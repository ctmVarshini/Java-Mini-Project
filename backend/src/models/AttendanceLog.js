const mongoose = require('mongoose');

const attendanceLogSchema = new mongoose.Schema(
  {
    student: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    action: {
      type: String,
      enum: ['EXIT', 'ENTRY'],
      required: true
    },
    gate: { type: String, default: 'Main Gate' },
    timestamp: { type: Date, default: Date.now },
    isLateReturn: { type: Boolean, default: false },
    remarks: { type: String, default: '' },
    recordedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
    outpass: { type: mongoose.Schema.Types.ObjectId, ref: 'Outpass', default: null }
  },
  { timestamps: true, collection: 'attendance_logs' }
);

module.exports = mongoose.model('AttendanceLog', attendanceLogSchema);
