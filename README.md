# Culinary Academy – Student Management (Java, Swing, MySQL)

A desktop system for a culinary school: the administrator manages courses, students and grades; students sign in to see their profile, grades and weekly schedule, and register for courses.

Java course project, Software Engineering studies (2026). The interface is in Hebrew and English.

![Admin](screenshots/admin.png)

## Features

**Administrator**
- Courses: list, add, delete (day of week and hours)
- Students: list, add, delete; add grades; student average
- System statistics in the footer

**Student**
- Profile, grades and average, weekly schedule
- Register to and unregister from courses, with checks for double registration and schedule conflicts (two courses at the same time)

![Student](screenshots/student.png)

## Architecture

The project is split into four modules, each with one responsibility:

```
model/     entities: Course, Student, Credentials
DAO/       data access over JDBC: generic CRUD interface DaoCrud<T, ID>,
           CourseDao / StudentDao interfaces and their JDBC implementations, DBConnection
Service/   facades with the business rules: ClientFacade (abstract) → AdminFacade, StudentFacade
GUI/       Swing screens: LoginForm, AdminForm, StudentForm
```

- Generic DAO interface with `Optional` results
- Facade pattern between the screens and the data layer; login decides which facade (admin or student) the user gets
- JDBC with prepared statements, MySQL with foreign keys and cascading deletes
- Streams for averages and grade display

## Database

`database.sql` creates the `school_system` schema (courses, students, credentials, grades) and fills it with demo data.

## Running locally

1. Install MySQL 8 and run `database.sql`.
2. Set the connection details as environment variables (defaults in brackets):
   `DB_URL` (`jdbc:mysql://localhost:3306/school_system?serverTimezone=UTC`), `DB_USER` (`root`), `DB_PASSWORD` (empty).
3. Open the folder in IntelliJ IDEA (the modules and the MySQL connector in `lib/` are already configured) and run `GUI.LoginForm`.

Demo users: administrator `admin` / `1234`; student `daniel_c` / `pass123`.

## Possible next steps

- Hash passwords and move the administrator account to the database
- Build with Maven or Gradle instead of IDE modules
- Unit tests for the facades
