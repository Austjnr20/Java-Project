import java.awt.*;
import javax.swing.*;


public class StudentDashboard extends JFrame {
    public StudentDashboard(String studentNo) throws Exception {
        super("Student Dashboard");
        String name = new StudentDao().studentName(studentNo);
        if (name == null) throw new IllegalArgumentException("Student not found: " + studentNo);

        JLabel header = new JLabel("Welcome, " + name);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 18f));
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Results", new ResultsView(studentNo));
        tabs.addTab("Test/Exam Timetable", new StudentTimetableView(studentNo));
        tabs.addTab("My Seats", new StudentSeatView(studentNo));
        // Complaints module: tabs.addTab("Complaints", new ComplaintForm(studentNo));

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new StudentDashboard(args.length > 0 ? args[0] : "S001").setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
