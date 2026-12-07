package Complaints;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ComplaintManagementForm extends JFrame {
    private final int staffId;
    private final boolean adminView;
    private final ComplaintDAO dao = new ComplaintDAO();
    private List<Complaint> complaints = new ArrayList<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Student", "Course", "Part", "Submitted", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextArea complaintArea = new JTextArea(4, 30);
    private final JTextArea responseArea = new JTextArea(4, 30);
    private final JButton resolveButton = new JButton("Resolve");
    private final JButton rejectButton = new JButton("Reject");

    public ComplaintManagementForm(int staffId, boolean adminView) {
        this.staffId = staffId;
        this.adminView = adminView;
        setTitle(adminView ? "All Complaints" : "Complaints for My Courses");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 620);
        setLocationRelativeTo(null);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedComplaint();
            }
        });

        complaintArea.setEditable(false);
        complaintArea.setLineWrap(true);
        complaintArea.setWrapStyleWord(true);
        responseArea.setLineWrap(true);
        responseArea.setWrapStyleWord(true);
        responseArea.setEnabled(!adminView);
        resolveButton.setEnabled(false);
        rejectButton.setEnabled(false);
        resolveButton.addActionListener(event -> reply("RESOLVED"));
        rejectButton.addActionListener(event -> reply("REJECTED"));

        JPanel details = new JPanel(new GridLayout(2, 1, 6, 6));
        JScrollPane complaintScroll = new JScrollPane(complaintArea);
        complaintScroll.setBorder(BorderFactory.createTitledBorder("Student's complaint"));
        JScrollPane responseScroll = new JScrollPane(responseArea);
        responseScroll.setBorder(BorderFactory.createTitledBorder("Your response"));
        details.add(complaintScroll);
        details.add(responseScroll);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(resolveButton);
        buttons.add(rejectButton);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.add(details, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshTable();
    }

    private void refreshTable() {
        table.clearSelection();
        tableModel.setRowCount(0);
        complaintArea.setText("");
        responseArea.setText("");
        responseArea.setEnabled(!adminView);
        resolveButton.setEnabled(false);
        rejectButton.setEnabled(false);

        new SwingWorker<List<Complaint>, Void>() {
            @Override
            protected List<Complaint> doInBackground() throws Exception {
                return adminView ? dao.findAll() : dao.findByStaff(staffId);
            }
            @Override
            protected void done() {
                try {
                    complaints = get();
                    for (Complaint c : complaints) {
                        tableModel.addRow(new Object[]{
                                c.getComplaintId(), c.getStudentNo(), c.getCourseCode(),
                                c.getComponent(), c.getDateSubmitted(), c.getStatus()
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

    private void showSelectedComplaint() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= complaints.size()) {
            complaintArea.setText("");
            responseArea.setText("");
            responseArea.setEnabled(!adminView);
            resolveButton.setEnabled(false);
            rejectButton.setEnabled(false);
            return;
        }

        Complaint complaint = complaints.get(row);
        complaintArea.setText(complaint.getMessage());
        responseArea.setText(complaint.getResponse() == null ? "" : complaint.getResponse());
        boolean canReply = !adminView && "PENDING".equals(complaint.getStatus());
        responseArea.setEnabled(canReply);
        resolveButton.setEnabled(canReply);
        rejectButton.setEnabled(canReply);
    }

    private void reply(String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= complaints.size()) {
            return;
        }

        String response = responseArea.getText().trim();
        if (response.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please type a response first.");
            return;
        }

        try {
            Complaint complaint = complaints.get(row);
            if (dao.respond(complaint.getComplaintId(), staffId, response, newStatus)) {
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this,
                        "This complaint could not be updated. It may already have been answered.",
                        "Update failed", JOptionPane.WARNING_MESSAGE);
                refreshTable();
            }
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void showDatabaseError(SQLException exception) {
        JOptionPane.showMessageDialog(this, "Database error: " + exception.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
