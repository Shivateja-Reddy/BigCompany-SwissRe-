package com.bigcompany.reader;

import com.bigcompany.model.Employee;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads employee data from a CSV file.
 *
 * Expected CSV format:
 * Id,firstName,lastName,salary,managerId
 * 123,Joe,Doe,60000,
 * 124,Martin,Chekov,45000,123
 *
 * Assumptions:
 * - First line is a header and is skipped
 * - managerId is empty for the CEO
 * - All fields are present and in correct order
 * - Salary is a whole number (integer)
 */
public class EmployeeCsvReader {

    private static final String COMMA = ",";
    private static final int EXPECTED_COLUMNS = 5;

    /**
     * Reads employees from the given CSV file path.
     *
     * @param filePath path to the CSV file
     * @return list of employees parsed from the file
     * @throws IOException if file cannot be read
     * @throws IllegalArgumentException if CSV format is invalid
     */
    public List<Employee> readFromFile(String filePath) throws IOException {
        List<Employee> employees = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(filePath))) {

            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                // Skip header line
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                // Skip blank lines
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                Employee employee = parseLine(line);
                employees.add(employee);
            }
        }

        return employees;
    }

    /**
     * Parses a single CSV line into an Employee.
     */
    private Employee parseLine(String line) {
        String[] parts = line.split(COMMA, -1); // -1 keeps trailing empty strings

        if (parts.length != EXPECTED_COLUMNS) {
            throw new IllegalArgumentException(
                    "Invalid CSV line, expected " + EXPECTED_COLUMNS
                    + " columns but found " + parts.length
                    + ": [" + line + "]");
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            String firstName = parts[1].trim();
            String lastName = parts[2].trim();
            int salary = Integer.parseInt(parts[3].trim());

            // managerId is empty for CEO
            String managerIdStr = parts[4].trim();
            Integer managerId = managerIdStr.isEmpty()
                    ? null
                    : Integer.parseInt(managerIdStr);

            return new Employee(id, firstName, lastName, salary, managerId);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid number format in CSV line: [" + line + "]", e);
        }
    }
}
