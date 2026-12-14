# Culinary Academy – Student Management (Java Swing, MySQL)

A desktop system for a culinary school with a modern, fully custom-designed interface built in pure **Java Swing**, without any external UI or look-and-feel library.

Java course project, Software Engineering studies (2026). The interface is in Hebrew and English.

| Login | Administrator |
|---|---|
| ![Login](screenshots/login.png) | ![Admin](screenshots/admin.png) |

## Design in pure Swing

Standard Swing looks gray and dated. Every screen here was styled by hand:

- A consistent design system: one color palette (gold, chocolate, soft pink) defined as constants and used across all screens
- Custom painting: the login card is drawn with `paintComponent`, `Graphics2D` anti-aliasing and rounded corners
- Restyled components: tabs (through `UIManager`), tables with custom cell renderers, gold header lines and soft selection colors, flat buttons and borders
- Hover effects on buttons with mouse listeners
- Spacing and layout with empty borders, so the screens breathe like a web page

![Student](screenshots/student.png)

## Features

**Administrator**
- Courses: list, add, delete (day of week and hours)
- Students: list, add, delete; add grades; student average
- System statistics in the footer

**Student**
- Profile, grades and average, weekly schedule
- Register to and unregister from courses, with checks for double registration and schedule conflicts (two courses at the same time)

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
- Facade pattern between the screens and the data layer; the login decides which facade (admin or student) the user gets
- JDBC with prepared statements, MySQL with foreign keys and cascading deletes
- Streams for averages and grade display

## Running locally

1. Install MySQL 8 and run `database.sql` (creates the `school_system` schema with demo data).
2. Set the connection details as environment variables (defaults in brackets):
   `DB_URL` (`jdbc:mysql://localhost:3306/school_system?serverTimezone=UTC`), `DB_USER` (`root`), `DB_PASSWORD` (empty).
3. Open the folder in IntelliJ IDEA (the modules and the MySQL connector in `lib/` are already configured) and run `GUI.LoginForm`.

Demo users: administrator `admin` / `1234`; student `daniel_c` / `pass123`.

## Possible next steps

- Hash passwords and move the administrator account to the database
- Build with Maven or Gradle instead of IDE modules
- Unit tests for the facades
