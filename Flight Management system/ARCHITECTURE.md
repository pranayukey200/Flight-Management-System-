# 🏗️ SkyBook System Architecture

## System Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENT BROWSER                           │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  login.html  →  user-dashboard.html OR admin-dash.html   │  │
│  │  auth.js + user-dashboard.js + admin-dashboard.js         │  │
│  │  styles.css (900+ lines of premium CSS)                   │  │
│  │  localStorage (session management)                        │  │
│  └──────────────────────────────────────────────────────────┘  │
└──────────────────────────┬──────────────────────────────────────┘
                           │ HTTP Requests
                           │ fetch(/api/auth, /api/flights, /api/bookings)
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                   JAVA HTTP SERVER (Port 8080)                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  Main.java - HttpServer Bootstrap                        │  │
│  │  ├── /api/auth        → AuthHandler.java                 │  │
│  │  ├── /api/flights     → FlightHandler.java               │  │
│  │  ├── /api/bookings    → BookingHandler.java              │  │
│  │  └── /                → Static File Handler               │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  REQUEST HANDLERS                                        │  │
│  │  ├── AuthHandler       → parseForm → UserDAO.auth()      │  │
│  │  ├── FlightHandler     → parseForm → FlightDAO.list()    │  │
│  │  ├── BookingHandler    → parseForm → BookingDAO.add()    │  │
│  │  └── Utils.java        → readBody, parseForm, sendJson  │  │
│  └──────────────────────────────────────────────────────────┘  │
└──────────────────────────┬──────────────────────────────────────┘
                           │ JDBC
                           │ SQL Queries
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                  DATABASE ACCESS LAYER (DAO)                    │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  Database.java       → Connection Factory                │  │
│  │  ├── getConnection() → Creates JDBC Connection           │  │
│  │  └── MySQL Driver    → mysql-connector-j-9.5.0.jar      │  │
│  │                                                            │  │
│  │  UserDAO.java        → User Operations                    │  │
│  │  ├── authenticate()  → SELECT from users                 │  │
│  │  ├── register()      → INSERT into users                 │  │
│  │  └── getById()       → SELECT user by id                 │  │
│  │                                                            │  │
│  │  FlightDAO.java      → Flight Operations                  │  │
│  │  ├── listAll()       → SELECT all flights                │  │
│  │  ├── addFlight()     → INSERT new flight                 │  │
│  │  └── decreaseSeats() → UPDATE available seats            │  │
│  │                                                            │  │
│  │  BookingDAO.java     → Booking Operations                 │  │
│  │  ├── listAll()       → SELECT all bookings               │  │
│  │  └── addBooking()    → Transactional add booking         │  │
│  └──────────────────────────────────────────────────────────┘  │
└──────────────────────────┬──────────────────────────────────────┘
                           │ MySQL JDBC Driver
                           │ PreparedStatements
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                    MYSQL DATABASE                               │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  Database: flightapp                                     │  │
│  │                                                            │  │
│  │  ┌─────────────────────────────────────┐                │  │
│  │  │ users table                         │                │  │
│  │  │ ├── id (PK)                         │                │  │
│  │  │ ├── email (UNIQUE)                  │                │  │
│  │  │ ├── password                        │                │  │
│  │  │ ├── full_name                       │                │  │
│  │  │ └── user_type (user/admin)          │                │  │
│  │  └─────────────────────────────────────┘                │  │
│  │                                                            │  │
│  │  ┌─────────────────────────────────────┐                │  │
│  │  │ flights table                       │                │  │
│  │  │ ├── id (PK)                         │                │  │
│  │  │ ├── flight_number                   │                │  │
│  │  │ ├── origin, destination             │                │  │
│  │  │ ├── departure_time                  │                │  │
│  │  │ ├── total_seats, available_seats    │                │  │
│  │  │ ├── price                           │                │  │
│  │  │ └── created_by (FK → users)        │                │  │
│  │  └─────────────────────────────────────┘                │  │
│  │                                                            │  │
│  │  ┌─────────────────────────────────────┐                │  │
│  │  │ bookings table                      │                │  │
│  │  │ ├── id (PK)                         │                │  │
│  │  │ ├── flight_id (FK → flights)       │                │  │
│  │  │ ├── user_id (FK → users)           │                │  │
│  │  │ ├── passenger_name                  │                │  │
│  │  │ ├── phone, email                    │                │  │
│  │  │ ├── seat_class                      │                │  │
│  │  │ └── booking_date                    │                │  │
│  │  └─────────────────────────────────────┘                │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Request/Response Cycle

