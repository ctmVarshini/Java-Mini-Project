const jwt = require('jsonwebtoken');
const User = require('../models/User');

/**
 * Verifies Bearer JWT token and attaches req.user.
 * Returns 401 if token is missing or invalid.
 */
const authenticate = async (req, res, next) => {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Authentication required. Missing Bearer token.' });
  }

  const token = authHeader.split(' ')[1];
  try {
    const decoded = jwt.verify(token, process.env.JWT_SECRET || 'hostel_management_super_secret_key_2026');
    const user = await User.findById(decoded.id).select('-passwordHash');
    if (!user) {
      return res.status(401).json({ error: 'Invalid token: user not found.' });
    }
    req.user = user;
    next();
  } catch (err) {
    return res.status(401).json({ error: 'Invalid or expired token.' });
  }
};

/**
 * Enforces Role-Based Access Control (RBAC).
 * Returns 403 if authenticated user's role is not in allowedRoles.
 */
const authorize = (...allowedRoles) => {
  return (req, res, next) => {
    if (!req.user) {
      return res.status(401).json({ error: 'Authentication required.' });
    }
    if (!allowedRoles.includes(req.user.role)) {
      return res.status(403).json({
        error: `Forbidden: requires one of [${allowedRoles.join(', ')}], but your role is ${req.user.role}.`
      });
    }
    next();
  };
};

module.exports = { authenticate, authorize };
