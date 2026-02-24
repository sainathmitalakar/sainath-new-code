# Getting Started with LIMS

## 🚀 Quick Start Guide - Get Running in 10 Minutes

This guide will help you get the Laboratory Information Management System up and running quickly.

---

## Prerequisites Check

Before starting, ensure you have:
- ✅ Java 17 or higher → Run `java -version`
- ✅ PostgreSQL 12+ → Run `psql --version`
- ✅ Maven 3.8+ → Run `mvn -version`
- ✅ Node.js 16+ → Run `node -v`

If any are missing, see [INSTALLATION.md](INSTALLATION.md) for installation instructions.

---

## Step 1: Database Setup (2 minutes)

```bash
# Start PostgreSQL (if not already running)
sudo systemctl start postgresql  # Linux
brew services start postgresql   # macOS

# Create database and tables
sudo -u postgres psql -f scripts/schema.sql

# Verify installation
psql -U lims_user -d lims_db -h localhost -c "\dt"
```

**Expected Output:** List of 11 tables (users, roles, patients, samples, tests, etc.)

**Default Database Credentials:**
- Database: `lims_db`
- Username: `lims_user`
- Password: `lims_password`

---

## Step 2: Configure Application (1 minute)

Edit `src/main/resources/application.properties` if needed:

```properties
# Database (default values, change if needed)
spring.datasource.url=jdbc:postgresql://localhost:5432/lims_db
spring.datasource.username=lims_user
spring.datasource.password=lims_password

# JWT Secret (keep default for development, change for production)
app.jwt.secret=5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437

# Email (optional for testing, configure for production)
spring.mail.host=smtp.gmail.com
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

**Note:** For development, default values work fine. Just ensure database credentials match.

---

## Step 3: Build Backend (2 minutes)

```bash
# Build the application
mvn clean package

# This will:
# - Download dependencies (first time only)
# - Compile Java code
# - Run tests
# - Create executable JAR file

# Output: target/lims.jar
```

**Troubleshooting:**
- If build fails, try: `mvn clean package -DskipTests`
- If Maven is slow, ensure internet connection is stable

---

## Step 4: Run Backend (1 minute)

```bash
# Start the application
java -jar target/lims.jar

# Wait for this message:
# "Started LimsApplication in X.XXX seconds"
```

**Backend is now running at:** [http://localhost:8080](http://localhost:8080)

**Test it:**
```bash
# In another terminal
curl http://localhost:8080/actuator/health

# Expected: {"status":"UP"}
```

---

## Step 5: Setup Frontend (3 minutes)

Open a **new terminal window** (keep backend running):

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies (first time only, takes ~2 minutes)
npm install

# Start development server
npm start

# Browser will automatically open http://localhost:3000
```

