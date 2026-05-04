package com.bigcompany.service;

import com.bigcompany.model.AnalysisResult;
import com.bigcompany.model.Employee;
import com.bigcompany.model.ReportingLineViolation;
import com.bigcompany.model.SalaryViolation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Core service that performs organizational analysis.
 *
 * Salary policy rules:
 *   - Manager must earn AT LEAST 20% more than average salary of direct subordinates
 *   - Manager must earn NO MORE THAN 50% more than average salary of direct subordinates
 *
 * Reporting line rule:
 *   - An employee should NOT have more than 4 managers between them and the CEO
 *
 * Assumptions:
 *   - "Direct subordinates" means only immediate reports (not the whole subtree)
 *   - Managers with no subordinates are not evaluated for salary policy
 *   - CEO is not evaluated for salary policy (no manager above)
 *   - "Managers between employee and CEO" excludes CEO and the employee themselves
 *     e.g. CEO -> A -> B -> C -> D -> E: E has 4 managers (A,B,C,D) — exactly at limit
 *     CEO -> A -> B -> C -> D -> E -> F: F has 5 managers — 1 too many
 */
public class OrgAnalysisService {

    private static final double MIN_SALARY_RATIO = 1.20; // at least 20% more
    private static final double MAX_SALARY_RATIO = 1.50; // no more than 50% more
    private static final int MAX_MANAGERS_ALLOWED = 4;

    /**
     * Performs the full organizational analysis.
     *
     * @param employees list of all employees
     * @return analysis result containing all violations found
     */
    public AnalysisResult analyze(List<Employee> employees) {
        // Build a lookup map: employeeId -> Employee
        Map<Integer, Employee> employeeMap = employees.stream()
                .collect(Collectors.toMap(Employee::getId, e -> e));

        // Build subordinate map: managerId -> list of direct subordinates
        Map<Integer, List<Employee>> subordinatesMap = employees.stream()
                .filter(e -> e.getManagerId() != null)
                .collect(Collectors.groupingBy(Employee::getManagerId));

        List<SalaryViolation> underpaid = new ArrayList<>();
        List<SalaryViolation> overpaid = new ArrayList<>();
        List<ReportingLineViolation> longLines = new ArrayList<>();

        for (Employee employee : employees) {
            // Check salary violations for managers only
            if (subordinatesMap.containsKey(employee.getId())) {
                checkSalaryPolicy(employee,
                        subordinatesMap.get(employee.getId()),
                        underpaid, overpaid);
            }

            // Check reporting line length for all non-CEO employees
            if (!employee.isCeo()) {
                checkReportingLine(employee, employeeMap, longLines);
            }
        }

        return new AnalysisResult(underpaid, overpaid, longLines);
    }

    /**
     * Checks if a manager's salary complies with the salary policy.
     * Adds a violation to underpaid or overpaid lists if policy is breached.
     */
    private void checkSalaryPolicy(Employee manager,
                                    List<Employee> subordinates,
                                    List<SalaryViolation> underpaid,
                                    List<SalaryViolation> overpaid) {

        double avgSubordinateSalary = subordinates.stream()
                .mapToInt(Employee::getSalary)
                .average()
                .orElse(0);

        double minAllowed = avgSubordinateSalary * MIN_SALARY_RATIO;
        double maxAllowed = avgSubordinateSalary * MAX_SALARY_RATIO;
        double managerSalary = manager.getSalary();

        if (managerSalary < minAllowed) {
            double shortfall = minAllowed - managerSalary;
            underpaid.add(new SalaryViolation(manager, shortfall));

        } else if (managerSalary > maxAllowed) {
            double excess = managerSalary - maxAllowed;
            overpaid.add(new SalaryViolation(manager, excess));
        }
    }

    /**
     * Counts the number of managers between an employee and the CEO.
     * Adds a violation if there are more than 4 managers in the chain.
     *
     * Traverses up the hierarchy counting managers until CEO is reached.
     * Guards against circular references to prevent infinite loops.
     */
    private void checkReportingLine(Employee employee,
                                     Map<Integer, Employee> employeeMap,
                                     List<ReportingLineViolation> longLines) {

        int managerCount = 0;
        Integer currentManagerId = employee.getManagerId();

        // Walk up the hierarchy until we reach CEO (null managerId)
        while (currentManagerId != null) {
            Employee currentManager = employeeMap.get(currentManagerId);

            if (currentManager == null) {
                // Defensive: manager ID not found — stop traversal
                break;
            }

            managerCount++;
            currentManagerId = currentManager.getManagerId();
        }

        if (managerCount > MAX_MANAGERS_ALLOWED) {
            int excess = managerCount - MAX_MANAGERS_ALLOWED;
            longLines.add(new ReportingLineViolation(
                    employee, managerCount, excess));
        }
    }
}
