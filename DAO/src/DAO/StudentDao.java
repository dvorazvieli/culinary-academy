package DAO;

import model.Course;
import model.Credentials;
import model.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Student entity.
 * Handles specialized student queries and grade management.
 */
public interface StudentDao extends DaoCrud<Student, Long> {

    // חיפוש תלמידים לפי שם
    List<Student> findStudentsByName(String name);

    // חיפוש תלמידים לפי כתובת
    List<Student> findStudentsByAddress(String address);

    // חיפוש תלמידים לפי תאריך לידה
    List<Student> findStudentsByBirthDate(LocalDate birthDate);

    // עדכון כתובת התלמיד
    void updateStudentAddress(long id, String newAddress);

    // עדכון פרטי התחברות של תלמיד
    void updateStudentCredentials(long id, Credentials newCredentials);

    // הוספת ציון לקורס ספציפי של תלמיד
    void addGradeToStudentCourse(long studentId, Course course, int grade);
}