package com.bigcompany.model;

/**
 * Represents a reporting line that is too long.
 * Captures how many extra managers the employee has beyond the allowed 4.
 *
 * Assumption: "more than 4 managers between them and CEO" means
 * employees whose depth in hierarchy is greater than 5
 * (CEO at depth 1, so depth 6+ means 5+ managers above = more than 4 between).
 */
public class ReportingLineViolation {

    private final Employee employee;
    private final int managerCount;     // actual number of managers above
    private final int excessManagers;   // how many more than allowed (4)

    public ReportingLineViolation(Employee employee,
                                   int managerCount,
                                   int excessManagers) {
        this.employee = employee;
        this.managerCount = managerCount;
        this.excessManagers = excessManagers;
    }

    public Employee getEmployee() {
        return employee;
    }

    public int getManagerCount() {
        return managerCount;
    }

    public int getExcessManagers() {
        return excessManagers;
    }
}
