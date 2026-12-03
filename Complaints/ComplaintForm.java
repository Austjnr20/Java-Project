package Complaints;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ComplaintForm extends JFrame {
    private final String studentNo;
    private final ComplaintDAO dao = new ComplaintDAO();
    private final JComboBox<String> courseCombo = new JComboBox<>();
    private final JComboBox<String> componentCombo =
            new JComboBox<>(new String[]{"COURSEWORK", "EXAM"});
    private final JTextArea messageArea = new JTextArea(5, 30);
    private final DefaultTableModel historyModel = new DefaultTableModel(
            new Object[]{"ID", "Course", "Part", "Submitted", "Status", "Lecturer response"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public ComplaintForm(String studentNo) {
        this.studentNo = studentNo;
        setTitle("My Complaints");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 560);
        setLocationRelativeTo(null);

        JPanel fields = new JPanel(new GridLayout(0, 2, 6, 6));
        fields.add(new JLabel("Course unit:"));
        fields.add(courseCombo);
        fields.add(new JLabel("Disputed mark:"));
        fields.add(componentCombo);

        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JButton submitButton = new JButton("Submit complaint");
        submitButton.addActionListener(event -> submitComplaint());

        JPanel form = new JPanel(new BorderLayout(6, 6));
        form.setBorder(BorderFactory.createTitledBorder("New complaint"));
        form.add(fields, BorderLayout.NORTH);
        form.add(new JScrollPane(messageArea), BorderLayout.CENTER);
        form.add(submitButton, BorderLayout.SOUTH);

        JScrollPane history = new JScrollPane(new JTable(historyModel));
        history.setBorder(BorderFactory.createTitledBorder("My complaints"));

        setLayout(new BorderLayout(8, 8));
        add(form, BorderLayout.NORTH);
        add(history, BorderLayout.CENTER);

        loadCourses();
        refreshHistory();
    }

    private void loadCourses() {
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                return dao.coursesWithResults(studentNo);
            }
            @Override
            protected void done() {
                try {
                    DefaultComboBoxModel<String> courses = new DefaultComboBoxModel<>();
                    for (String code : get()) courses.addElement(code);
                    courseCombo.setModel(courses);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    showDatabaseError(new SQLException(e.getCause().getMessage()));
                }
            }
        }.execute();
    }

    private void submitComplaint() {
        String message = messageArea.getText().trim();
        if (courseCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "You have no results to complain about.");
            return;
        }
        if (message.length() < 10) {
            JOptionPane.showMessageDialog(this, "Please explain the problem (at least 10 characters).");
            return;
        }

        try {
            String courseCode = (String) courseCombo.getSelectedItem();
            int staffId = dao.lecturerFor(courseCode);
            if (staffId == -1) {
                JOptionPane.showMessageDialog(this, "No lecturer is assigned to " + courseCode + " yet.");
                return;
            }

            Complaint complaint = new Complaint(
                    studentNo,
                    courseCode,
                    staffId,
                    (String) componentCombo.getSelectedItem(),
                    message);
            if (dao.submit(complaint)) {
                JOptionPane.showMessageDialog(this, "Complaint sent to the lecturer.");
                messageArea.setText("");
                refreshHistory();
            } else {
                JOptionPane.showMessageDialog(this, "The complaint was not saved. Please try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void refreshHistory() {
        historyModel.setRowCount(0);
        new SwingWorker<List<Complaint>, Void>() {
            @Override
            protected List<Complaint> doInBackground() throws Exception {
                return dao.findByStudent(studentNo);
            }
            @Override
            protected void done() {
                try {
                    for (Complaint c : get()) {
                        historyModel.addRow(new Object[]{
                                c.getComplaintId(), c.getCourseCode(), c.getComponent(),
                                c.getDateSubmitted(), c.getStatus(),
                                c.getResponse() == null ? "" : c.getResponse()
                        });
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    showDatabaseError(new SQLException(e.getCause().getMessage()));
                }
            }
        }.execute();
    }

    private void showDatabaseError(SQLException exception) {
        JOptionPane.showMessageDialog(this, "Database error: " + exception.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
