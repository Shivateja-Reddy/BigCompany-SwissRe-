package com.bigcompany.reader;

import com.bigcompany.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for EmployeeCsvReader.
 */
class EmployeeCsvReaderTest {

    private EmployeeCsvReader reader;

    @BeforeEach
    void setUp() {
        reader = new EmployeeCsvReader();
    }

    @Test
    @DisplayName("Reads CEO correctly - no managerId")
    void readCeo_shouldHaveNullManagerId(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("emp.csv");
        Files.writeString(csv,
                "Id,firstName,lastName,salary,managerId\n" +
                "123,Joe,Doe,60000,\n");

        List<Employee> employees = reader.readFromFile(csv.toString());

        assertEquals(1, employees.size());
        Employee ceo = employees.get(0);
        assertEquals(123, ceo.getId());
        assertEquals("Joe", ceo.getFirstName());
        assertEquals("Doe", ceo.getLastName());
        assertEquals(60000, ceo.getSalary());
        assertNull(ceo.getManagerId(), "CEO should have null managerId");
        assertTrue(ceo.isCeo());
    }

    @Test
    @DisplayName("Reads regular employee correctly - with managerId")
    void readEmployee_shouldHaveManagerId(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("emp.csv");
        Files.writeString(csv,
                "Id,firstName,lastName,salary,managerId\n" +
                "124,Martin,Chekov,45000,123\n");

        List<Employee> employees = reader.readFromFile(csv.toString());

        assertEquals(1, employees.size());
        Employee emp = employees.get(0);
        assertEquals(124, emp.getId());
        assertEquals(45000, emp.getSalary());
        assertEquals(123, emp.getManagerId());
        assertFalse(emp.isCeo());
    }

    @Test
    @DisplayName("Reads multiple employees correctly")
    void readMultipleEmployees(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("emp.csv");
        Files.writeString(csv,
                "Id,firstName,lastName,salary,managerId\n" +
                "123,Joe,Doe,60000,\n" +
                "124,Martin,Chekov,45000,123\n" +
                "125,Bob,Ronstad,47000,123\n");

        List<Employee> employees = reader.readFromFile(csv.toString());

        assertEquals(3, employees.size());
    }

    @Test
    @DisplayName("Skips blank lines in CSV")
    void readCsv_shouldSkipBlankLines(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("emp.csv");
        Files.writeString(csv,
                "Id,firstName,lastName,salary,managerId\n" +
                "123,Joe,Doe,60000,\n" +
                "\n" +
                "124,Martin,Chekov,45000,123\n");

        List<Employee> employees = reader.readFromFile(csv.toString());

        assertEquals(2, employees.size());
    }

    @Test
    @DisplayName("Throws exception for invalid number format")
    void invalidNumberFormat_shouldThrowException(@TempDir Path tempDir)
            throws IOException {
        Path csv = tempDir.resolve("emp.csv");
        Files.writeString(csv,
                "Id,firstName,lastName,salary,managerId\n" +
                "ABC,Joe,Doe,60000,\n");

        assertThrows(IllegalArgumentException.class,
                () -> reader.readFromFile(csv.toString()));
    }

    @Test
    @DisplayName("Throws exception for wrong number of columns")
    void wrongColumnCount_shouldThrowException(@TempDir Path tempDir)
            throws IOException {
        Path csv = tempDir.resolve("emp.csv");
        Files.writeString(csv,
                "Id,firstName,lastName,salary,managerId\n" +
                "123,Joe,Doe,60000\n"); // missing managerId column

        assertThrows(IllegalArgumentException.class,
                () -> reader.readFromFile(csv.toString()));
    }

    @Test
    @DisplayName("Throws IOException for non-existent file")
    void nonExistentFile_shouldThrowIOException() {
        assertThrows(IOException.class,
                () -> reader.readFromFile("/non/existent/file.csv"));
    }

    @Test
    @DisplayName("Returns empty list for header-only CSV")
    void headerOnlyCsv_shouldReturnEmptyList(@TempDir Path tempDir)
            throws IOException {
        Path csv = tempDir.resolve("emp.csv");
        Files.writeString(csv, "Id,firstName,lastName,salary,managerId\n");

        List<Employee> employees = reader.readFromFile(csv.toString());

        assertTrue(employees.isEmpty());
    }
}
