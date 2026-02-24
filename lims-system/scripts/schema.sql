-- ============================================================================
-- Laboratory Information Management System (LIMS) - Database Schema
-- ============================================================================
-- Description: Production-ready PostgreSQL database schema for LIMS
-- Version: 1.0
-- Created: 2026-02-24
-- ============================================================================

-- ============================================================================
-- DATABASE CREATION
-- ============================================================================

-- Drop database if exists (use with caution in production)
-- DROP DATABASE IF EXISTS lims_db;

-- Create database
CREATE DATABASE lims_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Connect to the database
\c lims_db;

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================================================
-- SEQUENCES
-- ============================================================================

-- Sequences for ID generation (PostgreSQL IDENTITY columns handle this automatically)
-- These are created implicitly by GENERATED ALWAYS AS IDENTITY

-- ============================================================================
-- TABLES
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Table: roles
-- Description: System roles for role-based access control
-- ----------------------------------------------------------------------------
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255),

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100)
);

COMMENT ON TABLE roles IS 'System roles for role-based access control';
COMMENT ON COLUMN roles.name IS 'Role name (e.g., ROLE_ADMIN, ROLE_DOCTOR)';
COMMENT ON COLUMN roles.uuid IS 'Universally unique identifier for external references';
COMMENT ON COLUMN roles.deleted IS 'Soft delete flag - TRUE if deleted, FALSE if active';

-- ----------------------------------------------------------------------------
-- Table: users
-- Description: System users with authentication and authorization
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    employee_id VARCHAR(50) UNIQUE,
    department VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    failed_login_attempts INTEGER DEFAULT 0,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100)
);

COMMENT ON TABLE users IS 'System users with authentication and authorization information';
COMMENT ON COLUMN users.username IS 'Unique username for login';
COMMENT ON COLUMN users.password IS 'BCrypt hashed password';
COMMENT ON COLUMN users.is_active IS 'Account active status - FALSE if deactivated';
COMMENT ON COLUMN users.is_locked IS 'Account lock status - TRUE if locked after failed login attempts';
COMMENT ON COLUMN users.failed_login_attempts IS 'Counter for failed login attempts - resets on successful login';

-- ----------------------------------------------------------------------------
-- Table: user_roles
-- Description: Join table for many-to-many relationship between users and roles
-- ----------------------------------------------------------------------------
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

COMMENT ON TABLE user_roles IS 'Join table mapping users to their assigned roles';

-- ----------------------------------------------------------------------------
-- Table: patients
-- Description: Patient demographic and medical information
-- ----------------------------------------------------------------------------
CREATE TABLE patients (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    medical_record_number VARCHAR(50) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL CHECK (gender IN ('MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY')),
    email VARCHAR(100),
    phone_number VARCHAR(20) NOT NULL,
    address VARCHAR(500),
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(20),
    emergency_contact_relation VARCHAR(50),
    insurance_provider VARCHAR(100),
    insurance_policy_number VARCHAR(100),
    blood_group VARCHAR(10),
    allergies VARCHAR(500),
    medical_history TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100)
);

COMMENT ON TABLE patients IS 'Patient demographic and medical information';
COMMENT ON COLUMN patients.medical_record_number IS 'Unique medical record number (MRN)';
COMMENT ON COLUMN patients.gender IS 'Patient gender: MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY';
COMMENT ON COLUMN patients.blood_group IS 'Blood type (e.g., A+, O-, AB+)';
COMMENT ON COLUMN patients.allergies IS 'Known allergies and adverse reactions';

