require('dotenv').config();
const express = require('express');
const cors = require('cors');
const path = require('path');
const connectDB = require('./config/db');

const authRoutes = require('./routes/auth');
const userRoutes = require('./routes/users');
const roomRoutes = require('./routes/rooms');
const outpassRoutes = require('./routes/outpasses');
const attendanceRoutes = require('./routes/attendance');
const ticketRoutes = require('./routes/tickets');
const visitorRoutes = require('./routes/visitors');
const assetRoutes = require('./routes/assets');
const dashboardRoutes = require('./routes/dashboard');
const notificationRoutes = require('./routes/notifications');
const emergencyRoutes = require('./routes/emergencies');
const lostAndFoundRoutes = require('./routes/lostAndFound');

const app = express();
app.use(cors());
app.use(express.json({ limit: '8mb' }));
app.use('/uploads', express.static(path.join(__dirname, '../uploads')));

app.get('/api/v1/health', (req, res) => {
  res.json({ status: 'ok', service: 'Hostel Management API v1' });
});

app.use('/api/v1/auth', authRoutes);
app.use('/api/v1/users', userRoutes);
app.use('/api/v1', roomRoutes); // /rooms, /allocations, /room-swap-requests
app.use('/api/v1/outpasses', outpassRoutes);
app.use('/api/v1/attendance', attendanceRoutes);
app.use('/api/v1/tickets', ticketRoutes);
app.use('/api/v1/visitors', visitorRoutes);
app.use('/api/v1/assets', assetRoutes);
app.use('/api/v1/dashboard', dashboardRoutes);
app.use('/api/v1/notifications', notificationRoutes);
app.use('/api/v1/emergencies', emergencyRoutes);
app.use('/api/v1/lost-and-found', lostAndFoundRoutes);

const PORT = process.env.PORT || 5000;

connectDB().then(() => {
  app.listen(PORT, () => {
    console.log(`Hostel Management API running on http://localhost:${PORT}/api/v1`);
  });
});
