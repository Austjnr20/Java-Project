package com.university.admin;

import com.university.db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DepartmentForm extends JPanel {
    private JTextField txtDeptId, txtDeptName;
    private JComboBox<String> cmbHod;
    private JTable table;
    private DefaultTableModel tableModel;

    public DepartmentForm() {
        setLayout(new BorderLayout(10, 10));

        // --- TOP FORM PANEL ---
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        formPanel.add(new JLabel("Department ID (e.g., COMP):"));
        txtDeptId = new JTextField();
        formPanel.add(txtDeptId);

        formPanel.add(new JLabel("Department Name:"));
        txtDeptName = new JTextField();
        formPanel.add(txtDeptName);

        formPanel.add(new JLabel("Head of Department (HoD):"));
        cmbHod = new JComboBox<>();
        formPanel.add(cmbHod);

        add(formPanel, BorderLayout.NORTH);

        // --- CENTER TABLE ---
        tableModel = new DefaultTableModel(new String[]{"Dept ID", "Department Name", "HoD Staff ID"}, 0);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtDeptId.setText(tableModel.getValueAt(row, 0).toString());
                txtDeptId.setEditable(false);
                txtDeptName.setText(tableModel.getValueAt(row, 1).toString());
                Object hodVal = tableModel.getValueAt(row, 2);
                selectComboItemByPrefix(cmbHod, hodVal == null ? "None" : hodVal.toString());
            }
        });

        // --- BOTTOM BUTTONS ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnRefresh);
        add(btnPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addDepartment());
        btnUpdate.addActionListener(e -> updateDepartment());
        btnDelete.addActionListener(e -> deleteDepartment());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> refreshData());

        refreshData();
    }

    public void refreshData() {
        loadStaffIntoHodCombo();
        loadDepartments();
    }

    private void loadStaffIntoHodCombo() {
        cmbHod.removeAllItems();
        cmbHod.addItem("None");
        String sql = "SELECT staff_id, name FROM staff ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                cmbHod.addItem(rs.getString("staff_id") + " - " + rs.getString("name"));
            }
        } catch (SQLException ex) {
            showError("Error loading staff list: " + ex.getMessage());
        }
    }

    private void loadDepartments() {
        tableModel.setRowCount(0);
        String sql = "SELECT dept_id, name, hod FROM department ORDER BY dept_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("dept_id"),
                        rs.getString("name"),
                        rs.getString("hod")
                });
            }
        } catch (SQLException ex) {
            showError("Error loading departments: " + ex.getMessage());
        }
    }

    private void addDepartment() {
        String id = txtDeptId.getText().trim();
        String name = txtDeptName.getText().trim();
        String hodId = getSelectedHodId();

        if (id.isEmpty() || name.isEmpty()) {
            showError("Department ID and Name are required.");
            return;
        }

        String sql = "INSERT INTO department (dept_id, name, hod) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, name);
            if (hodId == null) ps.setNull(3, Types.VARCHAR);
            else ps.setString(3, hodId);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Department added successfully.");
            clearForm();
            loadDepartments();
        } catch (SQLException ex) {
            showError("Failed to add department: " + ex.getMessage());
        }
    }

    private void updateDepartment() {
        String id = txtDeptId.getText().trim();
        String name = txtDeptName.getText().trim();
        String hodId = getSelectedHodId();

        if (id.isEmpty() || name.isEmpty()) {
            showError("Select a department to update.");
            return;
        }

        String sql = "UPDATE department SET name = ?, hod = ? WHERE dept_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            if (hodId == null) ps.setNull(2, Types.VARCHAR);
            else ps.setString(2, hodId);
            ps.setString(3, id);

            int updated = ps.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Department updated successfully.");
                clearForm();
                loadDepartments();
            }
        } catch (SQLException ex) {
            showError("Failed to update department: " + ex.getMessage());
        }
    }

    private void deleteDepartment() {
        String id = txtDeptId.getText().trim();
        if (id.isEmpty()) {
            showError("Select a department to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete department " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM department WHERE dept_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Department deleted.");
            clearForm();
            loadDepartments();
        } catch (SQLException ex) {
            showError("Cannot delete department (it may have staff or courses linked): " + ex.getMessage());
        }
    }

    private String getSelectedHodId() {
        String selected = (String) cmbHod.getSelectedItem();
        if (selected == null || selected.equals("None")) return null;
        return selected.split(" - ")[0];
    }

    private void selectComboItemByPrefix(JComboBox<String> combo, String prefix) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(prefix)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(0);
    }

    private void clearForm() {
        txtDeptId.setText("");
        txtDeptId.setEditable(true);
        txtDeptName.setText("");
        cmbHod.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void openWindow() {
        JFrame frame = new JFrame("Department & Staff Administration");
        frame.setSize(850, 520);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        DepartmentForm deptPanel = new DepartmentForm();
        StaffManagementForm staffPanel = new StaffManagementForm();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Departments", deptPanel);
        tabbedPane.addTab("Staff Management", staffPanel);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 0) {
                deptPanel.refreshData();
            } else {
                staffPanel.refreshData();
            }
        });

        frame.add(tabbedPane);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DepartmentForm::openWindow);
    }
}