const express = require('express');
const crypto = require('crypto');
const Outpass = require('../models/Outpass');
const AttendanceLog = require('../models/AttendanceLog');
const { authenticate, authorize } = require('../middleware/auth');
const { notifyRoles, notifyUser } = require('../utils/notificationService');

const router = express.Router();

// POST /api/v1/outpasses - Student submits outpass request
router.post('/', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const { type, reason, destination, fromDate, toDate } = req.body;
    if (!type || !reason || !destination || !fromDate || !toDate) {
      return res.status(400).json({ error: 'type, reason, destination, fromDate, and toDate are required.' });
    }
    const validDate = value => /^\d{4}-\d{2}-\d{2}$/.test(value)
      && !Number.isNaN(new Date(`${value}T00:00:00.000Z`).getTime())
      && new Date(`${value}T00:00:00.000Z`).toISOString().slice(0, 10) === value;
    if (!validDate(fromDate) || !validDate(toDate) || toDate < fromDate) {
      return res.status(400).json({ error: 'fromDate and toDate must be valid dates, and toDate cannot precede fromDate.' });
    }
    const outpass = await Outpass.create({
      student: req.user._id,
      type,
      reason,
      destination,
      fromDate,
      toDate
    });
    await notifyRoles(['WARDEN', 'ADMIN'], 'New outpass request', `${req.user.name} (${req.user.userId}) submitted an outpass request.`, 'OUTPASS_REQUEST');
    await outpass.populate('student', 'name userId block roomNumber');
    res.status(201).json(outpass);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/outpasses - List outpasses (supports ?status=PENDING)
router.get('/', authenticate, async (req, res) => {
  try {
    const filter = {};
    if (req.user.role === 'STUDENT') {
      filter.student = req.user._id;
    }
    if (req.query.status) {
      filter.status = req.query.status;
    }
    const outpasses = await Outpass.find(filter)
      .populate('student', 'name userId block roomNumber')
      .sort({ createdAt: -1 });
    res.json(outpasses);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// PATCH /api/v1/outpasses/:id/decision - Warden/Admin approves or rejects outpass
router.patch('/:id/decision', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { decision, remarks } = req.body;
    if (!['APPROVED', 'REJECTED'].includes(decision)) {
      return res.status(400).json({ error: 'decision must be APPROVED or REJECTED.' });
    }
    const outpass = await Outpass.findById(req.params.id);
    if (!outpass) {
      return res.status(404).json({ error: 'Outpass not found.' });
    }
    const previousStatus = outpass.status;
    outpass.status = decision;
    outpass.reviewedBy = req.user._id;
    outpass.reviewedAt = new Date();
    outpass.remarks = remarks || '';
    if (decision === 'APPROVED') {
      outpass.qrToken = crypto.randomBytes(32).toString('hex');
      const returnAt = new Date(`${outpass.toDate}T23:59:59.999Z`);
      outpass.qrExpiresAt = Number.isNaN(returnAt.getTime()) ? new Date(Date.now() + 86400000) : returnAt;
      outpass.qrVerifiedAt = null;
      outpass.qrUsed = false;
      outpass.verifiedBy = null;
    } else {
      outpass.qrToken = null;
      outpass.qrExpiresAt = null;
      outpass.qrVerifiedAt = null;
      outpass.qrUsed = false;
      outpass.verifiedBy = null;
    }
    await outpass.save();
    if (previousStatus !== decision) {
      await notifyUser(outpass.student, `Outpass ${decision.toLowerCase()}`, `Your outpass request was ${decision.toLowerCase()}.${outpass.remarks ? ` Warden remarks: ${outpass.remarks}` : ''}`, `OUTPASS_${decision}`);
    }
    await outpass.populate('student', 'name userId block roomNumber');
    outpass.qrToken = undefined;
    res.json(outpass);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// A student's own approved pass is the only endpoint that returns its QR token.
router.get('/mine/:id/qr', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const outpass = await Outpass.findOne({ _id: req.params.id, student: req.user._id }).select('+qrToken');
    if (!outpass) return res.status(404).json({ error: 'Outpass not found.' });
    if (outpass.status !== 'APPROVED') return res.status(409).json({ error: 'QR is available only for approved outpasses.' });
    // Backfill passes approved before QR support was installed.
    if (!outpass.qrToken) {
      outpass.qrToken = crypto.randomBytes(32).toString('hex');
      outpass.qrExpiresAt = new Date(`${outpass.toDate}T23:59:59.999Z`);
      outpass.qrVerifiedAt = null;
      outpass.qrUsed = false;
      await outpass.save();
    }
    res.json({ token: outpass.qrToken, expiresAt: outpass.qrExpiresAt, used: outpass.qrUsed });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

// Gate staff validate the token and record alternating exit/entry scans.
router.post('/verify-qr', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const token = typeof req.body.token === 'string' ? req.body.token.trim() : '';
    if (!/^[a-f0-9]{64}$/i.test(token)) return res.status(400).json({ success: false, message: 'Invalid QR code.' });
    const outpass = await Outpass.findOne({ qrToken: token }).select('+qrToken').populate('student', 'name userId');
    const reject = (message, status = 400) => res.status(status).json({ success: false, message });
    if (!outpass || !outpass.student) return reject('QR code is not genuine.', 404);
    if (outpass.status !== 'APPROVED') return reject('Outpass is not approved.');
    const now = new Date();
    if (!outpass.qrExpiresAt || outpass.qrExpiresAt < now || new Date(`${outpass.fromDate}T00:00:00.000Z`) > now) return reject('Outpass is outside its valid date range.');
    if (outpass.qrUsed) return reject('This outpass has already been used.');
    if (outpass.qrVerifiedAt && now.getTime() - outpass.qrVerifiedAt.getTime() < 3000) return reject('Duplicate scan ignored.');
    const previous = await AttendanceLog.findOne({ outpass: outpass._id }).sort({ timestamp: -1 });
    const action = !previous || previous.action === 'ENTRY' ? 'EXIT' : 'ENTRY';
    const claimed = await Outpass.findOneAndUpdate(
      { _id: outpass._id, qrUsed: false, qrVerifiedAt: outpass.qrVerifiedAt },
      { $set: { qrVerifiedAt: now, verifiedBy: req.user._id } },
      { new: true }
    );
    if (!claimed) return reject('Duplicate or concurrent scan rejected.');
    const log = await AttendanceLog.create({ student: outpass.student._id, outpass: outpass._id, action, gate: req.body.gate || 'Main Gate', timestamp: now, isLateReturn: action === 'ENTRY' && now.getHours() >= 21, recordedBy: req.user._id, remarks: 'Verified by outpass QR' });
    if (action === 'ENTRY') await Outpass.updateOne({ _id: outpass._id, qrUsed: false }, { $set: { qrUsed: true } });
    res.status(201).json({ success: true, message: `${action} recorded successfully for ${outpass.student.name}.`, action, student: outpass.student, timestamp: now, used: action === 'ENTRY' });
  } catch (err) { res.status(500).json({ success: false, message: err.message }); }
});

router.patch('/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const allowed = ['type', 'reason', 'destination', 'fromDate', 'toDate'];
    const update = {};
    for (const field of allowed) {
      if (req.body[field] !== undefined) update[field] = req.body[field];
    }
    const outpass = await Outpass.findByIdAndUpdate(req.params.id, update, {
      new: true,
      runValidators: true
    }).populate('student', 'name userId block roomNumber');
    if (!outpass) {
      return res.status(404).json({ error: 'Outpass not found.' });
    }
    res.json(outpass);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.delete('/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const outpass = await Outpass.findByIdAndDelete(req.params.id);
    if (!outpass) {
      return res.status(404).json({ error: 'Outpass not found.' });
    }
    res.json({ message: 'Outpass deleted.' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/outpasses/late-alerts - Approved outpasses expired without ENTRY log
router.get('/late-alerts', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const today = new Date().toISOString().slice(0, 10);
    const expiredOutpasses = await Outpass.find({
      status: 'APPROVED',
      toDate: { $lt: today }
    }).populate('student', 'name userId block roomNumber phone');

    const alerts = [];
    for (const op of expiredOutpasses) {
      if (!op.student) continue;
      const entryLog = await AttendanceLog.findOne({
        student: op.student._id,
        action: 'ENTRY',
        timestamp: { $gte: new Date(op.fromDate) }
      });
      if (!entryLog) {
        alerts.push(op);
      }
    }
    res.json(alerts);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
