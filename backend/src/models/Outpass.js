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
    remarks: { type: String, default: '' },
    qrToken: { type: String, select: false, default: null },
    qrExpiresAt: { type: Date, default: null },
    qrVerifiedAt: { type: Date, default: null },
    qrUsed: { type: Boolean, default: false },
    verifiedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null }
  },
  { timestamps: true, collection: 'outpasses' }
);

outpassSchema.index({ qrToken: 1 }, { unique: true, partialFilterExpression: { qrToken: { $type: 'string' } } });

module.exports = mongoose.model('Outpass', outpassSchema);
