import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StudentManagementForm extends JFrame {

    private DefaultTableModel model;
    private JTable table;
    private JTextField txtSearch = new JTextField(20);

    public StudentManagementForm() {
        setTitle("Student Management");
        setSize(750, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top: search
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");
        top.add(new JLabel("Search by name or reg no:"));
        top.add(txtSearch);
        top.add(btnSearch);
        top.add(btnRefresh);

        // Middle: the table
        String[] columns = {"Student No", "Registration No", "Name",
                "Date of Birth", "Gender", "Nationality"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // user cannot type inside the table
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Bottom: buttons
        JPanel bottom = new JPanel(new FlowLayout());
        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        bottom.add(btnAdd);
        bottom.add(btnEdit);
        bottom.add(btnDelete);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> searchStudents());
        btnRefresh.addActionListener(e -> loadStudents());
        btnAdd.addActionListener(e -> new StudentForm().setVisible(true));
        btnEdit.addActionListener(e -> editStudent());
        btnDelete.addActionListener(e -> deleteStudent());

        loadStudents();
    }

    private void loadStudents() {
        model.setRowCount(0); // clear the table first

        // TODO: database part (left blank for now)
        // Read all rows from the student table using the shared DBConnection
        // and add each one with model.addRow(...)

        // TEMPORARY sample rows (delete these when the database is connected)
        model.addRow(new Object[]{1, "IN13/00142/24", "Test Student", "2004-05-17", "Male", "Kenyan"});
        model.addRow(new Object[]{2, "IN13/00150/24", "Sample Two", "2003-11-02", "Female", "Kenyan"});
    }

    private void searchStudents() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadStudents();
            return;
        }

        // TODO: database part (left blank for now)
        // Find students whose name or registration_no contains the keyword
        JOptionPane.showMessageDialog(this, "Search not connected yet.");
    }

    private void editStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }

        // TODO: open StudentForm with this student's details filled in,
        // then update the row in the student table
        JOptionPane.showMessageDialog(this, "Edit not connected yet.");
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete this student?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        // TODO: database part (left blank for now)
        // Delete the row from the student table using student_no
        // (the value in column 0 of the selected row)
        JOptionPane.showMessageDialog(this, "Delete not connected yet.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentManagementForm().setVisible(true));
    }
}