### User Login Flow
```
┌──────────────┐
│  User clicks │
│ "Login"      │
└──────┬───────┘
       │
       ▼
┌──────────────────────────────────┐
│ JavaScript (auth.js)             │
│ → userLogin(e)                   │
│ → fetch('/api/auth/login')       │
│ → form body: email=X&password=Y  │
└──────┬───────────────────────────┘
       │ HTTP POST
       ▼
┌──────────────────────────────────┐
│ AuthHandler.handleLogin()        │
│ → readBody()                     │
│ → parseForm()                    │
│ → extract email & password       │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│ UserDAO.authenticate(email, pwd) │
│ → PreparedStatement              │
│ → SELECT * FROM users            │
│   WHERE email = ? AND password = │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│ MySQL Database                   │
│ → Find matching user record      │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│ Return User object or null       │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│ AuthHandler sends JSON response  │
│ {                                │
│  "success": true,                │
│  "userId": 1,                    │
│  "email": "user@skybook.com",    │
│  "fullName": "John Doe",         │
│  "userType": "user"              │
│ }                                │
└──────┬───────────────────────────┘
       │ HTTP 200
       ▼
┌──────────────────────────────────┐
│ JavaScript receives response     │
│ → setSession(user)               │
│ → save to localStorage           │
│ → redirect to dashboard          │
└──────────────────────────────────┘
```

---

## Session Management

```
LOGIN
├─ User submits credentials
├─ Server validates in database
├─ Returns success + user data
├─ Client stores in localStorage:
│  {
│    userId: 1,
│    email: "user@skybook.com",
│    fullName: "John Doe",
│    userType: "user"
│  }
└─ Redirect to dashboard

DASHBOARD LOAD
├─ Check if session exists via getSession()
├─ If no session → redirect to login
├─ If session exists:
│  ├─ Load user info from localStorage
│  ├─ Fetch /api/flights
│  ├─ Fetch /api/bookings
│  └─ Display dashboard
└─ Auto-refresh every 10 seconds

LOGOUT
├─ User clicks "Logout"
├─ clearSession() removes localStorage
├─ Redirect to login.html
└─ Session cleared
```

---

## Database Query Examples

### User Registration
```sql
-- Check if email exists
SELECT id FROM users WHERE email = ?

-- Insert new user
INSERT INTO users (email, password, full_name, user_type)
VALUES (?, ?, ?, 'user')
```

### Flight Creation (Admin)
```sql
-- Insert flight with admin as creator
INSERT INTO flights 
  (flight_number, origin, destination, departure_time, 
   total_seats, available_seats, price, created_by)
VALUES (?, ?, ?, ?, ?, ?, ?, admin_user_id)
```

### Flight Booking (User)
```sql
-- Start transaction
BEGIN

-- Get current seat count
SELECT available_seats FROM flights WHERE id = ?

-- Decrease seats
UPDATE flights SET available_seats = available_seats - 1 WHERE id = ?

-- Create booking
INSERT INTO bookings 
  (flight_id, user_id, passenger_name, phone, email, seat_class)
VALUES (?, ?, ?, ?, ?, ?)

-- Commit transaction
COMMIT
```

---

## File Dependencies

```
Main.java
├── imports Database.java → JDBC setup
├── imports AuthHandler.java → /api/auth
├── imports FlightHandler.java → /api/flights
├── imports BookingHandler.java → /api/bookings
└── creates HttpServer

AuthHandler.java
├── imports UserDAO.java → User operations
├── imports Utils.java → readBody, parseForm, sendJson
└── handles /api/auth/register, /api/auth/login

FlightHandler.java
├── imports FlightDAO.java → Flight operations
├── imports Utils.java → HTTP utilities
└── handles /api/flights GET, POST

BookingHandler.java
├── imports BookingDAO.java → Booking operations
├── imports FlightDAO.java → Decrease seats
├── imports Utils.java → HTTP utilities
└── handles /api/bookings GET, POST

UserDAO.java
├── imports Database.java → getConnection()
├── imports User.java → User model
└── executes user queries

FlightDAO.java
├── imports Database.java → getConnection()
├── imports Flight.java → Flight model
└── executes flight queries

BookingDAO.java
├── imports Database.java → getConnection()
├── imports Booking.java → Booking model
├── imports FlightDAO.java → decrease seats
└── executes booking queries
```

