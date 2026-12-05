package com.airtribe.learntrack.service;

import com.airtribe.learntrack.entity.Student;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.util.IdGenerator;
import com.airtribe.learntrack.util.InputValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for managing students. Data is kept in memory.
 */
public class StudentService {

    private final List<Student> students = new ArrayList<>();

    /** Adds a student without an email (overloaded). */
    public Student addStudent(String firstName, String lastName, String batch) throws InvalidInputException {
        return addStudent(firstName, lastName, null, batch);
    }

    /** Adds a student with an optional email (overloaded). */
    public Student addStudent(String firstName, String lastName, String email, String batch)
            throws InvalidInputException {
        String first = InputValidator.requireNonBlank(firstName, "First name");
        String last = InputValidator.requireNonBlank(lastName, "Last name");
        String validEmail = InputValidator.validateOptionalEmail(email);
        String validBatch = InputValidator.requireNonBlank(batch, "Batch");

        Student student = new Student(IdGenerator.getNextStudentId(), first, last, validEmail, validBatch);
        students.add(student);
        return student;
    }

    public Student findStudentById(int id) throws EntityNotFoundException {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        throw new EntityNotFoundException("Student", id);
    }

    /** Returns all students. */
    public List<Student> listStudents() {
        return new ArrayList<>(students);
    }

    /** Returns only active (or only inactive) students (overloaded). */
    public List<Student> listStudents(boolean activeOnly) {
        List<Student> result = new ArrayList<>();
        for (Student student : students) {
            if (student.isActive() == activeOnly) {
                result.add(student);
            }
        }
        return result;
    }

    /** Updates name, email and batch. Blank values keep the existing value. */
    public Student updateStudent(int id, String firstName, String lastName, String email, String batch)
            throws EntityNotFoundException, InvalidInputException {
        Student student = findStudentById(id);
        if (!InputValidator.isBlank(firstName)) {
            student.setFirstName(firstName.trim());
        }
        if (!InputValidator.isBlank(lastName)) {
            student.setLastName(lastName.trim());
        }
        if (!InputValidator.isBlank(email)) {
            student.setEmail(InputValidator.validateOptionalEmail(email));
        }
        if (!InputValidator.isBlank(batch)) {
            student.setBatch(batch.trim());
        }
        return student;
    }

    /** Soft delete: marks the student inactive instead of removing them. */
    public void deactivateStudent(int id) throws EntityNotFoundException, InvalidInputException {
        Student student = findStudentById(id);
        if (!student.isActive()) {
            throw new InvalidInputException("Student " + id + " is already inactive.");
        }
        student.setActive(false);
    }

    /** Hard delete: removes the student from the list entirely. */
    public void removeStudent(int id) throws EntityNotFoundException {
        Student student = findStudentById(id);
        students.remove(student);
    }

    /** Package-private: used by other services in this package only. */
    boolean isActiveStudent(int id) {
        try {
            return findStudentById(id).isActive();
        } catch (EntityNotFoundException e) {
            return false;
        }
    }
}