-- ----------------------------------------------------------------------------
-- Table: samples
-- Description: Laboratory samples collected from patients
-- ----------------------------------------------------------------------------
CREATE TABLE samples (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    barcode_number VARCHAR(100) UNIQUE NOT NULL,
    patient_id BIGINT NOT NULL,
    sample_type VARCHAR(50) NOT NULL CHECK (sample_type IN ('BLOOD', 'URINE', 'SERUM', 'PLASMA', 'TISSUE', 'SWAB', 'STOOL', 'SPUTUM', 'CEREBROSPINAL_FLUID', 'OTHER')),
    collection_date TIMESTAMP NOT NULL,
    received_date TIMESTAMP,
    collected_by BIGINT,
    received_by BIGINT,
    status VARCHAR(50) NOT NULL CHECK (status IN ('COLLECTED', 'IN_TRANSIT', 'RECEIVED', 'PROCESSING', 'STORED', 'REJECTED', 'DISPOSED')),
    priority VARCHAR(20) NOT NULL DEFAULT 'ROUTINE',
    volume VARCHAR(50),
    container_type VARCHAR(100),
    storage_location VARCHAR(200),
    storage_temperature VARCHAR(50),
    collection_method VARCHAR(200),
    collection_site VARCHAR(200),
    clinical_information TEXT,
    special_handling VARCHAR(500),
    rejection_reason VARCHAR(500),
    comments TEXT,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),

    CONSTRAINT fk_samples_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_samples_collected_by FOREIGN KEY (collected_by) REFERENCES users(id),
    CONSTRAINT fk_samples_received_by FOREIGN KEY (received_by) REFERENCES users(id)
);

COMMENT ON TABLE samples IS 'Laboratory samples collected from patients';
COMMENT ON COLUMN samples.barcode_number IS 'Unique barcode identifier for sample tracking';
COMMENT ON COLUMN samples.sample_type IS 'Type of biological sample';
COMMENT ON COLUMN samples.status IS 'Current status in the sample lifecycle';
COMMENT ON COLUMN samples.priority IS 'Priority level: ROUTINE (72h), URGENT (24h), STAT (2h)';
COMMENT ON COLUMN samples.rejection_reason IS 'Reason for sample rejection if status is REJECTED';

-- ----------------------------------------------------------------------------
-- Table: test_types
-- Description: Catalog of available laboratory test types
-- ----------------------------------------------------------------------------
CREATE TABLE test_types (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    test_code VARCHAR(50) UNIQUE NOT NULL,
    test_name VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    specimen_type VARCHAR(100),
    methodology VARCHAR(500),
    turnaround_time_hours INTEGER NOT NULL,
    reference_range VARCHAR(500),
    critical_low_value VARCHAR(100),
    critical_high_value VARCHAR(100),
    cost NUMERIC(10, 2),
    price NUMERIC(10, 2),
    cpt_code VARCHAR(50),
    loinc_code VARCHAR(50),
    preparation_instructions TEXT,
    special_requirements VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    requires_approval BOOLEAN NOT NULL DEFAULT FALSE,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100)
);

COMMENT ON TABLE test_types IS 'Catalog of available laboratory test types and their specifications';
COMMENT ON COLUMN test_types.test_code IS 'Unique code for the test type';
COMMENT ON COLUMN test_types.category IS 'Test category (e.g., Hematology, Chemistry, Microbiology)';
COMMENT ON COLUMN test_types.turnaround_time_hours IS 'Expected turnaround time in hours';
COMMENT ON COLUMN test_types.cpt_code IS 'Current Procedural Terminology code for billing';
COMMENT ON COLUMN test_types.loinc_code IS 'Logical Observation Identifiers Names and Codes';

-- ----------------------------------------------------------------------------
-- Table: test_type_parameters
-- Description: Individual parameters/components within a test type
-- ----------------------------------------------------------------------------
CREATE TABLE test_type_parameters (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    test_type_id BIGINT NOT NULL,
    parameter_name VARCHAR(200) NOT NULL,
    parameter_code VARCHAR(50),
    unit VARCHAR(50),
    reference_range VARCHAR(200),
    critical_low VARCHAR(50),
    critical_high VARCHAR(50),
    display_order INTEGER,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),

    CONSTRAINT fk_test_type_parameters_test_type FOREIGN KEY (test_type_id) REFERENCES test_types(id) ON DELETE CASCADE
);

