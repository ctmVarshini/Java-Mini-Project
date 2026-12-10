const mongoose = require('mongoose');

const messOptOutSchema = new mongoose.Schema(
  {
    student: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    date: { type: String, required: true },
    mealType: {
      type: String,
      enum: ['BREAKFAST', 'LUNCH', 'DINNER', 'ALL'],
      required: true
    },
    reason: { type: String, default: '' },
    rebateAmount: { type: Number, default: 60 }
  },
  { timestamps: true, collection: 'mess_opt_outs' }
);

module.exports = mongoose.model('MessOptOut', messOptOutSchema);
