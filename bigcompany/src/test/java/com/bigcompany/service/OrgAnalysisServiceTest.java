package com.bigcompany.service;

import com.bigcompany.model.AnalysisResult;
import com.bigcompany.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OrgAnalysisService.
 *
 * Tests cover:
 * - Underpaid manager detection
 * - Overpaid manager detection
 * - Compliant manager (no violation)
 * - Long reporting line detection
 * - Edge cases: CEO only, no violations, boundary values
 */
class OrgAnalysisServiceTest {

    private OrgAnalysisService service;

    @BeforeEach
    void setUp() {
        service = new OrgAnalysisService();
    }

    // ══════════════════════════════════════════
    // SALARY POLICY TESTS
    // ══════════════════════════════════════════

    @Test
    @DisplayName("Manager earning exactly 20% more than avg subordinates - compliant")
    void managerEarningExactly20PercentMore_shouldBeCompliant() {
        // avg subordinate = 50000, manager needs at least 60000 (20% more)
        Employee ceo = new Employee(1, "Joe", "CEO", 60000, null);
        Employee subordinate1 = new Employee(2, "Alice", "Dev", 50000, 1);
        Employee subordinate2 = new Employee(3, "Bob", "Dev", 50000, 1);
        // avg = 50000, manager earns 60000 = exactly 20% more

        List<Employee> employees = Arrays.asList(ceo, subordinate1, subordinate2);
        AnalysisResult result = service.analyze(employees);

        assertTrue(result.getUnderpaidManagers().isEmpty(),
                "Manager earning exactly 20% more should NOT be underpaid");
        assertTrue(result.getOverpaidManagers().isEmpty(),
                "Manager earning exactly 20% more should NOT be overpaid");
    }

    @Test
    @DisplayName("Manager earning less than 20% more than avg subordinates - underpaid")
    void managerEarningLessThan20PercentMore_shouldBeUnderpaid() {
        // avg subordinate = 50000, manager earns 55000 (only 10% more — below 20%)
        Employee manager = new Employee(1, "Joe", "Manager", 55000, null);
        Employee sub1 = new Employee(2, "Alice", "Dev", 50000, 1);
        Employee sub2 = new Employee(3, "Bob", "Dev", 50000, 1);

        List<Employee> employees = Arrays.asList(manager, sub1, sub2);
        AnalysisResult result = service.analyze(employees);

        assertEquals(1, result.getUnderpaidManagers().size(),
                "Should detect one underpaid manager");

        double shortfall = result.getUnderpaidManagers().get(0).getDifference();
        // min allowed = 50000 * 1.20 = 60000, manager earns 55000
        // shortfall = 60000 - 55000 = 5000
        assertEquals(5000.0, shortfall, 0.01,
                "Shortfall should be 5000");
    }

    @Test
    @DisplayName("Manager earning more than 50% more than avg subordinates - overpaid")
    void managerEarningMoreThan50PercentMore_shouldBeOverpaid() {
        // avg subordinate = 50000, max allowed = 75000 (50% more)
        // manager earns 80000 — too much!
        Employee manager = new Employee(1, "Joe", "Manager", 80000, null);
        Employee sub1 = new Employee(2, "Alice", "Dev", 50000, 1);
        Employee sub2 = new Employee(3, "Bob", "Dev", 50000, 1);

        List<Employee> employees = Arrays.asList(manager, sub1, sub2);
        AnalysisResult result = service.analyze(employees);

        assertEquals(1, result.getOverpaidManagers().size(),
                "Should detect one overpaid manager");

        double excess = result.getOverpaidManagers().get(0).getDifference();
        // max allowed = 50000 * 1.50 = 75000, manager earns 80000
        // excess = 80000 - 75000 = 5000
        assertEquals(5000.0, excess, 0.01,
                "Excess should be 5000");
    }

    @Test
    @DisplayName("Manager earning exactly 50% more than avg subordinates - compliant")
    void managerEarningExactly50PercentMore_shouldBeCompliant() {
        // avg subordinate = 50000, manager earns 75000 (exactly 50% more)
        Employee manager = new Employee(1, "Joe", "Manager", 75000, null);
        Employee sub1 = new Employee(2, "Alice", "Dev", 50000, 1);
        Employee sub2 = new Employee(3, "Bob", "Dev", 50000, 1);

        List<Employee> employees = Arrays.asList(manager, sub1, sub2);
        AnalysisResult result = service.analyze(employees);

        assertTrue(result.getUnderpaidManagers().isEmpty(),
                "Manager at exactly 50% more should NOT be underpaid");
        assertTrue(result.getOverpaidManagers().isEmpty(),
                "Manager at exactly 50% more should NOT be overpaid");
    }

