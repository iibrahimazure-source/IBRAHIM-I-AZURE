package com.leavemanagement.model;

/**
 * Abstract base class representing a person in the system.
 * Demonstrates ABSTRACTION (cannot be instantiated directly, defines a
 * contract via the abstract getRole() method) and ENCAPSULATION
 * (all fields are private, accessed only through getters/setters).
 */
public abstract class Person {

    private String id;
    private String fullName;
    private String email;
    private String phoneNumber;

    public Person(String id, String fullName, String email, String phoneNumber) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // Every concrete subclass must state its own role in the organisation.
    // This is overridden differently by Employee and Manager, demonstrating
    // POLYMORPHISM when Person references are used generically.
    public abstract String getRole();

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s", fullName, id, getRole());
    }
}
