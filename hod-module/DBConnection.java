import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException ex) {
            props.clear();
        }
        String url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/university_exam_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String user = props.getProperty("db.user", "root");
        String password = props.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }
}
