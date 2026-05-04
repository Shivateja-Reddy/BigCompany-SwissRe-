package com.bigcompany;

import com.bigcompany.model.AnalysisResult;
import com.bigcompany.model.Employee;
import com.bigcompany.reader.EmployeeCsvReader;
import com.bigcompany.reporter.ConsoleReporter;
import com.bigcompany.service.OrgAnalysisService;

import java.io.IOException;
import java.util.List;

/**
 * Main entry point for the Big Company Org Analyzer.
 *
 * Usage: java -jar org-analyzer.jar <path-to-csv-file>
 *
 * Example: java -jar org-analyzer.jar employees.csv
 */
public class Main {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -jar org-analyzer.jar <path-to-csv-file>");
            System.exit(1);
        }

        String filePath = args[0];

        EmployeeCsvReader reader = new EmployeeCsvReader();
        OrgAnalysisService analysisService = new OrgAnalysisService();
        ConsoleReporter reporter = new ConsoleReporter();

        try {
            System.out.println("Reading employee data from: " + filePath);
            List<Employee> employees = reader.readFromFile(filePath);
            System.out.println("Loaded " + employees.size() + " employees.\n");

            AnalysisResult result = analysisService.analyze(employees);
            reporter.report(result);

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid CSV format: " + e.getMessage());
            System.exit(1);
        }
    }
}
