const mongoose = require('mongoose');

const ticketSchema = new mongoose.Schema(
  {
    student: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    category: {
      type: String,
      enum: ['PLUMBING', 'ELECTRICAL', 'WIFI', 'CLEANLINESS'],
      required: true
    },
    title: { type: String, required: true },
    description: { type: String, required: true },
    roomNumber: { type: String, default: '' },
    status: {
      type: String,
      enum: ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'],
      default: 'OPEN'
    },
    assignedTo: { type: String, default: 'Unassigned' },
    resolutionNotes: { type: String, default: '' }
  },
  { timestamps: true, collection: 'tickets' }
);

module.exports = mongoose.model('Ticket', ticketSchema);