COMMENT ON TABLE test_type_parameters IS 'Individual parameters measured within each test type';
COMMENT ON COLUMN test_type_parameters.parameter_name IS 'Name of the parameter (e.g., Hemoglobin, WBC Count)';
COMMENT ON COLUMN test_type_parameters.unit IS 'Unit of measurement (e.g., g/dL, cells/µL)';
COMMENT ON COLUMN test_type_parameters.display_order IS 'Order in which parameters should be displayed in reports';

-- ----------------------------------------------------------------------------
-- Table: tests
-- Description: Individual test orders and results
-- ----------------------------------------------------------------------------
CREATE TABLE tests (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    test_code VARCHAR(50) NOT NULL,
    sample_id BIGINT NOT NULL,
    test_type_id BIGINT NOT NULL,
    ordered_by BIGINT,
    ordered_date TIMESTAMP NOT NULL,
    performed_by BIGINT,
    performed_date TIMESTAMP,
    verified_by BIGINT,
    verified_date TIMESTAMP,
    status VARCHAR(50) NOT NULL CHECK (status IN ('ORDERED', 'SPECIMEN_COLLECTED', 'IN_PROGRESS', 'COMPLETED', 'VERIFIED', 'REPORTED', 'CANCELLED', 'ON_HOLD')),
    result_value VARCHAR(500),
    result_unit VARCHAR(50),
    reference_range VARCHAR(200),
    result_interpretation VARCHAR(50) CHECK (result_interpretation IN ('NORMAL', 'ABNORMAL', 'CRITICAL', 'BORDERLINE', 'NOT_APPLICABLE')),
    methodology VARCHAR(500),
    instrument_used VARCHAR(200),
    reagent_lot_number VARCHAR(100),
    quality_control_passed BOOLEAN NOT NULL DEFAULT FALSE,
    comments TEXT,
    critical_flag BOOLEAN NOT NULL DEFAULT FALSE,
    abnormal_flag BOOLEAN NOT NULL DEFAULT FALSE,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),

    CONSTRAINT fk_tests_sample FOREIGN KEY (sample_id) REFERENCES samples(id),
    CONSTRAINT fk_tests_test_type FOREIGN KEY (test_type_id) REFERENCES test_types(id),
    CONSTRAINT fk_tests_ordered_by FOREIGN KEY (ordered_by) REFERENCES users(id),
    CONSTRAINT fk_tests_performed_by FOREIGN KEY (performed_by) REFERENCES users(id),
    CONSTRAINT fk_tests_verified_by FOREIGN KEY (verified_by) REFERENCES users(id)
);

COMMENT ON TABLE tests IS 'Individual test orders with results and quality control information';
COMMENT ON COLUMN tests.status IS 'Current status in the test lifecycle';
COMMENT ON COLUMN tests.result_interpretation IS 'Clinical interpretation of the result';
COMMENT ON COLUMN tests.quality_control_passed IS 'TRUE if QC checks passed before reporting';
COMMENT ON COLUMN tests.critical_flag IS 'TRUE if result is in critical range requiring immediate attention';
COMMENT ON COLUMN tests.abnormal_flag IS 'TRUE if result is outside normal reference range';

-- ----------------------------------------------------------------------------
-- Table: test_results
-- Description: Individual parameter results for multi-parameter tests
-- ----------------------------------------------------------------------------
CREATE TABLE test_results (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    test_id BIGINT NOT NULL,
    parameter_name VARCHAR(200) NOT NULL,
    parameter_code VARCHAR(50),
    result_value VARCHAR(500),
    unit VARCHAR(50),
    reference_range VARCHAR(200),
    is_abnormal BOOLEAN NOT NULL DEFAULT FALSE,
    is_critical BOOLEAN NOT NULL DEFAULT FALSE,
    comments TEXT,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),

    CONSTRAINT fk_test_results_test FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE
);

COMMENT ON TABLE test_results IS 'Individual parameter results for tests with multiple components';
COMMENT ON COLUMN test_results.is_abnormal IS 'TRUE if result is outside reference range';
COMMENT ON COLUMN test_results.is_critical IS 'TRUE if result requires immediate medical attention';

