-- =============================================
-- Database Schema: The Culinary Arts Institute
-- =============================================

CREATE DATABASE IF NOT EXISTS school_system;
USE school_system;

-- ניקוי טבלאות קודמות
DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS credentials;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS courses;

-- 1. טבלת קורסים (קולינריה מקצועית)
CREATE TABLE courses (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    day_of_week ENUM('SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'),
    start_time TIME,
    end_time TIME
);

-- 2. טבלת סטודנטים (שמות ריאליסטיים)
CREATE TABLE students (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    birth_date DATE
);

-- 3. פרטי התחברות
CREATE TABLE credentials (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT UNIQUE,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- 4. טבלת ציונים
CREATE TABLE grades (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT,
    course_id INT,
    grade INT,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

-- =============================================
-- הכנסת נתונים (Seeding)
-- =============================================

-- קורסים
INSERT INTO courses (id, name, day_of_week, start_time, end_time) VALUES
(401, 'קונדיטוריה צרפתית קלאסית', 'SUNDAY', '09:00:00', '13:00:00'),
(402, 'אמנות השוקולד והפרלינים', 'MONDAY', '10:00:00', '14:00:00'),
(403, 'בישול איטלקי ופסטה טרייה', 'TUESDAY', '16:00:00', '20:00:00'),
(404, 'אפיית לחמי מחמצת', 'WEDNESDAY', '08:00:00', '11:00:00'),
(405, 'קינוחי ראווה וטכניקות זילוף', 'THURSDAY', '15:00:00', '18:30:00'),
(406, 'צילום וסטיילינג של מזון', 'SUNDAY', '14:00:00', '17:00:00'),
(407, 'ניהול מטבח', 'TUESDAY', '09:00:00', '12:00:00');

-- סטודנטים
INSERT INTO students (id, name, address, birth_date) VALUES
(9001, 'דניאל כהן', 'תל אביב, בזל 15', '1998-05-12'),
(9002, 'מיכל לוין', 'חיפה, מוריה 42', '1999-11-20'),
(9003, 'איתי מזרחי', 'ירושלים, יפו 25', '1997-03-08'),
(9004, 'יעל שלום', 'רעננה, אחוזה 120', '2000-08-15'),
(9005, 'אדם גולדברג', 'גבעתיים, וייצמן 9', '2001-01-30'),
(9006, 'רוני ברק', 'מודיעין, נחל צין 3', '1996-06-10'),
(9007, 'עומר אטיאס', 'באר שבע, מצדה 44', '2002-04-22'),
(9008, 'מאיה גבאי', 'הרצליה, סוקולוב 12', '1998-09-05'),
(9009, 'יונתן הראל', 'נס ציונה, ויצמן 50', '1997-12-14'),
(9010, 'נועה קליין', 'חולון, שנקר 18', '2000-10-02');

-- פרטי התחברות
INSERT INTO credentials (student_id, username, password) VALUES
(9001, 'daniel_c', 'pass123'), (9002, 'michal_l', 'sweet99'), (9003, 'itay_m', 'chef88'),
(9004, 'yael_s', 'bake77'), (9005, 'adam_g', 'cook10'), (9006, 'roni_b', 'pro55'),
(9007, 'omer_a', 'kitchen24'), (9008, 'maya_g', 'sugar10'), (9009, 'yoni_h', 'yoni97'),
(9010, 'noa_k', 'cake00');

-- ציונים (מבנה ה-Map של הסטודנט)
INSERT INTO grades (student_id, course_id, grade) VALUES
(9001, 401, 95), (9001, 401, 98), (9001, 403, 90), -- דניאל
(9002, 402, 100), (9002, 405, 97),                -- מיכל
(9003, 403, 85), (9003, 404, 88), (9003, 403, 92), -- איתי
(9004, 404, 96), (9004, 407, 100),                -- יעל
(9005, 402, 90), (9005, 405, 93),                -- אדם
(9006, 406, 88), (9006, 401, 91),                -- רוני
(9007, 401, 82), (9007, 403, 85),                -- עומר
(9008, 405, 99), (9008, 402, 94),                -- מאיה
(9010, 404, 95), (9010, 401, 89);                -- נועה