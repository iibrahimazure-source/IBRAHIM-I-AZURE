package com.leavemanagement.exception;

/** Thrown when an employee applies for more leave days than their remaining balance allows. */
public class InsufficientLeaveBalanceException extends Exception {
    public InsufficientLeaveBalanceException(String message) {
        super(message);
    }
}
