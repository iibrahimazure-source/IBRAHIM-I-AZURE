package com.leavemanagement.model;

import java.time.LocalDate;

/**
 * A Manager is a special kind of Employee that is additionally permitted
 * to approve or reject leave requests. Demonstrates multi-level
 * INHERITANCE (Manager -> Employee -> Person) and overrides getRole()
 * to show POLYMORPHISM: code that holds a Person/Employee reference will
 * transparently print "Manager" instead of "Employee" for these objects.
 */
public class Manager extends Employee {

    private String officeLocation;

    public Manager(String id, String fullName, String email, String phoneNumber,
                    String department, String position, LocalDate dateOfHire,
                    String officeLocation) {
        super(id, fullName, email, phoneNumber, department, position, dateOfHire);
        this.officeLocation = officeLocation;
    }

    @Override
    public String getRole() {
        return "Manager";
    }

    public String getOfficeLocation() {
        return officeLocation;
    }

    public void setOfficeLocation(String officeLocation) {
        this.officeLocation = officeLocation;
    }
}
