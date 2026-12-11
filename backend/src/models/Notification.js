const mongoose = require('mongoose');

const notificationSchema = new mongoose.Schema({
  recipient: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true, index: true },
  sender: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
  broadcastId: { type: mongoose.Schema.Types.ObjectId, default: null, index: true },
  title: { type: String, required: true, trim: true },
  message: { type: String, required: true, trim: true },
  type: { type: String, required: true, trim: true },
  isRead: { type: Boolean, default: false, index: true }
}, { timestamps: true, collection: 'notifications' });

notificationSchema.index({ recipient: 1, createdAt: -1 });
notificationSchema.index({ broadcastId: 1, createdAt: -1 });

module.exports = mongoose.model('Notification', notificationSchema);
