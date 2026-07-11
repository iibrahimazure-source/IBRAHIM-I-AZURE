package com.leavemanagement.exception;

/** Thrown when attempting to register an employee ID that already exists. */
public class DuplicateEmployeeException extends Exception {
    public DuplicateEmployeeException(String message) {
        super(message);
    }
}
