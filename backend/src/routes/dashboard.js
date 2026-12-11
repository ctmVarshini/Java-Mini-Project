const express = require('express');
const User = require('../models/User');
const Room = require('../models/Room');
const Outpass = require('../models/Outpass');
const Ticket = require('../models/Ticket');
const AttendanceLog = require('../models/AttendanceLog');
const Emergency = require('../models/Emergency');
const LostAndFound = require('../models/LostAndFound');
const { authenticate, authorize } = require('../middleware/auth');

const router = express.Router();

router.get('/stats', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const now = new Date();
    const startOfToday = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    const startOfTomorrow = new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1);
    const firstMonth = new Date(Date.UTC(now.getUTCFullYear(), now.getUTCMonth() - 5, 1));

    const [
      students, rooms, bedTotals, pendingOutpasses, approvedOutpasses,
      openComplaints, resolvedComplaints, checkInsToday, checkOutsToday, activeEmergencyRequests, activeLostAndFound,
      complaintStatusRows, monthlyComplaintRows, monthlyOutpassRows
    ] = await Promise.all([
      User.countDocuments({ role: 'STUDENT' }),
      Room.countDocuments(),
      Room.aggregate([
        { $group: {
          _id: null,
          total: { $sum: { $cond: [
            { $gt: [{ $size: { $ifNull: ['$beds', []] } }, 0] },
            { $size: { $ifNull: ['$beds', []] } },
            { $ifNull: ['$capacity', 0] }
          ] } },
          occupied: { $sum: { $size: { $filter: {
            input: { $ifNull: ['$beds', []] }, as: 'bed', cond: { $eq: ['$$bed.isOccupied', true] }
          } } } }
        } }
      ]),
      Outpass.countDocuments({ status: 'PENDING' }),
      Outpass.countDocuments({ status: 'APPROVED' }),
      Ticket.countDocuments({ status: { $in: ['OPEN', 'IN_PROGRESS'] } }),
      Ticket.countDocuments({ status: { $in: ['RESOLVED', 'CLOSED'] } }),
      AttendanceLog.countDocuments({ action: 'ENTRY', timestamp: { $gte: startOfToday, $lt: startOfTomorrow } }),
      AttendanceLog.countDocuments({ action: 'EXIT', timestamp: { $gte: startOfToday, $lt: startOfTomorrow } }),
      Emergency.countDocuments({ status: { $in: ['ACTIVE', 'ACKNOWLEDGED'] } }),
      LostAndFound.countDocuments({ status: { $in: ['APPROVED', 'CLAIMED'] } }),
      Ticket.aggregate([{ $group: { _id: '$status', count: { $sum: 1 } } }]),
      Ticket.aggregate([
        { $match: { createdAt: { $gte: firstMonth } } },
        { $group: { _id: { $dateToString: { format: '%Y-%m', date: '$createdAt' } }, count: { $sum: 1 } } },
        { $sort: { _id: 1 } }
      ]),
      Outpass.aggregate([
        { $match: { createdAt: { $gte: firstMonth } } },
        { $group: { _id: { $dateToString: { format: '%Y-%m', date: '$createdAt' } }, count: { $sum: 1 } } },
        { $sort: { _id: 1 } }
      ])
    ]);

    const monthLabels = [];
    for (let offset = 5; offset >= 0; offset -= 1) {
      const date = new Date(Date.UTC(now.getUTCFullYear(), now.getUTCMonth() - offset, 1));
      monthLabels.push(date.toISOString().slice(0, 7));
    }
    const fillMonths = rows => {
      const counts = new Map(rows.map(row => [row._id, row.count]));
      return monthLabels.map(month => ({ month, count: counts.get(month) || 0 }));
    };
    const bed = bedTotals[0] || { total: 0, occupied: 0 };
    const complaintStatuses = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'].map(status => ({
      status,
      count: (complaintStatusRows.find(row => row._id === status) || {}).count || 0
    }));

    res.json({
      generatedAt: now.toISOString(),
      students,
      rooms,
      occupiedBeds: bed.occupied,
      availableBeds: Math.max(0, bed.total - bed.occupied),
      pendingOutpasses,
      approvedOutpasses,
      openComplaints,
      resolvedComplaints,
      checkInsToday,
      checkOutsToday,
      activeEmergencyRequests,
      emergencyFeatureAvailable: true,
      lostAndFound: activeLostAndFound,
      lostAndFoundFeatureAvailable: true,
      charts: {
        bedOccupancy: [
          { name: 'Occupied', value: bed.occupied },
          { name: 'Available', value: Math.max(0, bed.total - bed.occupied) }
        ],
        monthlyComplaints: fillMonths(monthlyComplaintRows),
        monthlyOutpasses: fillMonths(monthlyOutpassRows),
        complaintStatuses
      }
    });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
