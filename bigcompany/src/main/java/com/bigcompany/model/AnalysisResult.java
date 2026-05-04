package com.bigcompany.model;

/**
 * Holds the complete analysis results for the organization.
 */
public class AnalysisResult {

    private final java.util.List<SalaryViolation> underpaidManagers;
    private final java.util.List<SalaryViolation> overpaidManagers;
    private final java.util.List<ReportingLineViolation> longReportingLines;

    public AnalysisResult(
            java.util.List<SalaryViolation> underpaidManagers,
            java.util.List<SalaryViolation> overpaidManagers,
            java.util.List<ReportingLineViolation> longReportingLines) {
        this.underpaidManagers = underpaidManagers;
        this.overpaidManagers = overpaidManagers;
        this.longReportingLines = longReportingLines;
    }

    public java.util.List<SalaryViolation> getUnderpaidManagers() {
        return underpaidManagers;
    }

    public java.util.List<SalaryViolation> getOverpaidManagers() {
        return overpaidManagers;
    }

    public java.util.List<ReportingLineViolation> getLongReportingLines() {
        return longReportingLines;
    }
}
