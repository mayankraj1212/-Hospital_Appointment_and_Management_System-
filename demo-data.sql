-- ============================================================
--  HAMS · Demo Seed Data
--  Run AFTER all Spring Boot services have started at least once
--  (Spring JPA auto-creates the tables on first start-up)
--
--  Demo credentials
--  ─────────────────────────────────────────────
--  narmada@gmail.com   /  Admin@123   (ADMIN)
--  mayank@gmail.com    /  Doctor@123  (DOCTOR)
--  hemant@gmail.com    /  Patient@123 (PATIENT)
-- ============================================================

-- ── 1. Auth users ──────────────────────────────────────────
USE hams_auth;

INSERT INTO Users (Email, PasswordHash, Role, PhoneNumber, IsActive, CreatedAt, UpdatedAt) VALUES
  ('narmada@gmail.com',
   '$2b$10$Yxuz3ikEYDPkY1dJugb9qOvga05PEe4Sa7M7zhy5kMRpCwXstT9Tq',
   'ADMIN', '9900000001', 1, NOW(), NOW()),

  ('mayank@gmail.com',
   '$2b$10$lSq04byFEgvzssuI5cF6Wek/0ire.ADp7CIiWZfWldRXpN7qajc5m',
   'DOCTOR', '9900000002', 1, NOW(), NOW()),

  ('hemant@gmail.com',
   '$2b$10$hqXxosXVShekGcMvLiRSYuCwbeLy90se0XGjL1tGXTwA/EFbf4mC2',
   'PATIENT', '9900000003', 1, NOW(), NOW());

-- ── 2. Specialisations ─────────────────────────────────────
USE hams_profile;

INSERT INTO specialisations (name, description) VALUES
  ('Cardiology',       'Heart and cardiovascular system'),
  ('Dermatology',      'Skin, hair and nails'),
  ('Neurology',        'Brain and nervous system'),
  ('Orthopaedics',     'Bones, joints and muscles'),
  ('General Medicine', 'General health and common illnesses');

-- ── 3. Doctor profile ──────────────────────────────────────
-- user_id = 2  →  mayank@gmail.com
INSERT INTO doctor_profiles (
  user_id, specialisation_id, qualification_level,
  first_name, last_name, name, department_name,
  generated_password, experience, phone_number, email,
  visit_days_per_week, consultation_start_time, consultation_end_time,
  is_employed, created_at
) VALUES (
  2, 1, 'MD - Cardiology',
  'Mayank', 'Sharma', 'Mayank Sharma', 'Cardiology',
  'Doctor@123', 8, '9900000002', 'mayank@gmail.com',
  5, '09:00', '17:00', 1, NOW()
);

-- ── 4. Patient profile ─────────────────────────────────────
-- user_id = 3  →  hemant@gmail.com
INSERT INTO patient_profiles (
  user_id, name, blood_group, age, date_of_birth,
  contact_details, created_at
) VALUES (
  3, 'Hemant', 'B+', 22, '2002-03-15',
  '9900000003', NOW()
);
