package com.leavemanagement.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a single application for leave made by an {@link Employee}.
 * Encapsulates all fields privately and exposes controlled behaviour
 * through methods such as {@link #getNumberOfDays()}.
 */
public class LeaveRequest {

    private final String requestId;
    private final Employee employee;
    private final LeaveType leaveType;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String reason;
    private final LocalDate dateApplied;
    private LeaveStatus status;
    private String reviewerComments;
    private String reviewedBy;

    public LeaveRequest(String requestId, Employee employee, LeaveType leaveType,
                         LocalDate startDate, LocalDate endDate, String reason) {
        this.requestId = requestId;
        this.employee = employee;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.dateApplied = LocalDate.now();
        this.status = LeaveStatus.PENDING;
        this.reviewerComments = "";
        this.reviewedBy = "";
    }

    /** Inclusive day count between start and end date. */
    public long getNumberOfDays() {
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    public String getRequestId() {
        return requestId;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getReason() {
        return reason;
    }

    public LocalDate getDateApplied() {
        return dateApplied;
    }

    public LeaveStatus getStatus() {
        return status;
    }

    public void setStatus(LeaveStatus status) {
        this.status = status;
    }

    public String getReviewerComments() {
        return reviewerComments;
    }

    public void setReviewerComments(String reviewerComments) {
        this.reviewerComments = reviewerComments;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%d day(s)) - %s",
                requestId, employee.getFullName(), leaveType, getNumberOfDays(), status);
    }
}
