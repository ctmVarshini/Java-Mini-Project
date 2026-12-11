const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const User = require('../models/User');

const router = express.Router();

// POST /api/v1/auth/register
router.post('/register', async (req, res) => {
  try {
    const { name, username, email, password, confirmPassword } = req.body;
    const cleanName = (name || '').trim();
    const cleanUsername = (username || '').trim();
    const cleanEmail = (email || '').trim().toLowerCase();

    if (!cleanName || !cleanUsername || !cleanEmail || !password || !confirmPassword) {
      return res.status(400).json({ error: 'All fields (name, username, email, password, confirmPassword) are required.' });
    }

    if (!cleanEmail.endsWith('@bmsce.ac.in')) {
      return res.status(400).json({ error: 'Email must end with @bmsce.ac.in.' });
    }

    if (password !== confirmPassword) {
      return res.status(400).json({ error: 'Passwords do not match.' });
    }

    const existing = await User.findOne({
      $or: [{ email: cleanEmail }, { userId: cleanUsername }]
    });
    if (existing) {
      return res.status(409).json({ error: 'An account with this email or username already exists.' });
    }

    const passwordHash = await bcrypt.hash(password, 10);
    const user = await User.create({
      name: cleanName,
      userId: cleanUsername,
      email: cleanEmail,
      passwordHash,
      role: 'STUDENT'
    });

    res.status(201).json({
      message: 'Registration successful! You can now log in.',
      user: {
        id: user._id,
        name: user.name,
        email: user.email,
        userId: user.userId,
        role: user.role
      }
    });
  } catch (err) {
    res.status(500).json({ error: 'Registration failed: ' + err.message });
  }
});

// POST /api/v1/auth/login
router.post('/login', async (req, res) => {
  try {
    const { identifier, email, userId, password } = req.body;
    const loginKey = (identifier || email || userId || '').trim();

    if (!loginKey || !password) {
      return res.status(400).json({ error: 'Email/ID and password are required.' });
    }

    const user = await User.findOne({
      $or: [{ email: loginKey.toLowerCase() }, { userId: loginKey }]
    });

    if (!user) {
      return res.status(401).json({ error: 'Invalid credentials.' });
    }

    const isMatch = await bcrypt.compare(password, user.passwordHash);
    if (!isMatch) {
      return res.status(401).json({ error: 'Invalid credentials.' });
    }

    if (user.role === 'ADMIN' && user.gender !== 'FEMALE') {
      return res.status(403).json({ error: 'Admin access is restricted to female administrators.' });
    }

    const token = jwt.sign(
      { id: user._id, role: user.role, userId: user.userId },
      process.env.JWT_SECRET || 'hostel_management_super_secret_key_2026',
      { expiresIn: process.env.JWT_EXPIRES_IN || '24h' }
    );

    res.json({
      token,
      user: {
        id: user._id,
        name: user.name,
        email: user.email,
        userId: user.userId,
        role: user.role,
        phone: user.phone,
        block: user.block,
        roomNumber: user.roomNumber,
        bedNumber: user.bedNumber
      }
    });
  } catch (err) {
    res.status(500).json({ error: 'Login failed: ' + err.message });
  }
});

module.exports = router;
