# LIMS Database Schema - Usage Guide

## Overview
This directory contains the production-ready PostgreSQL database schema for the Laboratory Information Management System (LIMS).

## Files
- `schema.sql` - Complete database schema with all tables, indexes, constraints, default data, and views

## Schema Contents

### Database Structure
The schema includes the following components:

#### Core Tables (11 tables)
1. **roles** - System roles for RBAC
2. **users** - System users with authentication
3. **user_roles** - Join table for user-role mapping
4. **patients** - Patient demographic information
5. **samples** - Laboratory samples
6. **test_types** - Catalog of available tests
7. **test_type_parameters** - Parameters within test types
8. **tests** - Individual test orders and results
9. **test_results** - Detailed parameter results
10. **reports** - Generated test reports
11. **audit_logs** - Complete audit trail

#### Indexes
- **Single column indexes**: 50+ indexes on primary lookup columns
- **Composite indexes**: 5 optimized indexes for common query patterns
- **Unique indexes**: On username, email, barcode_number, medical_record_number, etc.

#### Constraints
- **Primary Keys**: All tables have BIGSERIAL primary keys
- **Foreign Keys**: 20+ foreign key constraints with appropriate cascade rules
- **Check Constraints**: On enum columns (status, gender, sample_type, etc.)
- **Unique Constraints**: On business keys and identifiers
- **Not Null Constraints**: On required fields

#### Features
- **Soft Delete**: All tables support soft delete via `deleted` flag
- **Audit Trail**: Complete audit fields (created_at, updated_at, created_by, updated_by)
- **UUID Support**: All entities have UUID for external references
- **Triggers**: Automatic updated_at timestamp updates
- **Views**: 3 reporting views for common queries

### Default Data

#### Roles (4 roles)
- `ROLE_ADMIN` - System Administrator
- `ROLE_DOCTOR` - Doctor
- `ROLE_LAB_TECHNICIAN` - Lab Technician
- `ROLE_RECEPTIONIST` - Receptionist

#### Default Admin User
- **Username**: `admin`
- **Password**: `Admin@123`
- **Email**: `admin@lims.com`
- **Employee ID**: `EMP001`
- **Role**: ROLE_ADMIN

#### Sample Test Types (2 examples)
- Complete Blood Count (CBC001)
- Basic Metabolic Panel (BMP001)

## Installation

### Method 1: Using psql command line

```bash
# Create and initialize the database
psql -U postgres -f schema.sql

# Or if you want to see verbose output
psql -U postgres -f schema.sql -v ON_ERROR_STOP=1
```

### Method 2: Step-by-step

```bash
# 1. Create the database
psql -U postgres -c "CREATE DATABASE lims_db;"

# 2. Connect and run the schema
psql -U postgres -d lims_db -f schema.sql
```

### Method 3: Using Docker

```bash
# If using Docker PostgreSQL
docker exec -i postgres_container psql -U postgres < schema.sql

# Or copy file to container first
docker cp schema.sql postgres_container:/schema.sql
docker exec -i postgres_container psql -U postgres -f /schema.sql
```

## Post-Installation

### Verify Installation

```sql
-- Connect to database
psql -U postgres -d lims_db

-- Check tables
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
ORDER BY table_name;

-- Check roles
SELECT * FROM roles WHERE deleted = FALSE;

-- Check admin user
SELECT username, email, is_active FROM users WHERE username = 'admin';

-- Verify admin has ROLE_ADMIN
SELECT u.username, r.name
FROM users u
JOIN user_roles ur ON u.id = ur.user_id
JOIN roles r ON ur.role_id = r.id
WHERE u.username = 'admin';
```

### Test Login Credentials

The default admin credentials are:
- **Username**: `admin`
- **Password**: `Admin@123`

**IMPORTANT**: Change the admin password immediately after first login in production!

## Application Configuration

Update your Spring Boot application.properties:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/lims_db
spring.datasource.username=postgres
spring.datasource.password=your_password_here

# JPA Configuration
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.format_sql=true
```

## Schema Features

### Soft Delete Pattern
All entities support soft delete. Instead of physical deletion:
```sql
-- Soft delete a user
UPDATE users SET deleted = TRUE, deleted_at = NOW(), deleted_by = 'admin' WHERE id = 1;

