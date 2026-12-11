const express = require('express');
const AttendanceLog = require('../models/AttendanceLog');
const RollCall = require('../models/RollCall');
const User = require('../models/User');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();

// POST /api/v1/attendance/scan - Record gate entry/exit with late-return tracking
router.post('/scan', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { studentId, action, gate, isLateReturn, remarks } = req.body;
    if (!studentId || !['EXIT', 'ENTRY'].includes(action)) {
      return res.status(400).json({ error: 'studentId and action (EXIT or ENTRY) are required.' });
    }

    const student = await User.findOne({
      $or: [{ _id: studentId.match(/^[0-9a-fA-F]{24}$/) ? studentId : null }, { userId: studentId }],
      role: 'STUDENT'
    });
    if (!student) {
      return res.status(404).json({ error: 'Student not found.' });
    }

    // Auto-detect late return if ENTRY after 21:00 unless explicitly provided
    const now = new Date();
    const autoLate = action === 'ENTRY' && now.getHours() >= 21;
    const log = await AttendanceLog.create({
      student: student._id,
      action,
      gate: gate || 'Main Gate',
      timestamp: now,
      isLateReturn: typeof isLateReturn === 'boolean' ? isLateReturn : autoLate,
      remarks: remarks || '',
      recordedBy: req.user._id
    });

    const populated = await log.populate('student', 'name userId block roomNumber');
    res.status(201).json(populated);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/attendance/logs - View gate entry/exit logs
router.get('/logs', authenticate, async (req, res) => {
  try {
    const filter = {};
    if (req.user.role === 'STUDENT') {
      filter.student = req.user._id;
    }
    if (req.query.lateOnly === 'true') {
      filter.isLateReturn = true;
    }
    const logs = await AttendanceLog.find(filter)
      .populate('student', 'name userId block roomNumber')
      .sort({ timestamp: -1 })
      .limit(100);
    res.json(logs);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// POST /api/v1/attendance/roll-call - Record nightly roll call check-in
router.post('/roll-call', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { studentId, date, status } = req.body;
    if (!studentId || !status) {
      return res.status(400).json({ error: 'studentId and status (PRESENT, ABSENT, ON_OUTPASS) are required.' });
    }
    const student = await User.findOne({
      $or: [{ _id: studentId.match(/^[0-9a-fA-F]{24}$/) ? studentId : null }, { userId: studentId }],
      role: 'STUDENT'
    });
    if (!student) {
      return res.status(404).json({ error: 'Student not found.' });
    }
    const rollDate = date || new Date().toISOString().slice(0, 10);
    const record = await RollCall.findOneAndUpdate(
      { student: student._id, date: rollDate },
      { status, recordedBy: req.user._id },
      { upsert: true, new: true }
    ).populate('student', 'name userId block roomNumber');
    res.status(201).json(record);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/attendance/roll-call - View nightly roll call records
router.get('/roll-call', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const filter = {};
    if (req.query.date) filter.date = req.query.date;
    const records = await RollCall.find(filter)
      .populate('student', 'name userId block roomNumber')
      .sort({ date: -1, createdAt: -1 })
      .limit(100);
    res.json(records);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.patch('/logs/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const allowed = ['action', 'gate', 'timestamp', 'isLateReturn', 'remarks'];
    const update = {};
    for (const field of allowed) {
      if (req.body[field] !== undefined) update[field] = req.body[field];
    }
    const log = await AttendanceLog.findByIdAndUpdate(req.params.id, update, {
      new: true,
      runValidators: true
    }).populate('student', 'name userId block roomNumber');
    if (!log) {
      return res.status(404).json({ error: 'Attendance log not found.' });
    }
    res.json(log);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.delete('/logs/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const log = await AttendanceLog.findByIdAndDelete(req.params.id);
    if (!log) {
      return res.status(404).json({ error: 'Attendance log not found.' });
    }
    res.json({ message: 'Attendance log deleted.' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.patch('/roll-call/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const record = await RollCall.findByIdAndUpdate(
      req.params.id,
      { status: req.body.status },
      { new: true, runValidators: true }
    ).populate('student', 'name userId block roomNumber');
    if (!record) {
      return res.status(404).json({ error: 'Roll call record not found.' });
    }
    res.json(record);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.delete('/roll-call/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const record = await RollCall.findByIdAndDelete(req.params.id);
    if (!record) {
      return res.status(404).json({ error: 'Roll call record not found.' });
    }
    res.json({ message: 'Roll call record deleted.' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
