-- ============================================================================
-- LIMS Database - Common Operations
-- ============================================================================
-- Description: Common SQL operations for LIMS database maintenance and queries
-- Usage: Copy and paste relevant queries into your SQL client
-- ============================================================================

-- ============================================================================
-- USER MANAGEMENT
-- ============================================================================

-- Create a new user with DOCTOR role
-- Replace placeholders with actual values
/*
INSERT INTO users (uuid, username, email, password, first_name, last_name,
                   phone_number, employee_id, department, is_active, created_at, deleted)
VALUES (
    uuid_generate_v4()::VARCHAR,
    'dr.smith',
    'dr.smith@lims.com',
    '$2a$10$BCRYPT_HASH_HERE',  -- Use BCrypt to hash the password
    'John',
    'Smith',
    '+1-555-0201',
    'EMP002',
    'Laboratory',
    TRUE,
    CURRENT_TIMESTAMP,
    FALSE
);

-- Assign DOCTOR role to the new user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'dr.smith' AND r.name = 'ROLE_DOCTOR';
*/

-- Change user password (BCrypt hash)
-- UPDATE users SET password = '$2a$10$NEW_HASH_HERE', updated_at = CURRENT_TIMESTAMP WHERE username = 'username_here';

-- Lock a user account
-- UPDATE users SET is_locked = TRUE, updated_at = CURRENT_TIMESTAMP WHERE username = 'username_here';

-- Unlock a user account
-- UPDATE users SET is_locked = FALSE, failed_login_attempts = 0, updated_at = CURRENT_TIMESTAMP WHERE username = 'username_here';

-- Deactivate a user
-- UPDATE users SET is_active = FALSE, updated_at = CURRENT_TIMESTAMP WHERE username = 'username_here';

-- Soft delete a user
-- UPDATE users SET deleted = TRUE, deleted_at = CURRENT_TIMESTAMP, deleted_by = 'admin' WHERE username = 'username_here';

-- Restore a soft-deleted user
-- UPDATE users SET deleted = FALSE, deleted_at = NULL, deleted_by = NULL WHERE username = 'username_here';

-- List all active users with their roles
SELECT
    u.id,
    u.username,
    u.email,
    u.first_name || ' ' || u.last_name AS full_name,
    u.employee_id,
    u.department,
    STRING_AGG(r.name, ', ') AS roles,
    CASE WHEN u.is_active THEN 'Active' ELSE 'Inactive' END AS status,
    CASE WHEN u.is_locked THEN 'Locked' ELSE 'Unlocked' END AS lock_status
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
WHERE u.deleted = FALSE
GROUP BY u.id, u.username, u.email, u.first_name, u.last_name, u.employee_id,
         u.department, u.is_active, u.is_locked
ORDER BY u.username;

-- ============================================================================
-- PATIENT MANAGEMENT
-- ============================================================================

-- Register a new patient
/*
INSERT INTO patients (uuid, medical_record_number, first_name, last_name,
                      date_of_birth, gender, email, phone_number, address,
                      city, state, postal_code, country, is_active,
                      created_at, deleted)
VALUES (
    uuid_generate_v4()::VARCHAR,
    'MRN' || LPAD(nextval('patients_id_seq')::TEXT, 8, '0'),  -- Auto-generate MRN
    'Jane',
    'Doe',
    '1990-05-15',
    'FEMALE',
    'jane.doe@email.com',
    '+1-555-1234',
    '123 Main Street',
    'New York',
    'NY',
    '10001',
    'USA',
    TRUE,
    CURRENT_TIMESTAMP,
    FALSE
);
*/

-- Search patients by name
SELECT
    p.id,
    p.medical_record_number,
    p.first_name || ' ' || p.last_name AS full_name,
    p.date_of_birth,
    EXTRACT(YEAR FROM AGE(p.date_of_birth)) AS age,
    p.gender,
    p.phone_number,
    p.email,
    COUNT(DISTINCT s.id) AS total_samples
