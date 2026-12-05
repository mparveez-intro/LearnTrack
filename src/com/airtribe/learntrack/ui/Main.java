package com.airtribe.learntrack.ui;

import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.entity.Enrollment;
import com.airtribe.learntrack.entity.EnrollmentStatus;
import com.airtribe.learntrack.entity.Person;
import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.entity.Trainer;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.service.CourseService;
import com.airtribe.learntrack.service.EnrollmentService;
import com.airtribe.learntrack.service.StudentService;
import com.airtribe.learntrack.util.IdGenerator;
import com.airtribe.learntrack.util.InputValidator;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Menu-driven console UI for LearnTrack.
 * Only displays menus, reads input and calls service methods;
 * all business rules live in the service layer.
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);

    private static final StudentService STUDENT_SERVICE = new StudentService();
    private static final CourseService COURSE_SERVICE = new CourseService();
    private static final EnrollmentService ENROLLMENT_SERVICE =
            new EnrollmentService(STUDENT_SERVICE, COURSE_SERVICE);

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("   Welcome to LearnTrack - Student & Course Manager");
        System.out.println("==========================================");
        loadSampleData();
        try {
            runMainMenu();
        } catch (NoSuchElementException e) {
            // Input stream closed (e.g. Ctrl+D / end of piped input).
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    // ------------------------------------------------------------------
    // Main menu
    // ------------------------------------------------------------------

    private static void runMainMenu() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== MAIN MENU =====");
            System.out.println("1. Student Management");
            System.out.println("2. Course Management");
            System.out.println("3. Enrollment Management");
            System.out.println("0. Exit");
            int choice = readMenuChoice();
            switch (choice) {
                case 1 -> runStudentMenu();
                case 2 -> runCourseMenu();
                case 3 -> runEnrollmentMenu();
                case 0 -> running = false;
                default -> printInvalidOption();
            }
        }
    }

    // ------------------------------------------------------------------
    // Student menu
    // ------------------------------------------------------------------

    private static void runStudentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("----- Student Management -----");
            System.out.println("1. Add new student");
            System.out.println("2. View all students");
            System.out.println("3. Search student by ID");
            System.out.println("4. Update student");
            System.out.println("5. Deactivate student");
            System.out.println("0. Back");
            int choice = readMenuChoice();
            switch (choice) {
                case 1 -> runSafely(Main::addStudent);
                case 2 -> viewAllStudents();
                case 3 -> runSafely(Main::searchStudentById);
                case 4 -> runSafely(Main::updateStudent);
                case 5 -> runSafely(Main::deactivateStudent);
                case 0 -> back = true;
                default -> printInvalidOption();
            }
        }
    }

    private static void addStudent() throws InvalidInputException {
        String firstName = readLine("First name: ");
        String lastName = readLine("Last name: ");
        String email = readLine("Email (optional, press Enter to skip): ");
        String batch = readLine("Batch: ");

        Student student = InputValidator.isBlank(email)
                ? STUDENT_SERVICE.addStudent(firstName, lastName, batch)
                : STUDENT_SERVICE.addStudent(firstName, lastName, email, batch);
        System.out.println("Student added: " + student);
    }

    private static void viewAllStudents() {
        printList("Students", STUDENT_SERVICE.listStudents());
    }

    private static void searchStudentById() throws InvalidInputException, EntityNotFoundException {
        int id = readInt("Student ID: ");
        System.out.println(STUDENT_SERVICE.findStudentById(id));
    }

    private static void updateStudent() throws InvalidInputException, EntityNotFoundException {
        int id = readInt("Student ID: ");
        System.out.println("Current: " + STUDENT_SERVICE.findStudentById(id));
        System.out.println("(Press Enter to keep the current value)");
        String firstName = readLine("New first name: ");
        String lastName = readLine("New last name: ");
        String email = readLine("New email: ");
        String batch = readLine("New batch: ");
        Student updated = STUDENT_SERVICE.updateStudent(id, firstName, lastName, email, batch);
        System.out.println("Student updated: " + updated);
    }

    private static void deactivateStudent() throws InvalidInputException, EntityNotFoundException {
        int id = readInt("Student ID to deactivate: ");
        STUDENT_SERVICE.deactivateStudent(id);
        System.out.println("Student " + id + " has been deactivated.");
    }

    // ------------------------------------------------------------------
    // Course menu
    // ------------------------------------------------------------------

    private static void runCourseMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("----- Course Management -----");
            System.out.println("1. Add new course");
            System.out.println("2. View all courses");
            System.out.println("3. Activate / Deactivate a course");
            System.out.println("0. Back");
            int choice = readMenuChoice();
            switch (choice) {
                case 1 -> runSafely(Main::addCourse);
                case 2 -> viewAllCourses();
                case 3 -> runSafely(Main::toggleCourse);
                case 0 -> back = true;
                default -> printInvalidOption();
            }
        }
    }

    private static void addCourse() throws InvalidInputException {
        String name = readLine("Course name: ");
        String description = readLine("Description: ");
        int weeks = InputValidator.parsePositiveInt(readLine("Duration (weeks): "), "Duration");
        Course course = COURSE_SERVICE.addCourse(name, description, weeks);
        System.out.println("Course added: " + course);
    }

    private static void viewAllCourses() {
        printList("Courses", COURSE_SERVICE.listCourses());
    }

    private static void toggleCourse() throws InvalidInputException, EntityNotFoundException {
        int id = readInt("Course ID: ");
        Course course = COURSE_SERVICE.toggleCourseActive(id);
        System.out.println("Course is now " + (course.isActive() ? "ACTIVE" : "INACTIVE") + ": " + course);
    }

    // ------------------------------------------------------------------
    // Enrollment menu
    // ------------------------------------------------------------------

    private static void runEnrollmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("----- Enrollment Management -----");
            System.out.println("1. Enroll a student in a course");
            System.out.println("2. View enrollments for a student");
            System.out.println("3. View all enrollments");
            System.out.println("4. Mark enrollment as COMPLETED");
            System.out.println("5. Mark enrollment as CANCELLED");
            System.out.println("0. Back");
            int choice = readMenuChoice();
            switch (choice) {
                case 1 -> runSafely(Main::enrollStudent);
                case 2 -> runSafely(Main::viewEnrollmentsForStudent);
                case 3 -> printList("Enrollments", ENROLLMENT_SERVICE.listEnrollments());
                case 4 -> runSafely(() -> changeEnrollmentStatus(EnrollmentStatus.COMPLETED));
                case 5 -> runSafely(() -> changeEnrollmentStatus(EnrollmentStatus.CANCELLED));
                case 0 -> back = true;
                default -> printInvalidOption();
            }
        }
    }

    private static void enrollStudent() throws InvalidInputException, EntityNotFoundException {
        int studentId = readInt("Student ID: ");
        int courseId = readInt("Course ID: ");
        Enrollment enrollment = ENROLLMENT_SERVICE.enrollStudent(studentId, courseId);
        System.out.println("Enrolled successfully: " + enrollment);
    }

    private static void viewEnrollmentsForStudent() throws InvalidInputException, EntityNotFoundException {
        int studentId = readInt("Student ID: ");
        Student student = STUDENT_SERVICE.findStudentById(studentId);
        List<Enrollment> list = ENROLLMENT_SERVICE.listEnrollmentsForStudent(studentId);
        System.out.println("Enrollments for " + student.getDisplayName() + ":");
        if (list.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (Enrollment enrollment : list) {
            String courseName = COURSE_SERVICE.findCourseById(enrollment.getCourseId()).getCourseName();
            System.out.println("  " + enrollment + " | " + courseName);
        }
    }

    private static void changeEnrollmentStatus(EnrollmentStatus status)
            throws InvalidInputException, EntityNotFoundException {
        int enrollmentId = readInt("Enrollment ID: ");
        Enrollment updated = ENROLLMENT_SERVICE.updateEnrollmentStatus(enrollmentId, status);
        System.out.println("Enrollment updated: " + updated);
    }

    // ------------------------------------------------------------------
    // Input helpers & error handling
    // ------------------------------------------------------------------

    /** An action that may fail with one of our checked exceptions. */
    @FunctionalInterface
    private interface MenuAction {
        void run() throws InvalidInputException, EntityNotFoundException;
    }

    /** Runs a menu action and turns any failure into a friendly message. */
    private static void runSafely(MenuAction action) {
        try {
            action.run();
        } catch (InvalidInputException e) {
            System.out.println("Invalid input: " + e.getMessage());
        } catch (EntityNotFoundException e) {
            System.out.println("Not found: " + e.getMessage());
        } catch (NoSuchElementException e) {
            throw e; // input closed; let main() exit cleanly
        } catch (RuntimeException e) {
            System.out.println("Something went wrong: " + e.getMessage());
        }
    }

    private static int readMenuChoice() {
        String raw = readLine("Choose an option: ");
        try {
            return InputValidator.parseInt(raw, "Option");
        } catch (InvalidInputException e) {
            return -1; // treated as an invalid option
        }
    }

    private static int readInt(String prompt) throws InvalidInputException {
        return InputValidator.parseInt(readLine(prompt), "ID");
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine();
    }

    private static void printInvalidOption() {
        System.out.println("Option not found. Please choose one of the listed numbers.");
    }

    private static void printList(String title, List<?> items) {
        System.out.println("--- " + title + " (" + items.size() + ") ---");
        if (items.isEmpty()) {
            System.out.println("  (none)");
        }
        for (Object item : items) {
            System.out.println("  " + item);
        }
    }

    // ------------------------------------------------------------------
    // Sample data
    // ------------------------------------------------------------------

    /** Pre-loads a few records so the menus have something to show. */
    private static void loadSampleData() {
        try {
            STUDENT_SERVICE.addStudent("Asha", "Verma", "asha.verma@example.com", "B1");
            STUDENT_SERVICE.addStudent("Rahul", "Mehta", "B2");
            COURSE_SERVICE.addCourse("Core Java", "OOP, collections and exceptions", 8);
            COURSE_SERVICE.addCourse("Spring Boot", "Building REST APIs", 6);
        } catch (InvalidInputException e) {
            System.out.println("Could not load sample data: " + e.getMessage());
        }

        // Polymorphism demo: the same call resolves to different overrides.
        Person trainer = new Trainer(IdGenerator.getNextTrainerId(), "Neha", "Kapoor",
                "neha.kapoor@example.com", "Java");
        System.out.println("Today's trainer: " + trainer.getDisplayName());
        System.out.println("Sample data loaded: 2 students (IDs 1001-1002), 2 courses (IDs 101-102).");
    }
}
