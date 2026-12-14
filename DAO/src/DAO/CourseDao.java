package DAO;

import model.Course;
import java.time.DayOfWeek;
import java.util.List;

/**
 * Data Access Object for Course entity.
 */
public interface CourseDao extends DaoCrud<Course, Long> {
    List<Course> findCoursesByName(String name);
    List<Course> findCoursesByDay(DayOfWeek day);
    void updateCourseName(long id, String newName);
    boolean isCourseOverlapping(Course course);
}