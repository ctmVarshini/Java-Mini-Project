const mongoose = require('mongoose');

const invoiceSchema = new mongoose.Schema(
  {
    student: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    month: { type: String, required: true },
    year: { type: Number, required: true },
    hostelFee: { type: Number, required: true },
    messFee: { type: Number, required: true },
    rebateAmount: { type: Number, default: 0 },
    totalAmount: { type: Number, required: true },
    status: {
      type: String,
      enum: ['PAID', 'UNPAID'],
      default: 'UNPAID'
    },
    dueDate: { type: String, required: true }
  },
  { timestamps: true, collection: 'invoices' }
);

module.exports = mongoose.model('Invoice', invoiceSchema);