**Frontend is now running at:** [http://localhost:3000](http://localhost:3000)

---

## Step 6: Login and Explore (1 minute)

1. Browser should open automatically at [http://localhost:3000](http://localhost:3000)
2. Login with default credentials:
   - **Username:** `admin`
   - **Password:** `Admin@123`

3. You should see the Dashboard with system statistics

### Explore the Application

**Try these features:**

1. **Patient Management**
   - Click "Patients" in the navigation
   - Click "Add Patient" to create a new patient
   - Fill in patient details
   - Click "Save"

2. **Sample Management**
   - Click "Samples"
   - Create a sample for the patient you just created
   - Notice the auto-generated barcode

3. **User Management** (Admin only)
   - Click "Users"
   - View all system users
   - Create new users with different roles

---

## 🎯 What You've Accomplished

✅ PostgreSQL database running with LIMS schema
✅ Backend API running on port 8080
✅ Frontend React app running on port 3000
✅ Logged in as admin user
✅ Ready to create patients, samples, and tests!

---

## 📚 Next Steps

### Learn the System

1. **Read the Documentation**
   - [README.md](README.md) - Project overview
   - [INSTALLATION.md](INSTALLATION.md) - Detailed installation
   - [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Complete feature list

2. **Try the API Directly**
   ```bash
   # Login via API
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"Admin@123"}'

   # Save the token from response
   # Use it in subsequent requests:
   curl -X GET http://localhost:8080/api/patients \
     -H "Authorization: Bearer YOUR_TOKEN_HERE"
   ```

3. **Create Test Data**
   - Create 2-3 patients
   - Create samples for each patient
   - Order tests for samples
   - Generate reports

### For Development

1. **Backend Development**
   ```bash
   # Run with hot reload
   mvn spring-boot:run

   # Run tests
   mvn test
   ```

2. **Frontend Development**
   ```bash
   cd frontend
   npm start  # Auto-reloads on file changes
   ```

3. **Database Changes**
   ```bash
   # Connect to database
   psql -U lims_user -d lims_db -h localhost

   # View tables
   \dt

   # Query data
   SELECT * FROM users;
   ```

---

## 🔧 Common Tasks

### Stop the Application

```bash
# Stop backend: Press Ctrl+C in backend terminal
# Stop frontend: Press Ctrl+C in frontend terminal

# Stop PostgreSQL
sudo systemctl stop postgresql  # Linux
brew services stop postgresql   # macOS
```

### Restart with Fresh Database

```bash
# Drop and recreate database
psql -U postgres -c "DROP DATABASE IF EXISTS lims_db;"
psql -U postgres -f scripts/schema.sql

# Restart backend
java -jar target/lims.jar
```

### Change Admin Password

```bash
# Connect to database
psql -U lims_user -d lims_db -h localhost

# Update password (example: "NewPassword123")
UPDATE users
SET password = '$2a$10$NEW_BCRYPT_HASH_HERE'
WHERE username = 'admin';
```

Generate BCrypt hash online at: [bcrypt-generator.com](https://bcrypt-generator.com/)

### View Logs

```bash
# Backend logs
tail -f logs/lims-application.log

# Or if running in terminal, logs appear in console

# Database logs
sudo tail -f /var/log/postgresql/postgresql-*.log
```

---

## 🐛 Troubleshooting

### Backend won't start

**Error: "Connection refused" or "Could not connect to database"**

```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Check database exists
psql -U postgres -l | grep lims_db

# Verify credentials
psql -U lims_user -d lims_db -h localhost
```

**Error: "Port 8080 already in use"**

```bash
# Find process using port 8080
sudo lsof -i :8080

# Kill it
kill -9 <PID>

# Or run on different port
java -jar -Dserver.port=8090 target/lims.jar
```

### Frontend issues

**Error: "Cannot connect to backend"**

1. Verify backend is running: `curl http://localhost:8080/actuator/health`
2. Check browser console (F12) for errors
3. Verify `frontend/.env` has `REACT_APP_API_URL=http://localhost:8080/api`

**Error: "Port 3000 already in use"**

```bash
# Run on different port
PORT=3001 npm start
```

### Login doesn't work

1. Check credentials: `admin` / `Admin@123`
2. Clear browser localStorage (F12 → Application → Local Storage → Clear)
3. Check backend logs for errors
4. Verify database has admin user:
   ```bash
   psql -U lims_user -d lims_db -c "SELECT * FROM users WHERE username='admin';"
   ```

---

## 📖 Learning Resources

### Understanding the Codebase

**Backend Structure:**
```
src/main/java/com/enterprise/lims/
├── controller/     → REST API endpoints
├── service/        → Business logic
├── repository/     → Database access
├── entity/         → Database models
├── dto/            → API request/response objects
└── security/       → Authentication & authorization
```

**Frontend Structure:**
```
frontend/src/
├── pages/          → Main application pages
├── components/     → Reusable UI components
├── services/       → API calls and authentication
└── utils/          → Helper functions
```

### API Endpoints

**Authentication:**
- `POST /api/auth/login` - Login
- `POST /api/auth/register` - Register new user (admin only)

**Patients:**
- `GET /api/patients` - List all patients
- `POST /api/patients` - Create patient
- `PUT /api/patients/{uuid}` - Update patient
- `DELETE /api/patients/{uuid}` - Delete patient

**Samples:**
- `GET /api/samples` - List all samples
- `POST /api/samples` - Create sample
- `PUT /api/samples/{uuid}` - Update sample

**Tests:**
- `GET /api/tests` - List all tests
- `POST /api/tests` - Order test
- `PUT /api/tests/{uuid}` - Update test

**Full API documentation:** See controller classes in `src/main/java/com/enterprise/lims/controller/`

---

## 🎓 User Roles and Permissions

The system has 4 roles with different permissions:

### ADMIN
- ✅ Full system access
- ✅ User management
- ✅ System configuration
- ✅ All CRUD operations

### LAB_TECHNICIAN
- ✅ Sample management
- ✅ Test execution
- ✅ Result entry
- ❌ User management
- ❌ Patient deletion

### DOCTOR
- ✅ Patient viewing
- ✅ Test ordering
- ✅ Report viewing
- ✅ Report approval
- ❌ User management
- ❌ Sample manipulation

### RECEPTIONIST
- ✅ Patient registration
- ✅ Patient updates
- ✅ Sample registration
- ❌ Test results
- ❌ User management

---

## 💡 Tips for Success

1. **Start Simple**
   - Create one patient
   - Create one sample for that patient
   - Order one test for that sample
   - Complete the workflow

2. **Use the UI First**
   - Learn the system through the web interface
   - Then explore the API with curl or Postman

3. **Check the Logs**
   - Backend logs show all API calls
   - Frontend console shows any errors
   - Database logs show all queries

4. **Read the Code**
   - Start with controller classes (API endpoints)
   - Then service classes (business logic)
   - Finally repository classes (database queries)

---

## ✅ Verification Checklist

After following this guide, you should be able to:

- [ ] Access backend at [http://localhost:8080](http://localhost:8080)
- [ ] Access frontend at [http://localhost:3000](http://localhost:3000)
- [ ] Login with admin credentials
- [ ] View the dashboard with statistics
- [ ] Create a new patient
- [ ] Create a sample for the patient
- [ ] Order a test for the sample
- [ ] View all patients, samples, and tests
- [ ] Search and filter data
- [ ] Logout and login again

If all checked, **congratulations!** 🎉 You're ready to use the LIMS system.

---

## 📞 Need More Help?

- **Detailed Installation:** [INSTALLATION.md](INSTALLATION.md)
- **Project Overview:** [README.md](README.md)
- **Complete Feature List:** [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)
- **All Deliverables:** [DELIVERABLES.md](DELIVERABLES.md)
- **Database Scripts:** `scripts/` directory
- **Test Examples:** `src/test/` directory

---

## 🎯 What's Next?

Now that you have the system running:

1. **For Users:** Start creating real patient and sample data
2. **For Developers:** Explore the codebase and make customizations
3. **For Production:** Follow [INSTALLATION.md](INSTALLATION.md) for production deployment
4. **For Testing:** Run `mvn test` to see 110+ test cases in action

---

**Welcome to LIMS!** 🔬

*You're all set to manage laboratory operations efficiently.*