-- ----------------------------------------------------------------------------
-- Table: reports
-- Description: Generated test reports and their metadata
-- ----------------------------------------------------------------------------
CREATE TABLE reports (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    report_number VARCHAR(100) UNIQUE NOT NULL,
    test_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    report_title VARCHAR(500) NOT NULL,
    status VARCHAR(50) NOT NULL CHECK (status IN ('DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'REJECTED', 'FINALIZED', 'AMENDED')),
    generated_by BIGINT,
    generated_date TIMESTAMP,
    approved_by BIGINT,
    approved_date TIMESTAMP,
    file_path VARCHAR(500),
    file_name VARCHAR(255),
    file_size BIGINT,
    mime_type VARCHAR(100),
    email_sent BOOLEAN NOT NULL DEFAULT FALSE,
    email_sent_date TIMESTAMP,
    printed BOOLEAN NOT NULL DEFAULT FALSE,
    print_count INTEGER DEFAULT 0,
    comments TEXT,

    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),

    CONSTRAINT fk_reports_test FOREIGN KEY (test_id) REFERENCES tests(id),
    CONSTRAINT fk_reports_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_reports_generated_by FOREIGN KEY (generated_by) REFERENCES users(id),
    CONSTRAINT fk_reports_approved_by FOREIGN KEY (approved_by) REFERENCES users(id)
);

COMMENT ON TABLE reports IS 'Generated test reports with approval workflow and distribution tracking';
COMMENT ON COLUMN reports.report_number IS 'Unique report identifier for external reference';
COMMENT ON COLUMN reports.status IS 'Report workflow status';
COMMENT ON COLUMN reports.file_path IS 'File system path where report PDF is stored';
COMMENT ON COLUMN reports.email_sent IS 'TRUE if report has been emailed to patient';
COMMENT ON COLUMN reports.print_count IS 'Number of times the report has been printed';

-- ----------------------------------------------------------------------------
-- Table: audit_logs
-- Description: Comprehensive audit trail of all system activities
-- ----------------------------------------------------------------------------
CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    uuid VARCHAR(255) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::VARCHAR,
    user_id BIGINT,
    username VARCHAR(100),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT,
    entity_uuid VARCHAR(100),
    description TEXT,
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    old_value TEXT,
    new_value TEXT,
    success BOOLEAN NOT NULL DEFAULT TRUE,
    error_message TEXT,

    -- Audit fields (minimal for audit table)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),

    -- Soft delete fields
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(100),

    CONSTRAINT fk_audit_logs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

COMMENT ON TABLE audit_logs IS 'Comprehensive audit trail tracking all system activities and changes';
COMMENT ON COLUMN audit_logs.action IS 'Action performed (LOGIN, LOGOUT, CREATE, UPDATE, DELETE, VIEW, EXPORT, APPROVE, REJECT, SUBMIT)';
COMMENT ON COLUMN audit_logs.entity_type IS 'Type of entity affected (User, Patient, Sample, Test, etc.)';
COMMENT ON COLUMN audit_logs.old_value IS 'JSON representation of entity state before change';
COMMENT ON COLUMN audit_logs.new_value IS 'JSON representation of entity state after change';
COMMENT ON COLUMN audit_logs.success IS 'TRUE if action completed successfully';

-- ============================================================================
-- INDEXES
-- ============================================================================

-- Roles indexes
CREATE INDEX idx_role_name ON roles(name);
CREATE INDEX idx_role_uuid ON roles(uuid);
CREATE INDEX idx_role_deleted ON roles(deleted);

-- Users indexes
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_user_uuid ON users(uuid);
CREATE INDEX idx_user_employee_id ON users(employee_id);
CREATE INDEX idx_user_deleted ON users(deleted);
CREATE INDEX idx_user_active ON users(is_active);

-- Patients indexes
CREATE INDEX idx_patient_mrn ON patients(medical_record_number);
CREATE INDEX idx_patient_email ON patients(email);
CREATE INDEX idx_patient_phone ON patients(phone_number);
CREATE INDEX idx_patient_uuid ON patients(uuid);
CREATE INDEX idx_patient_deleted ON patients(deleted);
CREATE INDEX idx_patient_active ON patients(is_active);

