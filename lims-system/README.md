# Laboratory Information Management System (LIMS)

## Overview

A production-ready, enterprise-grade Laboratory Information Management System built with **Java 17**, **Spring Boot 3.2**, **PostgreSQL**, and **React**. The system provides comprehensive management of laboratory operations including patient management, sample tracking, test management, report generation, and audit logging.

## 🚀 Features

### Core Functionality
- ✅ **User Management** - Role-based access control (Admin, Doctor, Lab Technician, Receptionist)
- ✅ **Patient Management** - Complete patient demographics and medical history
- ✅ **Sample Management** - Sample collection, tracking, and lifecycle management
- ✅ **Test Management** - Laboratory test ordering, execution, and result recording
- ✅ **Report Generation** - PDF report generation with OpenPDF
- ✅ **Email Notifications** - Automated email alerts for critical results
- ✅ **Audit Logging** - Comprehensive audit trail for compliance
- ✅ **Search & Filtering** - Advanced search across all entities
- ✅ **Pagination** - Efficient data handling with Spring Data pagination

### Technical Features
- ✅ **JWT Authentication** - Secure token-based authentication
- ✅ **Spring Security** - Role-based access control with @PreAuthorize
- ✅ **Soft Delete** - Data retention with soft delete functionality
- ✅ **UUID Support** - Unique identifiers for external references
- ✅ **Audit Fields** - Automatic tracking of created/updated by/at
- ✅ **Transaction Management** - ACID compliance with @Transactional
- ✅ **Exception Handling** - Global exception handler with custom exceptions
- ✅ **Validation** - Input validation using Jakarta Validation
- ✅ **Logging** - Comprehensive logging with Logback
- ✅ **MapStruct** - DTO mapping for clean separation of concerns

## 📋 Prerequisites

- **Java 17** or higher
- **PostgreSQL 12+**
- **Maven 3.8+**
- **Node.js 16+** (for React frontend)
- **npm or yarn** (for frontend dependencies)

## 🛠️ Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.2**
- **Spring Security** - JWT Authentication
- **Spring Data JPA** - Hibernate ORM
- **PostgreSQL** - Primary database
- **OpenPDF** - PDF report generation
- **MapStruct** - Object mapping
- **Lombok** - Reduce boilerplate code
- **JUnit 5 & Mockito** - Testing

### Frontend
- **React 18.2.0**
- **React Router 6**
- **Axios** - HTTP client
- **JWT Decode** - Token handling

## 📦 Installation

### Step 1: Clone or Extract

```bash
# Extract the ZIP file
unzip lims-system.zip
cd lims-system
```

### Step 2: Database Setup

```bash
# Install PostgreSQL (if not already installed)
# Ubuntu/Debian
sudo apt-get install postgresql postgresql-contrib

# macOS
brew install postgresql

# Start PostgreSQL service
sudo service postgresql start  # Linux
brew services start postgresql  # macOS

# Create database and run schema
psql -U postgres -f scripts/schema.sql

# Verify installation
psql -U postgres -d lims_db -f scripts/verify-schema.sql
```

**Default Database Credentials:**
- Database: `lims_db`
- Username: `lims_user`
- Password: `lims_password`

### Step 3: Configure Application

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/lims_db
spring.datasource.username=lims_user
spring.datasource.password=lims_password

# JWT Secret (CHANGE IN PRODUCTION!)
app.jwt.secret=YOUR_SECRET_KEY_HERE

# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
app.mail.from=noreply@lims-system.com
```

### Step 4: Build and Run Backend

```bash
# Build the application
mvn clean package

# Run the application
java -jar target/lims.jar

# Alternative: Run with Maven
mvn spring-boot:run
```

The backend will start on [http://localhost:8080](http://localhost:8080)

### Step 5: Setup and Run Frontend

```bash
cd frontend

# Install dependencies
npm install

# Configure backend URL (optional, defaults to localhost:8080)
# Edit frontend/.env
REACT_APP_API_URL=http://localhost:8080/api

# Start development server
npm start
```

The frontend will start on [http://localhost:3000](http://localhost:3000)

## 🔐 Default Credentials

After running the database schema, you can login with:

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | Admin@123 |

**⚠️ IMPORTANT: Change default passwords in production!**

## 📖 API Documentation

### Authentication

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}'

# Response
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin",
  "roles": ["ROLE_ADMIN"]
}
```

### Using the API

```bash
# Get all patients (with JWT token)
curl -X GET http://localhost:8080/api/patients \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Create patient
curl -X POST http://localhost:8080/api/patients \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1990-01-01",
    "gender": "MALE",
    "phoneNumber": "+1234567890",
    "email": "john.doe@example.com"
  }'
```

