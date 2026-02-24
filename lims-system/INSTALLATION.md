# LIMS Installation Guide

## Complete Production Installation Guide

This guide provides comprehensive step-by-step instructions for installing the Laboratory Information Management System (LIMS) on various platforms.

---

## Table of Contents

1. [System Requirements](#system-requirements)
2. [Quick Installation](#quick-installation)
3. [Detailed Installation Steps](#detailed-installation-steps)
4. [Database Setup](#database-setup)
5. [Application Configuration](#application-configuration)
6. [Building and Deployment](#building-and-deployment)
7. [Frontend Setup](#frontend-setup)
8. [Production Deployment](#production-deployment)
9. [Verification and Testing](#verification-and-testing)
10. [Troubleshooting](#troubleshooting)

---

## System Requirements

### Minimum Requirements
- **CPU:** 2 cores
- **RAM:** 4 GB
- **Disk:** 20 GB free space
- **OS:** Linux (Ubuntu 20.04+), Windows 10+, macOS 11+

### Recommended Requirements
- **CPU:** 4+ cores
- **RAM:** 8+ GB
- **Disk:** 50+ GB free space (SSD recommended)
- **OS:** Linux (Ubuntu 22.04 LTS)

### Software Requirements
- Java Development Kit (JDK) 17 or higher
- PostgreSQL 12 or higher
- Maven 3.8 or higher
- Node.js 16 or higher (for React frontend)
- Git (optional, for version control)

---

## Quick Installation

For experienced users who want to get started quickly:

```bash
# 1. Install dependencies
sudo apt-get update
sudo apt-get install -y openjdk-17-jdk postgresql postgresql-contrib maven nodejs npm

# 2. Setup database
sudo -u postgres psql -f scripts/schema.sql

# 3. Configure application
cp src/main/resources/application.properties.example src/main/resources/application.properties
# Edit application.properties with your settings

# 4. Build and run backend
mvn clean package
java -jar target/lims.jar

# 5. Setup and run frontend (in another terminal)
cd frontend
npm install
npm start
```

Access the application at [http://localhost:3000](http://localhost:3000)

---

## Detailed Installation Steps

### Step 1: Install Java 17

#### Ubuntu/Debian

```bash
# Update package index
sudo apt-get update

# Install OpenJDK 17
sudo apt-get install -y openjdk-17-jdk

# Verify installation
java -version
# Expected output: openjdk version "17.0.x"
```

#### Windows

1. Download JDK 17 from [Oracle](https://www.oracle.com/java/technologies/downloads/#java17) or [Adoptium](https://adoptium.net/)
2. Run the installer
3. Set `JAVA_HOME` environment variable:
   - System Properties → Advanced → Environment Variables
   - Add `JAVA_HOME` pointing to JDK installation directory
   - Add `%JAVA_HOME%\bin` to `PATH`
4. Verify: Open Command Prompt and run `java -version`

#### macOS

```bash
# Using Homebrew
brew install openjdk@17

# Set JAVA_HOME
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
source ~/.zshrc

# Verify
java -version
```

### Step 2: Install PostgreSQL

#### Ubuntu/Debian

```bash
# Install PostgreSQL
sudo apt-get install -y postgresql postgresql-contrib

# Start PostgreSQL service
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Verify installation
sudo systemctl status postgresql
```

#### Windows

1. Download PostgreSQL installer from [postgresql.org](https://www.postgresql.org/download/windows/)
2. Run the installer
3. Set password for `postgres` user
4. Default port: 5432
5. Install Stack Builder components (optional)

#### macOS

```bash
# Using Homebrew
brew install postgresql@14

# Start PostgreSQL
brew services start postgresql@14

# Verify
psql --version
```

### Step 3: Install Maven

#### Ubuntu/Debian

```bash
sudo apt-get install -y maven

# Verify
mvn -version
```

#### Windows

1. Download Maven from [maven.apache.org](https://maven.apache.org/download.cgi)
2. Extract to `C:\Program Files\Apache\Maven`
3. Add to PATH environment variable
4. Create `M2_HOME` variable pointing to Maven directory
5. Verify: `mvn -version`

#### macOS

```bash
brew install maven

# Verify
mvn -version
```

### Step 4: Install Node.js and npm

#### Ubuntu/Debian

```bash
# Install Node.js 18 LTS
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt-get install -y nodejs

# Verify
node -v
npm -v
```

#### Windows

1. Download Node.js installer from [nodejs.org](https://nodejs.org/)
2. Run the installer (includes npm)
3. Verify in Command Prompt: `node -v` and `npm -v`

#### macOS

```bash
brew install node@18

# Verify
node -v
npm -v
```

---

## Database Setup

### Step 1: Access PostgreSQL

```bash
# Switch to postgres user (Linux)
sudo -u postgres psql

# Or directly connect
psql -U postgres
```

### Step 2: Run Database Schema

```bash
# From the project root directory
sudo -u postgres psql -f scripts/schema.sql
```

This will:
- Create the `lims_db` database
- Create the `lims_user` with password `lims_password`
- Create all tables, indexes, and constraints
- Insert default data (roles and admin user)
- Create triggers and views

### Step 3: Verify Database Installation

```bash
# Run verification script
psql -U postgres -d lims_db -f scripts/verify-schema.sql

# Or manually verify
psql -U lims_user -d lims_db -h localhost

# Inside psql
\dt  # List all tables
SELECT * FROM roles;  # Check default roles
SELECT * FROM users;  # Check admin user
\q  # Exit
```

### Step 4: Change Default Passwords

```sql
-- Connect to database
psql -U lims_user -d lims_db -h localhost

-- Change admin password (hash is for "YourNewPassword123")
UPDATE users
SET password = '$2a$10$NEW_BCRYPT_HASH_HERE'
WHERE username = 'admin';
```

Generate BCrypt hash online or use:

```java
System.out.println(new BCryptPasswordEncoder().encode("YourNewPassword123"));
```

---

## Application Configuration

### Step 1: Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/lims_db
spring.datasource.username=lims_user
spring.datasource.password=lims_password
```

### Step 2: Configure JWT Secret

⚠️ **IMPORTANT:** Change the JWT secret in production!

```properties
# Generate a secure random secret (minimum 256 bits)
app.jwt.secret=YOUR_SECURE_SECRET_KEY_HERE_MINIMUM_32_CHARACTERS
app.jwt.expiration-ms=86400000
```

Generate a secure secret:

```bash
# Linux/macOS
openssl rand -base64 32

# Or use online generator
# https://generate-secret.vercel.app/32
```

### Step 3: Configure Email

```properties
# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

app.mail.from=noreply@lims-system.com
app.mail.from-name=LIMS System
```

**For Gmail:**
1. Enable 2-factor authentication
2. Generate App Password: Google Account → Security → App Passwords
3. Use the generated app password in configuration

### Step 4: Configure File Storage

```properties
# Report Storage
app.reports.storage-path=./reports
app.reports.temp-path=./reports/temp
```

Create directories:

```bash
mkdir -p reports/temp
chmod 755 reports
```

---

## Building and Deployment

### Step 1: Build the Application

```bash
# Navigate to project root
cd lims-system

# Clean and build
mvn clean package

# Skip tests (if needed)
mvn clean package -DskipTests
```

Build output: `target/lims.jar`

### Step 2: Run the Application

```bash
# Run directly
java -jar target/lims.jar

# Run with custom port
java -jar -Dserver.port=8090 target/lims.jar

# Run with production profile
java -jar -Dspring.profiles.active=prod target/lims.jar

# Run in background (Linux/macOS)
nohup java -jar target/lims.jar > application.log 2>&1 &

# Check logs
tail -f application.log
```

### Step 3: Verify Backend is Running

```bash
# Check health endpoint
curl http://localhost:8080/actuator/health

# Expected response:
# {"status":"UP"}

# Test login endpoint
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}'
```

---

## Frontend Setup

### Step 1: Navigate to Frontend Directory

```bash
cd lims-system/frontend
```

### Step 2: Install Dependencies

```bash
# Install all dependencies
npm install

# Or use yarn
yarn install
```

### Step 3: Configure Backend URL

Edit `frontend/.env`:

```bash
REACT_APP_API_URL=http://localhost:8080/api
```

For production:

```bash
REACT_APP_API_URL=https://your-domain.com/api
```

### Step 4: Run Development Server

```bash
# Start development server
npm start

# Application will open at http://localhost:3000
```

### Step 5: Build for Production

```bash
# Create production build
npm run build

# Output directory: frontend/build/
```

### Step 6: Serve Production Build

```bash
# Install serve (globally)
npm install -g serve

# Serve the build
serve -s build -p 3000

# Or use any static file server (nginx, Apache, etc.)
```

---

## Production Deployment

### Option 1: Systemd Service (Linux)

Create `/etc/systemd/system/lims.service`:

```ini
[Unit]
Description=LIMS Application
After=postgresql.service

[Service]
User=lims
WorkingDirectory=/opt/lims
ExecStart=/usr/bin/java -jar /opt/lims/lims.jar
Restart=always
RestartSec=10
StandardOutput=syslog
StandardError=syslog
SyslogIdentifier=lims

[Install]
WantedBy=multi-user.target
```

Deploy:

```bash
# Copy JAR to production directory
sudo mkdir -p /opt/lims
sudo cp target/lims.jar /opt/lims/
sudo cp -r reports /opt/lims/

# Create lims user
sudo useradd -r -s /bin/false lims
sudo chown -R lims:lims /opt/lims

# Enable and start service
sudo systemctl enable lims
sudo systemctl start lims
sudo systemctl status lims

# View logs
sudo journalctl -u lims -f
```

### Option 2: Nginx Reverse Proxy

Install Nginx:

```bash
sudo apt-get install -y nginx
```

Create `/etc/nginx/sites-available/lims`:

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # Frontend
    location / {
        root /var/www/lims/frontend;
        try_files $uri $uri/ /index.html;
    }

    # Backend API
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Enable and restart:

```bash
# Copy frontend build
sudo mkdir -p /var/www/lims
sudo cp -r frontend/build /var/www/lims/frontend
sudo chown -R www-data:www-data /var/www/lims

# Enable site
sudo ln -s /etc/nginx/sites-available/lims /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
```

### Option 3: Run as Background Process

```bash
# Start backend in background
nohup java -jar target/lims.jar > lims.log 2>&1 &
echo $! > lims.pid

# Stop application
kill $(cat lims.pid)
```

---

## Verification and Testing

### Step 1: Verify Database

```bash
psql -U lims_user -d lims_db -h localhost -c "SELECT COUNT(*) FROM users;"
```

Expected: At least 1 user (admin)

### Step 2: Verify Backend

```bash
# Health check
curl http://localhost:8080/actuator/health

# Login test
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}'
```

### Step 3: Verify Frontend

1. Open [http://localhost:3000](http://localhost:3000)
2. Login with `admin` / `Admin@123`
3. Verify all pages are accessible
4. Create a test patient
5. Check audit logs

### Step 4: Run Test Suite

```bash
# Run backend tests
mvn test

# Run specific tests
mvn test -Dtest=PatientServiceTest

# Generate coverage report
mvn test jacoco:report
```

---

## Troubleshooting

### Issue: Database Connection Failed

**Symptoms:** Application fails to start with "Connection refused"

**Solutions:**

```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Check PostgreSQL is listening on correct port
sudo netstat -plunt | grep postgres

# Check PostgreSQL configuration
sudo nano /etc/postgresql/14/main/postgresql.conf
# Ensure: listen_addresses = 'localhost'

# Check pg_hba.conf
sudo nano /etc/postgresql/14/main/pg_hba.conf
# Add: host lims_db lims_user 127.0.0.1/32 md5

# Restart PostgreSQL
sudo systemctl restart postgresql
```

### Issue: Port 8080 Already in Use

**Symptoms:** "Address already in use: bind"

**Solutions:**

```bash
# Find process using port 8080
sudo lsof -i :8080
# Or
sudo netstat -plunt | grep 8080

# Kill the process
sudo kill -9 <PID>

# Or change application port
java -jar -Dserver.port=8090 target/lims.jar
```

### Issue: Frontend Can't Connect to Backend

**Symptoms:** Login fails with network error

**Solutions:**

1. Verify backend is running: `curl http://localhost:8080/actuator/health`
2. Check browser console for errors (F12)
3. Verify CORS configuration in `SecurityConfig.java`
4. Check `frontend/.env` has correct API URL
5. Try with Postman/curl first to isolate issue

### Issue: Maven Build Fails

**Symptoms:** Compilation errors or dependency resolution failures

**Solutions:**

```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Update Maven
mvn -U clean install

# Skip tests
mvn clean package -DskipTests

# Use specific Java version
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
mvn clean package
```

### Issue: JWT Token Invalid

**Symptoms:** "Unauthorized" errors after login

**Solutions:**

1. Verify JWT secret is set correctly
2. Check token expiration time
3. Clear browser localStorage
4. Verify server time is correct (`date`)
5. Check logs for JWT validation errors

### Issue: Email Sending Fails

**Symptoms:** Emails not being sent

**Solutions:**

1. Verify SMTP credentials
2. For Gmail, use App Password, not account password
3. Check firewall allows SMTP port (587/465)
4. Test SMTP connection:

```bash
telnet smtp.gmail.com 587
```

---

## Next Steps

After successful installation:

1. ✅ Change default admin password
2. ✅ Create additional users with appropriate roles
3. ✅ Configure email settings for production
4. ✅ Set up regular database backups
5. ✅ Review and update application.properties
6. ✅ Configure HTTPS/SSL certificate
7. ✅ Set up monitoring and logging
8. ✅ Review security settings
9. ✅ Configure firewall rules
10. ✅ Set up backup and disaster recovery

---

## Support

For additional help:
- Documentation: See `README.md`
- Database scripts: `scripts/` directory
- Frontend guide: `frontend/README.md`
- Test documentation: `src/test/java/com/enterprise/lims/TEST_README.md`

---

**Installation Complete! 🎉**

Access your LIMS system at [http://localhost:3000](http://localhost:3000)

Default login: **admin** / **Admin@123** (Please change immediately!)
