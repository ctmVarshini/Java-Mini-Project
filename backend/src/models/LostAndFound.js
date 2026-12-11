const mongoose = require('mongoose');

const lostAndFoundSchema = new mongoose.Schema({
  itemName: { type: String, required: true, trim: true, maxlength: 120 },
  category: { type: String, enum: ['ELECTRONICS', 'DOCUMENTS', 'CLOTHING', 'KEYS', 'ACCESSORIES', 'ID_CARD', 'OTHER'], required: true },
  description: { type: String, required: true, trim: true, maxlength: 1000 },
  reportType: { type: String, enum: ['LOST', 'FOUND'], required: true },
  location: { type: String, required: true, trim: true, maxlength: 200 },
  reportDate: { type: Date, required: true },
  imageUrl: { type: String, default: '' },
  contactInfo: { type: String, default: '', trim: true, maxlength: 160 },
  reportedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  status: { type: String, enum: ['PENDING', 'APPROVED', 'REJECTED', 'CLAIMED', 'RETURNED'], default: 'PENDING', index: true },
  claimedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
  claimDescription: { type: String, default: '', maxlength: 500 },
  claimStatus: { type: String, enum: ['NONE', 'PENDING', 'APPROVED', 'REJECTED'], default: 'NONE' },
  approvedBy: { type: mongoose.Schema.Types.ObjectId, ref: 'User', default: null },
  returnedAt: { type: Date, default: null }
}, { timestamps: true, collection: 'lost_and_found' });

lostAndFoundSchema.index({ status: 1, reportType: 1, createdAt: -1 });
lostAndFoundSchema.index({ itemName: 'text', description: 'text' });

module.exports = mongoose.model('LostAndFound', lostAndFoundSchema);