---

## HTML/JS Dependencies

```
login.html
├── loads auth.js
├── has user registration form
├── has user login form
├── has admin login form
└── styled by styles.css

user-dashboard.html
├── loads auth.js → session validation
├── loads user-dashboard.js → logic
├── styled by styles.css
└── makes requests to:
    ├── /api/flights (GET)
    └── /api/bookings (GET, POST)

admin-dashboard.html
├── loads auth.js → session validation
├── loads admin-dashboard.js → logic
├── styled by styles.css
└── makes requests to:
    ├── /api/flights (GET, POST)
    └── /api/bookings (GET)

auth.js
├── exports setSession()
├── exports getSession()
├── exports clearSession()
├── exports isLoggedIn()
├── exports checkAuth()
├── exports requireAdmin()
├── exports requireUser()
├── exports showToast()
├── implements user login
├── implements user register
└── implements admin login
```

---

## Data Flow Diagram

```
User Registration
─────────────────
User Input (name, email, password)
           ↓
     auth.js (userRegister)
           ↓
  POST /api/auth/register
           ↓
    AuthHandler (handleRegister)
           ↓
   UserDAO.register(email, password, fullName)
           ↓
    Database.getConnection()
           ↓
   MySQL (INSERT into users)
           ↓
  Return new User object
           ↓
     JSON response
           ↓
  auth.js (show success)
           ↓
  Switch to login tab


User Login
──────────
User Input (email, password)
           ↓
     auth.js (userLogin)
           ↓
  POST /api/auth/login
           ↓
    AuthHandler (handleLogin)
           ↓
  UserDAO.authenticate(email, password)
           ↓
    Database.getConnection()
           ↓
 MySQL (SELECT from users WHERE email = ? AND password = ?)
           ↓
  Return matching User or null
           ↓
     JSON response
           ↓
  auth.js (if success)
           ├─ setSession()
           ├─ Save to localStorage
           └─ Redirect to dashboard


Flight Booking
──────────────
User clicks "Book Now"
           ↓
   Modal shows flight details
           ↓
User fills passenger form
           ↓
Click "Confirm Booking"
           ↓
 user-dashboard.js (submitBooking)
           ↓
POST /api/bookings
           ↓
 BookingHandler (handle)
           ↓
BookingDAO.addBooking (TRANSACTION)
           ├─ FlightDAO.decreaseSeats()
           ├─ INSERT into bookings
           └─ COMMIT
           ↓
    JSON response
           ↓
  JavaScript (show success)
           ├─ Toast notification
           ├─ Reload flights
           └─ Reload bookings
```

---

## Error Handling Flow

```
Database Error
      ↓
DAO catches SQLException
      ↓
Log error to console
      ↓
Throw exception
      ↓
Handler catches exception
      ↓
Log error with context
      ↓
Send error JSON response
      ↓
Client receives error
      ↓
JavaScript shows toast
      ↓
User sees friendly message
```

---

## Scaling Considerations

### Current Architecture
- Single-threaded (per request) via CachedThreadPool
- In-memory session (localStorage on client)
- Direct JDBC queries (no ORM overhead)
- MySQL connection pooling (implicit)

### For Production
```
┌─────────────────────────────────┐
│  Load Balancer (Nginx/HAProxy)  │
└────┬────────────────────────────┘
     │
     ├─→ Java Server 1 (Replica)
     ├─→ Java Server 2 (Replica)
     └─→ Java Server 3 (Replica)
            │
            └─→ Shared MySQL Database
```

### Recommendations
- Add connection pooling (HikariCP, C3P0)
- Use JWT tokens instead of localStorage
- Add Redis for distributed sessions
- Implement rate limiting
- Add API versioning (/api/v1/flights)
- Use HTTPS/TLS certificates

---

## Memory & Performance

**Current Setup**
- JVM: Default heap size (~256MB)
- Database: Single connection per query
- Threads: CachedThreadPool (grows as needed)

**Optimization Tips**
```
# Set JVM heap size
java -Xmx1G -classpath "out;libs/*" com.flightapp.Main

# Monitor connections
Check Java console for "[Database]" logs

# Profile requests
All handlers print start/end timestamps
```

---

**This architecture provides a clean separation of concerns while remaining simple enough for educational purposes and small-scale production use.**
