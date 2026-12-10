const express = require('express');
const Invoice = require('../models/Invoice');
const { authenticate } = require('../middleware/auth');

const router = express.Router();

// GET /api/v1/invoices - Inspect monthly hostel/mess invoices & rebates
router.get('/', authenticate, async (req, res) => {
  try {
    const filter = req.user.role === 'STUDENT' ? { student: req.user._id } : {};
    const invoices = await Invoice.find(filter)
      .populate('student', 'name userId block roomNumber')
      .sort({ year: -1, createdAt: -1 });
    res.json(invoices);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
