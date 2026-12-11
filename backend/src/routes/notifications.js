const express = require('express');
const mongoose = require('mongoose');
const Notification = require('../models/Notification');
const User = require('../models/User');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();
router.use(authenticate);

router.post('/broadcasts', authorize('ADMIN'), async (req, res) => {
  try {
    const title = typeof req.body.title === 'string' ? req.body.title.trim() : '';
    const message = typeof req.body.message === 'string' ? req.body.message.trim() : '';
    if (!title || !message) return res.status(400).json({ error: 'title and message are required.' });
    const students = await User.find({ role: 'STUDENT' }).select('_id');
    const broadcastId = new mongoose.Types.ObjectId();
    if (students.length) {
      await Notification.insertMany(students.map(student => ({
        recipient: student._id,
        sender: req.user._id,
        broadcastId,
        title,
        message,
        type: 'HOSTEL_ANNOUNCEMENT'
      })));
    }
    res.status(201).json({ broadcastId, title, message, recipients: students.length, createdAt: new Date() });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.get('/broadcasts', authorize('ADMIN'), async (req, res) => {
  try {
    const broadcasts = await Notification.aggregate([
      { $match: { type: 'HOSTEL_ANNOUNCEMENT', broadcastId: { $ne: null } } },
      { $sort: { createdAt: -1 } },
      { $group: {
        _id: '$broadcastId',
        title: { $first: '$title' },
        message: { $first: '$message' },
        createdAt: { $first: '$createdAt' },
        recipients: { $sum: 1 },
        unreadRecipients: { $sum: { $cond: [{ $eq: ['$isRead', false] }, 1, 0] } }
      } },
      { $sort: { createdAt: -1 } },
      { $limit: 100 },
      { $project: { _id: 0, broadcastId: '$_id', title: 1, message: 1, createdAt: 1, recipients: 1, unreadRecipients: 1 } }
    ]);
    res.json(broadcasts);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.patch('/broadcasts/:id', authorize('ADMIN'), async (req, res) => {
  try {
    if (!mongoose.Types.ObjectId.isValid(req.params.id)) return res.status(400).json({ error: 'Invalid broadcast ID.' });
    const title = typeof req.body.title === 'string' ? req.body.title.trim() : '';
    const message = typeof req.body.message === 'string' ? req.body.message.trim() : '';
    if (!title || !message) return res.status(400).json({ error: 'title and message are required.' });
    const result = await Notification.updateMany(
      { broadcastId: req.params.id, type: 'HOSTEL_ANNOUNCEMENT' },
      { $set: { title, message } }
    );
    if (!result.matchedCount) return res.status(404).json({ error: 'Broadcast not found.' });
    res.json({ message: 'Announcement updated for all students.', updated: result.modifiedCount });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.delete('/broadcasts/:id', authorize('ADMIN'), async (req, res) => {
  try {
    if (!mongoose.Types.ObjectId.isValid(req.params.id)) return res.status(400).json({ error: 'Invalid broadcast ID.' });
    const result = await Notification.deleteMany({ broadcastId: req.params.id, type: 'HOSTEL_ANNOUNCEMENT' });
    if (!result.deletedCount) return res.status(404).json({ error: 'Broadcast not found.' });
    res.json({ message: 'Announcement removed from all student dashboards.', deleted: result.deletedCount });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.get('/unread-count', async (req, res) => {
  try {
    const unreadCount = await Notification.countDocuments({ recipient: req.user._id, isRead: false });
    res.json({ unreadCount });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.get('/', async (req, res) => {
  try {
    const notifications = await Notification.find({ recipient: req.user._id }).sort({ createdAt: -1 }).limit(100);
    res.json(notifications);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.patch('/read-all', async (req, res) => {
  try {
    const result = await Notification.updateMany({ recipient: req.user._id, isRead: false }, { $set: { isRead: true } });
    res.json({ message: 'All notifications marked as read.', updated: result.modifiedCount });
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.patch('/:id/read', async (req, res) => {
  try {
    const notification = await Notification.findOneAndUpdate(
      { _id: req.params.id, recipient: req.user._id },
      { $set: { isRead: true } },
      { new: true }
    );
    if (!notification) return res.status(404).json({ error: 'Notification not found.' });
    res.json(notification);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

module.exports = router;
