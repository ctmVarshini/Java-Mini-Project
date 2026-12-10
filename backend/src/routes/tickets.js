const express = require('express');
const Ticket = require('../models/Ticket');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();

// POST /api/v1/tickets - Student creates maintenance/complaint ticket
router.post('/', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const { category, title, description } = req.body;
    if (!category || !description) {
      return res.status(400).json({ error: 'category and description are required.' });
    }
    const ticket = await Ticket.create({
      student: req.user._id,
      category,
      title: title || `${category} Issue`,
      description,
      roomNumber: req.user.roomNumber ? `${req.user.block}-${req.user.roomNumber}` : 'General'
    });
    res.status(201).json(ticket);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/tickets - List tickets (filterable by status & category)
router.get('/', authenticate, async (req, res) => {
  try {
    const filter = {};
    if (req.user.role === 'STUDENT') {
      filter.student = req.user._id;
    }
    if (req.query.status) filter.status = req.query.status;
    if (req.query.category) filter.category = req.query.category;

    const tickets = await Ticket.find(filter)
      .populate('student', 'name userId block roomNumber')
      .sort({ createdAt: -1 });
    res.json(tickets);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// PATCH /api/v1/tickets/:id/status - Warden/Admin assigns & updates ticket status
router.patch('/:id/status', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { status, assignedTo, resolutionNotes } = req.body;
    const validStatuses = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];
    if (status && !validStatuses.includes(status)) {
      return res.status(400).json({ error: `status must be one of ${validStatuses.join(', ')}` });
    }

    const ticket = await Ticket.findById(req.params.id);
    if (!ticket) {
      return res.status(404).json({ error: 'Ticket not found.' });
    }

    if (status) ticket.status = status;
    if (assignedTo !== undefined) ticket.assignedTo = assignedTo;
    if (resolutionNotes !== undefined) ticket.resolutionNotes = resolutionNotes;

    await ticket.save();
    res.json(ticket);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
