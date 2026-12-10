const express = require('express');
const MessMenu = require('../models/MessMenu');
const MessOptOut = require('../models/MessOptOut');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();

// GET /api/v1/mess/menu - View weekly mess menu
router.get('/menu', authenticate, async (req, res) => {
  try {
    const order = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
    const menus = await MessMenu.find();
    menus.sort((a, b) => order.indexOf(a.dayOfWeek) - order.indexOf(b.dayOfWeek));
    res.json(menus);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// POST /api/v1/mess/opt-outs - Student submits meal opt-out before cutoff
router.post('/opt-outs', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const { date, mealType, reason } = req.body;
    if (!date || !mealType) {
      return res.status(400).json({ error: 'date (YYYY-MM-DD) and mealType are required.' });
    }

    const rebateMap = { BREAKFAST: 50, LUNCH: 80, DINNER: 80, ALL: 200 };
    const optOut = await MessOptOut.create({
      student: req.user._id,
      date,
      mealType,
      reason: reason || '',
      rebateAmount: rebateMap[mealType] || 60
    });
    res.status(201).json(optOut);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/mess/opt-outs - List opt-outs
router.get('/opt-outs', authenticate, async (req, res) => {
  try {
    const filter = req.user.role === 'STUDENT' ? { student: req.user._id } : {};
    const optOuts = await MessOptOut.find(filter)
      .populate('student', 'name userId')
      .sort({ createdAt: -1 });
    res.json(optOuts);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
