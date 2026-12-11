require('dotenv').config();
const bcrypt = require('bcryptjs');
const connectDB = require('./config/db');
const User = require('./models/User');
const Room = require('./models/Room');
const Outpass = require('./models/Outpass');
const AttendanceLog = require('./models/AttendanceLog');
const Ticket = require('./models/Ticket');
const Invoice = require('./models/Invoice');
const RoomSwapRequest = require('./models/RoomSwapRequest');

const createStudent = (userId, name, email, phone, block, roomNumber, bedNumber) => ({
  name,
  email,
  userId,
  passwordHash: null,
  role: 'STUDENT',
  gender: 'FEMALE',
  phone,
  block,
  roomNumber,
  bedNumber
});

const createRooms = (students) => {
  const studentByLocation = new Map(
    students.map((student) => [
      `${student.block}-${student.roomNumber}-${student.bedNumber}`,
      student
    ])
  );
  const rooms = [];

  const addBlock = (block, roomCount, startNumber, capacityForRoom) => {
    for (let index = 0; index < roomCount; index += 1) {
      const roomNumber = String(startNumber + index);
      const capacity = capacityForRoom(index + 1);
      const beds = Array.from({ length: capacity }, (_, bedIndex) => {
        const bedNumber = `B${bedIndex + 1}`;
        const student = studentByLocation.get(`${block}-${roomNumber}-${bedNumber}`);
        return {
          bedNumber,
          isOccupied: Boolean(student),
          occupiedBy: student ? student._id : null
        };
      });

      rooms.push({
        block,
        roomNumber,
        floor: Number(roomNumber.charAt(0)),
        capacity,
        beds
      });
    }
  };

  addBlock('A', 18, 101, () => 2);
  addBlock('B', 24, 201, (roomIndex) => (roomIndex <= 8 ? 1 : 3));
  addBlock('C', 16, 301, () => 2);
  addBlock('D', 24, 401, (roomIndex) => (roomIndex <= 12 ? 1 : 2));

  return rooms;
};

