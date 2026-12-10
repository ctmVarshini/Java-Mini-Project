const express = require('express');
const User = require('../models/User');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();

// GET /api/v1/users/me - Current user profile + roommates
router.get('/me', authenticate, async (req, res) => {
  try {
    const user = req.user.toObject();
    let roommates = [];
    if (user.block && user.roomNumber) {
      roommates = await User.find({
        block: user.block,
        roomNumber: user.roomNumber,
        _id: { $ne: user._id }
      }).select('name email userId bedNumber phone');
    }
    res.json({ ...user, roommates });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/users - List users (WARDEN, ADMIN only)
router.get('/', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const filter = {};
    if (req.query.role) {
      filter.role = req.query.role;
    }
    const users = await User.find(filter).select('-passwordHash').sort({ name: 1 });
    res.json(users);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
