const express = require('express');
const crypto = require('crypto');
const fs = require('fs/promises');
const path = require('path');
const LostAndFound = require('../models/LostAndFound');
const { authenticate, authorize } = require('../middleware/auth');
const { notifyRoles, notifyUser } = require('../utils/notificationService');

const router = express.Router();
const imageDirectory = path.join(__dirname, '../../uploads/lost-and-found');
const categories = ['ELECTRONICS', 'DOCUMENTS', 'CLOTHING', 'KEYS', 'ACCESSORIES', 'ID_CARD', 'OTHER'];

const populateReport = query => query
  .populate('reportedBy', 'name userId phone')
  .populate('claimedBy', 'name userId phone')
  .populate('approvedBy', 'name userId');

router.post('/upload', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const { contentBase64, contentType } = req.body;
    if (typeof contentBase64 !== 'string' || typeof contentType !== 'string') return res.status(400).json({ error: 'An image file is required.' });
    const allowedTypes = { 'image/jpeg': 'jpg', 'image/png': 'png', 'image/webp': 'webp' };
    const extension = allowedTypes[contentType.toLowerCase()];
    if (!extension) return res.status(400).json({ error: 'Only JPEG, PNG, and WebP images are supported.' });
    const raw = contentBase64.replace(/^data:image\/(?:jpeg|png|webp);base64,/i, '');
    if (!/^[A-Za-z0-9+/]*={0,2}$/.test(raw)) return res.status(400).json({ error: 'Invalid image encoding.' });
    const bytes = Buffer.from(raw, 'base64');
    if (!bytes.length || bytes.length > 4 * 1024 * 1024) return res.status(400).json({ error: 'Image must be smaller than 4 MB.' });
    const isJpeg = bytes[0] === 0xff && bytes[1] === 0xd8 && bytes[2] === 0xff;
    const isPng = bytes.subarray(0, 8).equals(Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]));
    const isWebp = bytes.toString('ascii', 0, 4) === 'RIFF' && bytes.toString('ascii', 8, 12) === 'WEBP';
    if (!({ 'image/jpeg': isJpeg, 'image/png': isPng, 'image/webp': isWebp })[contentType.toLowerCase()]) {
      return res.status(400).json({ error: 'Image contents do not match the declared file type.' });
    }
    await fs.mkdir(imageDirectory, { recursive: true });
    const filename = `${crypto.randomUUID()}.${extension}`;
    await fs.writeFile(path.join(imageDirectory, filename), bytes, { flag: 'wx' });
    res.status(201).json({ imageUrl: `/uploads/lost-and-found/${filename}` });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.post('/', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const { itemName, category, description, reportType, location, reportDate, imageUrl = '', contactInfo = '' } = req.body;
    const parsedDate = typeof reportDate === 'string' ? new Date(`${reportDate}T00:00:00.000Z`) : new Date(NaN);
    const validDate = typeof reportDate === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(reportDate)
      && !Number.isNaN(parsedDate.getTime()) && parsedDate.toISOString().slice(0, 10) === reportDate;
    if (typeof itemName !== 'string' || !itemName.trim() || itemName.trim().length > 120) return res.status(400).json({ error: 'Item name is required (maximum 120 characters).' });
    if (!categories.includes(category)) return res.status(400).json({ error: 'Select a valid item category.' });
    if (typeof description !== 'string' || !description.trim() || description.trim().length > 1000) return res.status(400).json({ error: 'Description is required (maximum 1000 characters).' });
    if (!['LOST', 'FOUND'].includes(reportType)) return res.status(400).json({ error: 'Report type must be LOST or FOUND.' });
    if (typeof location !== 'string' || !location.trim() || location.trim().length > 200) return res.status(400).json({ error: 'Location is required (maximum 200 characters).' });
    if (!validDate || new Date(`${reportDate}T00:00:00.000Z`) > new Date()) return res.status(400).json({ error: 'Report date must be a valid date that is not in the future.' });
    if (reportType === 'LOST' && (typeof contactInfo !== 'string' || !contactInfo.trim())) return res.status(400).json({ error: 'Contact information is required for lost item reports.' });
    if (typeof contactInfo !== 'string' || contactInfo.length > 160) return res.status(400).json({ error: 'Contact information must be at most 160 characters.' });
    if (typeof imageUrl !== 'string' || (imageUrl && !/^\/uploads\/lost-and-found\/[a-f0-9-]+\.(jpg|png|webp)$/i.test(imageUrl))) return res.status(400).json({ error: 'Upload a valid item photograph.' });

    const report = await LostAndFound.create({
      itemName: itemName.trim(), category, description: description.trim(), reportType,
      location: location.trim(), reportDate: new Date(`${reportDate}T00:00:00.000Z`), imageUrl,
      contactInfo: contactInfo.trim(), reportedBy: req.user._id
    });
    await notifyRoles(['WARDEN', 'ADMIN'], `New ${reportType.toLowerCase()} item report`, `${req.user.name} reported a ${reportType.toLowerCase()} item: ${report.itemName}.`, 'LOST_FOUND_REPORT');
    await report.populate('reportedBy', 'name userId phone');
    res.status(201).json(report);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.get('/', authenticate, async (req, res) => {
  try {
    const filter = {};
    if (req.user.role === 'STUDENT') {
      if (req.query.mine === 'true') filter.$or = [{ reportedBy: req.user._id }, { claimedBy: req.user._id }];
      else filter.status = { $in: ['APPROVED', 'CLAIMED'] };
    }
    if (req.query.reportType && ['LOST', 'FOUND'].includes(req.query.reportType)) filter.reportType = req.query.reportType;
    if (req.query.category && categories.includes(req.query.category)) filter.category = req.query.category;
    if (req.query.status && ['PENDING', 'APPROVED', 'REJECTED', 'CLAIMED', 'RETURNED'].includes(req.query.status)) filter.status = req.query.status;
    if (req.query.search && typeof req.query.search === 'string') {
      const safe = req.query.search.slice(0, 80).replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      filter.itemName = { $regex: safe, $options: 'i' };
    }
    let query = LostAndFound.find(filter).sort({ createdAt: -1 });
    if (req.user.role !== 'STUDENT') query = populateReport(query);
    else query = query.populate('reportedBy', 'name userId');
    const reports = await query;
    const result = req.user.role === 'STUDENT' ? reports.map(doc => {
      const item = doc.toObject();
      delete item.claimDescription;
      delete item.claimedBy;
      delete item.approvedBy;
      return item;
    }) : reports;
    res.json(result);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.get('/:id', authenticate, async (req, res) => {
  try {
    const report = await populateReport(LostAndFound.findById(req.params.id));
    if (!report) return res.status(404).json({ error: 'Lost and found report not found.' });
    if (req.user.role === 'STUDENT' && !['APPROVED', 'CLAIMED'].includes(report.status)
        && !report.reportedBy._id.equals(req.user._id) && !(report.claimedBy && report.claimedBy._id.equals(req.user._id))) {
      return res.status(404).json({ error: 'Lost and found report not found.' });
    }
    const data = report.toObject();
    if (req.user.role === 'STUDENT' && report.claimedBy && !report.claimedBy._id.equals(req.user._id)) {
      delete data.claimDescription;
      delete data.claimedBy;
    }
    res.json(data);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.post('/:id/claim', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const claimDescription = typeof req.body.claimDescription === 'string' ? req.body.claimDescription.trim() : '';
    if (!claimDescription || claimDescription.length > 500) return res.status(400).json({ error: 'Claim details are required (maximum 500 characters).' });
    const report = await LostAndFound.findById(req.params.id);
    if (!report) return res.status(404).json({ error: 'Lost and found report not found.' });
    if (report.reportType !== 'FOUND' || report.status !== 'APPROVED') return res.status(409).json({ error: 'Only approved found items can be claimed.' });
    if (report.reportedBy.equals(req.user._id)) return res.status(403).json({ error: 'You cannot claim an item you reported.' });
    if (report.claimStatus === 'PENDING' || report.claimStatus === 'APPROVED') return res.status(409).json({ error: 'This item already has an active claim.' });
    report.claimedBy = req.user._id;
    report.claimDescription = claimDescription;
    report.claimStatus = 'PENDING';
    await report.save();
    await notifyRoles(['WARDEN', 'ADMIN'], 'Lost and found ownership claim', `${req.user.name} submitted an ownership claim for ${report.itemName}.`, 'LOST_FOUND_CLAIM');
    res.status(201).json({ message: 'Claim submitted for warden review.', claimStatus: report.claimStatus });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.patch('/:id/decision', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { decision } = req.body;
    if (!['APPROVED', 'REJECTED'].includes(decision)) return res.status(400).json({ error: 'decision must be APPROVED or REJECTED.' });
    const report = await LostAndFound.findById(req.params.id);
    if (!report) return res.status(404).json({ error: 'Lost and found report not found.' });
    if (report.status !== 'PENDING') return res.status(409).json({ error: 'Only pending reports can be reviewed.' });
    report.status = decision;
    if (decision === 'APPROVED') report.approvedBy = req.user._id;
    await report.save();
    await notifyUser(report.reportedBy, `Lost and found report ${decision.toLowerCase()}`, `Your ${report.reportType.toLowerCase()} report for ${report.itemName} was ${decision.toLowerCase()}.`, `LOST_FOUND_${decision}`);
    res.json(await populateReport(LostAndFound.findById(report._id)));
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.patch('/:id/claim-decision', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { decision } = req.body;
    if (!['APPROVED', 'REJECTED'].includes(decision)) return res.status(400).json({ error: 'decision must be APPROVED or REJECTED.' });
    const report = await LostAndFound.findById(req.params.id);
    if (!report) return res.status(404).json({ error: 'Lost and found report not found.' });
    if (report.reportType !== 'FOUND' || report.claimStatus !== 'PENDING' || !report.claimedBy) return res.status(409).json({ error: 'There is no pending ownership claim to review.' });
    report.claimStatus = decision;
    if (decision === 'APPROVED') report.status = 'CLAIMED';
    await report.save();
    await notifyUser(report.claimedBy, `Item claim ${decision.toLowerCase()}`, `Your claim for ${report.itemName} was ${decision.toLowerCase()}.`, `LOST_FOUND_CLAIM_${decision}`);
    res.json(await populateReport(LostAndFound.findById(report._id)));
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.patch('/:id/return', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const report = await LostAndFound.findById(req.params.id);
    if (!report) return res.status(404).json({ error: 'Lost and found report not found.' });
    if (!['APPROVED', 'CLAIMED'].includes(report.status)) return res.status(409).json({ error: 'Only approved or claimed items can be marked returned.' });
    report.status = 'RETURNED';
    report.returnedAt = new Date();
    await report.save();
    await notifyUser(report.reportedBy, 'Lost and found item returned', `Your ${report.reportType.toLowerCase()} item report for ${report.itemName} was marked returned.`, 'LOST_FOUND_RETURNED');
    if (report.claimedBy && !report.claimedBy.equals(report.reportedBy)) {
      await notifyUser(report.claimedBy, 'Lost and found item returned', `The item ${report.itemName} was marked returned.`, 'LOST_FOUND_RETURNED');
    }
    res.json(await populateReport(LostAndFound.findById(report._id)));
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.delete('/:id', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const report = await LostAndFound.findByIdAndDelete(req.params.id);
    if (!report) return res.status(404).json({ error: 'Lost and found report not found.' });
    if (report.imageUrl) {
      const filename = path.basename(report.imageUrl);
      await fs.unlink(path.join(imageDirectory, filename)).catch(() => {});
    }
    res.json({ message: 'Report deleted.' });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

module.exports = router;
