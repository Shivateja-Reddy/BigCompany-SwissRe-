package com.bigcompany.model;

/**
 * Represents a salary policy violation for a manager.
 * Captures how much the manager earns less or more than allowed.
 */
public class SalaryViolation {

    private final Employee manager;
    private final double difference; // positive = how much off policy

    public SalaryViolation(Employee manager, double difference) {
        this.manager = manager;
        this.difference = difference;
    }

    public Employee getManager() {
        return manager;
    }

    public double getDifference() {
        return difference;
    }
}
