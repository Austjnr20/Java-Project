import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** MySQL connection settings are supplied through environment variables. */
public class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/exam_management?useSSL=false&serverTimezone=UTC";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("STAFF_DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("STAFF_DB_USER", "root");
        String password = System.getenv("STAFF_DB_PASSWORD");
        if (password == null) {
            throw new SQLException("Set the STAFF_DB_PASSWORD environment variable before connecting.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
