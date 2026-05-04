package com.bigcompany.reporter;

import com.bigcompany.model.AnalysisResult;
import com.bigcompany.model.ReportingLineViolation;
import com.bigcompany.model.SalaryViolation;

/**
 * Prints the analysis results to the console in a readable format.
 */
public class ConsoleReporter {

    /**
     * Prints all analysis results to System.out.
     *
     * @param result the analysis result to report
     */
    public void report(AnalysisResult result) {
        printSalaryUnderpaid(result);
        printSalaryOverpaid(result);
        printLongReportingLines(result);
        printSummary(result);
    }

    private void printSalaryUnderpaid(AnalysisResult result) {
        System.out.println("========================================");
        System.out.println("  MANAGERS EARNING LESS THAN REQUIRED  ");
        System.out.println("========================================");

        if (result.getUnderpaidManagers().isEmpty()) {
            System.out.println("  None found.");
        } else {
            for (SalaryViolation violation : result.getUnderpaidManagers()) {
                System.out.printf("  %-30s | Salary: %,8.0f | Should earn %.0f more%n",
                        violation.getManager().getFullName(),
                        (double) violation.getManager().getSalary(),
                        violation.getDifference());
            }
        }
        System.out.println();
    }

    private void printSalaryOverpaid(AnalysisResult result) {
        System.out.println("========================================");
        System.out.println("  MANAGERS EARNING MORE THAN ALLOWED   ");
        System.out.println("========================================");

        if (result.getOverpaidManagers().isEmpty()) {
            System.out.println("  None found.");
        } else {
            for (SalaryViolation violation : result.getOverpaidManagers()) {
                System.out.printf("  %-30s | Salary: %,8.0f | Earns %.0f too much%n",
                        violation.getManager().getFullName(),
                        (double) violation.getManager().getSalary(),
                        violation.getDifference());
            }
        }
        System.out.println();
    }

    private void printLongReportingLines(AnalysisResult result) {
        System.out.println("========================================");
        System.out.println("  EMPLOYEES WITH TOO LONG REPORTING LINE");
        System.out.println("========================================");

        if (result.getLongReportingLines().isEmpty()) {
            System.out.println("  None found.");
        } else {
            for (ReportingLineViolation violation : result.getLongReportingLines()) {
                System.out.printf("  %-30s | Managers above: %d | %d too many%n",
                        violation.getEmployee().getFullName(),
                        violation.getManagerCount(),
                        violation.getExcessManagers());
            }
        }
        System.out.println();
    }

    private void printSummary(AnalysisResult result) {
        System.out.println("========================================");
        System.out.println("               SUMMARY                 ");
        System.out.println("========================================");
        System.out.println("  Managers underpaid:        "
                + result.getUnderpaidManagers().size());
        System.out.println("  Managers overpaid:         "
                + result.getOverpaidManagers().size());
        System.out.println("  Long reporting lines:      "
                + result.getLongReportingLines().size());
        System.out.println("========================================");
    }
}
