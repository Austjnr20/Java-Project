package complaints;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ComplaintManagementForm extends JFrame {

    private final int staffId;
    private final boolean adminView;
    private final ComplaintDAO dao = new ComplaintDAO();
    private List<Complaint> complaints;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"ID", "Student", "Course", "Part", "Submitted", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea txtMessage = new JTextArea(4, 30);
    private final JTextArea txtResponse = new JTextArea(4, 30);
    private final JButton btnResolve = new JButton("Resolve");
    private final JButton btnReject = new JButton("Reject");

    public ComplaintManagementForm(int staffId, boolean adminView) {
        this.staffId = staffId;
        this.adminView = adminView;
        setTitle(adminView ? "All Complaints" : "Complaints for My Courses");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 620);
        setLocationRelativeTo(null);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelected();
        });

        txtMessage.setEditable(false);
        txtMessage.setLineWrap(true);
        txtResponse.setLineWrap(true);
        txtResponse.setEnabled(!adminView);
        btnResolve.setEnabled(false);
        btnReject.setEnabled(false);
        btnResolve.addActionListener(e -> reply("RESOLVED"));
        btnReject.addActionListener(e -> reply("REJECTED"));

        JPanel details = new JPanel(new GridLayout(2, 1, 6, 6));
        JScrollPane m = new JScrollPane(txtMessage);
        m.setBorder(BorderFactory.createTitledBorder("Student's complaint"));
        JScrollPane r = new JScrollPane(txtResponse);
        r.setBorder(BorderFactory.createTitledBorder("Your response"));
        details.add(m);
        details.add(r);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnResolve);
        buttons.add(btnReject);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.add(details, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        try {
            complaints = adminView ? dao.findAll() : dao.findByStaff(staffId);
            for (Complaint c : complaints) {
                model.addRow(new Object[] {
                        c.getComplaintId(), c.getStudentNo(), c.getCourseCode(),
                        c.getComponent(), c.getDateSubmitted(), c.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Complaint c = complaints.get(row);
        txtMessage.setText(c.getMessage());
        txtResponse.setText(c.getResponse() == null ? "" : c.getResponse());
        boolean canReply = !adminView && "PENDING".equals(c.getStatus());
        btnResolve.setEnabled(canReply);
        btnReject.setEnabled(canReply);
    }

    private void reply(String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String text = txtResponse.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please type a response first.");
            return;
        }
        try {
            Complaint c = complaints.get(row);
            if (dao.respond(c.getComplaintId(), staffId, text, newStatus)) {
                refreshTable();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}