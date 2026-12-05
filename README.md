# LearnTrack: Student & Course Management (Console App)

LearnTrack is a menu-driven Java console application for managing **students**, **courses** and **enrollments** at a training institute. It's a Core Java / OOP practice project: packages, encapsulation, inheritance, polymorphism, static utilities, overloading, collections (`ArrayList`) and custom exceptions. All data is kept in memory.

## Features

| Area | Operations |
|------|------------|
| **Students** | Add (with or without email), view all, search by ID, update, deactivate (soft delete) |
| **Courses** | Add, view all, activate / deactivate |
| **Enrollments** | Enroll a student in a course, view a student's enrollments, view all, mark as COMPLETED / CANCELLED |
| **Validation** | Non-numeric input, unknown menu options, unknown IDs, bad email, inactive student or course, duplicate enrollment. Each shows a clear message and the app keeps running. |

Two students (IDs `1001`, `1002`) and two courses (IDs `101`, `102`) are pre-loaded at startup so you can try the menus right away.

## Project structure

```
LearnTrack/
├── README.md
├── docs/
│   ├── Setup_Instructions.md   JDK version + Hello World walkthrough
│   ├── JVM_Basics.md           JDK vs JRE vs JVM, bytecode, WORA
│   ├── Design_Notes.md         ArrayList, static, inheritance decisions
│   └── HelloWorld.java
└── src/com/airtribe/learntrack/
    ├── entity/      Person, Student, Trainer, Course, Enrollment, EnrollmentStatus
    ├── service/     StudentService, CourseService, EnrollmentService
    ├── exception/   EntityNotFoundException, InvalidInputException
    ├── util/        IdGenerator, InputValidator
    └── ui/          Main  (menu-driven console)
```

## Requirements

- JDK **17** or newer (developed with JDK 17.0.12). See [docs/Setup_Instructions.md](docs/Setup_Instructions.md).

## How to compile and run

Run these from the `LearnTrack` folder.

