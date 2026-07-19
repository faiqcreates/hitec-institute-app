-- HITEC Institute App Database Schema
-- Run: psql -U youruser -d institute_app -f schema.sql

CREATE TYPE user_role AS ENUM ('student', 'teacher', 'admin');

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role user_role NOT NULL,
    reg_number VARCHAR(50) UNIQUE,        -- student registration no. / employee ID
    department VARCHAR(100),
    profile_photo_url TEXT,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE classes (
    id SERIAL PRIMARY KEY,
    class_name VARCHAR(100) NOT NULL,      -- e.g. "BSCE-5A"
    department VARCHAR(100),
    teacher_id INTEGER REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE student_class_enrollment (
    id SERIAL PRIMARY KEY,
    student_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    class_id INTEGER REFERENCES classes(id) ON DELETE CASCADE,
    UNIQUE(student_id, class_id)
);

CREATE TABLE timetable (
    id SERIAL PRIMARY KEY,
    class_id INTEGER REFERENCES classes(id) ON DELETE CASCADE,
    subject VARCHAR(100) NOT NULL,
    day_of_week VARCHAR(10) NOT NULL,      -- Monday..Saturday
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room VARCHAR(50)
);

CREATE TABLE attendance (
    id SERIAL PRIMARY KEY,
    student_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    class_id INTEGER REFERENCES classes(id) ON DELETE CASCADE,
    date DATE NOT NULL,
    status VARCHAR(10) NOT NULL CHECK (status IN ('present', 'absent', 'leave')),
    marked_by INTEGER REFERENCES users(id),
    UNIQUE(student_id, class_id, date)
);

CREATE TABLE announcements (
    id SERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    body TEXT NOT NULL,
    posted_by INTEGER REFERENCES users(id),
    target_role user_role,                 -- NULL = everyone
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE assignments (
    id SERIAL PRIMARY KEY,
    class_id INTEGER REFERENCES classes(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    due_date TIMESTAMP NOT NULL,
    created_by INTEGER REFERENCES users(id)
);

CREATE TABLE assignment_submissions (
    id SERIAL PRIMARY KEY,
    assignment_id INTEGER REFERENCES assignments(id) ON DELETE CASCADE,
    student_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    file_url TEXT,
    submitted_at TIMESTAMP DEFAULT NOW(),
    grade VARCHAR(10),
    UNIQUE(assignment_id, student_id)
);

-- Indexes for common lookups
CREATE INDEX idx_attendance_student ON attendance(student_id, date);
CREATE INDEX idx_timetable_class ON timetable(class_id);
CREATE INDEX idx_announcements_created ON announcements(created_at DESC);
