package com.leavemanagement.model;

/**
 * Enumerates the categories of leave supported by the system, each with
 * its own default annual entitlement (in working days). Using an enum
 * with instance data lets us avoid scattered "magic numbers" and keeps
 * business rules in one place.
 */
public enum LeaveType {
    ANNUAL("Annual Leave", 21),
    SICK("Sick Leave", 10),
    MATERNITY("Maternity Leave", 90),
    PATERNITY("Paternity Leave", 7),
    CASUAL("Casual Leave", 5),
    UNPAID("Unpaid Leave", 0);

    private final String displayName;
    private final int defaultEntitlementDays;

    LeaveType(String displayName, int defaultEntitlementDays) {
        this.displayName = displayName;
        this.defaultEntitlementDays = defaultEntitlementDays;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDefaultEntitlementDays() {
        return defaultEntitlementDays;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