FROM patients p
LEFT JOIN samples s ON p.id = s.patient_id AND s.deleted = FALSE
WHERE p.deleted = FALSE
  AND (p.first_name ILIKE '%search%' OR p.last_name ILIKE '%search%')
GROUP BY p.id, p.medical_record_number, p.first_name, p.last_name,
         p.date_of_birth, p.gender, p.phone_number, p.email
ORDER BY p.last_name, p.first_name;

-- Get patient details with recent samples
SELECT
    p.medical_record_number,
    p.first_name || ' ' || p.last_name AS patient_name,
    p.date_of_birth,
    p.gender,
    p.phone_number,
    COUNT(DISTINCT s.id) AS total_samples,
    COUNT(DISTINCT t.id) AS total_tests,
    MAX(s.collection_date) AS last_sample_date
FROM patients p
LEFT JOIN samples s ON p.id = s.patient_id AND s.deleted = FALSE
LEFT JOIN tests t ON s.id = t.sample_id AND t.deleted = FALSE
WHERE p.deleted = FALSE AND p.medical_record_number = 'MRN00000001'
GROUP BY p.medical_record_number, p.first_name, p.last_name,
         p.date_of_birth, p.gender, p.phone_number;

-- ============================================================================
-- SAMPLE MANAGEMENT
-- ============================================================================

-- Register a new sample
/*
INSERT INTO samples (uuid, barcode_number, patient_id, sample_type,
                     collection_date, status, priority, created_at, deleted)
SELECT
    uuid_generate_v4()::VARCHAR,
    'SMPL' || TO_CHAR(CURRENT_TIMESTAMP, 'YYYYMMDD') || LPAD(nextval('samples_id_seq')::TEXT, 6, '0'),
    p.id,
    'BLOOD',
    CURRENT_TIMESTAMP,
    'COLLECTED',
    'ROUTINE',
    CURRENT_TIMESTAMP,
    FALSE
FROM patients p
WHERE p.medical_record_number = 'MRN00000001';
*/

-- Update sample status
-- UPDATE samples SET status = 'RECEIVED', received_date = CURRENT_TIMESTAMP WHERE barcode_number = 'SMPL202602240000001';

-- Search samples by barcode or patient
SELECT
    s.barcode_number,
    p.medical_record_number,
    p.first_name || ' ' || p.last_name AS patient_name,
    s.sample_type,
    s.collection_date,
    s.status,
    s.priority,
    COUNT(t.id) AS test_count
FROM samples s
INNER JOIN patients p ON s.patient_id = p.id
LEFT JOIN tests t ON s.id = t.sample_id AND t.deleted = FALSE
WHERE s.deleted = FALSE
  AND (s.barcode_number ILIKE '%search%' OR p.medical_record_number ILIKE '%search%')
GROUP BY s.barcode_number, p.medical_record_number, p.first_name, p.last_name,
         s.sample_type, s.collection_date, s.status, s.priority
ORDER BY s.collection_date DESC;

-- Get pending samples (collected but not received)
SELECT
    s.barcode_number,
    p.medical_record_number,
    p.first_name || ' ' || p.last_name AS patient_name,
    s.sample_type,
    s.collection_date,
    s.priority,
    s.status
FROM samples s
INNER JOIN patients p ON s.patient_id = p.id
WHERE s.deleted = FALSE
  AND s.status IN ('COLLECTED', 'IN_TRANSIT')
ORDER BY
    CASE s.priority
        WHEN 'STAT' THEN 1
        WHEN 'URGENT' THEN 2
        WHEN 'ROUTINE' THEN 3
    END,
    s.collection_date;

-- ============================================================================
-- TEST MANAGEMENT
-- ============================================================================

