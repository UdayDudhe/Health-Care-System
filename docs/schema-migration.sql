-- Recommended MySQL schema alignment migration for Health Care System
-- Review and back up your database before executing in production.

ALTER TABLE patient
  MODIFY COLUMN first_name VARCHAR(100) NOT NULL,
  MODIFY COLUMN last_name VARCHAR(100) NOT NULL,
  MODIFY COLUMN address VARCHAR(255) NOT NULL,
  MODIFY COLUMN email_id VARCHAR(255) NOT NULL,
  MODIFY COLUMN city VARCHAR(100) NOT NULL,
  MODIFY COLUMN state VARCHAR(100) NOT NULL,
  MODIFY COLUMN gender VARCHAR(20) NOT NULL,
  ADD UNIQUE INDEX uq_patient_login_id (patient_login_id),
  ADD UNIQUE INDEX uq_patient_email_id (email_id);

ALTER TABLE doctor
  MODIFY COLUMN first_name VARCHAR(100) NOT NULL,
  MODIFY COLUMN last_name VARCHAR(100) NOT NULL,
  MODIFY COLUMN address VARCHAR(255) NOT NULL,
  MODIFY COLUMN email VARCHAR(255) NOT NULL,
  MODIFY COLUMN specialization VARCHAR(255) NULL,
  MODIFY COLUMN education VARCHAR(255) NOT NULL,
  MODIFY COLUMN gender VARCHAR(20) NOT NULL,
  MODIFY COLUMN description VARCHAR(1000) NULL,
  ADD COLUMN IF NOT EXISTS experience INT NULL;

ALTER TABLE role_table
  MODIFY COLUMN rolename VARCHAR(30) NOT NULL;

ALTER TABLE appointment_time
  ADD UNIQUE INDEX uq_doc_slot_day (doc_id, slot_start, day);

-- Note: Existing plaintext passwords in login_table must be migrated to BCrypt hashes
-- before authenticating with the updated Spring Security login flow.
