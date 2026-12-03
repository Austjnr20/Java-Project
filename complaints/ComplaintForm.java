package complaints;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class ComplaintForm extends JFrame {

    private final String studentNo;
    private final ComplaintDAO dao = new ComplaintDAO();

    private final JComboBox<String> cbCourse = new JComboBox<>();
    private final JComboBox<String> cbComponent =
            new JComboBox<>(new String[] {"COURSEWORK", "EXAM"});
    private final JTextArea txtMessage = new JTextArea(5, 30);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"ID", "Course", "Part", "Submitted", "Status", "Lecturer response"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };

    public ComplaintForm(String studentNo) {
        this.studentNo = studentNo;
        setTitle("My Complaints");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 560);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Course unit:"));
        form.add(cbCourse);
        form.add(new JLabel("Disputed mark:"));
        form.add(cbComponent);

        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);
        JButton btnSubmit = new JButton("Submit complaint");
        btnSubmit.addActionListener(e -> submit());

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setBorder(BorderFactory.createTitledBorder("New complaint"));
        top.add(form, BorderLayout.NORTH);
        top.add(new JScrollPane(txtMessage), BorderLayout.CENTER);
        top.add(btnSubmit, BorderLayout.SOUTH);

        JScrollPane history = new JScrollPane(new JTable(model));
        history.setBorder(BorderFactory.createTitledBorder("My complaints"));

        setLayout(new BorderLayout(8, 8));
        add(top, BorderLayout.NORTH);
        add(history, BorderLayout.CENTER);

        loadCourses();
        refreshTable();
    }

    private void loadCourses() {
        try {
            for (String code : dao.coursesWithResults(studentNo)) {
                cbCourse.addItem(code);
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void submit() {
        String message = txtMessage.getText().trim();
        if (cbCourse.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "You have no results to complain about.");
            return;
        }
        if (message.length() < 10) {
            JOptionPane.showMessageDialog(this, "Please explain the problem (at least 10 characters).");
            return;
        }
        try {
            String code = (String) cbCourse.getSelectedItem();
            int staffId = dao.lecturerFor(code);
            if (staffId == -1) {
                JOptionPane.showMessageDialog(this, "No lecturer is assigned to " + code + " yet.");
                return;
            }
            Complaint c = new Complaint(studentNo, code, staffId,
                    (String) cbComponent.getSelectedItem(), message);
            if (dao.submit(c)) {
                JOptionPane.showMessageDialog(this, "Complaint sent to the lecturer.");
                txtMessage.setText("");
                refreshTable();
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        try {
            for (Complaint c : dao.findByStudent(studentNo)) {
                model.addRow(new Object[] {
                        c.getComplaintId(), c.getCourseCode(), c.getComponent(),
                        c.getDateSubmitted(), c.getStatus(),
                        c.getResponse() == null ? "" : c.getResponse()
                });
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}