const express = require('express');
const Outpass = require('../models/Outpass');
const AttendanceLog = require('../models/AttendanceLog');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();

// POST /api/v1/outpasses - Student submits outpass request
router.post('/', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const { type, reason, destination, fromDate, toDate } = req.body;
    if (!type || !reason || !destination || !fromDate || !toDate) {
      return res.status(400).json({ error: 'type, reason, destination, fromDate, and toDate are required.' });
    }
    const outpass = await Outpass.create({
      student: req.user._id,
      type,
      reason,
      destination,
      fromDate,
      toDate
    });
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
    outpass.status = decision;
    outpass.reviewedBy = req.user._id;
    outpass.reviewedAt = new Date();
    outpass.remarks = remarks || '';
    await outpass.save();
    res.json(outpass);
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