    @Test
    @DisplayName("Manager with no subordinates - not evaluated for salary policy")
    void managerWithNoSubordinates_shouldNotBeEvaluated() {
        Employee ceo = new Employee(1, "Joe", "CEO", 100000, null);

        List<Employee> employees = Collections.singletonList(ceo);
        AnalysisResult result = service.analyze(employees);

        assertTrue(result.getUnderpaidManagers().isEmpty());
        assertTrue(result.getOverpaidManagers().isEmpty());
    }

    @Test
    @DisplayName("Multiple managers with mixed violations")
    void multipleManagersWithMixedViolations_shouldDetectAll() {
        // CEO (id=1) earns 200000 - way over average of 50000, but no parent to report
        // Manager (id=2) earns 55000 - avg subordinates=50000, needs min 60000 (underpaid)
        // Manager (id=3) earns 80000 - avg subordinates=50000, max allowed=75000 (overpaid)
        Employee ceo = new Employee(1, "CEO", "Boss", 200000, null);
        Employee underpaidMgr = new Employee(2, "Under", "Paid", 55000, 1);
        Employee overpaidMgr = new Employee(3, "Over", "Paid", 80000, 1);
        Employee sub1 = new Employee(4, "Alice", "Dev", 50000, 2);
        Employee sub2 = new Employee(5, "Bob", "Dev", 50000, 2);
        Employee sub3 = new Employee(6, "Carol", "Dev", 50000, 3);
        Employee sub4 = new Employee(7, "Dave", "Dev", 50000, 3);

        List<Employee> employees = Arrays.asList(
                ceo, underpaidMgr, overpaidMgr, sub1, sub2, sub3, sub4);
        AnalysisResult result = service.analyze(employees);

        assertEquals(1, result.getUnderpaidManagers().size());
        assertEquals(1, result.getOverpaidManagers().size());
        assertEquals("Under Paid",
                result.getUnderpaidManagers().get(0).getManager().getFullName());
        assertEquals("Over Paid",
                result.getOverpaidManagers().get(0).getManager().getFullName());
    }

    @Test
    @DisplayName("Average salary calculation with multiple subordinates of different salaries")
    void averageSalaryCalculation_shouldUseCorrectAverage() {
        // Subordinates: 30000, 40000, 50000 -> avg = 40000
        // Min allowed = 40000 * 1.20 = 48000
        // Manager earns 47000 -> underpaid by 1000
        Employee manager = new Employee(1, "Joe", "Manager", 47000, null);
        Employee sub1 = new Employee(2, "A", "Dev", 30000, 1);
        Employee sub2 = new Employee(3, "B", "Dev", 40000, 1);
        Employee sub3 = new Employee(4, "C", "Dev", 50000, 1);

        List<Employee> employees = Arrays.asList(manager, sub1, sub2, sub3);
        AnalysisResult result = service.analyze(employees);

        assertEquals(1, result.getUnderpaidManagers().size());
        assertEquals(1000.0,
                result.getUnderpaidManagers().get(0).getDifference(), 0.01);
    }

    // ══════════════════════════════════════════
    // REPORTING LINE TESTS
    // ══════════════════════════════════════════

    @Test
    @DisplayName("Employee with exactly 4 managers - compliant")
    void employeeWithExactly4Managers_shouldBeCompliant() {
        // CEO -> M1 -> M2 -> M3 -> M4 -> Employee
        // Employee has 4 managers above (M1,M2,M3,M4) — exactly at limit
        Employee ceo = new Employee(1, "CEO", "Boss", 100000, null);
        Employee m1  = new Employee(2, "M1", "Mgr", 80000, 1);
        Employee m2  = new Employee(3, "M2", "Mgr", 70000, 2);
        Employee m3  = new Employee(4, "M3", "Mgr", 60000, 3);
        Employee m4  = new Employee(5, "M4", "Mgr", 50000, 4);
        Employee emp = new Employee(6, "Emp", "Dev", 40000, 5);

        List<Employee> employees = Arrays.asList(ceo, m1, m2, m3, m4, emp);
        AnalysisResult result = service.analyze(employees);

        assertTrue(result.getLongReportingLines().isEmpty(),
                "Employee with exactly 4 managers should NOT be flagged");
    }

    @Test
    @DisplayName("Employee with 5 managers - reporting line too long by 1")
    void employeeWith5Managers_shouldBeDetected() {
        // CEO -> M1 -> M2 -> M3 -> M4 -> M5 -> Employee
        // Employee has 5 managers — 1 too many
        Employee ceo = new Employee(1, "CEO", "Boss", 100000, null);
        Employee m1  = new Employee(2, "M1", "Mgr", 80000, 1);
        Employee m2  = new Employee(3, "M2", "Mgr", 70000, 2);
        Employee m3  = new Employee(4, "M3", "Mgr", 60000, 3);
        Employee m4  = new Employee(5, "M4", "Mgr", 50000, 4);
        Employee m5  = new Employee(6, "M5", "Mgr", 45000, 5);
        Employee emp = new Employee(7, "Emp", "Dev", 40000, 6);

        List<Employee> employees = Arrays.asList(ceo, m1, m2, m3, m4, m5, emp);
        AnalysisResult result = service.analyze(employees);

        assertEquals(1, result.getLongReportingLines().size(),
                "Should detect one long reporting line violation");
        assertEquals(5,
                result.getLongReportingLines().get(0).getManagerCount(),
                "Should report 5 managers above");
        assertEquals(1,
                result.getLongReportingLines().get(0).getExcessManagers(),
                "Should report 1 excess manager");
        assertEquals("Emp Dev",
                result.getLongReportingLines().get(0).getEmployee().getFullName());
    }

