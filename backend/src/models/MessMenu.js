const mongoose = require('mongoose');

const messMenuSchema = new mongoose.Schema(
  {
    dayOfWeek: {
      type: String,
      enum: ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'],
      required: true,
      unique: true
    },
    breakfast: { type: String, required: true },
    lunch: { type: String, required: true },
    snacks: { type: String, required: true },
    dinner: { type: String, required: true }
  },
  { timestamps: true, collection: 'mess_menus' }
);

module.exports = mongoose.model('MessMenu', messMenuSchema);
