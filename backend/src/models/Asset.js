const mongoose = require('mongoose');

const assetSchema = new mongoose.Schema(
  {
    name: { type: String, required: true, trim: true },
    type: {
      type: String,
      enum: ['BED', 'FAN', 'AC', 'STUDY_TABLE', 'CHAIR', 'CUPBOARD', 'OTHER'],
      required: true
    },
    block: { type: String, required: true, trim: true },
    roomNumber: { type: String, required: true, trim: true },
    condition: {
      type: String,
      enum: ['GOOD', 'NEEDS_REPAIR', 'DAMAGED'],
      default: 'GOOD'
    },
    quantity: { type: Number, default: 1 }
  },
  { timestamps: true, collection: 'assets' }
);

module.exports = mongoose.model('Asset', assetSchema);
