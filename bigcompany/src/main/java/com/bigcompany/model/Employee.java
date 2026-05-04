package com.bigcompany.model;

/**
 * Represents an employee in the organization.
 * CEO is identified by having no managerId (null).
 *
 * Assumption: Employee IDs are integers, salaries are integers.
 * Assumption: Each employee has a unique ID.
 */
public class Employee {

    private final int id;
    private final String firstName;
    private final String lastName;
    private final int salary;
    private final Integer managerId; // null for CEO

    public Employee(int id, String firstName, String lastName,
                    int salary, Integer managerId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
        this.managerId = managerId;
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public int getSalary() {
        return salary;
    }

    public Integer getManagerId() {
        return managerId;
    }

    public boolean isCeo() {
        return managerId == null;
    }

    @Override
    public String toString() {
        return "Employee{id=" + id
                + ", name='" + getFullName() + "'"
                + ", salary=" + salary
                + ", managerId=" + managerId + "}";
    }
}
