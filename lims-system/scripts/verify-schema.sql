-- ============================================================================
-- LIMS Database Schema Verification Script
-- ============================================================================
-- Description: Verifies that all schema components are correctly installed
-- Usage: psql -U postgres -d lims_db -f verify-schema.sql
-- ============================================================================

\echo '============================================================================'
\echo 'LIMS Database Schema Verification'
\echo '============================================================================'
\echo ''

-- Set output formatting
\x off
\t off

-- Database Information
\echo '1. DATABASE INFORMATION'
\echo '----------------------'
SELECT
    current_database() AS database_name,
    pg_size_pretty(pg_database_size(current_database())) AS database_size,
    current_user AS connected_user,
    version() AS postgresql_version;
\echo ''

-- Table Count
\echo '2. TABLE VERIFICATION'
\echo '--------------------'
SELECT
    COUNT(*) AS total_tables,
    COUNT(*) FILTER (WHERE table_type = 'BASE TABLE') AS base_tables,
    COUNT(*) FILTER (WHERE table_type = 'VIEW') AS views
FROM information_schema.tables
WHERE table_schema = 'public';
\echo ''

-- List All Tables
\echo '3. ALL TABLES'
\echo '------------'
SELECT
    table_name,
    CASE table_type
        WHEN 'BASE TABLE' THEN 'Table'
        WHEN 'VIEW' THEN 'View'
        ELSE table_type
    END AS type
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_type, table_name;
\echo ''

-- Index Count
\echo '4. INDEX VERIFICATION'
\echo '--------------------'
SELECT
    COUNT(*) AS total_indexes,
    COUNT(*) FILTER (WHERE indexdef LIKE '%UNIQUE%') AS unique_indexes,
    COUNT(*) FILTER (WHERE indexdef NOT LIKE '%UNIQUE%' AND indexname NOT LIKE '%_pkey') AS regular_indexes,
    COUNT(*) FILTER (WHERE indexname LIKE '%_pkey') AS primary_key_indexes
FROM pg_indexes
WHERE schemaname = 'public';
\echo ''

-- Foreign Key Count
\echo '5. FOREIGN KEY VERIFICATION'
\echo '--------------------------'
SELECT
    COUNT(*) AS total_foreign_keys
FROM information_schema.table_constraints
WHERE constraint_schema = 'public'
AND constraint_type = 'FOREIGN KEY';
\echo ''

-- Check Constraints Count
\echo '6. CHECK CONSTRAINT VERIFICATION'
\echo '--------------------------------'
SELECT
    COUNT(*) AS total_check_constraints
FROM information_schema.table_constraints
WHERE constraint_schema = 'public'
AND constraint_type = 'CHECK';
\echo ''

-- Trigger Count
\echo '7. TRIGGER VERIFICATION'
\echo '----------------------'
SELECT
    COUNT(*) AS total_triggers,
    COUNT(DISTINCT tgrelid) AS tables_with_triggers
FROM pg_trigger
WHERE tgname LIKE 'update_%_updated_at';
\echo ''

-- List All Triggers
\echo '8. ALL TRIGGERS'
\echo '--------------'
SELECT
    tgrelid::regclass AS table_name,
    tgname AS trigger_name,
    pg_get_triggerdef(oid) AS trigger_definition
FROM pg_trigger
WHERE tgname LIKE 'update_%_updated_at'
ORDER BY tgrelid::regclass::text;
\echo ''

-- Roles Verification
\echo '9. ROLES VERIFICATION'
\echo '--------------------'
SELECT
    COUNT(*) AS total_roles,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_roles
FROM roles;
\echo ''

-- List All Roles
\echo '10. ALL ROLES'
\echo '------------'
SELECT
    id,
    name,
    description,
    CASE WHEN deleted THEN 'Deleted' ELSE 'Active' END AS status
FROM roles
ORDER BY name;
\echo ''

-- Users Verification
\echo '11. USERS VERIFICATION'
\echo '---------------------'
SELECT
    COUNT(*) AS total_users,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_users,
    COUNT(*) FILTER (WHERE is_active = TRUE AND deleted = FALSE) AS enabled_users,
    COUNT(*) FILTER (WHERE is_locked = TRUE AND deleted = FALSE) AS locked_users
FROM users;
\echo ''

-- Admin User Verification
\echo '12. ADMIN USER VERIFICATION'
\echo '---------------------------'
SELECT
    u.id,
    u.username,
    u.email,
    u.first_name,
    u.last_name,
    u.employee_id,
    CASE WHEN u.is_active THEN 'Yes' ELSE 'No' END AS is_active,
    CASE WHEN u.is_locked THEN 'Yes' ELSE 'No' END AS is_locked,
    STRING_AGG(r.name, ', ') AS roles
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
WHERE u.username = 'admin' AND u.deleted = FALSE
GROUP BY u.id, u.username, u.email, u.first_name, u.last_name, u.employee_id, u.is_active, u.is_locked;
\echo ''

-- Test Types Verification
\echo '13. TEST TYPES VERIFICATION'
\echo '--------------------------'
SELECT
    COUNT(*) AS total_test_types,
    COUNT(*) FILTER (WHERE is_active = TRUE AND deleted = FALSE) AS active_test_types
FROM test_types;
\echo ''

-- List Test Types
\echo '14. AVAILABLE TEST TYPES'
\echo '-----------------------'
SELECT
    test_code,
    test_name,
    category,
    turnaround_time_hours AS tat_hours,
    CASE WHEN is_active THEN 'Active' ELSE 'Inactive' END AS status
FROM test_types
WHERE deleted = FALSE
ORDER BY category, test_name;
\echo ''