const seed = async () => {
  await connectDB();

  await Promise.all([
    User.deleteMany({}),
    Room.deleteMany({}),
    Outpass.deleteMany({}),
    AttendanceLog.deleteMany({}),
    Ticket.deleteMany({}),
    Invoice.deleteMany({}),
    RoomSwapRequest.deleteMany({})
  ]);

  const passwordHash = await bcrypt.hash('password123', 10);

  const [, warden, ...students] = await User.create([
    {
      name: 'Dr. Kavya Rao',
      email: 'admin@hostel.edu',
      userId: 'ADM001',
      passwordHash,
      role: 'ADMIN',
      gender: 'FEMALE',
      phone: '9876543210'
    },
    {
      name: 'Prof. Meera Nair',
      email: 'warden@hostel.edu',
      userId: 'WRD001',
      passwordHash,
      role: 'WARDEN',
      gender: 'FEMALE',
      phone: '9876543211',
      block: 'A'
    },
    createStudent('STU001', 'Varshini C T M', 'varshini@hostel.edu', '9123456780', 'A', '101', 'B1'),
    createStudent('STU002', 'Ananya Sharma', 'ananya@hostel.edu', '9123456781', 'A', '101', 'B2'),
    createStudent('STU003', 'Priya Nair', 'priya@hostel.edu', '9123456782', 'A', '102', 'B1'),
    createStudent('STU004', 'Kavya Reddy', 'kavya.reddy@hostel.edu', '9123456783', 'A', '102', 'B2'),
    createStudent('STU005', 'Sneha Iyer', 'sneha@hostel.edu', '9123456784', 'B', '201', 'B1'),
    createStudent('STU006', 'Rhea Kapoor', 'rhea@hostel.edu', '9123456785', 'B', '202', 'B1'),
    createStudent('STU007', 'Ishita Das', 'ishita@hostel.edu', '9123456786', 'B', '203', 'B1'),
    createStudent('STU008', 'Meera Joshi', 'meera.joshi@hostel.edu', '9123456787', 'B', '204', 'B1'),
    createStudent('STU009', 'Aditi Menon', 'aditi@hostel.edu', '9123456788', 'B', '209', 'B1'),
    createStudent('STU010', 'Sana Khan', 'sana@hostel.edu', '9123456789', 'B', '209', 'B2'),
    createStudent('STU011', 'Nisha Patel', 'nisha@hostel.edu', '9123456790', 'B', '209', 'B3'),
    createStudent('STU012', 'Pooja Rao', 'pooja@hostel.edu', '9123456791', 'B', '210', 'B1'),
    createStudent('STU013', 'Tara Singh', 'tara@hostel.edu', '9123456792', 'B', '210', 'B2'),
    createStudent('STU014', 'Diya Gupta', 'diya@hostel.edu', '9123456793', 'B', '210', 'B3'),
    createStudent('STU015', 'Keerthi V', 'keerthi@hostel.edu', '9123456794', 'C', '301', 'B1'),
    createStudent('STU016', 'Amrutha S', 'amrutha@hostel.edu', '9123456795', 'C', '301', 'B2'),
    createStudent('STU017', 'Harini B', 'harini@hostel.edu', '9123456796', 'D', '401', 'B1'),
    createStudent('STU018', 'Lavanya C', 'lavanya@hostel.edu', '9123456797', 'D', '413', 'B1'),
    createStudent('STU019', 'Saanvi Rao', 'saanvi@hostel.edu', '9123456798', 'D', '413', 'B2')
  ].map((user) => ({ ...user, passwordHash }))
  );

  await Room.create(createRooms(students));

  const [student1, student2, student3, student4, student5, student6, student7, student8,
    student9, student10, student11, student12, student13, student14, student15, student16,
    student17, student18, student19] = students;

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
    },
    {
      student: student9._id,
      type: 'HOME',
      reason: 'Semester break travel',
      destination: 'Mysuru',
      fromDate: '2026-12-16',
      toDate: '2026-12-19',
      status: 'PENDING'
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
      student: student9._id,
      category: 'PLUMBING',
      title: 'Leaking tap in B-209',
      description: 'Washbasin tap is dripping continuously.',
      roomNumber: 'B-209',
      status: 'IN_PROGRESS',
      assignedTo: 'Ramesh (Plumber)'
    },
    {
      student: student2._id,
      category: 'ELECTRICAL',
      title: 'Study light not working',
      description: 'The desk light in bed B2 stopped working yesterday.',
      roomNumber: 'A-101',
      status: 'OPEN'
    },
    {
      student: student15._id,
      category: 'CLEANLINESS',
      title: 'Common area cleaning request',
      description: 'Please schedule cleaning for the third-floor common area.',
      roomNumber: 'C-301',
      status: 'RESOLVED',
      assignedTo: 'Facilities Team'
    }
  ]);

  await RoomSwapRequest.create([
    {
      student: student1._id,
      currentBlock: 'A',
      currentRoomNumber: '101',
      currentBedNumber: 'B1',
      targetBlock: 'A',
      targetRoomNumber: '103',
      targetBedNumber: 'B1',
      reason: 'Requesting a quieter room closer to the study hall.',
      status: 'PENDING'
    },
    {
      student: student10._id,
      currentBlock: 'B',
      currentRoomNumber: '209',
      currentBedNumber: 'B2',
      targetBlock: 'B',
      targetRoomNumber: '211',
      targetBedNumber: 'B1',
      reason: 'Prefer a room nearer to my classmates.',
      status: 'REJECTED',
      reviewedBy: warden._id,
      reviewedAt: new Date(),
      remarks: 'Target bed is unavailable.'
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
      timestamp: new Date(Date.now() - 3600 * 1000),
      isLateReturn: false,
      recordedBy: warden._id
    },
    {
      student: student2._id,
      action: 'EXIT',
      gate: 'Main Gate',
      timestamp: new Date(Date.now() - 3600 * 1000 * 2),
      isLateReturn: false,
      recordedBy: warden._id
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
  console.log('Rooms: A=18 twin, B=8 single + 16 triple, C=16 twin, D=12 single + 12 twin.');
  console.log('Demo students: 19 female students across all four blocks.');
  console.log('Sample accounts (password: password123):');
  console.log('  STUDENT: varshini@hostel.edu (STU001)');
  console.log('  WARDEN : warden@hostel.edu   (WRD001)');
  console.log('  FEMALE ADMIN: admin@hostel.edu (ADM001)');
  process.exit(0);
};

seed().catch((err) => {
  console.error('Seed error:', err);
  process.exit(1);
});
