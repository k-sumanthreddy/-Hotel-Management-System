# 🏨 Hotel Management System
### Java Swing + JDBC + MySQL | Menu-Driven Desktop Application

---

## 📋 Project Overview

A fully functional **Hotel Management System** built with Java Swing for the GUI, JDBC for database connectivity, and MySQL as the backend. It supports end-to-end hotel operations including room management, guest registration, bookings, check-in/check-out, payments, and reports.

---

## 🗂️ Module List

| Module | Description |
|---|---|
| 🛏 Room Management | Add, update, delete rooms; view availability |
| 👤 Guest Registration | Register guests, search by name or phone |
| 📋 Booking | New booking with auto price calculation, cancel booking |
| 🔑 Check-In / Check-Out | Process arrivals & departures, auto room status update |
| 💰 Payments | Record payments (Cash/Card/UPI), view all transactions |
| 📊 Reports | Occupancy, monthly revenue, guest stats, available rooms |

---

## 🗄️ Database Setup

### Step 1 — Create the Database

```sql
CREATE DATABASE hoteldb;
USE hoteldb;
```

### Step 2 — Create Tables

```sql
CREATE TABLE rooms (
    room_no     INT PRIMARY KEY,
    room_type   VARCHAR(50),
    price       DOUBLE,
    status      VARCHAR(20) DEFAULT 'Available'
);

CREATE TABLE guests (
    guest_id    INT PRIMARY KEY AUTO_INCREMENT,
    guest_name  VARCHAR(100),
    phone       VARCHAR(15),
    address     VARCHAR(200),
    id_proof    VARCHAR(100)
);

CREATE TABLE bookings (
    booking_id      INT PRIMARY KEY AUTO_INCREMENT,
    guest_id        INT,
    room_no         INT,
    check_in        DATE,
    check_out       DATE,
    total_amount    DOUBLE,
    status          VARCHAR(20) DEFAULT 'Active',
    FOREIGN KEY (guest_id) REFERENCES guests(guest_id),
    FOREIGN KEY (room_no)  REFERENCES rooms(room_no)
);

CREATE TABLE payments (
    payment_id      INT PRIMARY KEY AUTO_INCREMENT,
    booking_id      INT,
    amount_paid     DOUBLE,
    payment_date    DATE,
    payment_mode    VARCHAR(30),
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
);
```

### Step 3 — Insert Sample Rooms

```sql
INSERT INTO rooms VALUES (101, 'Single', 1200, 'Available');
INSERT INTO rooms VALUES (102, 'Single', 1200, 'Available');
INSERT INTO rooms VALUES (201, 'Double', 2200, 'Available');
INSERT INTO rooms VALUES (202, 'Double', 2200, 'Available');
INSERT INTO rooms VALUES (301, 'Suite',  4500, 'Available');
```

---

## ⚙️ Project Setup (Eclipse / IntelliJ / NetBeans)

### Prerequisites

- Java JDK 8 or above
- MySQL Server 8.x
- MySQL Connector/J JAR (`mysql-connector-j-X.X.X.jar`)
- Any Java IDE

### Steps

1. **Clone / copy** `HotelManagementSystem.java` into your IDE project's `src` folder.

2. **Add MySQL Connector JAR** to the Build Path:
   - Eclipse: Right-click project → Build Path → Add External JARs
   - IntelliJ: File → Project Structure → Modules → Dependencies → + JAR

3. **Update credentials** in the `DBConn` class:
   ```java
   static final String USER = "root";          // your MySQL username
   static final String PASS = "your_password"; // your MySQL password
   ```

4. **Run the MySQL setup SQL** from the section above.

5. **Run** `HotelManagementSystem.java` — the main menu will open.

---

## 🖥️ How to Use

### Room Management
- Enter Room No, Type (Single/Double/Suite), Price, and Status.
- Click **Add Room** to save or update.
- Select a row in the table and click **Delete Room** to remove.

### Guest Registration
- Fill in guest details and click **Register**.
- Use the **Search** field to find guests by name or phone number.

### Booking
- Enter Guest ID (from the Guests table), Room No, Check-In and Check-Out dates.
- Date format: `yyyy-MM-dd` (e.g., `2024-12-01`).
- Click **Confirm Booking** — total amount is auto-calculated based on room price × nights.
- Select a booking row and click **Cancel Booking** to cancel.

### Check-In / Check-Out
- Enter the **Booking ID** and click **Fetch Details** to see full booking info.
- Click **Check-Out** to mark the booking as completed and free the room.

### Payments
- Enter Booking ID, amount paid, and payment mode.
- Click **Record Payment** — today's date is used automatically.

### Reports
- **Occupancy** — shows room status breakdown and active bookings.
- **Revenue** — monthly revenue totals from payments.
- **Guest Stats** — top 10 guests by number of stays and total paid.
- **Available Rooms** — lists all rooms currently free.

---

## 📁 File Structure

```
HotelManagementSystem.java      ← Single-file project (all classes)
README.md                       ← This file
mysql-connector-j-X.X.X.jar     ← Add to build path (download separately)
```

### Classes Inside the Java File

```
HotelManagementSystem   — Main menu / entry point
DBConn                  — Database connection utility
UI                      — Shared style helpers
RoomManagement          — Room CRUD frame
GuestRegistration       — Guest registration & search frame
BookingFrame            — Booking management frame
CheckInOut              — Check-in / check-out frame
PaymentFrame            — Payment recording frame
ReportFrame             — Reports & analytics frame
```

---

## 🧰 Technologies Used

| Technology | Purpose |
|---|---|
| Java Swing | Desktop GUI (JFrame, JTable, JTextField, etc.) |
| JDBC | Java Database Connectivity |
| MySQL 8.x | Relational database backend |
| PreparedStatement | Parameterized, SQL-injection-safe queries |

---

## 🔄 Booking Workflow

```
Register Guest → Check Room Availability → Create Booking
→ Record Payment → Check-In → Check-Out → Room Available Again
```

---

## 🚀 Possible Enhancements

- Login/authentication screen with role-based access (Admin / Receptionist)
- PDF invoice generation on check-out
- Room image gallery
- Email confirmation on booking
- Date picker widget instead of manual text input
- Export reports to Excel/CSV

---

## 📝 Notes

- All dates must be entered in `yyyy-MM-dd` format.
- Total booking amount = (Room Price per Night) × (Number of Nights).
- Cancelling a booking or checking out automatically sets the room status back to **Available**.
- The project uses a single `.java` file for simplicity; for larger teams, split into separate files per class.

---

*Built as a ready-to-use Java desktop project. Modify freely for academic or commercial use.*