-- Order a new test
/*
INSERT INTO tests (uuid, test_code, sample_id, test_type_id, ordered_by,
                   ordered_date, status, created_at, deleted)
SELECT
    uuid_generate_v4()::VARCHAR,
    'TEST' || TO_CHAR(CURRENT_TIMESTAMP, 'YYYYMMDD') || LPAD(nextval('tests_id_seq')::TEXT, 6, '0'),
    s.id,
    tt.id,
    u.id,
    CURRENT_TIMESTAMP,
    'ORDERED',
    CURRENT_TIMESTAMP,
    FALSE
FROM samples s
CROSS JOIN test_types tt
CROSS JOIN users u
WHERE s.barcode_number = 'SMPL202602240000001'
  AND tt.test_code = 'CBC001'
  AND u.username = 'admin';
*/

-- Update test status to IN_PROGRESS
-- UPDATE tests SET status = 'IN_PROGRESS', updated_at = CURRENT_TIMESTAMP WHERE test_code = 'TEST202602240000001';

-- Complete a test with results
/*
UPDATE tests SET
    status = 'COMPLETED',
    performed_by = (SELECT id FROM users WHERE username = 'lab_tech'),
    performed_date = CURRENT_TIMESTAMP,
    result_value = '14.5',
    result_unit = 'g/dL',
    reference_range = '12.0-16.0',
    result_interpretation = 'NORMAL',
    quality_control_passed = TRUE,
    updated_at = CURRENT_TIMESTAMP
WHERE test_code = 'TEST202602240000001';
*/

-- Get tests by status
SELECT
    t.test_code,
    tt.test_name,
    p.medical_record_number,
    p.first_name || ' ' || p.last_name AS patient_name,
    s.barcode_number,
    t.status,
    t.ordered_date,
    u1.username AS ordered_by,
    u2.username AS performed_by,
    t.performed_date
FROM tests t
INNER JOIN test_types tt ON t.test_type_id = tt.id
INNER JOIN samples s ON t.sample_id = s.id
INNER JOIN patients p ON s.patient_id = p.id
LEFT JOIN users u1 ON t.ordered_by = u1.id
LEFT JOIN users u2 ON t.performed_by = u2.id
WHERE t.deleted = FALSE
  AND t.status = 'ORDERED'
ORDER BY
    CASE s.priority
        WHEN 'STAT' THEN 1
        WHEN 'URGENT' THEN 2
        WHEN 'ROUTINE' THEN 3
    END,
    t.ordered_date;

-- Get critical/abnormal test results
SELECT
    t.test_code,
    tt.test_name,
    p.medical_record_number,
    p.first_name || ' ' || p.last_name AS patient_name,
    t.result_value,
    t.result_unit,
    t.reference_range,
    t.result_interpretation,
    CASE WHEN t.critical_flag THEN 'CRITICAL' ELSE 'ABNORMAL' END AS flag_type,
    t.performed_date,
    u.username AS performed_by
FROM tests t
INNER JOIN test_types tt ON t.test_type_id = tt.id
INNER JOIN samples s ON t.sample_id = s.id
INNER JOIN patients p ON s.patient_id = p.id
LEFT JOIN users u ON t.performed_by = u.id
WHERE t.deleted = FALSE
  AND (t.critical_flag = TRUE OR t.abnormal_flag = TRUE)
  AND t.status IN ('COMPLETED', 'VERIFIED', 'REPORTED')
ORDER BY
    CASE WHEN t.critical_flag THEN 1 ELSE 2 END,
    t.performed_date DESC;

-- ============================================================================
-- REPORT MANAGEMENT
-- ============================================================================

-- Generate a new report
/*
INSERT INTO reports (uuid, report_number, test_id, patient_id, report_title,
                     status, generated_by, generated_date, created_at, deleted)
SELECT
    uuid_generate_v4()::VARCHAR,
    'RPT' || TO_CHAR(CURRENT_TIMESTAMP, 'YYYYMMDD') || LPAD(nextval('reports_id_seq')::TEXT, 6, '0'),
    t.id,
    s.patient_id,
    tt.test_name || ' Report',
    'DRAFT',
    u.id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    FALSE
FROM tests t
INNER JOIN test_types tt ON t.test_type_id = tt.id
INNER JOIN samples s ON t.sample_id = s.id
CROSS JOIN users u
WHERE t.test_code = 'TEST202602240000001'
  AND u.username = 'admin';
*/

