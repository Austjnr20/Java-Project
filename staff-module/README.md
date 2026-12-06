# Staff Module

Swing-based staff dashboard for managing course results and viewing the exam timetable.

## Build

Requires Java 11+ and Maven. From this directory, run `mvn package`. The MySQL Connector/J dependency is declared in `pom.xml`.

## Database configuration

Configure the connection using environment variables before running the application:

- `STAFF_DB_URL` (optional; defaults to `jdbc:mysql://localhost:3306/exam_management?useSSL=false&serverTimezone=UTC`)
- `STAFF_DB_USER` (optional; defaults to `root`)
- `STAFF_DB_PASSWORD` (required; provide your own local database password)

The SQL script under `sql/` is for local testing only. Do not run it against the group's shared database without checking for schema conflicts.

To start the standalone dashboard after compiling, run `java -cp target/classes:<path-to-mysql-connector> StaffDashboard S001` (use `;` instead of `:` on Windows).
