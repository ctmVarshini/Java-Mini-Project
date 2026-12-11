const mongoose = require('mongoose');

const emergencySchema = new mongoose.Schema({
  student: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true, index: true },
  emergencyType: { type: String, enum: ['MEDICAL', 'FIRE', 'SECURITY', 'OTHER'], required: true },
  description: { type: String, required: true, trim: true, maxlength: 500 },
  location: { type: String, trim: true, default: '' },
  status: { type: String, enum: ['ACTIVE', 'ACKNOWLEDGED', 'RESOLVED'], default: 'ACTIVE', index: true },
  acknowledgedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
  resolvedAt: { type: Date, default: null }
}, { timestamps: true, collection: 'emergencies' });

emergencySchema.index({ status: 1, createdAt: -1 });

module.exports = mongoose.model('Emergency', emergencySchema);
