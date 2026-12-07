import javax.swing.*;

public class DashboardRouter {

    public static void open(User user) {
        switch (user.role) {
            case "ADMIN":
                // DashboardForm already shows the admin screen itself,
                // so nothing to open here.
                break;

            case "STUDENT":
                // new StudentDashboard();   // Member 7: uncomment when ready
                showPlaceholder("Student dashboard coming soon");
                break;

            case "STAFF":
                // new StaffDashboard();     // Member 9: uncomment when ready
                showPlaceholder("Staff dashboard coming soon");
                break;

            case "HOD":
                // new HODDashboard();       // Member 10: uncomment when ready
                showPlaceholder("HOD dashboard coming soon");
                break;

            default:
                JOptionPane.showMessageDialog(null,
                        "Unknown role: " + user.role,
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void showPlaceholder(String message) {
        JOptionPane.showMessageDialog(null, message);
    }
}
