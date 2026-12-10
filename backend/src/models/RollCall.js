const mongoose = require('mongoose');

const rollCallSchema = new mongoose.Schema(
  {
    student: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    date: { type: String, required: true }, // YYYY-MM-DD
    status: {
      type: String,
      enum: ['PRESENT', 'ABSENT', 'ON_OUTPASS'],
      required: true
    },
    recordedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null }
  },
  { timestamps: true, collection: 'roll_calls' }
);

rollCallSchema.index({ student: 1, date: 1 }, { unique: true });

module.exports = mongoose.model('RollCall', rollCallSchema);
