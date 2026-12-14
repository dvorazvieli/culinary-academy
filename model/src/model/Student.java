package model;

import java.time.LocalDate;
import java.util.*;

/**
 * Represents a Student using the Builder Design Pattern.
 */
public class Student implements Comparable<Student> {
    private long id;
    private String name;
    private String address;
    private Credentials credentials;
    private LocalDate birthDate;
    private Map<Course, List<Integer>> coursesAndGrades;

    private Student(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.address = builder.address;
        this.credentials = builder.credentials;
        this.birthDate = builder.birthDate;
        this.coursesAndGrades = builder.coursesAndGrades;
    }

    // --- Getters ---
    public long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Credentials getCredentials() { return credentials; }
    public LocalDate getBirthDate() { return birthDate; }
    public Map<Course, List<Integer>> getCoursesAndGrades() { return coursesAndGrades; }

    // --- Setters (נדרשים עבור עדכונים ב-Service) ---
    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setCredentials(Credentials credentials) { this.credentials = credentials; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    // --- Builder Pattern ---
    public static class Builder {
        private long id;
        private String name;
        private String address;
        private Credentials credentials;
        private LocalDate birthDate;
        private Map<Course, List<Integer>> coursesAndGrades = new HashMap<>();

        public Builder setId(long id) {
            this.id = id;
            return this;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public Builder setAddress(String address) {
            this.address = address;
            return this;
        }

        public Builder setCredentials(Credentials credentials) {
            this.credentials = credentials;
            return this;
        }

        public Builder setBirthDate(LocalDate birthDate) {
            this.birthDate = birthDate;
            return this;
        }

        public Builder addCourseWithGrades(Course course, List<Integer> grades) {
            this.coursesAndGrades.putIfAbsent(course, new ArrayList<>(grades));
            return this;
        }

        public Student build() {
            return new Student(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return id == student.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public int compareTo(Student o) {
        return Long.compare(this.id, o.id);
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "'}";
    }
}