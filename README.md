# Employee Leave Management System

A GUI-based Java Swing desktop application for managing employee leave
requests — built for the INF811D Object Oriented Programming term project
(University of Cape Coast, CoDE).

## Features

- Register employees and managers with department, position, and hire date
- Apply for leave (Annual, Sick, Maternity, Paternity, Casual, Unpaid) with
  automatic balance checking
- Manager approval/rejection workflow with reviewer comments
- Full leave history with filtering by employee and status
- Dashboard with live summary statistics
- Per-employee leave balance reports with progress-bar visualisation

## OOP Concepts Demonstrated

| Concept | Where |
|---|---|
| Encapsulation | All model fields are `private` with controlled getters/setters (`Person`, `Employee`, `LeaveRequest`) |
| Inheritance | `Employee extends Person`, `Manager extends Employee` |
| Polymorphism | `getRole()` overridden per subclass; collections of `Employee` transparently hold `Manager` objects |
| Abstraction | `Person` is an abstract class defining a contract via `getRole()` |
| Exception Handling | Custom checked exceptions (`InsufficientLeaveBalanceException`, `InvalidLeaveDateException`, `DuplicateEmployeeException`, `EmployeeNotFoundException`) validated in the service layer |
| Collections | `LinkedHashMap<String, Employee>`, `ArrayList<LeaveRequest>`, `EnumMap<LeaveType, Double>` |
| Event-driven programming | Swing `ActionListener`/`ChangeListener` callbacks throughout the GUI |

## Project Structure

```
src/com/leavemanagement/
├── Main.java                     Application entry point
├── model/                        Domain classes (Person, Employee, Manager, LeaveRequest, enums)
├── exception/                    Custom checked exceptions
├── service/                      LeaveManagementService — all business logic
└── gui/                          Swing screens (Dashboard, Registration, Apply, Approve, History, Reports)
```

## Requirements

- Java JDK 17 or later (no external libraries needed — pure Java SE + Swing)

## How to Compile and Run

```bash
# From the project root
javac -d bin $(find src -name "*.java")
java -cp bin com.leavemanagement.Main
```

On first launch the system preloads a few sample employees and leave
requests so the screens are not empty — feel free to remove
`service.loadSampleData();` in `MainFrame.java` if you'd rather start blank.

## Author

Azure — MSc Information Technology, University of Cape Coast (CoDE)
