package com.airtribe.learntrack.util;

/**
 * Generates unique, auto-incrementing IDs for each entity type.
 * All state is static because there must be exactly one counter per entity
 * type for the whole application.
 */
public final class IdGenerator {

    private static int studentIdCounter = 1000;
    private static int courseIdCounter = 100;
    private static int enrollmentIdCounter = 1;
    private static int trainerIdCounter = 500;

    /** Utility class: no instances. */
    private IdGenerator() {
    }

    public static int getNextStudentId() {
        return ++studentIdCounter;
    }

    public static int getNextCourseId() {
        return ++courseIdCounter;
    }

    public static int getNextEnrollmentId() {
        return enrollmentIdCounter++;
    }

    public static int getNextTrainerId() {
        return ++trainerIdCounter;
    }
}
