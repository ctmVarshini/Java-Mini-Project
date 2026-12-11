const Notification = require('../models/Notification');
const User = require('../models/User');

const notifyUser = (recipient, title, message, type) => Notification.create({ recipient, title, message, type });

const notifyRoles = async (roles, title, message, type) => {
  const users = await User.find({ role: { $in: roles } }).select('_id');
  if (!users.length) return [];
  return Notification.insertMany(users.map(user => ({ recipient: user._id, title, message, type })));
};

module.exports = { notifyUser, notifyRoles };
