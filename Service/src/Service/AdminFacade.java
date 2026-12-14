package Service;

import model.Course;
import model.Credentials;
import model.Student;
import java.util.List;
import java.time.LocalTime;

public class AdminFacade extends ClientFacade {

    @Override
    public boolean login(Credentials credentials) {
        if (credentials == null) return false;
        return "admin".equalsIgnoreCase(credentials.getUserName().trim()) &&
                "1234".equals(credentials.getPassword().trim());
    }

    public void addCourse(Course course) throws Exception {
        if (courseDao.read(course.getId()).isPresent()) {
            throw new Exception("Error: Course ID already exists.");
        }
        courseDao.add(course);
    }

    public List<Course> getAllCourses() {
        return courseDao.getAll();
    }

    public void deleteCourse(long id) {
        courseDao.delete(id);
    }

    public void addStudent(Student student) throws Exception {
        if (studentDao.read(student.getId()).isPresent()) {
            throw new Exception("Error: Student ID already exists.");
        }
        studentDao.add(student);
    }

    public List<Student> getAllStudents() {
        return studentDao.getAll();
    }

    public void deleteStudent(long id) {
        studentDao.delete(id);
    }

    public void addGradeToStudent(long studentId, Course course, int grade) throws Exception {
        if (grade < 0 || grade > 100) throw new Exception("Invalid grade: must be 0-100.");

        Student s = studentDao.read(studentId).orElseThrow(() -> new Exception("Student not found"));

        // בדיקה האם הקורס קיים ברשימת הקורסים של הסטודנט
        if (!s.getCoursesAndGrades().containsKey(course)) {
            throw new Exception("Error: Student is not registered to this course!");
        }

        studentDao.addGradeToStudentCourse(studentId, course, grade);
    }

    /**
     * פונקציה חדשה עבור עמודת ה-GPA ב-AdminForm
     */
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

    /**
     * Implementation of Multi-Threading.
     * Background task that removes expired courses every minute.
     */
    public void startExpiredCoursesCleaner() {
        Thread cleaner = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    LocalTime now = LocalTime.now();
                    List<Course> allCourses = courseDao.getAll();

                    allCourses.stream()
                            .filter(c -> c.getEndTime().isBefore(now))
                            .forEach(c -> courseDao.delete(c.getId()));

                    Thread.sleep(60000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        cleaner.setDaemon(true);
        cleaner.start();
    }
}