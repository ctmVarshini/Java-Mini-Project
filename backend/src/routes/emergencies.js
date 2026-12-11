const express = require('express');
const Emergency = require('../models/Emergency');
const { authenticate, authorize } = require('../middleware/auth');
const { notifyRoles, notifyUser } = require('../utils/notificationService');

const router = express.Router();

router.post('/', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const { emergencyType, description, location = '' } = req.body;
    const categories = ['MEDICAL', 'FIRE', 'SECURITY', 'OTHER'];
    if (!categories.includes(emergencyType)) return res.status(400).json({ error: 'Select a valid emergency category.' });
    if (typeof description !== 'string' || !description.trim()) return res.status(400).json({ error: 'A short emergency description is required.' });
    if (typeof location !== 'string') return res.status(400).json({ error: 'location must be text.' });

    const emergency = await Emergency.create({
      student: req.user._id,
      emergencyType,
      description: description.trim().slice(0, 500),
      location: location.trim().slice(0, 250)
    });
    await notifyRoles(['WARDEN', 'ADMIN'], 'Student SOS emergency', `${req.user.name} (${req.user.userId}) reported a ${emergencyType.toLowerCase()} emergency${req.user.roomNumber ? ` in room ${req.user.block}-${req.user.roomNumber}` : ''}.`, 'SOS_EMERGENCY');
    await emergency.populate('student', 'name userId block roomNumber');
    res.status(201).json(emergency);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.get('/', authenticate, async (req, res) => {
  try {
    const filter = {};
    if (req.user.role === 'STUDENT') filter.student = req.user._id;
    if (req.query.activeOnly === 'true') filter.status = { $in: ['ACTIVE', 'ACKNOWLEDGED'] };
    const emergencies = await Emergency.find(filter)
      .populate('student', 'name userId block roomNumber')
      .populate('acknowledgedBy', 'name userId')
      .sort({ createdAt: -1 });
    res.json(emergencies);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.patch('/:id/status', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { status } = req.body;
    if (!['ACKNOWLEDGED', 'RESOLVED'].includes(status)) return res.status(400).json({ error: 'status must be ACKNOWLEDGED or RESOLVED.' });
    const emergency = await Emergency.findById(req.params.id);
    if (!emergency) return res.status(404).json({ error: 'Emergency request not found.' });
    if (emergency.status === 'RESOLVED') return res.status(409).json({ error: 'This emergency is already resolved.' });
    if (emergency.status === status) return res.status(409).json({ error: `This emergency is already ${status.toLowerCase()}.` });

    emergency.status = status;
    if (status === 'ACKNOWLEDGED') emergency.acknowledgedBy = req.user._id;
    if (status === 'RESOLVED') emergency.resolvedAt = new Date();
    await emergency.save();
    const studentId = emergency.student;
    await notifyUser(studentId,
      status === 'ACKNOWLEDGED' ? 'Emergency acknowledged' : 'Emergency resolved',
      status === 'ACKNOWLEDGED' ? 'The warden has acknowledged your emergency request.' : 'The warden has marked your emergency request as resolved.',
      `SOS_${status}`);
    await emergency.populate('student', 'name userId block roomNumber');
    await emergency.populate('acknowledgedBy', 'name userId');
    res.json(emergency);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

module.exports = router;
