package com.airtribe.learntrack.service;

import com.airtribe.learntrack.entity.Course;
import com.airtribe.learntrack.exception.EntityNotFoundException;
import com.airtribe.learntrack.exception.InvalidInputException;
import com.airtribe.learntrack.util.IdGenerator;
import com.airtribe.learntrack.util.InputValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for managing courses. Data is kept in memory.
 */
public class CourseService {

    private final List<Course> courses = new ArrayList<>();

    public Course addCourse(String courseName, String description, int durationInWeeks)
            throws InvalidInputException {
        String name = InputValidator.requireNonBlank(courseName, "Course name");
        if (durationInWeeks <= 0) {
            throw new InvalidInputException("Duration must be greater than 0 weeks.");
        }
        String desc = InputValidator.isBlank(description) ? "" : description.trim();

        Course course = new Course(IdGenerator.getNextCourseId(), name, desc, durationInWeeks);
        courses.add(course);
        return course;
    }

    public Course findCourseById(int id) throws EntityNotFoundException {
        for (Course course : courses) {
            if (course.getId() == id) {
                return course;
            }
        }
        throw new EntityNotFoundException("Course", id);
    }

    public List<Course> listCourses() {
        return new ArrayList<>(courses);
    }

    /** Sets the active flag and returns the updated course. */
    public Course setCourseActive(int id, boolean active) throws EntityNotFoundException {
        Course course = findCourseById(id);
        course.setActive(active);
        return course;
    }

    /** Flips active/inactive and returns the updated course. */
    public Course toggleCourseActive(int id) throws EntityNotFoundException {
        Course course = findCourseById(id);
        course.setActive(!course.isActive());
        return course;
    }

    /** Package-private: used by EnrollmentService. */
    boolean isActiveCourse(int id) {
        try {
            return findCourseById(id).isActive();
        } catch (EntityNotFoundException e) {
            return false;
        }
    }
}
