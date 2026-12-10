const mongoose = require('mongoose');

const visitorSchema = new mongoose.Schema(
  {
    visitorName: { type: String, required: true, trim: true },
    phone: { type: String, required: true, trim: true },
    visitingStudentId: { type: String, required: true, trim: true },
    purpose: { type: String, required: true },
    entryTime: { type: Date, default: Date.now },
    exitTime: { type: Date, default: null },
    recordedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null }
  },
  { timestamps: true, collection: 'visitors' }
);

module.exports = mongoose.model('Visitor', visitorSchema);
