require('dotenv').config();
const bcrypt = require('bcryptjs');
const connectDB = require('./config/db');
const User = require('./models/User');
const Room = require('./models/Room');
const Outpass = require('./models/Outpass');
const AttendanceLog = require('./models/AttendanceLog');
const Ticket = require('./models/Ticket');
const MessMenu = require('./models/MessMenu');
const MessOptOut = require('./models/MessOptOut');
const Invoice = require('./models/Invoice');
const RoomSwapRequest = require('./models/RoomSwapRequest');

const seed = async () => {
  await connectDB();

  await Promise.all([
    User.deleteMany({}),
    Room.deleteMany({}),
    Outpass.deleteMany({}),
    AttendanceLog.deleteMany({}),
    Ticket.deleteMany({}),
    MessMenu.deleteMany({}),
    MessOptOut.deleteMany({}),
    Invoice.deleteMany({}),
    RoomSwapRequest.deleteMany({})
  ]);

  const passwordHash = await bcrypt.hash('password123', 10);

  const [admin, warden, student1, student2, student3] = await User.create([
    {
      name: 'Dr. Arvind Kumar',
      email: 'admin@hostel.edu',
      userId: 'ADM001',
      passwordHash,
      role: 'ADMIN',
      phone: '9876543210'
    },
    {
      name: 'Prof. Meera Nair',
      email: 'warden@hostel.edu',
      userId: 'WRD001',
      passwordHash,
      role: 'WARDEN',
      phone: '9876543211',
      block: 'A'
    },
    {
      name: 'Varshini C T M',
      email: 'varshini@hostel.edu',
      userId: 'STU001',
      passwordHash,
      role: 'STUDENT',
      phone: '9123456780',
      block: 'A',
      roomNumber: '101',
      bedNumber: 'B1'
    },
    {
      name: 'Ananya Sharma',
      email: 'ananya@hostel.edu',
      userId: 'STU002',
      passwordHash,
      role: 'STUDENT',
      phone: '9123456781',
      block: 'A',
      roomNumber: '101',
      bedNumber: 'B2'
    },
    {
      name: 'Rohan Verma',
      email: 'rohan@hostel.edu',
      userId: 'STU003',
      passwordHash,
      role: 'STUDENT',
      phone: '9123456782',
      block: 'B',
      roomNumber: '201',
      bedNumber: 'B1'
    }
  ]);

  await Room.create([
    {
      block: 'A',
      roomNumber: '101',
      floor: 1,
      capacity: 2,
      beds: [
        { bedNumber: 'B1', isOccupied: true, occupiedBy: student1._id },
        { bedNumber: 'B2', isOccupied: true, occupiedBy: student2._id }
      ]
    },
    {
      block: 'A',
      roomNumber: '102',
      floor: 1,
      capacity: 2,
      beds: [
        { bedNumber: 'B1', isOccupied: false, occupiedBy: null },
        { bedNumber: 'B2', isOccupied: false, occupiedBy: null }
      ]
    },
    {
      block: 'B',
      roomNumber: '201',
      floor: 2,
      capacity: 2,
      beds: [
        { bedNumber: 'B1', isOccupied: true, occupiedBy: student3._id },
        { bedNumber: 'B2', isOccupied: false, occupiedBy: null }
      ]
    }
  ]);

  await Outpass.create([
    {
      student: student1._id,
      type: 'WEEKEND',
      reason: 'Family function in hometown',
      destination: 'Bengaluru',
      fromDate: '2026-12-12',
      toDate: '2026-12-14',
      status: 'PENDING'
    },
    {
      student: student2._id,
      type: 'NIGHT_OUT',
      reason: 'Hackathon at partner university',
      destination: 'City Tech Park',
      fromDate: '2026-12-11',
      toDate: '2026-12-12',
      status: 'APPROVED',
      reviewedBy: warden._id,
      reviewedAt: new Date(),
      remarks: 'Approved with ID card'
    }
  ]);

  await Ticket.create([
    {
      student: student1._id,
      category: 'WIFI',
      title: 'Weak WiFi signal in A-101',
      description: 'Router disconnects every 15 minutes during evening hours.',
      roomNumber: 'A-101',
      status: 'OPEN'
    },
    {
      student: student3._id,
      category: 'PLUMBING',
      title: 'Leaking tap in B-201',
      description: 'Washbasin tap is dripping continuously.',
      roomNumber: 'B-201',
      status: 'IN_PROGRESS',
      assignedTo: 'Ramesh (Plumber)'
    }
  ]);

  await AttendanceLog.create([
    {
      student: student1._id,
      action: 'EXIT',
      gate: 'Main Gate',
      timestamp: new Date(Date.now() - 3600 * 1000 * 4),
      isLateReturn: false,
      recordedBy: warden._id
    },
    {
      student: student1._id,
      action: 'ENTRY',
      gate: 'Main Gate',
      timestamp: new Date(Date.now() - 3600 * 1000 * 1),
      isLateReturn: false,
      recordedBy: warden._id
    }
  ]);

  await MessMenu.create([
    { dayOfWeek: 'MONDAY', breakfast: 'Idli, Sambar, Chutney', lunch: 'Rice, Dal Tadka, Aloo Gobi', snacks: 'Samosa & Tea', dinner: 'Chapati, Paneer Butter Masala' },
    { dayOfWeek: 'TUESDAY', breakfast: 'Poha, Jalebi, Milk', lunch: 'Jeera Rice, Rajma, Salad', snacks: 'Biscuits & Coffee', dinner: 'Rice, Dal Fry, Bhindi' },
    { dayOfWeek: 'WEDNESDAY', breakfast: 'Masala Dosa, Chutney', lunch: 'Rice, Kadhi Pakora, Papad', snacks: 'Veg Puff & Tea', dinner: 'Chapati, Veg Biryani, Raita' },
    { dayOfWeek: 'THURSDAY', breakfast: 'Aloo Paratha, Curd', lunch: 'Rice, Chole, Poori', snacks: 'Bread Pakora & Tea', dinner: 'Chapati, Mix Veg, Dal' },
    { dayOfWeek: 'FRIDAY', breakfast: 'Upma, Vada, Coffee', lunch: 'Rice, Sambar, Beans Poriyal', snacks: 'Cake & Milk', dinner: 'Chapati, Dal Makhani, Rice' },
    { dayOfWeek: 'SATURDAY', breakfast: 'Chole Bhature', lunch: 'Veg Pulao, Raita', snacks: 'Bhel Puri & Tea', dinner: 'Chapati, Matar Paneer' },
    { dayOfWeek: 'SUNDAY', breakfast: 'Poori Bhaji, Halwa', lunch: 'Special Thali, Gulab Jamun', snacks: 'Sandwich & Juice', dinner: 'Fried Rice, Manchurian' }
  ]);

  await MessOptOut.create([
    {
      student: student1._id,
      date: '2026-12-13',
      mealType: 'ALL',
      reason: 'Weekend outpass',
      rebateAmount: 200
    }
  ]);

  await Invoice.create([
    {
      student: student1._id,
      month: 'December',
      year: 2026,
      hostelFee: 4500,
      messFee: 3200,
      rebateAmount: 200,
      totalAmount: 7500,
      status: 'UNPAID',
      dueDate: '2026-12-20'
    },
    {
      student: student1._id,
      month: 'November',
      year: 2026,
      hostelFee: 4500,
      messFee: 3200,
      rebateAmount: 150,
      totalAmount: 7550,
      status: 'PAID',
      dueDate: '2026-11-20'
    }
  ]);

  console.log('Seed data inserted successfully!');
  console.log('Sample accounts (password: password123):');
  console.log('  STUDENT: varshini@hostel.edu (STU001)');
  console.log('  WARDEN : warden@hostel.edu   (WRD001)');
  console.log('  ADMIN  : admin@hostel.edu    (ADM001)');
  process.exit(0);
};

seed().catch((err) => {
  console.error('Seed error:', err);
  process.exit(1);
});
