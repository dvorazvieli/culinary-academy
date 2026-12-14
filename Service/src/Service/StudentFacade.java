package Service;

import model.Course;
import model.Credentials;
import model.Student;
import java.util.*;
import java.util.stream.Collectors;

public class StudentFacade extends ClientFacade {

    private long loggedInStudentId = -1L;

    @Override
    public boolean login(Credentials credentials) {
        Optional<Student> studentMatch = studentDao.getAll().stream()
                .filter(s -> s.getCredentials().getUserName().equals(credentials.getUserName()))
                .filter(s -> s.getCredentials().getPassword().equals(credentials.getPassword()))
                .findFirst();

        studentMatch.ifPresent(s -> this.loggedInStudentId = s.getId());
        return studentMatch.isPresent();
    }

    public Optional<Student> getLoggedInStudent() {
        return (loggedInStudentId != -1L) ? studentDao.read(loggedInStudentId) : Optional.empty();
    }

    public void updateAddress(String newAddress) {
        getLoggedInStudent().ifPresent(s -> {
            s.setAddress(newAddress);
            studentDao.update(s);
        });
    }

    public void registerToCourse(Course course) throws Exception {
        // 1. בדיקת התחברות
        Student s = getLoggedInStudent().orElseThrow(() -> new Exception("Not logged in"));

        if (course == null) return;

        // 2. בדיקת כפילות - האם הסטודנט כבר רשום לקורס הזה?
        if (s.getCoursesAndGrades().containsKey(course)) {
            throw new Exception("Already Registered: You are already enrolled in " + course.getName());
        }

        // 3. בדיקת התנגשות שעות (Scheduling Conflict)
        boolean hasConflict = s.getCoursesAndGrades().keySet().stream()
                .anyMatch(existingCourse -> existingCourse.isOverlapping(course));

        if (hasConflict) {
            throw new Exception("Schedule Conflict: You already have a course at this time!");
        }

        // 4. הרישום בפועל ב-DB: הוספת שורה לטבלת grades עם ציון ברירת מחדל 0
        // זו הפקודה שבאמת יוצרת את הרישום בבסיס הנתונים
        studentDao.addGradeToStudentCourse(s.getId(), course, 0);

        // 5. עדכון האובייקט בזיכרון (כדי שה-GUI יתעדכן מיד ללא צורך בלוג-אין מחדש)
        s.getCoursesAndGrades().put(course, new ArrayList<>(List.of(0)));
    }

    public void unregisterFromCourse(Course course) {
        getLoggedInStudent().ifPresent(s -> {
            if (course != null) {
                s.getCoursesAndGrades().remove(course);
                studentDao.update(s);
            }
        });
    }

    public Map<Course, List<Integer>> getMyGrades() {
        return getLoggedInStudent()
                .map(Student::getCoursesAndGrades)
                .orElse(Collections.emptyMap());
    }

    public List<Course> getAllAvailableCourses() {
        List<Course> allCourses = courseDao.getAll();
        return getLoggedInStudent()
                .map(s -> allCourses.stream()
                        .filter(c -> !s.getCoursesAndGrades().containsKey(c))
                        .collect(Collectors.toList()))
                .orElse(allCourses);
    }

    public double getStudentAverage(long studentId) {
        return studentDao.read(studentId)
                .map(s -> s.getCoursesAndGrades().values().stream()
                        .flatMap(List::stream)
                        // מחשבים ממוצע רק על ציונים שגדולים מ-0 (ציוני אמת)
                        .filter(grade -> grade > 0)
                        .mapToInt(Integer::intValue)
                        .average()
                        .orElse(0.0))
                .orElse(0.0);
    }
}