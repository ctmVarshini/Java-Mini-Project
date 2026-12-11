const express = require('express');
const Ticket = require('../models/Ticket');
const { authenticate, authorize } = require('../middleware/auth');
const { notifyRoles, notifyUser } = require('../utils/notificationService');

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
    await notifyRoles(['WARDEN', 'ADMIN'], 'New maintenance complaint', `${req.user.name} submitted: ${ticket.title}.`, 'MAINTENANCE_NEW');
    await ticket.populate('student', 'name userId block roomNumber');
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

    const previousStatus = ticket.status;
    if (status) ticket.status = status;
    if (assignedTo !== undefined) ticket.assignedTo = assignedTo;
    if (resolutionNotes !== undefined) ticket.resolutionNotes = resolutionNotes;

    await ticket.save();
    if (status && status !== previousStatus) {
      await notifyUser(ticket.student, 'Maintenance complaint updated', `Your complaint “${ticket.title}” is now ${status.replace('_', ' ').toLowerCase()}.`, 'MAINTENANCE_STATUS');
    }
    res.json(ticket);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.patch('/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const allowed = ['category', 'title', 'description', 'roomNumber', 'status', 'assignedTo', 'resolutionNotes'];
    const update = {};
    for (const field of allowed) {
      if (req.body[field] !== undefined) update[field] = req.body[field];
    }
    const beforeUpdate = await Ticket.findById(req.params.id).select('status student title');
    const ticket = await Ticket.findByIdAndUpdate(req.params.id, update, {
      new: true,
      runValidators: true
    }).populate('student', 'name userId block roomNumber');
    if (!ticket) {
      return res.status(404).json({ error: 'Ticket not found.' });
    }
    if (beforeUpdate && update.status && update.status !== beforeUpdate.status) {
      await notifyUser(beforeUpdate.student, 'Maintenance complaint updated', `Your complaint “${ticket.title}” is now ${update.status.replace('_', ' ').toLowerCase()}.`, 'MAINTENANCE_STATUS');
    }
    res.json(ticket);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

router.delete('/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const ticket = await Ticket.findByIdAndDelete(req.params.id);
    if (!ticket) {
      return res.status(404).json({ error: 'Ticket not found.' });
    }
    res.json({ message: 'Ticket deleted.' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