-- Approve a report
/*
UPDATE reports SET
    status = 'APPROVED',
    approved_by = (SELECT id FROM users WHERE username = 'dr.smith'),
    approved_date = CURRENT_TIMESTAMP,
    updated_at = CURRENT_TIMESTAMP
WHERE report_number = 'RPT202602240000001';
*/

-- Get pending reports for approval
SELECT
    r.report_number,
    r.report_title,
    p.medical_record_number,
    p.first_name || ' ' || p.last_name AS patient_name,
    tt.test_name,
    r.status,
    r.generated_date,
    u.username AS generated_by
FROM reports r
INNER JOIN tests t ON r.test_id = t.id
INNER JOIN test_types tt ON t.test_type_id = tt.id
INNER JOIN patients p ON r.patient_id = p.id
LEFT JOIN users u ON r.generated_by = u.id
WHERE r.deleted = FALSE
  AND r.status IN ('DRAFT', 'PENDING_APPROVAL')
ORDER BY r.generated_date;

-- ============================================================================
-- ANALYTICS & REPORTING
-- ============================================================================

-- Daily test volume by status
SELECT
    DATE(t.ordered_date) AS date,
    t.status,
    COUNT(*) AS test_count
FROM tests t
WHERE t.deleted = FALSE
  AND t.ordered_date >= CURRENT_DATE - INTERVAL '30 days'
GROUP BY DATE(t.ordered_date), t.status
ORDER BY date DESC, t.status;

-- Test turnaround time analysis
SELECT
    tt.test_name,
    tt.turnaround_time_hours AS expected_tat,
    AVG(EXTRACT(EPOCH FROM (t.verified_date - t.ordered_date))/3600)::NUMERIC(10,2) AS avg_actual_tat_hours,
    MIN(EXTRACT(EPOCH FROM (t.verified_date - t.ordered_date))/3600)::NUMERIC(10,2) AS min_tat_hours,
    MAX(EXTRACT(EPOCH FROM (t.verified_date - t.ordered_date))/3600)::NUMERIC(10,2) AS max_tat_hours,
    COUNT(*) AS completed_tests
FROM tests t
INNER JOIN test_types tt ON t.test_type_id = tt.id
WHERE t.deleted = FALSE
  AND t.status = 'VERIFIED'
  AND t.verified_date IS NOT NULL
GROUP BY tt.test_name, tt.turnaround_time_hours
ORDER BY completed_tests DESC;

-- Sample processing status summary
SELECT
    s.status,
    COUNT(*) AS sample_count,
    ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER(), 2) AS percentage
FROM samples s
WHERE s.deleted = FALSE
  AND s.collection_date >= CURRENT_DATE - INTERVAL '7 days'
GROUP BY s.status
ORDER BY sample_count DESC;

-- Top 10 most ordered tests
SELECT
    tt.test_code,
    tt.test_name,
    tt.category,
    COUNT(*) AS order_count,
    COUNT(*) FILTER (WHERE t.status IN ('COMPLETED', 'VERIFIED', 'REPORTED')) AS completed_count
FROM tests t
INNER JOIN test_types tt ON t.test_type_id = tt.id
WHERE t.deleted = FALSE
  AND t.ordered_date >= CURRENT_DATE - INTERVAL '30 days'
GROUP BY tt.test_code, tt.test_name, tt.category
ORDER BY order_count DESC
LIMIT 10;

