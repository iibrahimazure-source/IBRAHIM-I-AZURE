package com.leavemanagement.service;

import com.leavemanagement.exception.*;
import com.leavemanagement.model.*;

import java.time.LocalDate;
import java.util.*;

/**
 * Central service class holding all business logic for the Employee Leave
 * Management System. Demonstrates use of COLLECTIONS (LinkedHashMap,
 * ArrayList), MODULAR PROGRAMMING (each operation is a focused method),
 * and EXCEPTION HANDLING (validation performed before state changes,
 * with meaningful custom exceptions thrown on invalid input).
 */
public class LeaveManagementService {

    private final Map<String, Employee> employees = new LinkedHashMap<>();
    private final List<LeaveRequest> leaveRequests = new ArrayList<>();

    private int employeeSequence = 1;
    private int requestSequence = 1;

    public String nextEmployeeId() {
        return String.format("EMP%03d", employeeSequence);
    }

    public String nextRequestId() {
        return String.format("REQ%04d", requestSequence);
    }

    // ---------------------------------------------------------------
    // Employee management
    // ---------------------------------------------------------------

    public Employee registerEmployee(String fullName, String email, String phoneNumber,
                                      String department, String position, LocalDate dateOfHire,
                                      boolean isManager, String officeLocation)
            throws DuplicateEmployeeException {

        String id = nextEmployeeId();
        if (employees.containsKey(id)) {
            throw new DuplicateEmployeeException("Employee ID " + id + " already exists.");
        }

        Employee employee = isManager
                ? new Manager(id, fullName, email, phoneNumber, department, position, dateOfHire, officeLocation)
                : new Employee(id, fullName, email, phoneNumber, department, position, dateOfHire);

        employees.put(id, employee);
        employeeSequence++;
        return employee;
    }

    public void removeEmployee(String employeeId) throws EmployeeNotFoundException {
        if (!employees.containsKey(employeeId)) {
            throw new EmployeeNotFoundException("No employee found with ID " + employeeId);
        }
        employees.remove(employeeId);
    }

    public Employee findEmployee(String employeeId) throws EmployeeNotFoundException {
        Employee employee = employees.get(employeeId);
        if (employee == null) {
            throw new EmployeeNotFoundException("No employee found with ID " + employeeId);
        }
        return employee;
    }

    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }

    public List<Manager> getAllManagers() {
        List<Manager> managers = new ArrayList<>();
        for (Employee e : employees.values()) {
            if (e instanceof Manager) {
                managers.add((Manager) e);
            }
        }
        return managers;
    }

    // ---------------------------------------------------------------
    // Leave application workflow
    // ---------------------------------------------------------------

    public LeaveRequest applyForLeave(String employeeId, LeaveType type,
                                       LocalDate startDate, LocalDate endDate, String reason)
            throws EmployeeNotFoundException, InvalidLeaveDateException, InsufficientLeaveBalanceException {

        Employee employee = findEmployee(employeeId);

        if (startDate == null || endDate == null) {
            throw new InvalidLeaveDateException("Start date and end date must both be provided.");
        }
        if (endDate.isBefore(startDate)) {
            throw new InvalidLeaveDateException("End date cannot be before the start date.");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new InvalidLeaveDateException("Start date cannot be in the past.");
        }

        long requestedDays = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        double balance = employee.getLeaveBalance(type);

        if (type != LeaveType.UNPAID && requestedDays > balance) {
            throw new InsufficientLeaveBalanceException(String.format(
                    "%s only has %.0f day(s) of %s remaining, but requested %d day(s).",
                    employee.getFullName(), balance, type.getDisplayName(), requestedDays));
        }

        String requestId = nextRequestId();
        LeaveRequest request = new LeaveRequest(requestId, employee, type, startDate, endDate, reason);
        leaveRequests.add(request);
        requestSequence++;

        // Tentatively hold the days pending approval so double-booking is prevented.
        if (type != LeaveType.UNPAID) {
            employee.deductLeaveBalance(type, requestedDays);
        }

        return request;
    }

    public void approveLeave(String requestId, String reviewerName, String comments)
            throws EmployeeNotFoundException {
        LeaveRequest request = findRequest(requestId);
        request.setStatus(LeaveStatus.APPROVED);
        request.setReviewedBy(reviewerName);
        request.setReviewerComments(comments);
    }

    public void rejectLeave(String requestId, String reviewerName, String comments)
            throws EmployeeNotFoundException {
        LeaveRequest request = findRequest(requestId);
        // Rejected leave restores the previously held balance.
        if (request.getLeaveType() != LeaveType.UNPAID) {
            request.getEmployee().restoreLeaveBalance(request.getLeaveType(), request.getNumberOfDays());
        }
        request.setStatus(LeaveStatus.REJECTED);
        request.setReviewedBy(reviewerName);
        request.setReviewerComments(comments);
    }

    private LeaveRequest findRequest(String requestId) throws EmployeeNotFoundException {
        for (LeaveRequest r : leaveRequests) {
            if (r.getRequestId().equals(requestId)) {
                return r;
            }
        }
        throw new EmployeeNotFoundException("No leave request found with ID " + requestId);
    }

    public List<LeaveRequest> getPendingRequests() {
        List<LeaveRequest> pending = new ArrayList<>();
        for (LeaveRequest r : leaveRequests) {
            if (r.getStatus() == LeaveStatus.PENDING) {
                pending.add(r);
            }
        }
        return pending;
    }

    public List<LeaveRequest> getAllRequests() {
        return new ArrayList<>(leaveRequests);
    }

    public List<LeaveRequest> getRequestsForEmployee(String employeeId) {
        List<LeaveRequest> result = new ArrayList<>();
        for (LeaveRequest r : leaveRequests) {
            if (r.getEmployee().getId().equals(employeeId)) {
                result.add(r);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------
    // Reporting
    // ---------------------------------------------------------------

    public int countByStatus(LeaveStatus status) {
        int count = 0;
        for (LeaveRequest r : leaveRequests) {
            if (r.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    /** Loads a few sample records so the GUI is not empty on first launch. */
    public void loadSampleData() {
        try {
            registerEmployee("Ama Serwaa", "ama.serwaa@company.com", "0244000111",
                    "Human Resources", "HR Officer", LocalDate.of(2021, 3, 15), false, null);
            registerEmployee("Kwabena Owusu", "kwabena.owusu@company.com", "0244000222",
                    "Finance", "Accountant", LocalDate.of(2019, 6, 1), false, null);
            registerEmployee("Efua Mensah", "efua.mensah@company.com", "0244000333",
                    "Operations", "Operations Manager", LocalDate.of(2017, 1, 10), true, "Head Office - Ho");

            applyForLeave("EMP001", LeaveType.ANNUAL,
                    LocalDate.now().plusDays(5), LocalDate.now().plusDays(9), "Family vacation");
            applyForLeave("EMP002", LeaveType.SICK,
                    LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "Medical appointment");
        } catch (Exception e) {
            // Sample data is best-effort only; ignore failures silently at startup.
        }
    }
}
