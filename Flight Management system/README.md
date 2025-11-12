
# SkyBook — Flight booking (run guide)

This repository is a small, self-contained Java HTTP server that serves a single-page front-end (under `web/`) and provides simple APIs for flights, bookings and authentication. The project uses MySQL when available but contains an in-memory fallback so you can run a demo without installing a database.

This README explains how to run the project locally (Windows / PowerShell), how to set up the database (optional), and how to debug common issues.

---

## Quick summary

- Web UI (single page): `http://localhost:8080/app.html`
- Java server main class: `com.flightapp.Main`
- Compiled classes placed into `out/`
- JDBC driver: `libs/mysql-connector-java.jar`
- SQL schema: `sql/schema.sql`
- A helper script exists: `compile-and-run.bat` (PowerShell/Windows-friendly)

---

## Prerequisites

- Java 17 JDK (or higher) installed and available on PATH. Use `java -version` and `javac -version` to verify.
- Optional: MySQL server if you want persistent storage. The app gracefully falls back to in-memory stores when MySQL is unavailable.

Files of interest in this repo:

- `src/` — Java source code
- `web/` — Unified single-page app and static assets (app UI)
- `sql/schema.sql` — database schema and sample data
- `libs/mysql-connector-java.jar` — MySQL JDBC driver (used at runtime)
- `compile-and-run.bat` — convenience script to compile and run on Windows

---

## 1) (Optional) Create MySQL database — for persistent storage

If you want to use MySQL (recommended for persistence), create the database and import the schema.

1. Start your MySQL server.
2. Create the `flightapp` database and import schema (PowerShell example):

```powershell
# from project root
mysql -u root -p < sql/schema.sql
# or, if you have password in Database.java and want non-interactive:
mysql -u root -p1234 < sql/schema.sql
```

Notes:

- Default credentials in the code are in `src/com/flightapp/Database.java`:

```java
private static String url = "jdbc:mysql://localhost:3306/flightapp?useSSL=false&serverTimezone=UTC";
private static String user = "root"; // <-- update before running
private static String password = "1234"; // <-- update before running
```

- Change these values or call `Database.setCredentials(...)` before starting if your MySQL user/password differ.

If MySQL is unreachable, the app will print a message and automatically use in-memory data structures for users, flights and bookings (demo-mode).

---

## 2) Build & run (Windows — PowerShell)

There are two ways to run the app: using the convenience `compile-and-run.bat` or running commands manually.

Recommended (one-step) — use the bundled script:

```powershell
# from repository root
./compile-and-run.bat
```

This script:
- compiles sources to `out/` (uses `javac --release 17 -encoding UTF-8`)
- creates an executable JAR under `out/`
- launches the server with the MySQL driver on the classpath

Manual steps (if you prefer):

```powershell
# 1) Compile (creates the out/ folder)
javac --release 17 -encoding UTF-8 -d out src/com/flightapp/*.java src/com/flightapp/utils/*.java src/com/flightapp/dao/*.java src/com/flightapp/handlers/*.java src/com/flightapp/models/*.java

# 2) Package JAR (optional)
cd out
jar cfe IOOPproject.jar com.flightapp.Main com/
cd ..

# 3) Run with JDBC driver on classpath
java -cp "out\IOOPproject.jar;libs\mysql-connector-java.jar" com.flightapp.Main

# or run directly with compiled classes on the classpath
java -cp "out;libs\mysql-connector-java.jar" com.flightapp.Main
```

Expected server output (example):

```
? Server started at http://localhost:8080
? Serving web/ for static files
? API endpoints: /api/flights and /api/bookings
```

If you see `MySQL JDBC Driver loaded successfully` and `Connection established successfully` messages, your server connected to MySQL. If not, the app will continue in demo/in-memory mode.

---

## 3) Open the UI

Open a browser and go to:

```
http://localhost:8080/app.html
```

UI highlights:
- Login / Register
- Admin portal (admin-only flows)
- Search flights as a guest
- Book seats with the seat map UI

---

## 4) API quick reference (for automation/testing)

All requests accept `application/x-www-form-urlencoded` bodies.

- POST `/api/auth/register` — register new user
	- params: `fullName`, `email`, `password`

- POST `/api/auth/login` — login
	- params: `email`, `password`
	- success returns: `{ success:true, token: "...", userId: <id>, email: "...", fullName: "...", userType: "user|admin" }`

- POST `/api/auth/logout` — logout
	- params: `token`

- GET `/api/flights` — list flights
- POST `/api/flights` — create a flight (admin)

- GET `/api/bookings` — list bookings
- POST `/api/bookings` — create booking

Example (PowerShell register):

```powershell
$body = "fullName=Demo%20User&email=demo@example.com&password=demo123" 
Invoke-WebRequest -Uri "http://localhost:8080/api/auth/register" -Method POST -ContentType "application/x-www-form-urlencoded" -Body $body
```

---

## 5) In-memory fallback & demo mode

- If the MySQL connection fails, the app falls back to in-memory stores for users, flights and bookings.
- This means you can fully exercise the UI without MySQL — data will be lost when the server shuts down.
- The server logs indicate when fallback is used (e.g. `DB unavailable, using in-memory demo flights`).

---

## 6) Troubleshooting

- "No suitable driver found for jdbc:mysql://..." — make sure `libs/mysql-connector-java.jar` exists and you run the server with it on the classpath.

- "Public Key Retrieval is not allowed" — add `allowPublicKeyRetrieval=true` to the JDBC URL in `Database.java` or configure MySQL server/public key settings. Example URL:

```java
jdbc:mysql://localhost:3306/flightapp?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
```

- "Port 8080 already in use" — stop other services using the port, e.g.:

```powershell
Stop-Process -Name java -Force
```

- If registration or login fails with `500` and you expect DB mode, check `server.log` or console for stack traces.

---

## 7) Development notes & next steps

- `src/com/flightapp/utils/SecureAuthUtil.java` contains password hashing (SHA-256); for production swap to bcrypt/Argon2.
- Consider switching to an embedded file DB (SQLite) if you want per-user persistent demo data without installing MySQL.
- Client currently stores the token in `localStorage` for demo simplicity — use httpOnly cookies for production.

---

## 8) Files changed / important files

- `compile-and-run.bat` — runs the full compile->jar->run flow on Windows and includes the MySQL driver on the classpath.
- `src/com/flightapp/Database.java` — contains JDBC URL and credentials (edit before running if you use custom DB settings).

---

If you'd like, I can also:

- Add a `README` badge and a short deploy/CI example for GitHub Actions
- Add a small `.env.example` and update `Database` to read credentials from env vars
- Add a short script to seed demo users for easier testing

Enjoy — tell me if you want this README adjusted (shorter/longer, more technical, or with screenshots).
