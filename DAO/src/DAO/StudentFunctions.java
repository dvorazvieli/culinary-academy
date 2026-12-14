package DAO;

import model.Credentials;
import model.Student;
import model.Course;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of StudentDao using JDBC with Singleton pattern.
 * Manages Students, their Credentials, and their Course Grades.
 */
public class StudentFunctions implements StudentDao {

    private static final StudentFunctions instance = new StudentFunctions();

    public static StudentFunctions getInstance() {
        return instance;
    }

    private StudentFunctions() {}

    @Override
    public void add(Student student) {
        String insertStudent = "INSERT INTO students (id, name, address, birth_date) VALUES (?, ?, ?, ?)";
        String insertCreds = "INSERT INTO credentials (student_id, username, password) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(insertStudent);
                 PreparedStatement ps2 = conn.prepareStatement(insertCreds)) {

                ps1.setLong(1, student.getId());
                ps1.setString(2, student.getName());
                ps1.setString(3, student.getAddress());
                ps1.setDate(4, Date.valueOf(student.getBirthDate()));
                ps1.executeUpdate();

                ps2.setLong(1, student.getId());
                ps2.setString(2, student.getCredentials().getUserName());
                ps2.setString(3, student.getCredentials().getPassword());
                ps2.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Student> read(Long id) {
        if (id == null) return Optional.empty();

        String sql = "SELECT s.*, c.id as cred_id, c.username, c.password " +
                "FROM students s " +
                "LEFT JOIN credentials c ON s.id = c.student_id " +
                "WHERE s.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Credentials creds = new Credentials(
                            rs.getLong("cred_id"),
                            rs.getString("username"),
                            rs.getString("password")
                    );

                    Student student = new Student.Builder()
                            .setId(rs.getLong("id"))
                            .setName(rs.getString("name"))
                            .setAddress(rs.getString("address"))
                            .setBirthDate(rs.getDate("birth_date").toLocalDate())
                            .setCredentials(creds)
                            .build();

                    loadGradesForStudent(student, conn);
                    return Optional.of(student);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private void loadGradesForStudent(Student student, Connection conn) throws SQLException {
        String sql = "SELECT g.grade, c.* FROM grades g " +
                "JOIN courses c ON g.course_id = c.id " +
                "WHERE g.student_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, student.getId());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Course course = new Course(
                            rs.getLong("id"),
                            rs.getString("name"),
                            java.time.DayOfWeek.valueOf(rs.getString("day_of_week")),
                            rs.getTime("start_time").toLocalTime(),
                            rs.getTime("end_time").toLocalTime()
                    );

                    int grade = rs.getInt("grade");
                    student.getCoursesAndGrades()
                            .computeIfAbsent(course, k -> new ArrayList<>())
                            .add(grade);
                }
            }
        }
    }

    @Override
    public void update(Student student) {
        String sql = "UPDATE students SET name = ?, address = ?, birth_date = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Update Basic Info
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, student.getName());
                    pstmt.setString(2, student.getAddress());
                    pstmt.setDate(3, Date.valueOf(student.getBirthDate()));
                    pstmt.setLong(4, student.getId());
                    pstmt.executeUpdate();
                }

                // Update Credentials
                updateStudentCredentials(student.getId(), student.getCredentials());

                // Sync Grades (Delete and Re-insert)
                String deleteGrades = "DELETE FROM grades WHERE student_id = ?";
                try (PreparedStatement pstmt3 = conn.prepareStatement(deleteGrades)) {
                    pstmt3.setLong(1, student.getId());
                    pstmt3.executeUpdate();
                }

                String insertGrade = "INSERT INTO grades (student_id, course_id, grade) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt4 = conn.prepareStatement(insertGrade)) {
                    for (var entry : student.getCoursesAndGrades().entrySet()) {
                        for (Integer grade : entry.getValue()) {
                            pstmt4.setLong(1, student.getId());
                            pstmt4.setLong(2, entry.getKey().getId());
                            pstmt4.setInt(3, grade);
                            pstmt4.executeUpdate();
                        }
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Student> getAll() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id FROM students";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                read(rs.getLong("id")).ifPresent(students::add);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    @Override
    public List<Student> findStudentsByName(String name) {
        return findByColumn("name", "%" + name + "%");
    }

    @Override
    public List<Student> findStudentsByAddress(String address) {
        return findByColumn("address", "%" + address + "%");
    }

    @Override
    public List<Student> findStudentsByBirthDate(LocalDate birthDate) {
        return findByColumn("birth_date", Date.valueOf(birthDate));
    }

    // Helper method to reduce code duplication (Clean Code)
    private List<Student> findByColumn(String column, Object value) {
        List<Student> result = new ArrayList<>();
        String sql = "SELECT id FROM students WHERE " + column + " LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setObject(1, value);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    read(rs.getLong("id")).ifPresent(result::add);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    @Override
    public void updateStudentAddress(long id, String newAddress) {
        String sql = "UPDATE students SET address = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newAddress);
            pstmt.setLong(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateStudentCredentials(long id, Credentials newCredentials) {
        String sql = "UPDATE credentials SET username = ?, password = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newCredentials.getUserName());
            pstmt.setString(2, newCredentials.getPassword());
            pstmt.setLong(3, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addGradeToStudentCourse(long studentId, Course course, int grade) {
        String sql = "INSERT INTO grades (student_id, course_id, grade) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, studentId);
            pstmt.setLong(2, course.getId());
            pstmt.setInt(3, grade);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}