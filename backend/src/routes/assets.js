const express = require('express');
const Asset = require('../models/Asset');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();

// POST /api/v1/assets - Add asset to a room
router.post('/', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { name, type, block, roomNumber, condition, quantity } = req.body;
    if (!name || !type || !block || !roomNumber) {
      return res.status(400).json({ error: 'name, type, block, and roomNumber are required.' });
    }
    const asset = await Asset.create({
      name,
      type,
      block,
      roomNumber,
      condition: condition || 'GOOD',
      quantity: quantity || 1
    });
    res.status(201).json(asset);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/assets - List assets (filterable by block/roomNumber)
router.get('/', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const filter = {};
    if (req.query.block) filter.block = req.query.block;
    if (req.query.roomNumber) filter.roomNumber = req.query.roomNumber;
    const assets = await Asset.find(filter).sort({ block: 1, roomNumber: 1, name: 1 });
    res.json(assets);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// PATCH /api/v1/assets/:id - Update asset condition/quantity
router.patch('/:id', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { condition, quantity } = req.body;
    const update = {};
    if (condition) update.condition = condition;
    if (quantity !== undefined) update.quantity = quantity;
    const asset = await Asset.findByIdAndUpdate(req.params.id, update, { new: true });
    if (!asset) {
      return res.status(404).json({ error: 'Asset not found.' });
    }
    res.json(asset);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.delete('/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const asset = await Asset.findByIdAndDelete(req.params.id);
    if (!asset) {
      return res.status(404).json({ error: 'Asset not found.' });
    }
    res.json({ message: 'Asset deleted.' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
