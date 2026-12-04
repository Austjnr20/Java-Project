# Course Unit & Teaching Assignment Management System

## Overview

This project is part of the University Examination Management System developed as a group project.

The module is responsible for managing academic course units and assigning teaching staff to those course units. It provides a graphical user interface built with Java Swing and Java2D, with MySQL serving as the database management system.

**Project Contribution:** Member 4 – Course Unit Management

## Features

### 1. Course Unit Management
- Register new course units.
- Update existing course unit information.
- Delete course units.
- View registered course units in a tabular format.
- Search and filter course units.
- Assign course units to their respective departments.
- View dashboard statistics.

### 2. Teaching Assignment Management
- Assign teaching staff to course units.
- Select staff members from the staff records.
- Select available course units.
- Specify academic years and semesters.
- Update and delete teaching assignments.
- Search and filter teaching assignments.
- Prevent duplicate assignments based on staff, course unit, academic year and semester.

### 3. User Interface
- Modern dark-themed interface.
- Sidebar navigation.
- Dashboard with statistical cards.
- Rounded panels and components.
- Search functionality.
- Integrated navigation between forms within one application window.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 25 | Core programming language |
| Java Swing | Graphical User Interface |
| Java2D | UI graphics and custom styling |
| MySQL | Database management |
| JDBC | Database connectivity |
| Maven | Dependency and project management |
| IntelliJ IDEA | Development environment |

## Project Structure

```text
member-4-course-unit/
│
├── pom.xml
├── README.md
│
└── src/
    └── main/
        └── java/
            └── org/
                └── example/
                    ├── CourseUnitManagement.java
                    ├── CourseUnitForm.java
                    ├── TeachingAssignmentForm.java
                    ├── DashboardPanel.java
                    ├── Theme.java
                    ├── BaseForm.java
                    ├── DBConnection.java
                    ├── CourseUnit.java
                    ├── TeachingAssignment.java
                    ├── CourseUnitDAO.java
                    ├── TeachingAssignmentDAO.java
                    ├── DepartmentDAO.java
                    ├── DashboardDAO.java
                    └── DepartmentItem.java
```

## Database Configuration

The application uses MySQL.

Configure the following environment variables before running the application:

```text
DB_URL=jdbc:mysql://localhost:3306/course_unit_management_dev
DB_USER=root
DB_PASSWORD=your_mysql_password
```

Replace `your_mysql_password` with your local MySQL password.

The database must contain the required tables and relationships for course units, departments, staff and teaching assignments.

## How to Run

1. Install JDK 25 or a compatible configured JDK.
2. Install MySQL Server.
3. Create and configure the required database.
4. Clone or download the repository.
5. Open the `member-4-course-unit` folder in IntelliJ IDEA.
6. Allow Maven to download the project dependencies.
7. Configure the database environment variables.
8. Run `CourseUnitManagement.java`.

## Database Tables

The module primarily manages:

- `course_unit` – Stores course unit information.
- `teaching_assignment` – Stores teaching assignments.

It also references:

- `department` – Provides department information.
- `staff` – Provides teaching staff information.

## Integration

This module is designed as a component of the larger University Examination Management System.

Its forms, models, DAOs and supporting classes can be integrated into the main application while retaining the module's interface design.

The standalone `CourseUnitManagement` class serves as the module's launcher for independent testing.

## Developer Contribution

**Member 4 – Course Unit Management**

Responsible for the design and implementation of:
- Course Unit Management.
- Teaching Assignment Management.
- Associated database operations.
- Module dashboard and navigation.
- User interface styling and components.

---

*University Examination Management System – Group Project*
