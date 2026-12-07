# Student Results & Viewing module

1. Run `sql/test_schema.sql` in MySQL.
2. Set your MySQL user/password in `src/DBConnection.java`.
3. Download MySQL Connector/J and put the jar in this folder.
4. Compile: `javac -d out src/*.java`
5. Run: `java -cp "out;mysql-connector-j.jar" StudentDashboard S001`
   (use `:` instead of `;` on Linux/macOS; match the jar's real file name)

Assumptions to confirm with the group:
- Coursework is out of 30, exam out of 70 (see Grading.java).
- A student's units are those with a row in `results` (create it at registration, marks empty).
- Table and column names match `sql/test_schema.sql`.
