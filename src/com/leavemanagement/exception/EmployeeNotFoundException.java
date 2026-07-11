package com.leavemanagement.exception;

/** Thrown when an operation references an employee ID that does not exist. */
public class EmployeeNotFoundException extends Exception {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
