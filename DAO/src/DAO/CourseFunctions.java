package DAO;

import model.Course;
import java.sql.*;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of CourseDao using JDBC.
 * Uses Singleton Design Pattern.
 */
public class CourseFunctions implements CourseDao {

    private static final CourseFunctions instance = new CourseFunctions();

    public static CourseFunctions getInstance() {
        return instance;
    }

    private CourseFunctions() {}

    @Override
    public void add(Course course) {
        String sql = "INSERT INTO courses (id, name, day_of_week, start_time, end_time) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, course.getId());
            pstmt.setString(2, course.getName());
            pstmt.setString(3, course.getDayOfWeek().name());
            pstmt.setTime(4, Time.valueOf(course.getStartTime()));
            pstmt.setTime(5, Time.valueOf(course.getEndTime()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Course> read(Long id) {
        String sql = "SELECT * FROM courses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCourse(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Course> getAll() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                courses.add(mapResultSetToCourse(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    private Course mapResultSetToCourse(ResultSet rs) throws SQLException {
        return new Course(
                rs.getLong("id"),
                rs.getString("name"),
                DayOfWeek.valueOf(rs.getString("day_of_week")),
                rs.getTime("start_time").toLocalTime(),
                rs.getTime("end_time").toLocalTime()
        );
    }

    @Override
    public void update(Course course) {
        String sql = "UPDATE courses SET name = ?, day_of_week = ?, start_time = ?, end_time = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, course.getName());
            pstmt.setString(2, course.getDayOfWeek().name());
            pstmt.setTime(3, Time.valueOf(course.getStartTime()));
            pstmt.setTime(4, Time.valueOf(course.getEndTime()));
            pstmt.setLong(5, course.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Course> findCoursesByName(String name) {
        List<Course> result = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE name LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapResultSetToCourse(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    @Override
    public List<Course> findCoursesByDay(DayOfWeek day) {
        List<Course> result = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE day_of_week = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, day.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapResultSetToCourse(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    @Override
    public void updateCourseName(long id, String newName) {
        String sql = "UPDATE courses SET name = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newName);
            pstmt.setLong(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean isCourseOverlapping(Course course) {
        String sql = "SELECT COUNT(*) FROM courses WHERE day_of_week = ? AND id != ? AND " +
                "((start_time < ? AND end_time > ?) OR (start_time < ? AND end_time > ?))";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, course.getDayOfWeek().name());
            pstmt.setLong(2, course.getId());
            pstmt.setTime(3, Time.valueOf(course.getEndTime()));
            pstmt.setTime(4, Time.valueOf(course.getStartTime()));
            pstmt.setTime(5, Time.valueOf(course.getEndTime()));
            pstmt.setTime(6, Time.valueOf(course.getStartTime()));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}