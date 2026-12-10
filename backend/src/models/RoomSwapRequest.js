const mongoose = require('mongoose');

const roomSwapRequestSchema = new mongoose.Schema(
  {
    student: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    currentBlock: { type: String, required: true },
    currentRoomNumber: { type: String, required: true },
    currentBedNumber: { type: String, required: true },
    targetBlock: { type: String, required: true },
    targetRoomNumber: { type: String, required: true },
    targetBedNumber: { type: String, required: true },
    reason: { type: String, required: true },
    status: {
      type: String,
      enum: ['PENDING', 'APPROVED', 'REJECTED'],
      default: 'PENDING'
    },
    reviewedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
    reviewedAt: { type: Date, default: null },
    remarks: { type: String, default: '' }
  },
  { timestamps: true, collection: 'room_swap_requests' }
);

module.exports = mongoose.model('RoomSwapRequest', roomSwapRequestSchema);
