<<<<<<< HEAD
# Hostel Management System

A full-stack Hostel Management System with a **JavaFX** desktop client, **Node.js / Express** REST API (`/api/v1`) with **JWT + RBAC** (`STUDENT`, `WARDEN`, `ADMIN`), and **MongoDB** (Mongoose).

---

## Project Structure

- `backend/` — Node.js + Express + Mongoose REST API (`/api/v1`)
- `frontend/` — JavaFX 21 Maven desktop application (`java.net.http.HttpClient`, Jackson, `javafx.concurrent.Task`, FXML + CSS)

---

## Prerequisites

- **Node.js** (v18+) & **npm**
- **MongoDB** running locally on `mongodb://127.0.0.1:27017` (or set `MONGO_URI` in `backend/.env`)
- **Java JDK 17+** & **Maven 3.8+**

---

## 1. Run the Backend & Seed MongoDB

```powershell
cd backend
npm install
npm run seed
npm start
```

The API server starts at `http://localhost:5000/api/v1`.

### Sample Accounts (password: `password123`)
| Role | Email | User ID |
|---|---|---|
| `STUDENT` | `varshini@hostel.edu` | `STU001` |
| `STUDENT` | `ananya@hostel.edu` | `STU002` |
| `STUDENT` | `priya@hostel.edu` | `STU003` |
| `WARDEN` | `warden@hostel.edu` | `WRD001` |
| `FEMALE ADMIN` | `admin@hostel.edu` | `ADM001` |

The seeded demo contains 19 female students across four blocks:

- A: 18 twin-sharing rooms
- B: 8 single rooms and 16 triple-sharing rooms
- C: 16 twin-sharing rooms
- D: 12 single rooms and 12 twin-sharing rooms

---

## 2. Run the JavaFX Desktop App

```powershell
cd frontend
mvn javafx:run
```

All HTTP requests run on background threads via `javafx.concurrent.Task`, keeping the JavaFX Application Thread responsive.
=======
# Java-Mini-Project
A complete desktop Hostel Management System built with JavaFX, Spring Boot, and MySQL. Helps hostel wardens and admins easily manage student admissions, room allocations, Sharing or Single room and fee records in one place.
>>>>>>> 2b1a3147c0b01ed65f2adc46a2f46b1691dbd98f
