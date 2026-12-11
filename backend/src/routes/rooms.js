const express = require('express');
const Room = require('../models/Room');
const User = require('../models/User');
const RoomSwapRequest = require('../models/RoomSwapRequest');
const { authenticate, authorize } = require('../middleware/auth');
const { notifyRoles, notifyUser } = require('../utils/notificationService');

const router = express.Router();

// GET /api/v1/rooms - View rooms, bed occupancy, and available beds
router.get('/rooms', authenticate, async (req, res) => {
  try {
    const filter = {};
    if (req.query.block) filter.block = req.query.block;
    const rooms = await Room.find(filter)
      .populate('beds.occupiedBy', 'name userId email')
      .sort({ block: 1, roomNumber: 1 });
    res.json(rooms);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// POST /api/v1/allocations - Assign student to an available bed (409 Conflict if occupied)
router.post('/allocations', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { studentId, block, roomNumber, bedNumber } = req.body;
    if (!studentId || !block || !roomNumber || !bedNumber) {
      return res.status(400).json({ error: 'studentId, block, roomNumber, and bedNumber are required.' });
    }

    const student = await User.findOne({
      $or: [{ _id: studentId.match(/^[0-9a-fA-F]{24}$/) ? studentId : null }, { userId: studentId }],
      role: 'STUDENT'
    });
    if (!student) {
      return res.status(404).json({ error: 'Student not found.' });
    }

    const room = await Room.findOne({ block, roomNumber });
    if (!room) {
      return res.status(404).json({ error: 'Room not found.' });
    }

    const occupiedCount = room.beds.filter((b) => b.isOccupied).length;
    if (occupiedCount >= room.capacity) {
      return res.status(409).json({ error: `Conflict: Room ${block}-${roomNumber} has reached full capacity (${room.capacity}).` });
    }

    const targetBed = room.beds.find((b) => b.bedNumber === bedNumber);
    if (!targetBed) {
      return res.status(404).json({ error: `Bed ${bedNumber} not found in room ${block}-${roomNumber}.` });
    }

    if (targetBed.isOccupied) {
      return res.status(409).json({ error: `Conflict: Bed ${bedNumber} in ${block}-${roomNumber} is already occupied.` });
    }

    // Free previous bed if student was already allocated
    if (student.block && student.roomNumber && student.bedNumber) {
      const prevRoom = await Room.findOne({ block: student.block, roomNumber: student.roomNumber });
      if (prevRoom) {
        const prevBed = prevRoom.beds.find((b) => b.bedNumber === student.bedNumber);
        if (prevBed) {
          prevBed.isOccupied = false;
          prevBed.occupiedBy = null;
          await prevRoom.save();
        }
      }
    }

    targetBed.isOccupied = true;
    targetBed.occupiedBy = student._id;
    await room.save();

    student.block = block;
    student.roomNumber = roomNumber;
    student.bedNumber = bedNumber;
    await student.save();

    res.status(201).json({
      message: `Allocated ${student.name} (${student.userId}) to ${block}-${roomNumber} Bed ${bedNumber}.`,
      room
    });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// POST /api/v1/room-swap-requests - Student requests a room swap
router.post('/room-swap-requests', authenticate, authorize('STUDENT'), async (req, res) => {
  try {
    const { targetBlock, targetRoomNumber, targetBedNumber, reason } = req.body;
    if (!targetBlock || !targetRoomNumber || !targetBedNumber || !reason) {
      return res.status(400).json({ error: 'targetBlock, targetRoomNumber, targetBedNumber, and reason are required.' });
    }

    const swapRequest = await RoomSwapRequest.create({
      student: req.user._id,
      currentBlock: req.user.block || 'UNASSIGNED',
      currentRoomNumber: req.user.roomNumber || 'UNASSIGNED',
      currentBedNumber: req.user.bedNumber || 'UNASSIGNED',
      targetBlock,
      targetRoomNumber,
      targetBedNumber,
      reason
    });

    await notifyRoles(['WARDEN', 'ADMIN'], 'New room swap request', `${req.user.name} (${req.user.userId}) requested a room change.`, 'ROOM_SWAP_REQUEST');
    await swapRequest.populate('student', 'name userId email');
    res.status(201).json(swapRequest);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET /api/v1/room-swap-requests - List swap requests
router.get('/room-swap-requests', authenticate, async (req, res) => {
  try {
    const filter = {};
    if (req.user.role === 'STUDENT') {
      filter.student = req.user._id;
    } else if (req.query.status) {
      filter.status = req.query.status;
    }
    const requests = await RoomSwapRequest.find(filter)
      .populate('student', 'name userId email')
      .sort({ createdAt: -1 });
    res.json(requests);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// PATCH /api/v1/room-swap-requests/:id/decision - Approve/reject room swap
router.patch('/room-swap-requests/:id/decision', authenticate, authorize('WARDEN', 'ADMIN'), async (req, res) => {
  try {
    const { decision, remarks } = req.body;
    if (!['APPROVED', 'REJECTED'].includes(decision)) {
      return res.status(400).json({ error: 'decision must be APPROVED or REJECTED.' });
    }

    const swapReq = await RoomSwapRequest.findById(req.params.id);
    if (!swapReq) {
      return res.status(404).json({ error: 'Room swap request not found.' });
    }
    if (swapReq.status !== 'PENDING') {
      return res.status(400).json({ error: `Request is already ${swapReq.status}.` });
    }

    if (decision === 'APPROVED') {
      const targetRoom = await Room.findOne({ block: swapReq.targetBlock, roomNumber: swapReq.targetRoomNumber });
      if (!targetRoom) {
        return res.status(404).json({ error: 'Target room not found.' });
      }
      const targetBed = targetRoom.beds.find((b) => b.bedNumber === swapReq.targetBedNumber);
      if (!targetBed || targetBed.isOccupied) {
        return res.status(409).json({ error: 'Target bed is not available.' });
      }

      const student = await User.findById(swapReq.student);
      if (student.block && student.roomNumber && student.bedNumber) {
        const oldRoom = await Room.findOne({ block: student.block, roomNumber: student.roomNumber });
        if (oldRoom) {
          const oldBed = oldRoom.beds.find((b) => b.bedNumber === student.bedNumber);
          if (oldBed) {
            oldBed.isOccupied = false;
            oldBed.occupiedBy = null;
            await oldRoom.save();
          }
        }
      }

      targetBed.isOccupied = true;
      targetBed.occupiedBy = student._id;
      await targetRoom.save();

      student.block = swapReq.targetBlock;
      student.roomNumber = swapReq.targetRoomNumber;
      student.bedNumber = swapReq.targetBedNumber;
      await student.save();
    }

    swapReq.status = decision;
    swapReq.reviewedBy = req.user._id;
    swapReq.reviewedAt = new Date();
    swapReq.remarks = remarks || '';
    await swapReq.save();
    await notifyUser(swapReq.student, `Room swap ${decision.toLowerCase()}`, `Your room swap request was ${decision.toLowerCase()}.${swapReq.remarks ? ` Warden remarks: ${swapReq.remarks}` : ''}`, `ROOM_SWAP_${decision}`);

    res.json(swapReq);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// PATCH /api/v1/room-swap-requests/:id - Admin edits request details
router.patch('/room-swap-requests/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const allowed = ['targetBlock', 'targetRoomNumber', 'targetBedNumber', 'reason'];
    const update = {};
    for (const field of allowed) {
      if (req.body[field] !== undefined) update[field] = req.body[field];
    }
    const request = await RoomSwapRequest.findByIdAndUpdate(req.params.id, update, {
      new: true,
      runValidators: true
    }).populate('student', 'name userId email');
    if (!request) {
      return res.status(404).json({ error: 'Room swap request not found.' });
    }
    res.json(request);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// DELETE /api/v1/room-swap-requests/:id - Admin deletes completed request
router.delete('/room-swap-requests/:id', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const request = await RoomSwapRequest.findByIdAndDelete(req.params.id);
    if (!request) {
      return res.status(404).json({ error: 'Room swap request not found.' });
    }
    res.json({ message: 'Room swap request deleted.' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// DELETE /api/v1/allocations/:studentId - Admin removes a student's bed allocation
router.delete('/allocations/:studentId', authenticate, authorize('ADMIN'), async (req, res) => {
  try {
    const student = await User.findOne({
      $or: [{ _id: req.params.studentId.match(/^[0-9a-fA-F]{24}$/) ? req.params.studentId : null }, { userId: req.params.studentId }],
      role: 'STUDENT'
    });
    if (!student) {
      return res.status(404).json({ error: 'Student not found.' });
    }
    if (student.block && student.roomNumber && student.bedNumber) {
      const room = await Room.findOne({ block: student.block, roomNumber: student.roomNumber });
      if (room) {
        const bed = room.beds.find((item) => item.bedNumber === student.bedNumber);
        if (bed) {
          bed.isOccupied = false;
          bed.occupiedBy = null;
          await room.save();
        }
      }
    }
    student.block = null;
    student.roomNumber = null;
    student.bedNumber = null;
    await student.save();
    res.json({ message: `Removed allocation for ${student.name} (${student.userId}).` });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;