    @Test
    @DisplayName("Employee with 6 managers - reporting line too long by 2")
    void employeeWith6Managers_shouldReportExcess2() {
        Employee ceo = new Employee(1, "CEO", "Boss", 100000, null);
        Employee m1  = new Employee(2, "M1", "Mgr", 90000, 1);
        Employee m2  = new Employee(3, "M2", "Mgr", 80000, 2);
        Employee m3  = new Employee(4, "M3", "Mgr", 70000, 3);
        Employee m4  = new Employee(5, "M4", "Mgr", 60000, 4);
        Employee m5  = new Employee(6, "M5", "Mgr", 50000, 5);
        Employee m6  = new Employee(7, "M6", "Mgr", 45000, 6);
        Employee emp = new Employee(8, "Emp", "Dev", 40000, 7);

        List<Employee> employees = Arrays.asList(ceo,m1,m2,m3,m4,m5,m6,emp);
        AnalysisResult result = service.analyze(employees);

        assertEquals(1, result.getLongReportingLines().size());
        assertEquals(6, result.getLongReportingLines().get(0).getManagerCount());
        assertEquals(2, result.getLongReportingLines().get(0).getExcessManagers());
    }

    @Test
    @DisplayName("Direct report to CEO has 1 manager - compliant")
    void directReportToCeo_shouldBeCompliant() {
        Employee ceo = new Employee(1, "CEO", "Boss", 100000, null);
        Employee emp = new Employee(2, "Alice", "Dev", 50000, 1);

        List<Employee> employees = Arrays.asList(ceo, emp);
        AnalysisResult result = service.analyze(employees);

        assertTrue(result.getLongReportingLines().isEmpty());
    }

    @Test
    @DisplayName("CEO only - no violations")
    void ceoOnly_shouldHaveNoViolations() {
        Employee ceo = new Employee(1, "Joe", "CEO", 100000, null);

        AnalysisResult result = service.analyze(
                Collections.singletonList(ceo));

        assertTrue(result.getUnderpaidManagers().isEmpty());
        assertTrue(result.getOverpaidManagers().isEmpty());
        assertTrue(result.getLongReportingLines().isEmpty());
    }

    @Test
    @DisplayName("No violations in well-structured organization")
    void wellStructuredOrg_shouldHaveNoViolations() {
        // CEO earns 100000
        // Manager earns 75000 (avg sub = 50000, 50% more — exactly at max limit)
        // Subordinates earn 50000
        Employee ceo = new Employee(1, "Joe", "CEO", 100000, null);
        Employee mgr = new Employee(2, "Jane", "Mgr", 72000, 1);
        // avg = 60000, 72000 = 20% more exactly — at min limit
        Employee sub1 = new Employee(3, "Alice", "Dev", 60000, 2);
        Employee sub2 = new Employee(4, "Bob", "Dev", 60000, 2);

        List<Employee> employees = Arrays.asList(ceo, mgr, sub1, sub2);
        AnalysisResult result = service.analyze(employees);

        assertTrue(result.getUnderpaidManagers().isEmpty());
        assertTrue(result.getOverpaidManagers().isEmpty());
        assertTrue(result.getLongReportingLines().isEmpty());
    }

    @Test
    @DisplayName("Multiple employees with long reporting lines")
    void multipleEmployeesWithLongLines_shouldDetectAll() {
        Employee ceo = new Employee(1, "CEO", "Boss", 100000, null);
        Employee m1  = new Employee(2, "M1",  "Mgr",  90000, 1);
        Employee m2  = new Employee(3, "M2",  "Mgr",  80000, 2);
        Employee m3  = new Employee(4, "M3",  "Mgr",  70000, 3);
        Employee m4  = new Employee(5, "M4",  "Mgr",  60000, 4);
        Employee m5  = new Employee(6, "M5",  "Mgr",  50000, 5);
        Employee e1  = new Employee(7, "E1",  "Dev",  40000, 6); // 5 managers
        Employee e2  = new Employee(8, "E2",  "Dev",  40000, 6); // 5 managers

        List<Employee> employees = Arrays.asList(ceo,m1,m2,m3,m4,m5,e1,e2);
        AnalysisResult result = service.analyze(employees);

        assertEquals(2, result.getLongReportingLines().size(),
                "Both employees should be flagged");
    }
}
