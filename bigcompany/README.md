# Big Company Org Analyzer

Analyzes organizational structure to identify salary policy violations and excessive reporting lines.

## Problem Statement

BIG COMPANY wants to:
1. Ensure every manager earns **at least 20% more** than the average salary of their direct subordinates
2. Ensure every manager earns **no more than 50% more** than the average salary of their direct subordinates
3. Identify employees who have **more than 4 managers** between them and the CEO

## CSV File Format

```
Id,firstName,lastName,salary,managerId
123,Joe,Doe,60000,
124,Martin,Chekov,45000,123
125,Bob,Ronstad,47000,123
300,Alice,Hasacat,50000,124
```

- First line is the header (skipped)
- CEO has no `managerId` (empty field)
- Up to 1000 rows supported

## Assumptions

1. **Direct subordinates only** — salary policy is checked against immediate reports, not the entire subtree
2. **Managers with no subordinates** are not evaluated for salary policy
3. **Reporting line counting** — "managers between employee and CEO" means all managers in the chain above the employee, excluding the CEO and the employee themselves
   - Example: `CEO -> A -> B -> C -> D -> E` — E has 4 managers (A, B, C, D) — exactly at limit, NOT flagged
   - Example: `CEO -> A -> B -> C -> D -> E -> F` — F has 5 managers — flagged with excess=1
4. **Salary is an integer** (no decimals in CSV)
5. **Employee IDs are unique** integers
6. **One CEO exists** (employee with no managerId)

## Project Structure

```
src/
├── main/java/com/bigcompany/
│   ├── Main.java                      # Entry point
│   ├── model/
│   │   ├── Employee.java              # Employee entity
│   │   ├── AnalysisResult.java        # Holds all results
│   │   ├── SalaryViolation.java       # Salary policy violation
│   │   └── ReportingLineViolation.java# Reporting line violation
│   ├── reader/
│   │   └── EmployeeCsvReader.java     # CSV file parser
│   ├── service/
│   │   └── OrgAnalysisService.java    # Core analysis logic
│   └── reporter/
│       └── ConsoleReporter.java       # Console output
└── test/java/com/bigcompany/
    ├── service/
    │   └── OrgAnalysisServiceTest.java # 13 unit tests
    └── reader/
        └── EmployeeCsvReaderTest.java  # 7 unit tests
```

## Build and Run

### Prerequisites
- Java 17+
- Maven 3.6+

### Build
```bash
mvn clean package
```

### Run Tests
```bash
mvn test
```

### Run Application
```bash
java -jar target/org-analyzer-1.0.0.jar src/main/resources/employees.csv
```

## Sample Output

```
Reading employee data from: employees.csv
Loaded 10 employees.

========================================
  MANAGERS EARNING LESS THAN REQUIRED
========================================
  Joe Doe                        | Salary:   60,000 | Should earn 3000 more

========================================
  MANAGERS EARNING MORE THAN ALLOWED
========================================
  None found.

========================================
  EMPLOYEES WITH TOO LONG REPORTING LINE
========================================
  Extra Deep                     | Managers above: 5 | 1 too many

========================================
               SUMMARY
========================================
  Managers underpaid:        1
  Managers overpaid:         0
  Long reporting lines:      1
========================================
```

## Design Decisions

- **Plain Java SE** — no external dependencies except JUnit 5
- **Single Responsibility** — each class has one clear purpose
- **Immutable models** — Employee fields are final
- **Stream API** — used for clean functional data processing
- **Defensive coding** — handles missing manager IDs gracefully
- **Maven** — standard build tool with executable JAR packaging
