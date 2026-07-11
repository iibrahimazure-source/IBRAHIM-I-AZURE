package com.leavemanagement.exception;

/** Thrown when a leave request has an illogical or invalid date range. */
public class InvalidLeaveDateException extends Exception {
    public InvalidLeaveDateException(String message) {
        super(message);
    }
}
