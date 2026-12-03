package com.university.admin;

import com.university.db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StaffManagementForm extends JPanel {
    private JTextField txtStaffId, txtName, txtRank, txtDob;
    private JComboBox<String> cmbGender, cmbDept;
    private JTable table;
    private DefaultTableModel tableModel;

    public StaffManagementForm() {
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        formPanel.add(new JLabel("Staff ID (e.g., STF001):"));
        txtStaffId = new JTextField();
        formPanel.add(txtStaffId);

        formPanel.add(new JLabel("Full Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Rank (e.g., Lecturer):"));
        txtRank = new JTextField();
        formPanel.add(txtRank);

        formPanel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        txtDob = new JTextField();
        formPanel.add(txtDob);

        formPanel.add(new JLabel("Gender:"));
        cmbGender = new JComboBox<>(new String[]{"Male", "Female"});
        formPanel.add(cmbGender);

        formPanel.add(new JLabel("Department:"));
        cmbDept = new JComboBox<>();
        formPanel.add(cmbDept);

        add(formPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Staff ID", "Name", "Rank", "DOB", "Gender", "Dept ID"}, 0);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtStaffId.setText(tableModel.getValueAt(row, 0).toString());
                txtStaffId.setEditable(false);
                txtName.setText(tableModel.getValueAt(row, 1).toString());
                txtRank.setText(tableModel.getValueAt(row, 2).toString());
                txtDob.setText(tableModel.getValueAt(row, 3).toString());
                cmbGender.setSelectedItem(tableModel.getValueAt(row, 4).toString());
                selectComboItemByPrefix(cmbDept, tableModel.getValueAt(row, 5).toString());
            }
        });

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

        btnAdd.addActionListener(e -> addStaff());
        btnUpdate.addActionListener(e -> updateStaff());
        btnDelete.addActionListener(e -> deleteStaff());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> refreshData());

        refreshData();
    }

    public void refreshData() {
        loadDepartmentsIntoCombo();
        loadStaff();
    }

    private void loadDepartmentsIntoCombo() {
        cmbDept.removeAllItems();
        String sql = "SELECT dept_id, name FROM department ORDER BY dept_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                cmbDept.addItem(rs.getString("dept_id") + " - " + rs.getString("name"));
            }
        } catch (SQLException ex) {
            showError("Error loading departments: " + ex.getMessage());
        }
    }

    private void loadStaff() {
        tableModel.setRowCount(0);
        String sql = "SELECT staff_id, name, staff_rank, date_of_birth, gender, dept_id FROM staff ORDER BY staff_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("staff_id"),
                        rs.getString("name"),
                        rs.getString("staff_rank"),
                        rs.getDate("date_of_birth").toString(),
                        rs.getString("gender"),
                        rs.getString("dept_id")
                });
            }
        } catch (SQLException ex) {
            showError("Error loading staff: " + ex.getMessage());
        }
    }

    private void addStaff() {
        if (!validateInputs()) return;

        String sql = "INSERT INTO staff (staff_id, name, staff_rank, date_of_birth, gender, dept_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtStaffId.getText().trim());
            ps.setString(2, txtName.getText().trim());
            ps.setString(3, txtRank.getText().trim());
            ps.setDate(4, Date.valueOf(txtDob.getText().trim()));
            ps.setString(5, cmbGender.getSelectedItem().toString());
            ps.setString(6, getSelectedDeptId());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff member added successfully.");
            clearForm();
            loadStaff();
        } catch (IllegalArgumentException ex) {
            showError("Invalid Date format. Use YYYY-MM-DD (e.g., 1985-06-15).");
        } catch (SQLException ex) {
            showError("Failed to add staff: " + ex.getMessage());
        }
    }

    private void updateStaff() {
        if (!validateInputs()) return;

        String sql = "UPDATE staff SET name = ?, staff_rank = ?, date_of_birth = ?, gender = ?, dept_id = ? WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtRank.getText().trim());
            ps.setDate(3, Date.valueOf(txtDob.getText().trim()));
            ps.setString(4, cmbGender.getSelectedItem().toString());
            ps.setString(5, getSelectedDeptId());
            ps.setString(6, txtStaffId.getText().trim());

            int updated = ps.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Staff updated successfully.");
                clearForm();
                loadStaff();
            }
        } catch (IllegalArgumentException ex) {
            showError("Invalid Date format. Use YYYY-MM-DD.");
        } catch (SQLException ex) {
            showError("Failed to update staff: " + ex.getMessage());
        }
    }

    private void deleteStaff() {
        String id = txtStaffId.getText().trim();
        if (id.isEmpty()) {
            showError("Select a staff member to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete staff " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM staff WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff deleted.");
            clearForm();
            loadStaff();
        } catch (SQLException ex) {
            showError("Cannot delete staff (may be assigned to a course): " + ex.getMessage());
        }
    }

    private boolean validateInputs() {
        if (txtStaffId.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()
                || txtRank.getText().trim().isEmpty() || txtDob.getText().trim().isEmpty()) {
            showError("All text fields are required.");
            return false;
        }
        if (cmbDept.getItemCount() == 0) {
            showError("No departments found. Add a department first in the Departments tab.");
            return false;
        }
        return true;
    }

    private String getSelectedDeptId() {
        String selected = (String) cmbDept.getSelectedItem();
        return selected.split(" - ")[0];
    }

    private void selectComboItemByPrefix(JComboBox<String> combo, String prefix) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(prefix)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        txtStaffId.setText("");
        txtStaffId.setEditable(true);
        txtName.setText("");
        txtRank.setText("");
        txtDob.setText("");
        cmbGender.setSelectedIndex(0);
        if (cmbDept.getItemCount() > 0) cmbDept.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}