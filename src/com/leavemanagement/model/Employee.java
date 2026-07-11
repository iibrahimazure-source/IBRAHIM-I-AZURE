package com.leavemanagement.model;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

/**
 * Represents a regular staff member. Extends {@link Person}, demonstrating
 * INHERITANCE. Each employee owns a private map of remaining leave-day
 * balances per {@link LeaveType} (further ENCAPSULATION - the map itself
 * is never exposed for direct mutation from outside the class).
 */
public class Employee extends Person {

    private String department;
    private String position;
    private LocalDate dateOfHire;
    private final Map<LeaveType, Double> leaveBalances;

    public Employee(String id, String fullName, String email, String phoneNumber,
                     String department, String position, LocalDate dateOfHire) {
        super(id, fullName, email, phoneNumber);
        this.department = department;
        this.position = position;
        this.dateOfHire = dateOfHire;
        this.leaveBalances = new EnumMap<>(LeaveType.class);
        for (LeaveType type : LeaveType.values()) {
            leaveBalances.put(type, (double) type.getDefaultEntitlementDays());
        }
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public LocalDate getDateOfHire() {
        return dateOfHire;
    }

    public double getLeaveBalance(LeaveType type) {
        return leaveBalances.getOrDefault(type, 0.0);
    }

    /** Package-private mutator used only by the service layer's business logic. */
    public void deductLeaveBalance(LeaveType type, double days) {
        double current = getLeaveBalance(type);
        leaveBalances.put(type, current - days);
    }

    public void restoreLeaveBalance(LeaveType type, double days) {
        double current = getLeaveBalance(type);
        leaveBalances.put(type, current + days);
    }

    public Map<LeaveType, Double> getAllLeaveBalances() {
        // Return a defensive copy so external code cannot bypass business rules.
        return new EnumMap<>(leaveBalances);
    }
}
