import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DashboardForm extends JFrame {
    private JPanel dashboardPanel;
    private JLabel lbAdmin;
    private JButton btnRegister;

    public DashboardForm() {
        setTitle("Dashboard");
        setContentPane(dashboardPanel);
        setMinimumSize(new Dimension(500, 429));
        setSize(1200, 700);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        btnRegister.setVisible(false);   // <-- NEW: hidden until we know the user is an admin

        // Register button: only admins will see it (set below)
        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                RegistrationForm registrationForm = new RegistrationForm(DashboardForm.this, false);
                User newUser = registrationForm.user;

                if (newUser != null) {
                    JOptionPane.showMessageDialog(DashboardForm.this,
                            "New user: " + newUser.name,
                            "Successful Registration",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        boolean hasRegisteredUsers = connectToDatabase();
        User user;

        if (hasRegisteredUsers) {
            // normal case: show login
            LoginForm loginForm = new LoginForm(this);
            user = loginForm.user;
        } else {
            // empty table: create the first account (forced to ADMIN)
            RegistrationForm registrationForm = new RegistrationForm(this, true);
            user = registrationForm.user;
        }

        if (user == null) {
            // login cancelled or failed
            dispose();
            System.exit(0);
            return;
        }

        Session.setCurrentUser(user);

        if ("ADMIN".equals(user.role)) {
            lbAdmin.setText("Admin: " + user.name);
            btnRegister.setVisible(true);
            setLocationRelativeTo(null);
            setVisible(true);
        } else {
            // students, staff and HODs go to their own dashboards
            DashboardRouter.open(user);
            dispose();
        }
    }

    private boolean connectToDatabase() {
        boolean hasRegisteredUsers = false;

        final String MYSQL_SERVER_URL = "";
        final String DB_URL = "";
        final String USERNAME = "";
        final String PASSWORD = "";

        try {
            // first, connect to MySQL server and create the database if not created
            Connection conn = DriverManager.getConnection(MYSQL_SERVER_URL, USERNAME, PASSWORD);
            Statement statement = conn.createStatement();
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS JavaAssignment");
            statement.close();
            conn.close();

            // second, connect to the database and create the table "users" if not created
            conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
            statement = conn.createStatement();
            String sql = "CREATE TABLE IF NOT EXISTS users ("
                    + "id INT NOT NULL PRIMARY KEY AUTO_INCREMENT,"
                    + "name VARCHAR(200) NOT NULL,"
                    + "email VARCHAR(200) NOT NULL UNIQUE,"
                    + "password VARCHAR(200) NOT NULL,"
                    + "role VARCHAR(20) NOT NULL,"
                    + "linkedId VARCHAR(50)"
                    + ")";
            statement.executeUpdate(sql);

            // check if there are users in the table
            ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM users");
            if (resultSet.next()) {
                hasRegisteredUsers = resultSet.getInt(1) > 0;
            }

            resultSet.close();
            statement.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return hasRegisteredUsers;
    }

    public static void main(String[] args) {
        new DashboardForm();
    }
}