-- Table Row Counts
\echo '15. TABLE ROW COUNTS'
\echo '-------------------'
SELECT
    'roles' AS table_name,
    COUNT(*) AS total_rows,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_rows
FROM roles
UNION ALL
SELECT
    'users' AS table_name,
    COUNT(*) AS total_rows,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_rows
FROM users
UNION ALL
SELECT
    'patients' AS table_name,
    COUNT(*) AS total_rows,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_rows
FROM patients
UNION ALL
SELECT
    'samples' AS table_name,
    COUNT(*) AS total_rows,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_rows
FROM samples
UNION ALL
SELECT
    'test_types' AS table_name,
    COUNT(*) AS total_rows,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_rows
FROM test_types
UNION ALL
SELECT
    'tests' AS table_name,
    COUNT(*) AS total_rows,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_rows
FROM tests
UNION ALL
SELECT
    'reports' AS table_name,
    COUNT(*) AS total_rows,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_rows
FROM reports
UNION ALL
SELECT
    'audit_logs' AS table_name,
    COUNT(*) AS total_rows,
    COUNT(*) FILTER (WHERE deleted = FALSE) AS active_rows
FROM audit_logs
ORDER BY table_name;
\echo ''

-- Table Sizes
\echo '16. TABLE SIZES'
\echo '--------------'
SELECT
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS total_size,
    pg_size_pretty(pg_relation_size(schemaname||'.'||tablename)) AS table_size,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename) - pg_relation_size(schemaname||'.'||tablename)) AS index_size
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
\echo ''

-- Unused Indexes Check
\echo '17. INDEX USAGE STATISTICS'
\echo '-------------------------'
SELECT
    schemaname,
    tablename,
    indexname,
    idx_scan AS index_scans,
    CASE
        WHEN idx_scan = 0 THEN 'Unused'
        WHEN idx_scan < 10 THEN 'Low Usage'
        WHEN idx_scan < 100 THEN 'Medium Usage'
        ELSE 'High Usage'
    END AS usage_level
FROM pg_stat_user_indexes
WHERE schemaname = 'public'
ORDER BY idx_scan, tablename;
\echo ''

-- Views Verification
\echo '18. VIEWS VERIFICATION'
\echo '---------------------'
SELECT
    table_name AS view_name,
    view_definition
FROM information_schema.views
WHERE table_schema = 'public'
ORDER BY table_name;
\echo ''

-- Extensions Verification
\echo '19. EXTENSIONS VERIFICATION'
\echo '--------------------------'
SELECT
    extname AS extension_name,
    extversion AS version
FROM pg_extension
WHERE extname != 'plpgsql'
ORDER BY extname;
\echo ''

-- Final Status
\echo '20. VERIFICATION SUMMARY'
\echo '-----------------------'
WITH verification_results AS (
    SELECT
        'Tables' AS component,
        COUNT(*)::TEXT AS count,
        CASE WHEN COUNT(*) >= 11 THEN 'OK' ELSE 'MISSING' END AS status
    FROM information_schema.tables
    WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
    UNION ALL
    SELECT
        'Indexes' AS component,
        COUNT(*)::TEXT AS count,
        CASE WHEN COUNT(*) >= 50 THEN 'OK' ELSE 'INCOMPLETE' END AS status
    FROM pg_indexes
    WHERE schemaname = 'public'
    UNION ALL
    SELECT
        'Foreign Keys' AS component,
        COUNT(*)::TEXT AS count,
        CASE WHEN COUNT(*) >= 15 THEN 'OK' ELSE 'INCOMPLETE' END AS status
    FROM information_schema.table_constraints
    WHERE constraint_schema = 'public' AND constraint_type = 'FOREIGN KEY'
    UNION ALL
    SELECT
        'Roles' AS component,
        COUNT(*)::TEXT AS count,
        CASE WHEN COUNT(*) = 4 THEN 'OK' ELSE 'INCOMPLETE' END AS status
    FROM roles WHERE deleted = FALSE
    UNION ALL
    SELECT
        'Admin User' AS component,
        COUNT(*)::TEXT AS count,
        CASE WHEN COUNT(*) = 1 THEN 'OK' ELSE 'MISSING' END AS status
    FROM users WHERE username = 'admin' AND deleted = FALSE
    UNION ALL
    SELECT
        'Triggers' AS component,
        COUNT(*)::TEXT AS count,
        CASE WHEN COUNT(*) >= 10 THEN 'OK' ELSE 'INCOMPLETE' END AS status
    FROM pg_trigger WHERE tgname LIKE 'update_%_updated_at'
    UNION ALL
    SELECT
        'Views' AS component,
        COUNT(*)::TEXT AS count,
        CASE WHEN COUNT(*) >= 3 THEN 'OK' ELSE 'MISSING' END AS status
    FROM information_schema.views WHERE table_schema = 'public'
)
SELECT
    component,
    count,
    status,
    CASE
        WHEN status = 'OK' THEN '✓'
        ELSE '✗'
    END AS result
FROM verification_results
ORDER BY component;
\echo ''

-- Overall Status
\echo '============================================================================'
WITH overall_check AS (
    SELECT
        CASE
            WHEN
                (SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE') >= 11
                AND (SELECT COUNT(*) FROM pg_indexes WHERE schemaname = 'public') >= 50
                AND (SELECT COUNT(*) FROM roles WHERE deleted = FALSE) = 4
                AND (SELECT COUNT(*) FROM users WHERE username = 'admin' AND deleted = FALSE) = 1
            THEN 'Schema verification PASSED - All components installed correctly!'
            ELSE 'Schema verification FAILED - Some components are missing!'
        END AS overall_status
)
SELECT overall_status FROM overall_check;
\echo '============================================================================'
\echo ''