-- Samples indexes
CREATE INDEX idx_sample_barcode ON samples(barcode_number);
CREATE INDEX idx_sample_status ON samples(status);
CREATE INDEX idx_sample_collection_date ON samples(collection_date);
CREATE INDEX idx_sample_uuid ON samples(uuid);
CREATE INDEX idx_sample_patient ON samples(patient_id);
CREATE INDEX idx_sample_deleted ON samples(deleted);
CREATE INDEX idx_sample_priority ON samples(priority);

-- Test Types indexes
CREATE INDEX idx_test_type_code ON test_types(test_code);
CREATE INDEX idx_test_type_name ON test_types(test_name);
CREATE INDEX idx_test_type_category ON test_types(category);
CREATE INDEX idx_test_type_deleted ON test_types(deleted);
CREATE INDEX idx_test_type_active ON test_types(is_active);

-- Test Type Parameters indexes
CREATE INDEX idx_test_type_param_test_type ON test_type_parameters(test_type_id);
CREATE INDEX idx_test_type_param_deleted ON test_type_parameters(deleted);

-- Tests indexes
CREATE INDEX idx_test_code ON tests(test_code);
CREATE INDEX idx_test_status ON tests(status);
CREATE INDEX idx_test_ordered_date ON tests(ordered_date);
CREATE INDEX idx_test_uuid ON tests(uuid);
CREATE INDEX idx_test_sample ON tests(sample_id);
CREATE INDEX idx_test_type ON tests(test_type_id);
CREATE INDEX idx_test_deleted ON tests(deleted);
CREATE INDEX idx_test_critical_flag ON tests(critical_flag);
CREATE INDEX idx_test_abnormal_flag ON tests(abnormal_flag);

-- Test Results indexes
CREATE INDEX idx_test_result_test ON test_results(test_id);
CREATE INDEX idx_test_result_parameter ON test_results(parameter_name);
CREATE INDEX idx_test_result_deleted ON test_results(deleted);
CREATE INDEX idx_test_result_abnormal ON test_results(is_abnormal);
CREATE INDEX idx_test_result_critical ON test_results(is_critical);

-- Reports indexes
CREATE INDEX idx_report_number ON reports(report_number);
CREATE INDEX idx_report_status ON reports(status);
CREATE INDEX idx_report_generated_date ON reports(generated_date);
CREATE INDEX idx_report_test ON reports(test_id);
CREATE INDEX idx_report_patient ON reports(patient_id);
CREATE INDEX idx_report_deleted ON reports(deleted);

-- Audit Logs indexes
CREATE INDEX idx_audit_entity_type ON audit_logs(entity_type);
CREATE INDEX idx_audit_action ON audit_logs(action);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_audit_user ON audit_logs(user_id);
CREATE INDEX idx_audit_entity_id ON audit_logs(entity_id);
CREATE INDEX idx_audit_deleted ON audit_logs(deleted);

-- Composite indexes for common queries
CREATE INDEX idx_samples_patient_status ON samples(patient_id, status) WHERE deleted = FALSE;
CREATE INDEX idx_tests_sample_status ON tests(sample_id, status) WHERE deleted = FALSE;
CREATE INDEX idx_tests_status_ordered_date ON tests(status, ordered_date) WHERE deleted = FALSE;
CREATE INDEX idx_reports_patient_status ON reports(patient_id, status) WHERE deleted = FALSE;
CREATE INDEX idx_audit_user_timestamp ON audit_logs(user_id, timestamp) WHERE deleted = FALSE;

-- ============================================================================
-- TRIGGERS
-- ============================================================================

-- Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply update trigger to all tables
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_roles_updated_at BEFORE UPDATE ON roles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_patients_updated_at BEFORE UPDATE ON patients
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_samples_updated_at BEFORE UPDATE ON samples
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_test_types_updated_at BEFORE UPDATE ON test_types
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_test_type_parameters_updated_at BEFORE UPDATE ON test_type_parameters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_tests_updated_at BEFORE UPDATE ON tests
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_test_results_updated_at BEFORE UPDATE ON test_results
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reports_updated_at BEFORE UPDATE ON reports
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_audit_logs_updated_at BEFORE UPDATE ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- DEFAULT DATA - ROLES
-- ============================================================================

INSERT INTO roles (name, description, uuid, created_at, deleted) VALUES
('ROLE_ADMIN', 'System Administrator - Full access to all system functions', uuid_generate_v4()::VARCHAR, CURRENT_TIMESTAMP, FALSE),
('ROLE_DOCTOR', 'Doctor - Can order tests, view results, approve reports', uuid_generate_v4()::VARCHAR, CURRENT_TIMESTAMP, FALSE),
('ROLE_LAB_TECHNICIAN', 'Lab Technician - Can process samples, perform tests, enter results', uuid_generate_v4()::VARCHAR, CURRENT_TIMESTAMP, FALSE),
('ROLE_RECEPTIONIST', 'Receptionist - Can register patients, collect samples, manage appointments', uuid_generate_v4()::VARCHAR, CURRENT_TIMESTAMP, FALSE);

-- ============================================================================
-- DEFAULT DATA - ADMIN USER
-- ============================================================================
-- Password: Admin@123 (BCrypt hashed with strength 10)
-- BCrypt hash generated for: Admin@123

INSERT INTO users (
    uuid,
    username,
    email,
    password,
    first_name,
    last_name,
    phone_number,
    employee_id,
    department,
    is_active,
    is_locked,
    failed_login_attempts,
    created_at,
    deleted
) VALUES (
    uuid_generate_v4()::VARCHAR,
    'admin',
    'admin@lims.com',
    '$2a$10$xQZ0n3YXbNTxKBVDFXLh2eYgJvKdWFbPVKzV7nQXqF1yYvJvKZnWi',
    'System',
    'Administrator',
    '+1-555-0100',
    'EMP001',
    'Administration',
    TRUE,
    FALSE,
    0,
    CURRENT_TIMESTAMP,
    FALSE
);

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';

-- ============================================================================
-- SAMPLE TEST TYPES (Optional - Comment out if not needed)
-- ============================================================================

-- Complete Blood Count (CBC)
INSERT INTO test_types (
    uuid,
    test_code,
    test_name,
    description,
    category,
    department,
    specimen_type,
    methodology,
    turnaround_time_hours,
    reference_range,
    cost,
    price,
    cpt_code,
    loinc_code,
    is_active,
    requires_approval,
    created_at,
    deleted
) VALUES (
    uuid_generate_v4()::VARCHAR,
    'CBC001',
    'Complete Blood Count',
    'Comprehensive blood test measuring red cells, white cells, and platelets',
    'Hematology',
    'Clinical Laboratory',
    'BLOOD',
    'Automated hematology analyzer',
    24,
    'Varies by parameter',
    15.00,
    45.00,
    '85025',
    '58410-2',
    TRUE,
    FALSE,
    CURRENT_TIMESTAMP,
    FALSE
);

-- Basic Metabolic Panel (BMP)
INSERT INTO test_types (
    uuid,
    test_code,
    test_name,
    description,
    category,
    department,
    specimen_type,
    methodology,
    turnaround_time_hours,
    reference_range,
    cost,
    price,
    cpt_code,
    loinc_code,
    is_active,
    requires_approval,
    created_at,
    deleted
) VALUES (
    uuid_generate_v4()::VARCHAR,
    'BMP001',
    'Basic Metabolic Panel',
    'Blood chemistry test measuring glucose, calcium, and electrolytes',
    'Chemistry',
    'Clinical Laboratory',
    'SERUM',
    'Automated chemistry analyzer',
    24,
    'Varies by parameter',
    20.00,
    60.00,
    '80048',
    '24323-8',
    TRUE,
    FALSE,
    CURRENT_TIMESTAMP,
    FALSE
);

-- ============================================================================
-- VIEWS (Optional - for reporting and analytics)
-- ============================================================================