-- User activity summary
SELECT
    u.username,
    u.first_name || ' ' || u.last_name AS full_name,
    STRING_AGG(DISTINCT r.name, ', ') AS roles,
    COUNT(DISTINCT CASE WHEN al.action = 'LOGIN' THEN al.id END) AS login_count,
    MAX(al.timestamp) AS last_activity,
    COUNT(DISTINCT al.id) AS total_actions
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
LEFT JOIN audit_logs al ON u.id = al.user_id AND al.timestamp >= CURRENT_DATE - INTERVAL '30 days'
WHERE u.deleted = FALSE
GROUP BY u.username, u.first_name, u.last_name
ORDER BY last_activity DESC NULLS LAST;

-- ============================================================================
-- AUDIT & COMPLIANCE
-- ============================================================================

-- Recent audit trail
SELECT
    al.timestamp,
    al.username,
    al.action,
    al.entity_type,
    al.entity_id,
    al.description,
    CASE WHEN al.success THEN 'Success' ELSE 'Failed' END AS result
FROM audit_logs al
WHERE al.deleted = FALSE
ORDER BY al.timestamp DESC
LIMIT 100;

-- Failed login attempts
SELECT
    al.username,
    al.ip_address,
    COUNT(*) AS failed_attempts,
    MAX(al.timestamp) AS last_attempt
FROM audit_logs al
WHERE al.deleted = FALSE
  AND al.action = 'LOGIN'
  AND al.success = FALSE
  AND al.timestamp >= CURRENT_DATE - INTERVAL '7 days'
GROUP BY al.username, al.ip_address
ORDER BY failed_attempts DESC, last_attempt DESC;

-- User actions on critical entities
SELECT
    al.timestamp,
    al.username,
    al.action,
    al.entity_type,
    al.entity_id,
    al.description,
    al.ip_address
FROM audit_logs al
WHERE al.deleted = FALSE
  AND al.entity_type IN ('Patient', 'Sample', 'Test', 'Report')
  AND al.action IN ('CREATE', 'UPDATE', 'DELETE')
  AND al.timestamp >= CURRENT_DATE - INTERVAL '24 hours'
ORDER BY al.timestamp DESC;

-- ============================================================================
-- MAINTENANCE QUERIES
-- ============================================================================

-- Find orphaned records (should return 0 rows in a healthy database)
-- Note: These queries help identify data integrity issues

-- Tests without samples
SELECT t.id, t.test_code
FROM tests t
LEFT JOIN samples s ON t.sample_id = s.id
WHERE t.deleted = FALSE AND s.id IS NULL;

-- Samples without patients
SELECT s.id, s.barcode_number
FROM samples s
LEFT JOIN patients p ON s.patient_id = p.id
WHERE s.deleted = FALSE AND p.id IS NULL;

-- Reports without tests
SELECT r.id, r.report_number
FROM reports r
LEFT JOIN tests t ON r.test_id = t.id
WHERE r.deleted = FALSE AND t.id IS NULL;

-- ============================================================================
-- PERFORMANCE MONITORING
-- ============================================================================

-- Long-running queries (if pg_stat_statements is enabled)
-- SELECT query, calls, total_time, mean_time, max_time
-- FROM pg_stat_statements
-- ORDER BY mean_time DESC
-- LIMIT 20;

-- Table bloat check
SELECT
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS total_size,
    n_live_tup AS live_rows,
    n_dead_tup AS dead_rows,
    ROUND(n_dead_tup * 100.0 / NULLIF(n_live_tup + n_dead_tup, 0), 2) AS dead_row_percentage
FROM pg_stat_user_tables
WHERE schemaname = 'public'
ORDER BY n_dead_tup DESC;

-- Vacuum and analyze recommendations
SELECT
    schemaname,
    tablename,
    last_vacuum,
    last_autovacuum,
    last_analyze,
    last_autoanalyze,
    n_dead_tup
FROM pg_stat_user_tables
WHERE schemaname = 'public'
  AND (last_vacuum IS NULL OR last_vacuum < CURRENT_TIMESTAMP - INTERVAL '7 days')
ORDER BY n_dead_tup DESC;