-- Query only active records
SELECT * FROM users WHERE deleted = FALSE;
```

### Audit Fields
All tables track:
- `created_at` - When record was created
- `updated_at` - When record was last updated (auto-updated by trigger)
- `created_by` - Username who created the record
- `updated_by` - Username who last updated the record
- `deleted` - Soft delete flag
- `deleted_at` - When record was deleted
- `deleted_by` - Username who deleted the record

### UUID Support
Every entity has a UUID for external references:
```sql
-- Query by UUID instead of internal ID
SELECT * FROM patients WHERE uuid = '123e4567-e89b-12d3-a456-426614174000';
```

## Maintenance

### Backup Database

```bash
# Full database backup
pg_dump -U postgres lims_db > lims_backup_$(date +%Y%m%d).sql

# Schema only backup
pg_dump -U postgres -s lims_db > lims_schema_$(date +%Y%m%d).sql

# Data only backup
pg_dump -U postgres -a lims_db > lims_data_$(date +%Y%m%d).sql
```

### Update Statistics

```sql
-- Update table statistics for query optimization
ANALYZE;

-- Update specific table
ANALYZE users;
```

### Monitor Index Usage

```sql
-- Check unused indexes
SELECT schemaname, tablename, indexname, idx_scan
FROM pg_stat_user_indexes
WHERE idx_scan = 0 AND indexname NOT LIKE '%_pkey'
ORDER BY schemaname, tablename;
```

### Database Size

```sql
-- Check database size
SELECT pg_size_pretty(pg_database_size('lims_db'));

-- Check table sizes
SELECT
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
```

## Security Recommendations

### Production Deployment

1. **Change Default Password**
   ```sql
   UPDATE users
   SET password = '$2a$10$NEW_BCRYPT_HASH_HERE'
   WHERE username = 'admin';
   ```

2. **Create Application User**
   ```sql
   CREATE USER lims_app WITH PASSWORD 'secure_random_password';
   GRANT CONNECT ON DATABASE lims_db TO lims_app;
   GRANT USAGE ON SCHEMA public TO lims_app;
   GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO lims_app;
   GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO lims_app;
   ```

3. **Enable SSL/TLS**
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/lims_db?ssl=true&sslmode=require
   ```

4. **Restrict Network Access**
   - Configure `pg_hba.conf` to allow only trusted hosts
   - Use connection pooling
   - Set appropriate connection limits

5. **Regular Backups**
   - Schedule daily automated backups
   - Test backup restoration regularly
   - Store backups securely off-site

## Troubleshooting

### Common Issues

#### Issue: Database already exists
```bash
# Drop and recreate (WARNING: deletes all data)
psql -U postgres -c "DROP DATABASE IF EXISTS lims_db;"
psql -U postgres -f schema.sql
```

#### Issue: Permission denied
```bash
# Run as postgres user
sudo -u postgres psql -f schema.sql
```

#### Issue: UUID extension not found
```sql
-- Install UUID extension manually
psql -U postgres -d lims_db
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
```

#### Issue: Trigger errors on update
```sql
-- Verify trigger exists
SELECT tgname, tgrelid::regclass
FROM pg_trigger
WHERE tgname LIKE 'update_%_updated_at';
```

## Performance Tuning

### Recommended PostgreSQL Settings

```conf
# postgresql.conf recommendations
shared_buffers = 256MB                  # 25% of RAM
effective_cache_size = 1GB              # 50-75% of RAM
maintenance_work_mem = 64MB
work_mem = 16MB
max_connections = 100
```

### Query Optimization

```sql
-- Enable query execution plan
EXPLAIN ANALYZE SELECT * FROM tests WHERE status = 'COMPLETED';

-- Check slow queries
SELECT query, calls, total_time, mean_time
FROM pg_stat_statements
ORDER BY total_time DESC
LIMIT 10;
```

## Support

For issues or questions:
1. Check the application logs
2. Review PostgreSQL logs at `/var/log/postgresql/`
3. Verify database connectivity
4. Check table constraints and foreign keys

## License

This schema is part of the LIMS system. See main application LICENSE file.
