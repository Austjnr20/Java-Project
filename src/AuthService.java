import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {

    // Fill these in the same way you did in LoginForm,
    // or replace getConnection() with DBConnection.getConnection()
    // once the database person gives you their class.
    private static final String DB_URL = "";
    private static final String DB_USER = "";
    private static final String DB_PASS = "";

    private static Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        // later: return DBConnection.getConnection();
    }

    // Returns the User if email and password are correct, otherwise null
    public User login(String email, String password) {
        String sql = "SELECT name, email, role, linkedId FROM users "
                + "WHERE email = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, hash(password));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.name = rs.getString("name");
                    user.email = rs.getString("email");
                    user.role = rs.getString("role");
                    user.linkedId = rs.getString("linkedId");
                    return user;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;   // wrong email or password
    }

    // Shared hashing method. The registration form must use this too.
    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}