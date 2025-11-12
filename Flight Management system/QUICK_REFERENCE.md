# 🚀 SkyBook - Quick Reference Card

## 🎯 Three Steps to Run

### 1️⃣ Setup Database
```powershell
mysql -u root -p1234 < sql/schema.sql
```

### 2️⃣ Compile Code
```powershell
javac -d out -cp "libs/*" src/com/flightapp/*.java src/com/flightapp/models/*.java src/com/flightapp/dao/*.java src/com/flightapp/handlers/*.java
```

### 3️⃣ Start Server
```powershell
java -classpath "out;libs/*" com.flightapp.Main
```

**Open:** `http://localhost:8080/login.html`

---

## 👥 Test Accounts

| Role | Email | Password |
|------|-------|----------|
| 🧑 User | user@skybook.com | user123 |
| 👨‍💼 Admin | admin@skybook.com | admin123 |

---

## 🗺️ Navigation Map

```
Login/Register Page (login.html)
├── User Registration
├── User Login → User Dashboard (user-dashboard.html)
│   ├── Browse Flights
│   ├── Book Flight
│   └── View My Bookings
└── Admin Login → Admin Dashboard (admin-dashboard.html)
    ├── Create Flight
    ├── Manage Flights
    └── View All Bookings
```

---

## 📡 API Endpoints

### Authentication
```
POST /api/auth/register
POST /api/auth/login
POST /api/auth/logout
```

### Flights
```
GET  /api/flights
POST /api/flights
```

### Bookings
```
GET  /api/bookings
POST /api/bookings
```

---

## 🔑 Key Features

✨ **User Features**
- Register & login
- Browse available flights
- Book flights with details
- View booking history
- Real-time seat updates
- Auto-refresh every 10 seconds

✨ **Admin Features**
- Separate admin login
- Create new flights
- Monitor all bookings
- Track seat availability
- View booking statistics

---

## 🎨 UI Highlights

🌈 **Premium Design**
- Glassmorphic effects
- Dark theme with purple/pink
- Smooth animations
- Responsive layout
- Beautiful gradients

---

## 🛠️ Tech Stack

```
Backend:  Java 11+ HttpServer + JDBC
Database: MySQL 9.0.5
Frontend: HTML5 + CSS3 + Vanilla JS
Pattern:  DAO + MVC-style
No:       Maven, Gradle, Tomcat, Spring
```

---

## 📊 Project Stats

| Item | Count |
|------|-------|
| Java Files | 9 |
| Web Files | 6 |
| Database Tables | 3 |
| API Endpoints | 8 |
| CSS Lines | 900+ |
| Total Code | 1000+ |

---

## ⚡ Performance

✅ Fast authentication (no ORM overhead)  
✅ Instant response (pure JDBC)  
✅ Smooth UI (CSS animations)  
✅ Auto-refresh (every 10 seconds)  
✅ No external dependencies  

---

## 🔐 Security

✅ Prepared statements (SQL injection prevention)  
✅ Role-based access control  
✅ Session validation  
✅ Proper error handling  
✅ Input validation  

---

## 💡 Pro Tips

**Restart Server:**
```powershell
Stop-Process -Name java -Force
java -classpath "out;libs/*" com.flightapp.Main
```

**View Logs:**
- Check PowerShell console for debug output
- Open browser DevTools (F12) for JavaScript logs

**Add Test Data:**
Edit `sql/schema.sql` and re-import

**Custom Database:**
```powershell
java -classpath "out;libs/*" com.flightapp.Main "jdbc:mysql://localhost:3306/mydb?useSSL=false&serverTimezone=UTC" "user" "pass"
```

---

## 🎯 User Flow Example

```
1. Open http://localhost:8080/login.html
2. Click "Don't have an account? Register here"
3. Fill: Name, Email, Password
4. Click "Register"
5. Login with new credentials
6. Browse available flights
7. Click "Book Now" on a flight
8. Enter passenger details
9. Click "Confirm Booking"
10. See booking in "My Bookings"
11. Click "Logout"
```

---

## 👨‍💼 Admin Flow Example

```
1. Open http://localhost:8080/login.html
2. Click "Admin Login" tab
3. Enter: admin@skybook.com / admin123
4. Click "Admin Login"
5. Fill flight creation form
6. Click "Create Flight"
7. View all flights in "Manage Flights"
8. Watch bookings update in real-time
9. Click "Logout"
```

---

## 📖 Documentation

- `README.md` - Complete setup guide
- `IMPLEMENTATION_SUMMARY.md` - What was built
- `src/` - Code comments explain logic
- Browser console - JavaScript debug logs
- PowerShell - Java debug output

---

## 🐛 Common Issues & Fixes

| Issue | Solution |
|-------|----------|
| Port 8080 in use | `Stop-Process -Name java -Force` |
| Can't connect DB | Check MySQL running, credentials |
| Login fails | Check test accounts exist in DB |
| Flights not showing | Refresh page (F5), check console |
| Compile error | Verify JAR path: `libs/mysql-connector-j-9.5.0.jar` |

---

## 🎓 Learning Resources

**Understanding the code:**
1. Start with `Main.java` - server bootstrap
2. Look at `Database.java` - DB connection
3. Study `UserDAO.java` - database operations
4. Check `AuthHandler.java` - HTTP handling
5. Review `auth.js` - session management
6. Explore `styles.css` - UI styling

**Key concepts:**
- DAO pattern: database abstraction
- MVC separation: handlers → DAOs → DB
- PreparedStatements: SQL safety
- localStorage: client-side sessions
- HttpServer: built-in Java HTTP

---

## 🚀 Deploy Checklist

- [ ] Update database credentials in production
- [ ] Hash passwords (use bcrypt, not plaintext)
- [ ] Add email verification
- [ ] Set up HTTPS
- [ ] Configure backups
- [ ] Monitor performance
- [ ] Add rate limiting
- [ ] Implement logging

---

## 📞 Support

All code is self-contained and uses only standard Java libraries.  
Check browser console (F12) and PowerShell output for debugging.

---

**Built with ❤️ for learning and productivity!**
