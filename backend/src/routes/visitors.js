const express = require('express');
const Visitor = require('../models/Visitor');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();

// POST /api/v1/visitors - Record visitor entry
router.post('/', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { visitorName, phone, visitingStudentId, purpose } = req.body;
    if (!visitorName || !phone || !visitingStudentId || !purpose) {
      return res.status(400).json({ error: 'visitorName, phone, visitingStudentId, and purpose are required.' });
    }
    const visitor = await Visitor.create({
      visitorName,
      phone,
      visitingStudentId,
      purpose,
      recordedBy: req.user._id
    });
    res.status(201).json(visitor);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/visitors - List visitor entries
router.get('/', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const visitors = await Visitor.find().sort({ entryTime: -1 }).limit(100);
    res.json(visitors);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// PATCH /api/v1/visitors/:id/checkout - Mark visitor exit
router.patch('/:id/checkout', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const visitor = await Visitor.findByIdAndUpdate(
      req.params.id,
      { exitTime: new Date() },
      { new: true }
    );
    if (!visitor) {
      return res.status(404).json({ error: 'Visitor record not found.' });
    }
    res.json(visitor);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.patch('/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const allowed = ['visitorName', 'phone', 'visitingStudentId', 'purpose', 'entryTime', 'exitTime'];
    const update = {};
    for (const field of allowed) {
      if (req.body[field] !== undefined) update[field] = req.body[field];
    }
    const visitor = await Visitor.findByIdAndUpdate(req.params.id, update, {
      new: true,
      runValidators: true
    });
    if (!visitor) {
      return res.status(404).json({ error: 'Visitor record not found.' });
    }
    res.json(visitor);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.delete('/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const visitor = await Visitor.findByIdAndDelete(req.params.id);
    if (!visitor) {
      return res.status(404).json({ error: 'Visitor record not found.' });
    }
    res.json({ message: 'Visitor record deleted.' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