## 📁 Project Structure

```
lims-system/
├── src/
│   ├── main/
│   │   ├── java/com/enterprise/lims/
│   │   │   ├── config/              # Security, async configuration
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── entity/              # JPA entities
│   │   │   ├── exception/           # Custom exceptions
│   │   │   ├── mapper/              # MapStruct mappers
│   │   │   ├── repository/          # Spring Data repositories
│   │   │   ├── security/            # JWT security components
│   │   │   ├── service/             # Business logic
│   │   │   └── LimsApplication.java # Main application
│   │   └── resources/
│   │       ├── application.properties
│   │       └── logback-spring.xml
│   └── test/                        # Unit and integration tests
├── frontend/                        # React frontend application
├── scripts/                         # Database scripts
├── docs/                            # Documentation
├── pom.xml                          # Maven configuration
└── README.md                        # This file
```

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn test jacoco:report

# Run specific test
mvn test -Dtest=PatientServiceTest

# Run integration tests only
mvn test -Dtest=*RepositoryTest
```

## 🚀 Building for Production

### Backend

```bash
# Build JAR file
mvn clean package -DskipTests

# Run in production mode
java -jar -Dspring.profiles.active=prod target/lims.jar
```

### Frontend

```bash
cd frontend

# Build for production
npm run build

# Serve with static server
npm install -g serve
serve -s build -p 3000
```

## 🔧 Configuration

### Environment Variables

You can override `application.properties` using environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://prod-host:5432/lims_db
export SPRING_DATASOURCE_USERNAME=prod_user
export SPRING_DATASOURCE_PASSWORD=prod_password
export APP_JWT_SECRET=your-production-secret-key
export SPRING_MAIL_HOST=smtp.company.com
export SPRING_MAIL_USERNAME=noreply@company.com
export SPRING_MAIL_PASSWORD=password

java -jar lims.jar
```

### Production Checklist

- [ ] Change default admin password
- [ ] Update JWT secret key
- [ ] Configure production database
- [ ] Set up email server (SMTP)
- [ ] Configure file storage path for reports
- [ ] Enable HTTPS/SSL
- [ ] Set up backup strategy
- [ ] Configure logging levels
- [ ] Review security settings
- [ ] Set up monitoring and alerts

## 📊 Database Maintenance

### Backup

```bash
# Backup database
pg_dump -U lims_user lims_db > backup_$(date +%Y%m%d).sql

# Restore database
psql -U lims_user lims_db < backup_20240101.sql
```

### Migrations

The application uses Hibernate DDL auto-update. For production:

1. Set `spring.jpa.hibernate.ddl-auto=validate`
2. Use Flyway or Liquibase for migrations
3. Keep database schema under version control

## 🐛 Troubleshooting

### Database Connection Issues

```bash
# Check PostgreSQL is running
sudo service postgresql status

# Check PostgreSQL logs
sudo tail -f /var/log/postgresql/postgresql-*.log

# Test database connection
psql -U lims_user -d lims_db -h localhost
```

### Port Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>
```

### Frontend Can't Connect to Backend

1. Check backend is running: `curl http://localhost:8080/api/auth/login`
2. Verify CORS configuration in `SecurityConfig.java`
3. Check `frontend/.env` has correct API URL

## 📈 Performance Tuning

### Database

```properties
# Connection pool
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=10

# Hibernate batch processing
spring.jpa.properties.hibernate.jdbc.batch_size=50
```

### JVM

```bash
# Run with optimized JVM settings
java -Xms512m -Xmx2048m -XX:+UseG1GC -jar lims.jar
```

## 🔒 Security

- JWT tokens expire after 24 hours (configurable)
- Passwords are hashed using BCrypt
- Role-based access control on all endpoints
- Account lockout after 5 failed login attempts
- Comprehensive audit logging
- Input validation on all endpoints
- CORS configured for production

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Support

For issues, questions, or contributions:
- Email: support@lims-system.com
- Documentation: `docs/` folder
- Database scripts: `scripts/` folder

## 🎯 Roadmap

- [ ] Barcode scanning integration
- [ ] Real-time notifications with WebSocket
- [ ] Advanced reporting and analytics
- [ ] Mobile application
- [ ] Integration with lab instruments
- [ ] FHIR/HL7 support
- [ ] Multi-language support
- [ ] Two-factor authentication

## 🙏 Acknowledgments

Built with enterprise-grade best practices and modern technologies for production use in laboratory environments.

---

**Version:** 1.0.0
**Last Updated:** 2024
**Status:** Production Ready
