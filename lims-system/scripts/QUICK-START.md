# LIMS Database Schema - Quick Start Guide

## Installation (Choose One Method)

### Method 1: Direct Installation
```bash
psql -U postgres -f schema.sql
```

### Method 2: With Verification
```bash
psql -U postgres -f schema.sql && psql -U postgres -d lims_db -f verify-schema.sql
```

### Method 3: Docker
```bash
docker exec -i postgres_container psql -U postgres < schema.sql
```

## Default Login Credentials

**IMPORTANT: Change these immediately in production!**

| Username | Password  | Role       | Email           |
|----------|-----------|------------|-----------------|
| admin    | Admin@123 | ROLE_ADMIN | admin@lims.com  |

## What's Included

### 11 Tables
- `roles` - System roles (4 roles pre-loaded)
- `users` - System users (admin user pre-loaded)
- `user_roles` - User-role mapping
- `patients` - Patient demographics
- `samples` - Laboratory samples
- `test_types` - Test catalog (2 sample tests pre-loaded)
- `test_type_parameters` - Test parameters
- `tests` - Test orders and results
- `test_results` - Detailed test results
- `reports` - Generated reports
- `audit_logs` - Complete audit trail

### 50+ Indexes
- Primary keys on all tables
- Unique indexes on business keys
- Performance indexes on frequently queried columns
- Composite indexes for common query patterns

### 20+ Foreign Keys
- Referential integrity between all related tables
- Appropriate cascade rules (CASCADE, SET NULL)

### 10 Auto-Update Triggers
- Automatic `updated_at` timestamp maintenance
- One trigger per table

### 3 Reporting Views
- `v_active_users` - Users with roles
- `v_patient_summary` - Patients with sample counts
- `v_test_workflow_summary` - Complete test workflow

## Spring Boot Configuration

Add to your `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/lims_db
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

## Verification

Run verification script:
```bash
psql -U postgres -d lims_db -f verify-schema.sql
```

Expected output:
- 11 tables created
- 50+ indexes created
- 4 roles created
- Admin user created
- All status checks show "OK"

## Quick Database Queries

### Connect to Database
```bash
psql -U postgres -d lims_db
```

### Check Admin User
```sql
SELECT * FROM users WHERE username = 'admin';
```

### Check Roles
```sql
SELECT * FROM roles WHERE deleted = FALSE;
```

### View All Tables
```sql
\dt
```

### View Table Structure
```sql
\d users
```

## Common Operations

See `common-operations.sql` for examples of:
- Creating users
- Registering patients
- Processing samples
- Ordering tests
- Generating reports
- Running analytics
- Audit queries

## File Structure

```
scripts/
├── schema.sql              # Main database schema (867 lines)
├── verify-schema.sql       # Verification script (comprehensive checks)
├── common-operations.sql   # Common SQL operations (templates and examples)
├── README.md              # Detailed documentation
└── QUICK-START.md         # This file
```

## Security Checklist for Production

- [ ] Change admin password
- [ ] Create application-specific database user
- [ ] Enable SSL/TLS connection
- [ ] Configure pg_hba.conf for network access
- [ ] Set up automated backups
- [ ] Review and adjust connection limits
- [ ] Enable query logging
- [ ] Set up monitoring

## Database Size

Initial installation:
- **Database size**: ~8 MB (empty with schema only)
- **Expected growth**: ~1-2 GB per month (varies by usage)

## Backup Command

```bash
# Full backup
pg_dump -U postgres lims_db > lims_backup_$(date +%Y%m%d).sql

# Restore backup
psql -U postgres -d lims_db < lims_backup_20260224.sql
```

## Troubleshooting

### Issue: "database lims_db already exists"
```bash
# Drop and recreate (WARNING: deletes all data!)
psql -U postgres -c "DROP DATABASE IF EXISTS lims_db;"
psql -U postgres -f schema.sql
```

### Issue: "permission denied"
```bash
# Run as postgres user
sudo -u postgres psql -f schema.sql
```

### Issue: "extension uuid-ossp does not exist"
```sql
-- Install extension manually
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
```

## Support Resources

- **Full Documentation**: See `README.md`
- **SQL Examples**: See `common-operations.sql`
- **Verification**: Run `verify-schema.sql`
- **PostgreSQL Docs**: https://www.postgresql.org/docs/

## Schema Version

- **Version**: 1.0
- **Created**: 2026-02-24
- **Compatible with**: PostgreSQL 12+
- **Spring Boot**: 3.x
- **JPA/Hibernate**: 6.x

---

**Note**: This is a production-ready schema. All tables include:
- Soft delete support (deleted flag)
- Full audit trail (created_at, updated_at, created_by, updated_by)
- UUID support for external references
- Proper indexing for performance
- Foreign key constraints for data integrity
