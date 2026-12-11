const mongoose = require('mongoose');

const userSchema = new mongoose.Schema(
  {
    name: { type: String, required: true, trim: true },
    email: { type: String, required: true, unique: true, lowercase: true, trim: true },
    userId: { type: String, required: true, unique: true, trim: true },
    passwordHash: { type: String, required: true },
    role: {
      type: String,
      enum: ['STUDENT', 'WARDEN', 'ADMIN'],
      default: 'STUDENT'
    },
    gender: {
      type: String,
      enum: ['FEMALE', 'MALE', 'OTHER'],
      default: 'OTHER'
    },
    phone: { type: String, default: '' },
    block: { type: String, default: null },
    roomNumber: { type: String, default: null },
    bedNumber: { type: String, default: null }
  },
  { timestamps: true, collection: 'users' }
);

module.exports = mongoose.model('User', userSchema);
