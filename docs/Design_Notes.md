# Design Notes

## Why `ArrayList` instead of an array?

- **Dynamic size.** We don't know how many students, courses or enrollments will be added. An array has a fixed length chosen at creation. An `ArrayList` grows automatically when you call `add()`.
- **Built-in operations.** `add`, `remove`, `size`, `isEmpty` and the enhanced `for` loop work out of the box. With arrays we'd have to write resize and shift-on-delete logic ourselves.
- **Type safety with generics.** `List<Student>` guarantees only `Student` objects go in, and nothing needs casting on the way out.
- **Coding to an interface.** Fields are declared as `List<...>` and built as `ArrayList`. The storage could later be swapped (for example to a `LinkedList` or a database-backed list) without changing callers.
- **Safe exposure.** `listStudents()` returns `new ArrayList<>(students)`, a copy, so the UI can't change the service's internal list by accident.

## Where static members are used, and why

| Location | Static member | Reason |
|----------|---------------|--------|
| `util.IdGenerator` | `private static int studentIdCounter`, `courseIdCounter`, `enrollmentIdCounter`, `trainerIdCounter` | There must be **one shared counter per entity type** for the whole app. If counters were instance fields, two `IdGenerator` objects would hand out duplicate IDs. |
| `util.IdGenerator` | `public static int getNextStudentId()` etc. | Stateless-to-the-caller helpers. No object is needed, so callers write `IdGenerator.getNextStudentId()`. The constructor is `private` so nobody can create an instance. |
| `util.InputValidator` | `static` `parseInt`, `requireNonBlank`, `validateOptionalEmail`, `isBlank`; `private static final Pattern EMAIL_PATTERN` | Pure utility functions with no per-object state. The regex is compiled **once** and reused, which is cheaper than compiling it on every call. |
| `ui.Main` | `private static final Scanner SCANNER`, the three service instances, `main(...)` | `main` must be static (the JVM calls it without creating an object). The scanner and services are created once and shared by every menu method. |

## Where inheritance is used, and what we gained

```
Person  (id, firstName, lastName, email, getDisplayName())
  ├── Student (batch, active)  -> overrides getDisplayName() to add batch
  └── Trainer (expertise)      -> overrides getDisplayName() to add "Trainer" + expertise
```

- **Reuse:** the `id/firstName/lastName/email` fields and their getters and setters are written once in `Person`. `Student` and `Trainer` get them for free.
- **`super` in constructors:** `Student(...)` and `Trainer(...)` call `super(id, firstName, lastName, email)` so `Person` sets up its own private fields. Encapsulation is kept, and subclasses never touch `Person`'s fields directly.
- **Polymorphism:** `Person trainer = new Trainer(...); trainer.getDisplayName();` calls `Trainer`'s version at runtime. Code can work with a general `Person` reference and still get type-specific behaviour.
- **Easy extension:** a new kind of person (for example `Mentor`) can be added by extending `Person`, without changing existing classes.

The custom exceptions use inheritance too. `EntityNotFoundException` and `InvalidInputException` extend `Exception`, so they are **checked** exceptions and the compiler forces callers to handle them.

## Access modifiers

- **`private`:** every entity field, internal service lists, `EnrollmentService.hasActiveEnrollment`, and the utility-class constructors.
- **`public`:** getters and setters, service API methods, and the exception constructors.
- **default (package-private):** `StudentService.isActiveStudent` and `CourseService.isActiveCourse`. Only `EnrollmentService`, in the same `service` package, needs them. The UI in another package can't call them.

## Overloading examples

- `Student(id, first, last, batch)` and `Student(id, first, last, email, batch)`: constructor overloading
- `Enrollment(id, studentId, courseId)` and `Enrollment(id, studentId, courseId, date)`
- `StudentService.addStudent(first, last, batch)` and `addStudent(first, last, email, batch)`
- `StudentService.listStudents()` and `listStudents(boolean activeOnly)`
- `EntityNotFoundException(String message)` and `EntityNotFoundException(String entity, int id)`

## Clean code choices

- `Main` only shows menus, reads input and calls services. Rules such as "can't enroll an inactive student" live in `EnrollmentService`.
- Each menu option maps to one short method (`addStudent`, `toggleCourse`, `enrollStudent`, ...).
- `runSafely(...)` keeps exception handling in one place, so it isn't repeated in every menu method.
- Names describe intent: `findCourseById`, `deactivateStudent`, `updateEnrollmentStatus`.
