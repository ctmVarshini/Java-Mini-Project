const mongoose = require('mongoose');

const bedSchema = new mongoose.Schema(
  {
    bedNumber: { type: String, required: true },
    isOccupied: { type: Boolean, default: false },
    occupiedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null }
  },
  { _id: false }
);

const roomSchema = new mongoose.Schema(
  {
    block: { type: String, required: true, trim: true },
    roomNumber: { type: String, required: true, trim: true },
    floor: { type: Number, default: 1 },
    capacity: { type: Number, required: true },
    beds: [bedSchema]
  },
  { timestamps: true, collection: 'rooms' }
);

roomSchema.index({ block: 1, roomNumber: 1 }, { unique: true });

module.exports = mongoose.model('Room', roomSchema);
