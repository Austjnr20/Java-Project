import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;

/**
 * Landing screen for a logged-in lecturer.
 *
 * Member 1's login code should open it like this:
 *     new StaffDashboard(staffId).setVisible(true);
 */
public class StaffDashboard extends JFrame {

    private final String staffId;

    public StaffDashboard(String staffId) {
        this.staffId = staffId;

        setTitle("Staff Dashboard - University Examination Management System");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(950, 600);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 13f));
        tabs.addTab("Manage Results", new MarksManagementForm(staffId));
        tabs.addTab("Exam Timetable", new StaffTimetableView(staffId));
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        String name = null;
        try {
            name = new StaffDAO().getStaffName(staffId);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not load staff details:\n" + e.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 64, 120));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("Welcome, " + (name != null ? name : "Staff") + "  (" + staffId + ")");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        header.add(title, BorderLayout.WEST);

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            // TODO: reopen member 1's login screen, e.g. new LoginForm().setVisible(true);
        });
        header.add(logout, BorderLayout.EAST);
        return header;
    }

    /** Standalone test: java StaffDashboard S001 */
    public static void main(String[] args) {
        String id = args.length > 0 ? args[0] : "S001";
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new StaffDashboard(id).setVisible(true));
    }
}
