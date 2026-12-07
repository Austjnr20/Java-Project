Import test_schema.sql;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/university_exams";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