-- View: Active users with role information
CREATE OR REPLACE VIEW v_active_users AS
SELECT
    u.id,
    u.uuid,
    u.username,
    u.email,
    u.first_name,
    u.last_name,
    u.employee_id,
    u.department,
    u.is_active,
    u.is_locked,
    STRING_AGG(r.name, ', ') AS roles,
    u.created_at,
    u.updated_at
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
WHERE u.deleted = FALSE AND u.is_active = TRUE
GROUP BY u.id, u.uuid, u.username, u.email, u.first_name, u.last_name,
         u.employee_id, u.department, u.is_active, u.is_locked, u.created_at, u.updated_at;

-- View: Patient summary with sample count
CREATE OR REPLACE VIEW v_patient_summary AS
SELECT
    p.id,
    p.uuid,
    p.medical_record_number,
    p.first_name,
    p.last_name,
    p.date_of_birth,
    p.gender,
    p.email,
    p.phone_number,
    p.is_active,
    COUNT(DISTINCT s.id) AS total_samples,
    MAX(s.collection_date) AS last_sample_date,
    p.created_at
FROM patients p
LEFT JOIN samples s ON p.id = s.patient_id AND s.deleted = FALSE
WHERE p.deleted = FALSE
GROUP BY p.id, p.uuid, p.medical_record_number, p.first_name, p.last_name,
         p.date_of_birth, p.gender, p.email, p.phone_number, p.is_active, p.created_at;

-- View: Test workflow status summary
CREATE OR REPLACE VIEW v_test_workflow_summary AS
SELECT
    t.id AS test_id,
    t.uuid AS test_uuid,
    t.test_code,
    tt.test_name,
    p.medical_record_number,
    p.first_name || ' ' || p.last_name AS patient_name,
    s.barcode_number AS sample_barcode,
    t.status,
    t.ordered_date,
    t.performed_date,
    t.verified_date,
    t.critical_flag,
    t.abnormal_flag,
    u1.username AS ordered_by_username,
    u2.username AS performed_by_username,
    u3.username AS verified_by_username
FROM tests t
INNER JOIN test_types tt ON t.test_type_id = tt.id
INNER JOIN samples s ON t.sample_id = s.id
INNER JOIN patients p ON s.patient_id = p.id
LEFT JOIN users u1 ON t.ordered_by = u1.id
LEFT JOIN users u2 ON t.performed_by = u2.id
LEFT JOIN users u3 ON t.verified_by = u3.id
WHERE t.deleted = FALSE;

-- ============================================================================
-- GRANTS (Update based on your security requirements)
-- ============================================================================

-- Grant appropriate permissions
-- Example for application user (create this user first)
-- CREATE USER lims_app WITH PASSWORD 'secure_password_here';
-- GRANT CONNECT ON DATABASE lims_db TO lims_app;
-- GRANT USAGE ON SCHEMA public TO lims_app;
-- GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO lims_app;
-- GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO lims_app;

-- ============================================================================
-- STATISTICS UPDATE
-- ============================================================================

-- Analyze tables for query optimization
ANALYZE roles;
ANALYZE users;
ANALYZE user_roles;
ANALYZE patients;
ANALYZE samples;
ANALYZE test_types;
ANALYZE test_type_parameters;
ANALYZE tests;
ANALYZE test_results;
ANALYZE reports;
ANALYZE audit_logs;

-- ============================================================================
-- END OF SCHEMA
-- ============================================================================

-- Verification queries
SELECT 'Schema created successfully!' AS status;
SELECT 'Total tables created: ' || COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE';
SELECT 'Total indexes created: ' || COUNT(*) AS index_count FROM pg_indexes WHERE schemaname = 'public';
SELECT 'Default roles created: ' || COUNT(*) AS role_count FROM roles WHERE deleted = FALSE;
SELECT 'Admin user created: ' || CASE WHEN EXISTS (SELECT 1 FROM users WHERE username = 'admin') THEN 'YES' ELSE 'NO' END AS admin_exists;
