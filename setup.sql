-- ============================================================
-- SPICAS — Student Performance Intelligence & Career Analytics
-- MySQL Database Schema + Demo Data
-- ============================================================

DROP DATABASE IF EXISTS spicas_db;
CREATE DATABASE spicas_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE spicas_db;

-- ── DEPARTMENTS ─────────────────────────────────────────────
CREATE TABLE departments (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    code        VARCHAR(20)  NOT NULL UNIQUE,
    hod_name    VARCHAR(100),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ── CLASSES ─────────────────────────────────────────────────
CREATE TABLE classes (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(50)  NOT NULL,
    department_id INT NOT NULL,
    year          INT NOT NULL,
    section       CHAR(1) NOT NULL,
    batch         VARCHAR(20),
    FOREIGN KEY (department_id) REFERENCES departments(id)
);

-- ── USERS (auth) ─────────────────────────────────────────────
CREATE TABLE users (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    email          VARCHAR(120) NOT NULL UNIQUE,
    password_hash  VARCHAR(256) NOT NULL,
    role           ENUM('ADMIN','ADVISOR','STAFF','STUDENT') NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    is_active      BOOLEAN DEFAULT TRUE,
    last_login     TIMESTAMP NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ── SESSIONS ────────────────────────────────────────────────
CREATE TABLE sessions (
    token       VARCHAR(64)  PRIMARY KEY,
    user_id     INT NOT NULL,
    expires_at  TIMESTAMP NOT NULL,
    ip_address  VARCHAR(45),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ── STUDENTS ────────────────────────────────────────────────
CREATE TABLE students (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    reg_number     VARCHAR(20)  NOT NULL UNIQUE,
    user_id        INT UNIQUE,
    class_id       INT NOT NULL,
    first_name     VARCHAR(50)  NOT NULL,
    last_name      VARCHAR(50)  NOT NULL,
    email          VARCHAR(120) NOT NULL,
    phone          VARCHAR(15),
    date_of_birth  DATE,
    gender         ENUM('Male','Female','Other'),
    current_sem    INT DEFAULT 1,
    cgpa           DECIMAL(4,2) DEFAULT 0.00,
    sgpa           DECIMAL(4,2) DEFAULT 0.00,
    total_credits  INT DEFAULT 0,
    backlogs       INT DEFAULT 0,
    status         ENUM('Active','Inactive','Alumni','Dropped') DEFAULT 'Active',
    join_date      DATE,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (class_id) REFERENCES classes(id),
    FOREIGN KEY (user_id)  REFERENCES users(id)
);

-- ── SUBJECTS ────────────────────────────────────────────────
CREATE TABLE subjects (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    code          VARCHAR(20)  NOT NULL UNIQUE,
    name          VARCHAR(100) NOT NULL,
    credits       INT DEFAULT 3,
    department_id INT,
    semester      INT,
    type          ENUM('Theory','Lab','Project','Elective') DEFAULT 'Theory',
    FOREIGN KEY (department_id) REFERENCES departments(id)
);

-- ── ACADEMIC RECORDS (per semester) ─────────────────────────
CREATE TABLE academic_records (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    semester        INT NOT NULL,
    academic_year   VARCHAR(20),
    sgpa            DECIMAL(4,2),
    cgpa            DECIMAL(4,2),
    credits_earned  INT DEFAULT 0,
    backlogs        INT DEFAULT 0,
    rank_in_class   INT,
    recorded_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    UNIQUE KEY unique_student_sem (student_id, semester)
);

-- ── SUBJECT GRADES ───────────────────────────────────────────
CREATE TABLE subject_grades (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    student_id         INT NOT NULL,
    subject_id         INT NOT NULL,
    academic_record_id INT,
    semester           INT NOT NULL,
    internal_marks     DECIMAL(5,2),
    external_marks     DECIMAL(5,2),
    total_marks        DECIMAL(5,2),
    grade              CHAR(3),
    grade_point        DECIMAL(3,1),
    result             ENUM('Pass','Fail','Absent','Withheld') DEFAULT 'Pass',
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id),
    FOREIGN KEY (academic_record_id) REFERENCES academic_records(id)
);

-- ── ATTENDANCE ───────────────────────────────────────────────
CREATE TABLE attendance (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    student_id        INT NOT NULL,
    subject_id        INT NOT NULL,
    semester          INT NOT NULL,
    academic_year     VARCHAR(20),
    classes_held      INT DEFAULT 0,
    classes_attended  INT DEFAULT 0,
    percentage        DECIMAL(5,2),
    status            ENUM('Good','Warning','Critical') DEFAULT 'Good',
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

-- ── COURSES ─────────────────────────────────────────────────
CREATE TABLE courses (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(200) NOT NULL,
    provider  VARCHAR(100),
    type      ENUM('NPTEL','Coursera','Udemy','Certification','Workshop','Core','Elective','Skill') DEFAULT 'NPTEL',
    duration  VARCHAR(50)
);

CREATE TABLE course_enrollments (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    student_id        INT NOT NULL,
    course_id         INT NOT NULL,
    enrolled_date     DATE,
    completion_pct    DECIMAL(5,2) DEFAULT 0,
    score             DECIMAL(5,2),
    status            ENUM('Enrolled','In Progress','Completed','Dropped') DEFAULT 'Enrolled',
    certificate_url   TEXT,
    completed_date    DATE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id)  REFERENCES courses(id)
);

-- ── CODING PROFILES ──────────────────────────────────────────
CREATE TABLE coding_profiles (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    platform        ENUM('LeetCode','HackerRank','CodeChef','Codeforces','GitHub') NOT NULL,
    username        VARCHAR(100),
    profile_url     TEXT,
    rating          DECIMAL(8,2) DEFAULT 0,
    max_rating      DECIMAL(8,2) DEFAULT 0,
    problems_solved INT DEFAULT 0,
    easy_solved     INT DEFAULT 0,
    medium_solved   INT DEFAULT 0,
    hard_solved     INT DEFAULT 0,
    global_rank     INT,
    stars           INT DEFAULT 0,
    badges          INT DEFAULT 0,
    contests_attended INT DEFAULT 0,
    last_synced     TIMESTAMP NULL,
    is_active       BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    UNIQUE KEY unique_student_platform (student_id, platform)
);

-- ── CODING SNAPSHOTS (weekly history) ───────────────────────
CREATE TABLE coding_snapshots (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    profile_id      INT NOT NULL,
    snapshot_date   DATE NOT NULL,
    problems_solved INT DEFAULT 0,
    easy_solved     INT DEFAULT 0,
    medium_solved   INT DEFAULT 0,
    hard_solved     INT DEFAULT 0,
    rating          DECIMAL(8,2) DEFAULT 0,
    global_rank     INT,
    contests_attended INT DEFAULT 0,
    FOREIGN KEY (profile_id) REFERENCES coding_profiles(id) ON DELETE CASCADE,
    UNIQUE KEY unique_profile_date (profile_id, snapshot_date)
);

-- ── CONTEST RECORDS ──────────────────────────────────────────
CREATE TABLE contest_records (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    profile_id      INT NOT NULL,
    contest_name    VARCHAR(200),
    platform        VARCHAR(50),
    contest_date    DATE,
    rank            INT,
    rating_change   DECIMAL(8,2),
    problems_solved INT DEFAULT 0,
    FOREIGN KEY (profile_id) REFERENCES coding_profiles(id) ON DELETE CASCADE
);

-- ── ACTIVITIES ───────────────────────────────────────────────
CREATE TABLE activities (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    type            ENUM('Hackathon','Event','Workshop','Certification','Competition','Internship','Paper','Technical','Other') NOT NULL,
    name            VARCHAR(200) NOT NULL,
    organization    VARCHAR(200),
    activity_date   DATE,
    role            VARCHAR(100),
    result          ENUM('Winner','Runner Up','Participant','Completed','Ongoing','Failed') DEFAULT 'Participant',
    description     TEXT,
    certificate_url TEXT,
    points          INT DEFAULT 0,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- ── HACKATHONS ───────────────────────────────────────────────
CREATE TABLE hackathons (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    name            VARCHAR(200) NOT NULL,
    organization    VARCHAR(200),
    hackathon_date  DATE,
    team_name       VARCHAR(100),
    team_size       INT DEFAULT 1,
    role            VARCHAR(100),
    round_reached   VARCHAR(50),
    result          ENUM('Winner','Runner Up','Top 10','Finalist','Participant') DEFAULT 'Participant',
    project_name    VARCHAR(200),
    project_desc    TEXT,
    prize           VARCHAR(200),
    certificate_url TEXT,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- ── PROJECTS ─────────────────────────────────────────────────
CREATE TABLE projects (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    name            VARCHAR(200) NOT NULL,
    description     TEXT,
    technologies    TEXT,
    role            VARCHAR(100),
    team_size       INT DEFAULT 1,
    start_date      DATE,
    end_date        DATE,
    github_url      TEXT,
    demo_url        TEXT,
    status          ENUM('Ongoing','Completed','Paused') DEFAULT 'Ongoing',
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- ── ACHIEVEMENTS ─────────────────────────────────────────────
CREATE TABLE achievements (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT NOT NULL,
    title           VARCHAR(200) NOT NULL,
    type            ENUM('Academic','Coding','Hackathon','Contest','Certification','Project','Other') NOT NULL,
    achieved_date   DATE,
    description     TEXT,
    issuer          VARCHAR(200),
    points          INT DEFAULT 10,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- ── PERFORMANCE SCORES ────────────────────────────────────────
CREATE TABLE performance_scores (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    student_id        INT NOT NULL UNIQUE,
    academic_score    DECIMAL(5,2) DEFAULT 0,
    coding_score      DECIMAL(5,2) DEFAULT 0,
    attendance_score  DECIMAL(5,2) DEFAULT 0,
    activity_score    DECIMAL(5,2) DEFAULT 0,
    course_score      DECIMAL(5,2) DEFAULT 0,
    overall_score     DECIMAL(5,2) DEFAULT 0,
    risk_level        ENUM('High Performer','Average','At Risk') DEFAULT 'Average',
    trend             ENUM('Improving','Stable','Declining') DEFAULT 'Stable',
    calculated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- ── PERFORMANCE SNAPSHOTS (monthly) ─────────────────────────
CREATE TABLE performance_snapshots (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    student_id        INT NOT NULL,
    snapshot_date     DATE NOT NULL,
    cgpa              DECIMAL(4,2),
    sgpa              DECIMAL(4,2),
    total_solved      INT DEFAULT 0,
    contest_rating    DECIMAL(8,2) DEFAULT 0,
    attendance_pct    DECIMAL(5,2) DEFAULT 0,
    performance_score DECIMAL(5,2) DEFAULT 0,
    class_rank        INT,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- ── RANKINGS ─────────────────────────────────────────────────
CREATE TABLE rankings (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    student_id        INT NOT NULL,
    class_id          INT NOT NULL,
    rank_in_class     INT,
    prev_rank         INT,
    rank_change       INT DEFAULT 0,
    dept_rank         INT,
    performance_score DECIMAL(5,2),
    semester          INT,
    calculated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (class_id)   REFERENCES classes(id)
);

-- ── AUDIT LOGS ───────────────────────────────────────────────
CREATE TABLE audit_logs (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT,
    username    VARCHAR(50),
    role        VARCHAR(20),
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id   VARCHAR(50),
    details     TEXT,
    ip_address  VARCHAR(45),
    status      ENUM('Success','Failed') DEFAULT 'Success',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- ── SYNC LOGS ────────────────────────────────────────────────
CREATE TABLE sync_logs (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    platform            VARCHAR(50),
    started_at          TIMESTAMP,
    completed_at        TIMESTAMP NULL,
    status              ENUM('Running','Completed','Failed') DEFAULT 'Running',
    students_processed  INT DEFAULT 0,
    success_count       INT DEFAULT 0,
    fail_count          INT DEFAULT 0,
    message             TEXT
);

-- ── NOTIFICATIONS ────────────────────────────────────────────
CREATE TABLE notifications (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT,
    title       VARCHAR(200) NOT NULL,
    message     TEXT,
    type        ENUM('Info','Warning','Success','Error') DEFAULT 'Info',
    is_read     BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ════════════════════════════════════════════════════════════
-- DEMO DATA
-- ════════════════════════════════════════════════════════════

-- Departments
INSERT INTO departments (name, code, hod_name) VALUES
('Computer Science & Engineering', 'CSE', 'Dr. Ramesh Kumar'),
('Information Technology',        'IT',  'Dr. Priya Subramaniam');

-- Classes
INSERT INTO classes (name, department_id, year, section, batch) VALUES
('CSE - A', 1, 2, 'A', '2023-2027'),
('CSE - B', 1, 2, 'B', '2023-2027'),
('IT  - A', 2, 2, 'A', '2023-2027'),
('IT  - B', 2, 2, 'B', '2023-2027');

-- Users (password = "Password@123" hashed with SHA-256+salt placeholder; real hash set by app)
-- We store a known bcrypt hash for "Admin@2024" for admin, "Advisor@2024" etc.
-- App will accept: admin/Admin@2024, advisor/Advisor@2024, staff/Staff@2024, student/Student@2024
-- Stored as SHA-256 of (salt + password) — app does this on startup seed
INSERT INTO users (username, email, password_hash, role, full_name) VALUES
('admin',    'admin@spicas.edu',    'SEED_ADMIN',   'ADMIN',   'System Administrator'),
('advisor1', 'advisor@spicas.edu',  'SEED_ADVISOR', 'ADVISOR', 'Dr. Kavitha Rajan'),
('staff1',   'staff@spicas.edu',    'SEED_STAFF',   'STAFF',   'Mr. Senthil Kumar'),
('stu001',   'cs001@spicas.edu',    'SEED_STU',     'STUDENT', 'Aarav Sharma');

-- Subjects
INSERT INTO subjects (code, name, credits, department_id, semester, type) VALUES
('MA101','Engineering Mathematics I',     4, NULL, 1, 'Theory'),
('PH101','Engineering Physics',           4, NULL, 1, 'Theory'),
('CS101','Problem Solving & Python',      4, 1,    1, 'Theory'),
('CS102','Digital Logic Design',          3, 1,    1, 'Theory'),
('CS103','Programming Lab',               2, 1,    1, 'Lab'),
('MA201','Engineering Mathematics II',    4, NULL, 2, 'Theory'),
('CS201','Data Structures & Algorithms',  4, 1,    2, 'Theory'),
('CS202','Computer Organization',         3, 1,    2, 'Theory'),
('CS203','OOP with Java',                 4, 1,    2, 'Theory'),
('CS204','Data Structures Lab',           2, 1,    2, 'Lab'),
('CS301','Operating Systems',             4, 1,    3, 'Theory'),
('CS302','Database Management Systems',   4, 1,    3, 'Theory'),
('CS303','Computer Networks',             4, 1,    3, 'Theory'),
('CS304','Software Engineering',          3, 1,    3, 'Theory'),
('CS305','DBMS Lab',                      2, 1,    3, 'Lab'),
('CS401','Design & Analysis of Algorithms',4,1,    4, 'Theory'),
('CS402','Compiler Design',               4, 1,    4, 'Theory'),
('CS403','Artificial Intelligence',       4, 1,    4, 'Theory'),
('CS404','Web Technologies',              3, 1,    4, 'Theory'),
('CS405','Full Stack Lab',                2, 1,    4, 'Lab');

-- Courses
INSERT INTO courses (name, provider, type, duration) VALUES
('Data Structures using Python',        'NPTEL',    'NPTEL',       '12 weeks'),
('Machine Learning Specialization',     'Coursera',  'Coursera',    '3 months'),
('Full Stack Web Development',          'Udemy',     'Udemy',       '40 hours'),
('Deep Learning with TensorFlow',       'Coursera',  'Coursera',    '2 months'),
('Cloud Computing Fundamentals',        'NPTEL',    'NPTEL',       '8 weeks'),
('Cybersecurity Essentials',            'Cisco',     'Certification','6 weeks'),
('AWS Cloud Practitioner',              'AWS',       'Certification','10 hours'),
('React.js for Beginners',              'Udemy',     'Udemy',       '20 hours'),
('Data Science with R',                 'NPTEL',    'NPTEL',       '8 weeks'),
('Competitive Programming',             'Udemy',     'Skill',       '30 hours');

-- ── STUDENTS (30 students with varied profiles) ───────────────
INSERT INTO students (reg_number, class_id, first_name, last_name, email, phone, gender, current_sem, cgpa, sgpa, total_credits, backlogs, status, join_date) VALUES
-- CSE-A: High Performers
('CS23A001', 1, 'Aarav',     'Sharma',    'cs23a001@spicas.edu', '9876543201', 'Male',   4, 9.21, 9.35, 90, 0, 'Active', '2023-07-15'),
('CS23A002', 1, 'Priya',     'Venkatesh', 'cs23a002@spicas.edu', '9876543202', 'Female', 4, 8.94, 9.12, 90, 0, 'Active', '2023-07-15'),
('CS23A003', 1, 'Karthik',   'Rajan',     'cs23a003@spicas.edu', '9876543203', 'Male',   4, 8.72, 8.88, 90, 0, 'Active', '2023-07-15'),
-- CSE-A: Average Performers
('CS23A004', 1, 'Divya',     'Krishnan',  'cs23a004@spicas.edu', '9876543204', 'Female', 4, 7.84, 8.02, 86, 0, 'Active', '2023-07-15'),
('CS23A005', 1, 'Rohit',     'Mehta',     'cs23a005@spicas.edu', '9876543205', 'Male',   4, 7.56, 7.68, 84, 0, 'Active', '2023-07-15'),
('CS23A006', 1, 'Sneha',     'Pillai',    'cs23a006@spicas.edu', '9876543206', 'Female', 4, 7.30, 7.45, 82, 0, 'Active', '2023-07-15'),
('CS23A007', 1, 'Arjun',     'Nair',      'cs23a007@spicas.edu', '9876543207', 'Male',   4, 7.10, 7.28, 80, 1, 'Active', '2023-07-15'),
('CS23A008', 1, 'Anjali',    'Suresh',    'cs23a008@spicas.edu', '9876543208', 'Female', 4, 6.85, 7.10, 78, 1, 'Active', '2023-07-15'),
-- CSE-A: Improving
('CS23A009', 1, 'Vishnu',    'Kumar',     'cs23a009@spicas.edu', '9876543209', 'Male',   4, 7.62, 8.45, 86, 0, 'Active', '2023-07-15'),
('CS23A010', 1, 'Meera',     'Balasubramanian','cs23a010@spicas.edu','9876543210','Female',4,7.45,8.30,84, 0, 'Active', '2023-07-15'),
-- CSE-A: At Risk
('CS23A011', 1, 'Rahul',     'Desai',     'cs23a011@spicas.edu', '9876543211', 'Male',   4, 5.90, 5.45, 70, 3, 'Active', '2023-07-15'),
('CS23A012', 1, 'Pooja',     'Shah',      'cs23a012@spicas.edu', '9876543212', 'Female', 4, 6.10, 5.88, 72, 2, 'Active', '2023-07-15'),
-- CSE-B: High Performers
('CS23B001', 2, 'Aditya',    'Rajendran', 'cs23b001@spicas.edu', '9876543221', 'Male',   4, 9.10, 9.28, 90, 0, 'Active', '2023-07-15'),
('CS23B002', 2, 'Kavitha',   'Murugan',   'cs23b002@spicas.edu', '9876543222', 'Female', 4, 8.85, 9.00, 90, 0, 'Active', '2023-07-15'),
('CS23B003', 2, 'Sanjay',    'Patel',     'cs23b003@spicas.edu', '9876543223', 'Male',   4, 8.60, 8.75, 88, 0, 'Active', '2023-07-15'),
-- CSE-B: Average
('CS23B004', 2, 'Lakshmi',   'Iyer',      'cs23b004@spicas.edu', '9876543224', 'Female', 4, 7.70, 7.85, 84, 0, 'Active', '2023-07-15'),
('CS23B005', 2, 'Nikhil',    'Chandran',  'cs23b005@spicas.edu', '9876543225', 'Male',   4, 7.40, 7.55, 82, 1, 'Active', '2023-07-15'),
('CS23B006', 2, 'Swati',     'Menon',     'cs23b006@spicas.edu', '9876543226', 'Female', 4, 7.20, 7.38, 80, 1, 'Active', '2023-07-15'),
-- CSE-B: Improving
('CS23B007', 2, 'Deepak',    'Varma',     'cs23b007@spicas.edu', '9876543227', 'Male',   4, 7.55, 8.20, 84, 0, 'Active', '2023-07-15'),
-- CSE-B: Declining / At Risk
('CS23B008', 2, 'Harish',    'Babu',      'cs23b008@spicas.edu', '9876543228', 'Male',   4, 6.20, 5.90, 74, 2, 'Active', '2023-07-15'),
-- IT-A: High Performers
('IT23A001', 3, 'Nithya',    'Selvan',    'it23a001@spicas.edu', '9876543231', 'Female', 4, 9.05, 9.18, 88, 0, 'Active', '2023-07-15'),
('IT23A002', 3, 'Praveen',   'Balaji',    'it23a002@spicas.edu', '9876543232', 'Male',   4, 8.75, 8.90, 88, 0, 'Active', '2023-07-15'),
-- IT-A: Average
('IT23A003', 3, 'Ranjani',   'Gopal',     'it23a003@spicas.edu', '9876543233', 'Female', 4, 7.60, 7.75, 82, 0, 'Active', '2023-07-15'),
('IT23A004', 3, 'Suresh',    'Anandan',   'it23a004@spicas.edu', '9876543234', 'Male',   4, 7.30, 7.48, 80, 1, 'Active', '2023-07-15'),
('IT23A005', 3, 'Geetha',    'Ramanan',   'it23a005@spicas.edu', '9876543235', 'Female', 4, 6.90, 7.05, 76, 1, 'Active', '2023-07-15'),
-- IT-A: Improving
('IT23A006', 3, 'Bala',      'Saktheeswar','it23a006@spicas.edu','9876543236', 'Male',   4, 7.80, 8.55, 86, 0, 'Active', '2023-07-15'),
-- IT-B: High Performers
('IT23B001', 4, 'Charanya',  'Vignesh',   'it23b001@spicas.edu', '9876543241', 'Female', 4, 8.92, 9.08, 88, 0, 'Active', '2023-07-15'),
-- IT-B: Average
('IT23B002', 4, 'Manikandan','Subramani', 'it23b002@spicas.edu', '9876543242', 'Male',   4, 7.50, 7.62, 82, 0, 'Active', '2023-07-15'),
('IT23B003', 4, 'Sangeetha', 'Ravi',      'it23b003@spicas.edu', '9876543243', 'Female', 4, 7.15, 7.30, 78, 1, 'Active', '2023-07-15'),
-- IT-B: At Risk
('IT23B004', 4, 'Vijay',     'Mohan',     'it23b004@spicas.edu', '9876543244', 'Male',   4, 5.75, 5.40, 68, 4, 'Active', '2023-07-15');

-- ── ACADEMIC RECORDS (Semesters 1–4 for selected students) ───
INSERT INTO academic_records (student_id, semester, academic_year, sgpa, cgpa, credits_earned, backlogs, rank_in_class) VALUES
-- Aarav Sharma (id=1): Improving trajectory
(1, 1, '2023-24', 8.80, 8.80, 22, 0, 4),
(1, 2, '2023-24', 9.10, 8.95, 23, 0, 2),
(1, 3, '2024-25', 9.30, 9.07, 23, 0, 1),
(1, 4, '2024-25', 9.35, 9.21, 22, 0, 1),
-- Priya Venkatesh (id=2)
(2, 1, '2023-24', 8.60, 8.60, 22, 0, 5),
(2, 2, '2023-24', 8.90, 8.75, 23, 0, 3),
(2, 3, '2024-25', 9.05, 8.85, 23, 0, 2),
(2, 4, '2024-25', 9.12, 8.94, 22, 0, 2),
-- Karthik Rajan (id=3)
(3, 1, '2023-24', 8.40, 8.40, 22, 0, 6),
(3, 2, '2023-24', 8.70, 8.55, 23, 0, 4),
(3, 3, '2024-25', 8.88, 8.66, 23, 0, 3),
(3, 4, '2024-25', 8.88, 8.72, 22, 0, 3),
-- Rahul Desai (id=11) - Declining
(11, 1, '2023-24', 7.20, 7.20, 20, 0, 10),
(11, 2, '2023-24', 6.80, 7.00, 22, 1, 11),
(11, 3, '2024-25', 5.90, 6.63, 20, 2, 12),
(11, 4, '2024-25', 5.45, 5.90, 18, 3, 12),
-- Bala Saktheeswar (id=26) - Improving
(26, 1, '2023-24', 6.80, 6.80, 22, 0, 8),
(26, 2, '2023-24', 7.40, 7.10, 23, 0, 6),
(26, 3, '2024-25', 8.10, 7.43, 23, 0, 4),
(26, 4, '2024-25', 8.55, 7.80, 22, 0, 3);

-- ── CODING PROFILES ──────────────────────────────────────────
INSERT INTO coding_profiles (student_id, platform, username, profile_url, rating, max_rating, problems_solved, easy_solved, medium_solved, hard_solved, global_rank, contests_attended, last_synced) VALUES
-- Aarav Sharma - High Performer
(1,'LeetCode',   'aarav_codes',  'https://leetcode.com/u/aarav_codes',   1842, 1920, 312, 110, 168, 34, 28500, 24, NOW()),
(1,'CodeChef',   'aarav_cc',     'https://codechef.com/users/aarav_cc',   1856, 1890,  89,   0,   0,  0,  1200, 18, NOW()),
(1,'Codeforces', 'aarav_cf',     'https://codeforces.com/profile/aarav_cf',1780,1820, 145,   0,   0,  0,  8400, 20, NOW()),
-- Priya Venkatesh
(2,'LeetCode',   'priya_v_lc',   'https://leetcode.com/u/priya_v_lc',    1765, 1810, 278, 102, 148, 28, 35200, 21, NOW()),
(2,'HackerRank', 'priya_hr',     'https://hackerrank.com/priya_hr',        0,    0,  120,   0,   0,  0,     0,  0, NOW()),
-- Karthik Rajan
(3,'LeetCode',   'karthik_r',    'https://leetcode.com/u/karthik_r',     1698, 1740, 245,  98, 128, 19, 42100, 19, NOW()),
(3,'CodeChef',   'karthik_chef', 'https://codechef.com/users/karthik_chef',1712,1750,  72,   0,   0,  0,  2400, 15, NOW()),
-- Divya Krishnan
(4,'LeetCode',   'divya_k',      'https://leetcode.com/u/divya_k',       1542, 1580, 187,  89,  82, 16, 68400, 15, NOW()),
-- Rohit Mehta
(5,'LeetCode',   'rohit_m_lc',   'https://leetcode.com/u/rohit_m_lc',    1480, 1520, 165,  82,  72, 11, 78200, 12, NOW()),
(5,'Codeforces', 'rohit_cf',     'https://codeforces.com/profile/rohit_cf',1350,1400, 98,   0,   0,  0, 28000, 10, NOW()),
-- Sneha Pillai
(6,'LeetCode',   'sneha_p',      'https://leetcode.com/u/sneha_p',       1420, 1460, 148,  75,  63, 10, 88000, 10, NOW()),
-- Arjun Nair
(7,'LeetCode',   'arjun_n_lc',   'https://leetcode.com/u/arjun_n_lc',    1380, 1420, 132,  72,  52,  8, 96000,  8, NOW()),
-- Anjali Suresh
(8,'LeetCode',   'anjali_s_lc',  'https://leetcode.com/u/anjali_s_lc',   1310, 1350, 118,  68,  42,  8,104000,  7, NOW()),
-- Vishnu Kumar - Improving
(9,'LeetCode',   'vishnu_k',     'https://leetcode.com/u/vishnu_k',      1620, 1680, 210,  90, 102, 18, 55000, 16, NOW()),
-- Meera Balasubramanian - Improving
(10,'LeetCode',  'meera_b',      'https://leetcode.com/u/meera_b',       1595, 1640, 195,  88,  92, 15, 60000, 14, NOW()),
-- Rahul Desai - At Risk (low activity)
(11,'LeetCode',  'rahul_d_lc',   'https://leetcode.com/u/rahul_d_lc',    1102, 1250,  48,  38,   9,  1,188000,  3, NOW()),
-- Pooja Shah
(12,'LeetCode',  'pooja_s_lc',   'https://leetcode.com/u/pooja_s_lc',    1180, 1280,  62,  45,  15,  2,165000,  4, NOW()),
-- Aditya Rajendran (CSE-B top)
(13,'LeetCode',  'aditya_r',     'https://leetcode.com/u/aditya_r',      1812, 1870, 298, 105, 158, 35, 32000, 22, NOW()),
(13,'Codeforces','aditya_cf',    'https://codeforces.com/profile/aditya_cf',1820,1860,162,0,0,0,6200,22, NOW()),
-- Kavitha Murugan
(14,'LeetCode',  'kavitha_m',    'https://leetcode.com/u/kavitha_m',     1748, 1790, 262,  98, 140, 24, 40000, 20, NOW()),
-- Sanjay Patel
(15,'LeetCode',  'sanjay_p',     'https://leetcode.com/u/sanjay_p',      1680, 1720, 228,  92, 118, 18, 48000, 17, NOW()),
-- Bala Saktheeswar - IT Rising star
(26,'LeetCode',  'bala_sk',      'https://leetcode.com/u/bala_sk',       1645, 1700, 218,  88, 108, 22, 52000, 18, NOW()),
(26,'HackerRank','bala_hr',      'https://hackerrank.com/bala_hr',          0,   0,  85,   0,   0,  0,     0,  0, NOW()),
-- Charanya Vignesh (IT-B top)
(27,'LeetCode',  'charanya_v',   'https://leetcode.com/u/charanya_v',    1780, 1820, 270, 100, 145, 25, 38000, 20, NOW()),
-- Vijay Mohan - At Risk
(30,'LeetCode',  'vijay_m_lc',   'https://leetcode.com/u/vijay_m_lc',    1050, 1200,  35,  30,   5,  0,210000,  2, NOW());

-- ── CODING SNAPSHOTS (last 6 months) ─────────────────────────
INSERT INTO coding_snapshots (profile_id, snapshot_date, problems_solved, easy_solved, medium_solved, hard_solved, rating, contests_attended) VALUES
-- Aarav LeetCode (profile_id=1): consistent growth
(1, '2026-03-01', 245, 90, 132, 23, 1720, 20),
(1, '2026-04-01', 265, 98, 144, 23, 1768, 21),
(1, '2026-05-01', 280, 103, 153, 24, 1800, 22),
(1, '2026-06-01', 295, 107, 161, 27, 1820, 23),
(1, '2026-07-01', 305, 109, 165, 31, 1835, 23),
(1, '2026-08-01', 312, 110, 168, 34, 1842, 24),
-- Rahul (profile_id=11): declining
(11,'2026-03-01',  55,  40,  13,  2, 1240,  4),
(11,'2026-04-01',  53,  40,  11,  2, 1200,  4),
(11,'2026-05-01',  51,  39,  11,  1, 1165,  4),
(11,'2026-06-01',  50,  38,  11,  1, 1135,  3),
(11,'2026-07-01',  49,  38,  10,  1, 1115,  3),
(11,'2026-08-01',  48,  38,   9,  1, 1102,  3),
-- Bala (improving):
(26,'2026-03-01', 148,  68,  72, 8,  1480, 12),
(26,'2026-04-01', 168,  75,  82, 11, 1530, 14),
(26,'2026-05-01', 185,  81,  90, 14, 1568, 15),
(26,'2026-06-01', 198,  84,  97, 17, 1600, 16),
(26,'2026-07-01', 210,  87, 105, 18, 1628, 17),
(26,'2026-08-01', 218,  88, 108, 22, 1645, 18);

-- ── PERFORMANCE SNAPSHOTS ────────────────────────────────────
INSERT INTO performance_snapshots (student_id, snapshot_date, cgpa, sgpa, total_solved, contest_rating, attendance_pct, performance_score, class_rank) VALUES
(1, '2026-03-01', 9.07, 9.30, 280, 1768, 94.5, 88.2,  1),
(1, '2026-05-01', 9.14, 9.32, 295, 1800, 95.2, 90.1,  1),
(1, '2026-08-01', 9.21, 9.35, 312, 1842, 96.0, 92.4,  1),
(11,'2026-03-01', 6.63, 5.90,  51, 1165, 65.0, 42.0, 12),
(11,'2026-05-01', 5.90, 5.70,  50, 1135, 61.0, 38.0, 12),
(11,'2026-08-01', 5.90, 5.45,  48, 1102, 58.0, 32.5, 12),
(26,'2026-03-01', 7.43, 8.10, 168, 1530, 82.0, 72.0,  4),
(26,'2026-05-01', 7.62, 8.30, 198, 1600, 85.0, 78.5,  3),
(26,'2026-08-01', 7.80, 8.55, 218, 1645, 88.0, 82.0,  3);

-- ── PERFORMANCE SCORES ────────────────────────────────────────
INSERT INTO performance_scores (student_id, academic_score, coding_score, attendance_score, activity_score, course_score, overall_score, risk_level, trend) VALUES
(1,  94.0, 92.0, 96.0, 88.0, 90.0, 92.4, 'High Performer', 'Improving'),
(2,  91.0, 88.0, 94.0, 82.0, 86.0, 89.5, 'High Performer', 'Stable'),
(3,  88.0, 84.0, 92.0, 78.0, 84.0, 86.2, 'High Performer', 'Stable'),
(4,  78.0, 72.0, 88.0, 70.0, 76.0, 77.0, 'Average',        'Stable'),
(5,  74.0, 68.0, 85.0, 65.0, 72.0, 73.5, 'Average',        'Stable'),
(6,  70.0, 64.0, 82.0, 60.0, 68.0, 69.8, 'Average',        'Stable'),
(7,  68.0, 60.0, 78.0, 55.0, 64.0, 66.5, 'Average',        'Declining'),
(8,  65.0, 55.0, 74.0, 50.0, 60.0, 62.8, 'Average',        'Declining'),
(9,  78.0, 80.0, 88.0, 72.0, 78.0, 79.5, 'Average',        'Improving'),
(10, 75.0, 78.0, 86.0, 70.0, 75.0, 77.0, 'Average',        'Improving'),
(11, 42.0, 28.0, 58.0, 30.0, 35.0, 32.5, 'At Risk',        'Declining'),
(12, 45.0, 32.0, 62.0, 35.0, 40.0, 37.2, 'At Risk',        'Declining'),
(13, 92.0, 90.0, 95.0, 86.0, 88.0, 91.0, 'High Performer', 'Improving'),
(14, 89.0, 86.0, 93.0, 80.0, 84.0, 87.8, 'High Performer', 'Stable'),
(15, 86.0, 82.0, 90.0, 76.0, 80.0, 84.5, 'High Performer', 'Stable'),
(26, 78.0, 82.0, 88.0, 75.0, 80.0, 82.0, 'Average',        'Improving'),
(27, 90.0, 88.0, 93.0, 82.0, 86.0, 88.5, 'High Performer', 'Stable'),
(30, 32.0, 20.0, 48.0, 20.0, 25.0, 25.0, 'At Risk',        'Declining');

-- ── RANKINGS ─────────────────────────────────────────────────
INSERT INTO rankings (student_id, class_id, rank_in_class, prev_rank, rank_change, performance_score, semester) VALUES
(1, 1,  1,  4,  3, 92.4, 4),
(2, 1,  2,  3,  1, 89.5, 4),
(3, 1,  3,  5,  2, 86.2, 4),
(4, 1,  4,  4,  0, 77.0, 4),
(5, 1,  5,  6,  1, 73.5, 4),
(9, 1,  6, 10,  4, 79.5, 4),
(10,1,  7,  9,  2, 77.0, 4),
(6, 1,  8,  7, -1, 69.8, 4),
(7, 1,  9,  8, -1, 66.5, 4),
(8, 1, 10,  9, -1, 62.8, 4),
(11,1, 12, 10, -2, 32.5, 4),
(12,1, 11, 11,  0, 37.2, 4),
(13,2,  1,  2,  1, 91.0, 4),
(14,2,  2,  1, -1, 87.8, 4),
(15,2,  3,  3,  0, 84.5, 4),
(26,3,  3,  8,  5, 82.0, 4),
(27,4,  1,  1,  0, 88.5, 4),
(30,4, 10,  8, -2, 25.0, 4);

-- ── ATTENDANCE ───────────────────────────────────────────────
INSERT INTO attendance (student_id, subject_id, semester, academic_year, classes_held, classes_attended, percentage, status) VALUES
(1, 16, 4, '2024-25', 60, 58, 96.7, 'Good'),
(1, 17, 4, '2024-25', 58, 56, 96.6, 'Good'),
(1, 18, 4, '2024-25', 62, 60, 96.8, 'Good'),
(11,16, 4, '2024-25', 60, 35, 58.3, 'Critical'),
(11,17, 4, '2024-25', 58, 34, 58.6, 'Critical'),
(11,18, 4, '2024-25', 62, 36, 58.1, 'Critical'),
(26,16, 4, '2024-25', 60, 53, 88.3, 'Good'),
(26,17, 4, '2024-25', 58, 50, 86.2, 'Good'),
(30,16, 4, '2024-25', 60, 29, 48.3, 'Critical');

-- ── SUBJECT GRADES ───────────────────────────────────────────
INSERT INTO subject_grades (student_id, subject_id, semester, internal_marks, external_marks, total_marks, grade, grade_point, result) VALUES
(1, 16, 4, 48, 90, 138, 'O',  10.0, 'Pass'),
(1, 17, 4, 46, 88, 134, 'O',  10.0, 'Pass'),
(1, 18, 4, 47, 89, 136, 'O',  10.0, 'Pass'),
(11,16, 4, 30, 40,  70, 'B',   6.0, 'Pass'),
(11,17, 4, 22, 30,  52, 'C',   5.0, 'Pass'),
(11,18, 4, 18, 24,  42, 'F',   0.0, 'Fail'),
(26,16, 4, 44, 82, 126, 'A+',  9.0, 'Pass'),
(26,17, 4, 43, 80, 123, 'A+',  9.0, 'Pass'),
(26,18, 4, 45, 84, 129, 'O',  10.0, 'Pass');

-- ── COURSE ENROLLMENTS ───────────────────────────────────────
INSERT INTO course_enrollments (student_id, course_id, enrolled_date, completion_pct, score, status, completed_date) VALUES
(1, 1, '2024-01-15', 100, 92.0, 'Completed', '2024-04-15'),
(1, 2, '2024-06-01', 100, 88.5, 'Completed', '2024-09-01'),
(1, 3, '2025-01-10',  65, NULL, 'In Progress', NULL),
(2, 1, '2024-01-15', 100, 88.0, 'Completed', '2024-04-15'),
(2, 5, '2024-06-01', 100, 84.0, 'Completed', '2024-08-01'),
(11,3, '2024-01-20',  20, NULL, 'In Progress', NULL),
(26,1, '2024-02-01', 100, 90.0, 'Completed', '2024-05-01'),
(26,3, '2024-07-15',  80, NULL, 'In Progress', NULL),
(26,10,'2024-09-01', 100, 85.0, 'Completed', '2024-11-01');

-- ── ACTIVITIES ───────────────────────────────────────────────
INSERT INTO activities (student_id, type, name, organization, activity_date, role, result, description, points) VALUES
(1,'Hackathon',  'Smart India Hackathon 2024', 'AICTE',          '2024-08-20', 'Team Lead', 'Winner',      'Built an AI-powered flood prediction system',       100),
(1,'Certification','AWS Solutions Architect',   'Amazon Web Services','2024-10-05','Candidate','Completed','AWS SAA-C03 Certification',                          50),
(1,'Event',      'TechFest IEEE',               'IEEE',           '2024-11-15', 'Presenter', 'Participant', 'Presented paper on ML optimization',               30),
(2,'Hackathon',  'Google Solution Challenge',   'Google',         '2024-09-10', 'Developer', 'Runner Up',   'Built a sustainable energy tracking app',           80),
(2,'Certification','TensorFlow Developer',      'Google',         '2024-07-20', 'Candidate', 'Completed',   'TF Developer Certificate',                          50),
(3,'Event',      'Codathon State Level',        'Anna University','2025-02-10', 'Contestant','Runner Up',   'Won 2nd place in state-level coding competition',   60),
(9,'Hackathon',  'HackWith India 2024',         'Microsoft',      '2024-10-15', 'Developer', 'Finalist',    'Built a health monitoring IoT project',              40),
(11,'Event',     'Workshop on Python',          'Department',     '2024-08-05', 'Attendee',  'Participant', 'Attended department workshop',                       10),
(26,'Hackathon', 'Hack4Good National',          'IBM',            '2025-01-20', 'Team Lead', 'Top 10',      'Built an AgriTech solution for farmers',             50),
(26,'Certification','Python for Everybody',     'Coursera',       '2024-09-15', 'Candidate', 'Completed',   'University of Michigan Coursera cert',              40),
(27,'Certification','Oracle Java SE 11',        'Oracle',         '2024-11-01', 'Candidate', 'Completed',   'Oracle Certified Professional Java SE 11',          60),
(13,'Hackathon', 'Smart India Hackathon 2024',  'AICTE',          '2024-08-20', 'Developer', 'Winner',      'Co-built the winning flood prediction system',     100);

-- ── HACKATHONS ───────────────────────────────────────────────
INSERT INTO hackathons (student_id, name, organization, hackathon_date, team_name, team_size, role, round_reached, result, project_name, prize) VALUES
(1, 'Smart India Hackathon 2024', 'AICTE',    '2024-08-20', 'TechTitans',   4, 'Team Lead', 'Finals',    'Winner',      'FloodSense AI',       '₹1,00,000'),
(1, 'IEEE Hackathon 2025',        'IEEE',     '2025-02-14', 'BinaryBrains', 4, 'Backend',   'Finals',    'Runner Up',   'CampusConnect',       '₹25,000'),
(2, 'Google Solution Challenge',  'Google',   '2024-09-10', 'GreenBytes',   4, 'Lead Dev',  'Finals',    'Runner Up',   'PowerTrack',          'Certificate'),
(9, 'HackWith India 2024',        'Microsoft','2024-10-15', 'HealthHackers',3, 'Developer', 'Semi-Finals','Finalist',   'VitalMonitor',        'Certificate'),
(26,'Hack4Good National',         'IBM',      '2025-01-20', 'AgriTech4U',   4, 'Team Lead', 'Top 10',    'Top 10',      'FarmAssist',          'Certificate');

-- ── PROJECTS ─────────────────────────────────────────────────
INSERT INTO projects (student_id, name, description, technologies, role, team_size, start_date, end_date, github_url, status) VALUES
(1,  'FloodSense AI',         'AI-based flood prediction using satellite data and ML','Python,TensorFlow,FastAPI,React','Team Lead',4,'2024-07-01','2024-08-20','https://github.com/aarav/floodsense','Completed'),
(1,  'Campus Connect',        'Student activity management platform',                 'Java,Spring Boot,React,MySQL',  'Backend',  4,'2025-01-01', NULL,       'https://github.com/aarav/campusconnect','Ongoing'),
(26, 'FarmAssist',            'AgriTech IoT app for precision farming',               'Python,Flask,Arduino,React',    'Lead',     4,'2024-12-01','2025-01-20','https://github.com/bala/farmassist','Completed'),
(26, 'SPICAS Dashboard',      'Student performance intelligence system',              'Java,MySQL,Bootstrap5,Chart.js','Lead',     2,'2025-06-01', NULL,       'https://github.com/bala/spicas','Ongoing');

-- ── ACHIEVEMENTS ─────────────────────────────────────────────
INSERT INTO achievements (student_id, title, type, achieved_date, description, issuer, points) VALUES
(1, 'SIH 2024 National Winner',         'Hackathon',    '2024-08-20', 'Won Smart India Hackathon 2024 at national level', 'AICTE',          100),
(1, 'LeetCode Guardian Badge',          'Coding',       '2025-05-10', 'Achieved Guardian status on LeetCode',             'LeetCode',        50),
(1, 'AWS Certified Solutions Architect','Certification','2024-10-05', 'Passed AWS SAA-C03 exam',                          'Amazon',          50),
(1, 'Rank 1 — Semester 4',             'Academic',     '2025-06-01', 'Achieved first rank in class for Semester 4',       'College',         30),
(2, 'Google Solution Challenge Finalist','Hackathon',   '2024-09-10', 'Runner-up in Google Solution Challenge',           'Google',          80),
(2, 'TensorFlow Developer Certificate', 'Certification','2024-07-20', 'Passed Google TensorFlow Developer exam',          'Google',          50),
(13,'SIH 2024 National Winner',         'Hackathon',    '2024-08-20', 'Co-won Smart India Hackathon 2024',                'AICTE',          100),
(26,'LeetCode 200 Problems Badge',      'Coding',       '2025-03-01', 'Solved 200 problems on LeetCode',                  'LeetCode',        30),
(26,'Hack4Good Top 10 Nationally',      'Hackathon',    '2025-01-20', 'Top 10 nationally in IBM Hack4Good',               'IBM',             50),
(27,'Oracle Java SE 11 Certified',      'Certification','2024-11-01', 'Oracle Certified Professional Java SE 11',         'Oracle',          60);

-- ── NOTIFICATIONS ────────────────────────────────────────────
INSERT INTO notifications (user_id, title, message, type) VALUES
(1, 'LeetCode Sync Completed',    '28 students synced successfully. 2 failed.', 'Success'),
(1, 'Students Requiring Attention', '3 students are classified as At Risk this semester.', 'Warning'),
(1, 'SIH Winners Recorded',        'Aarav Sharma and Aditya Rajendran recorded as SIH winners.', 'Info'),
(2, 'Weekly Analytics Updated',    'Performance scores recalculated for Class CSE-A.', 'Info');

-- ── AUDIT LOGS ───────────────────────────────────────────────
INSERT INTO audit_logs (username, role, action, entity_type, entity_id, details, status) VALUES
('admin',    'ADMIN',   'CREATE_STUDENT',   'Student', 'CS23A001', 'Created student Aarav Sharma',      'Success'),
('admin',    'ADMIN',   'SYNC_LEETCODE',    'Sync',    'ALL',      'Synced LeetCode for 28 students',   'Success'),
('advisor1', 'ADVISOR', 'VIEW_ANALYTICS',   'Class',   '1',        'Viewed CSE-A analytics dashboard',  'Success'),
('admin',    'ADMIN',   'UPDATE_CGPA',      'Student', 'CS23A001', 'Updated CGPA to 9.21',              'Success'),
('admin',    'ADMIN',   'DELETE_STUDENT',   'Student', 'OLD001',   'Removed dropped student',            'Success');

-- ── SYNC LOGS ────────────────────────────────────────────────
INSERT INTO sync_logs (platform, started_at, completed_at, status, students_processed, success_count, fail_count, message) VALUES
('LeetCode',   '2026-08-17 08:00:00', '2026-08-17 08:04:23', 'Completed', 28, 26, 2, 'Sync completed. 2 invalid usernames.'),
('LeetCode',   '2026-08-10 08:00:00', '2026-08-10 08:03:58', 'Completed', 28, 28, 0, 'All students synced successfully.'),
('CodeChef',   '2026-08-17 08:05:00', '2026-08-17 08:06:12', 'Completed', 12,  10, 2, 'CodeChef sync done.'),
('Codeforces', '2026-08-17 08:07:00', '2026-08-17 08:07:58', 'Completed',  8,   8, 0, 'Codeforces sync done.');

-- Final verification
SELECT 'Database setup complete.' AS status;
SELECT COUNT(*) AS total_students FROM students;
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS coding_profiles FROM coding_profiles;