**Windows (PowerShell)**
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out com.airtribe.learntrack.ui.Main
```

**macOS / Linux / Git Bash**
```bash
javac -d out $(find src -name "*.java")
java -cp out com.airtribe.learntrack.ui.Main
```

**IntelliJ IDEA / Eclipse:** open the `LearnTrack` folder, mark `src` as the *Sources Root*, then run `com.airtribe.learntrack.ui.Main`.

### Sample session

```
===== MAIN MENU =====
1. Student Management
2. Course Management
3. Enrollment Management
0. Exit
Choose an option: 3
...
Choose an option: 1
Student ID: 1001
Course ID: 101
Enrolled successfully: [1] Student #1001 -> Course #101 | 2026-12-05 | ACTIVE
Choose an option: 1
Student ID: abc
Invalid input: ID must be a whole number, but got: 'abc'
```

## Class diagram

```mermaid
classDiagram
    direction TB

    class Person {
        -int id
        -String firstName
        -String lastName
        -String email
        +Person()
        +Person(id, firstName, lastName, email)
        +getDisplayName() String
        +getters/setters()
    }
    class Student {
        -String batch
        -boolean active
        +Student(id, firstName, lastName, batch)
        +Student(id, firstName, lastName, email, batch)
        +getDisplayName() String
        +isActive() boolean
    }
    class Trainer {
        -String expertise
        +Trainer(id, firstName, lastName, email, expertise)
        +getDisplayName() String
    }
    class Course {
        -int id
        -String courseName
        -String description
        -int durationInWeeks
        -boolean active
    }
    class Enrollment {
        -int id
        -int studentId
        -int courseId
        -LocalDate enrollmentDate
        -EnrollmentStatus status
        +Enrollment(id, studentId, courseId)
        +Enrollment(id, studentId, courseId, date)
    }
    class EnrollmentStatus {
        <<enumeration>>
        ACTIVE
        COMPLETED
        CANCELLED
    }

    class StudentService {
        -List~Student~ students
        +addStudent(first, last, batch) Student
        +addStudent(first, last, email, batch) Student
        +findStudentById(id) Student
        +listStudents() List~Student~
        +listStudents(activeOnly) List~Student~
        +updateStudent(id, first, last, email, batch) Student
        +deactivateStudent(id)
        +removeStudent(id)
        ~isActiveStudent(id) boolean
    }
    class CourseService {
        -List~Course~ courses
        +addCourse(name, description, weeks) Course
        +findCourseById(id) Course
        +listCourses() List~Course~
        +setCourseActive(id, active) Course
        +toggleCourseActive(id) Course
        ~isActiveCourse(id) boolean
    }
    class EnrollmentService {
        -List~Enrollment~ enrollments
        +enrollStudent(studentId, courseId) Enrollment
        +findEnrollmentById(id) Enrollment
        +listEnrollments() List~Enrollment~
        +listEnrollmentsForStudent(studentId) List~Enrollment~
        +updateEnrollmentStatus(id, status) Enrollment
        -hasActiveEnrollment(studentId, courseId) boolean
    }

    class IdGenerator {
        <<utility>>
        -static int studentIdCounter
        -static int courseIdCounter
        -static int enrollmentIdCounter
        -static int trainerIdCounter
        +static getNextStudentId() int
        +static getNextCourseId() int
        +static getNextEnrollmentId() int
        +static getNextTrainerId() int
    }
    class InputValidator {
        <<utility>>
        +static parseInt(raw, field) int
        +static parsePositiveInt(raw, field) int
        +static requireNonBlank(value, field) String
        +static validateOptionalEmail(email) String
        +static isBlank(value) boolean
    }

    class EntityNotFoundException
    class InvalidInputException
    class Exception

    class Main {
        +static main(args)
        -runMainMenu()
        -runStudentMenu()
        -runCourseMenu()
        -runEnrollmentMenu()
        -runSafely(action)
    }

    Person <|-- Student
    Person <|-- Trainer
    Exception <|-- EntityNotFoundException
    Exception <|-- InvalidInputException

    Enrollment --> EnrollmentStatus
    Enrollment ..> Student : studentId
    Enrollment ..> Course : courseId

    StudentService o-- "0..*" Student
    CourseService o-- "0..*" Course
    EnrollmentService o-- "0..*" Enrollment
    EnrollmentService --> StudentService
    EnrollmentService --> CourseService

    StudentService ..> IdGenerator
    CourseService ..> IdGenerator
    EnrollmentService ..> IdGenerator
    StudentService ..> InputValidator
    CourseService ..> InputValidator
    StudentService ..> EntityNotFoundException : throws
    StudentService ..> InvalidInputException : throws

    Main --> StudentService
    Main --> CourseService
    Main --> EnrollmentService
    Main ..> Trainer
```

**Reading the diagram**

- `<|--` means **inheritance**: `Student` and `Trainer` extend `Person`, and the custom exceptions extend `Exception`.
- `o--` means **aggregation**: each service keeps an `ArrayList` of its entities.
- `-->` means **association**: `EnrollmentService` uses `StudentService` and `CourseService` to check IDs, and `Main` calls all three services.
- `..>` means **dependency**: services use the static `IdGenerator` / `InputValidator` helpers. An `Enrollment` refers to a `Student` and a `Course` by ID.
- Visibility: `+` public, `-` private, `~` package-private (default).

## OOP concepts at a glance

| Concept | Where |
|---------|-------|
| Encapsulation | All entity fields are `private` and reached through getters and setters |
| Constructor overloading | `Student` (with or without email), `Enrollment` (with or without date) |
| Method overloading | `StudentService.addStudent(...)`, `StudentService.listStudents(...)` |
| Inheritance + `super` | `Student` / `Trainer` extend `Person` and call `super(...)` |
| Overriding / polymorphism | `getDisplayName()` in `Person`, `Student`, `Trainer` |
| Static members | `IdGenerator` counters and methods, `InputValidator` helpers |
| Access levels | `public` API, `private` state, package-private `isActiveStudent` / `isActiveCourse` |
| Custom exceptions | `EntityNotFoundException`, `InvalidInputException` |
| Collections | `ArrayList` for every in-memory store |

More detail: [docs/Design_Notes.md](docs/Design_Notes.md) · [docs/JVM_Basics.md](docs/JVM_Basics.md)
