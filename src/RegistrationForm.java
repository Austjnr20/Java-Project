import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class RegistrationForm extends JDialog {
    private JTextField tfName;
    private JTextField tfEmail;
    private JComboBox<String> cbRole;
    private JTextField tfLinkedId;
    private JPasswordField pfPassword;
    private JPasswordField pfConfirmPassword;
    private JButton btnRegister;
    private JButton btnCancel;
    private JPanel registerPanel;

    public User user;   // the newly created user, or null if cancelled/failed

    // firstAdmin = true when the users table is empty (first account must be ADMIN)
    public RegistrationForm(JFrame parent, boolean firstAdmin) {
        super(parent);
        setTitle("Create a new account");
        setContentPane(registerPanel);
        setMinimumSize(new Dimension(450, 474));
        setModal(true);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        cbRole.addItem("ADMIN");
        cbRole.addItem("STUDENT");
        cbRole.addItem("STAFF");
        cbRole.addItem("HOD");

        if (firstAdmin) {
            cbRole.setSelectedItem("ADMIN");
            cbRole.setEnabled(false);
            tfLinkedId.setEnabled(false);
        }

        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerUser();
            }
        });

        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        setVisible(true);
    }

    private void registerUser() {
        String name = tfName.getText().trim();
        String email = tfEmail.getText().trim();
        String role = (String) cbRole.getSelectedItem();
        String linkedId = tfLinkedId.getText().trim();
        String password = String.valueOf(pfPassword.getPassword());
        String confirmPassword = String.valueOf(pfConfirmPassword.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Please enter name, email and password");
            return;
        }

        if (!"ADMIN".equals(role) && linkedId.isEmpty()) {
            showError("Please enter the Student No or Staff ID");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Confirm Password does not match");
            return;
        }

        user = addUserToDatabase(name, email, role, linkedId, password);
        if (user != null) {
            dispose();
        } else {
            showError("Failed to register new user. The email may already exist.");
        }
    }

    private User addUserToDatabase(String name, String email, String role,
                                   String linkedId, String password) {
        final String DB_URL = "";      // same details you used in AuthService
        final String USERNAME = "";
        final String PASSWORD = "";

        String sql = "INSERT INTO users (name, email, password, role, linkedId) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, AuthService.hash(password));   // hashed, never plain text
            ps.setString(4, role);
            ps.setString(5, linkedId.isEmpty() ? null : linkedId);

            if (ps.executeUpdate() > 0) {
                User newUser = new User();
                newUser.name = name;
                newUser.email = email;
                newUser.role = role;
                newUser.linkedId = linkedId;
                return newUser;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Try again",
                JOptionPane.ERROR_MESSAGE);
    }
}