const mongoose = require('mongoose');

const outpassSchema = new mongoose.Schema(
  {
    student: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    type: {
      type: String,
      enum: ['NIGHT_OUT', 'WEEKEND', 'HOME'],
      required: true
    },
    reason: { type: String, required: true },
    destination: { type: String, required: true },
    fromDate: { type: String, required: true },
    toDate: { type: String, required: true },
    status: {
      type: String,
      enum: ['PENDING', 'APPROVED', 'REJECTED'],
      default: 'PENDING'
    },
    reviewedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
    reviewedAt: { type: Date, default: null },
    remarks: { type: String, default: '' }
  },
  { timestamps: true, collection: 'outpasses' }
);

module.exports = mongoose.model('Outpass', outpassSchema);
