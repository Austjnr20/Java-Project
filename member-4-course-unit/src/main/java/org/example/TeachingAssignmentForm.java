package org.example;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class TeachingAssignmentForm extends JPanel {

    private final TeachingAssignmentDAO assignmentDAO =
            new TeachingAssignmentDAO();

    private final CourseUnitDAO courseUnitDAO =
            new CourseUnitDAO();

    private JComboBox<StaffItem> cmbStaff;
    private JComboBox<CourseItem> cmbCourse;

    private JTextField txtAcademicYear;

    private JComboBox<String> cmbSemester;

    private JButton btnSave;

    private Integer editingAssignmentId = null;

    private JTable assignmentTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField txtSearch;



    // Constructor


    public TeachingAssignmentForm() {

        setLayout(new BorderLayout());

        setBackground(Theme.BG);

        setBorder(
                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25
                )
        );

        JPanel header = createHeader();

        JPanel mainSection = new JPanel();

        mainSection.setBackground(Theme.BG);

        mainSection.setLayout(
                new BoxLayout(mainSection, BoxLayout.Y_AXIS)
        );

        JPanel registrationPanel = createRegistrationPanel();

        JPanel tablePanel = createTablePanel();

        registrationPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 250)
        );

        registrationPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        tablePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainSection.add(registrationPanel);

        mainSection.add(Box.createVerticalStrut(25));

        mainSection.add(tablePanel);

        JScrollPane scrollPane = new JScrollPane(mainSection);

        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollPane.getViewport().setBackground(Theme.BG);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        add(header, BorderLayout.NORTH);

        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }



    // Header


    private JPanel createHeader() {

        JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));

        header.setBackground(Theme.BG);

        JLabel heading = new JLabel(
                "Teaching Assignment Management"
        );

        heading.setForeground(Theme.TEXT);

        heading.setFont(Theme.TITLE);

        JLabel subtitle = new JLabel(
                "Assign lecturers to course units and manage teaching responsibilities"
        );

        subtitle.setForeground(Theme.MUTED);

        subtitle.setFont(Theme.SUBTITLE);

        header.add(heading);

        header.add(subtitle);

        return header;
    }



    // Registration panel


    private JPanel createRegistrationPanel() {

        RoundedPanel panel = new RoundedPanel(20);

        panel.setLayout(new BorderLayout(15, 20));

        panel.setBackground(Theme.PANEL);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20
                )
        );

        JLabel heading = new JLabel(
                "Create Teaching Assignment"
        );

        heading.setForeground(Theme.TEXT);

        heading.setFont(Theme.HEADING);

        panel.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(
                new GridLayout(1, 4, 15, 12)
        );

        fields.setBackground(Theme.PANEL);

        cmbStaff = new JComboBox<>();

        cmbCourse = new JComboBox<>();

        txtAcademicYear = createTextField("e.g. 2026/2027");

        cmbSemester = new JComboBox<>(new String[]{
                "Select Semester",
                "Semester 1",
                "Semester 2",
                "Semester 3"
        });

        styleComboBox(cmbStaff);

        styleComboBox(cmbCourse);

        styleComboBox(cmbSemester);

        fields.add(createField("Staff Member", cmbStaff));

        fields.add(createField("Course Unit", cmbCourse));

        fields.add(createField("Academic Year", txtAcademicYear));

        fields.add(createField("Semester", cmbSemester));

        panel.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        buttons.setBackground(Theme.PANEL);

        JButton btnClear = createButton(
                "Clear Fields",
                Theme.DANGER
        );

        btnSave = createButton(
                "Register Assignment",
                Theme.ACCENT
        );

        btnClear.addActionListener(e -> clearFields());

        btnSave.addActionListener(e -> saveAssignment());

        buttons.add(btnClear);

        buttons.add(btnSave);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }



    // LOoad staff


    private void loadStaff() {

        cmbStaff.removeAllItems();

        cmbStaff.addItem(
                new StaffItem(null, "Select Staff Member")
        );

        Map<String, String> staffMembers =
                assignmentDAO.getAllStaff();

        for (Map.Entry<String, String> entry :
                staffMembers.entrySet()) {

            cmbStaff.addItem(
                    new StaffItem(
                            entry.getKey(),
                            entry.getValue()
                    )
            );
        }
    }



    // load Course unit


    private void loadCourseUnits() {

        cmbCourse.removeAllItems();

        cmbCourse.addItem(
                new CourseItem(null, "Select Course Unit")
        );

        List<CourseUnit> courseUnits =
                courseUnitDAO.getAllCourseUnits();

        for (CourseUnit courseUnit : courseUnits) {

            cmbCourse.addItem(
                    new CourseItem(
                            courseUnit.getCode(),
                            courseUnit.getCode()
                                    + " - "
                                    + courseUnit.getName()
                    )
            );
        }
    }



    // Save Assignment

    private void saveAssignment() {

        StaffItem selectedStaff =
                (StaffItem) cmbStaff.getSelectedItem();

        CourseItem selectedCourse =
                (CourseItem) cmbCourse.getSelectedItem();

        String academicYear =
                txtAcademicYear.getText().trim();

        String semester =
                (String) cmbSemester.getSelectedItem();

        if (selectedStaff == null ||
                selectedStaff.getId() == null) {

            showWarning("Please select a staff member.");

            return;
        }

        if (selectedCourse == null ||
                selectedCourse.getCode() == null) {

            showWarning("Please select a course unit.");

            return;
        }

        if (academicYear.isEmpty()) {

            showWarning("Please enter the academic year.");

            return;
        }

        if (!academicYear.matches("\\d{4}/\\d{4}")) {

            showWarning(
                    "Enter academic year in this format: 2026/2027"
            );

            return;
        }

        String[] years = academicYear.split("/");

        int firstYear = Integer.parseInt(years[0]);

        int secondYear = Integer.parseInt(years[1]);

        if (secondYear != firstYear + 1) {

            showWarning(
                    "The second year must follow the first year."
            );

            return;
        }

        if (semester == null ||
                semester.equals("Select Semester")) {

            showWarning("Please select a semester.");

            return;
        }

        TeachingAssignment assignment =
                new TeachingAssignment(
                        editingAssignmentId == null
                                ? 0 : editingAssignmentId,
                        selectedStaff.getId(),
                        selectedCourse.getCode(),
                        academicYear,
                        semester
                );

        boolean success;

        if (editingAssignmentId == null) {

            success = assignmentDAO.addTeachingAssignment(
                    assignment
            );

        } else {

            success = assignmentDAO.updateTeachingAssignment(
                    assignment
            );
        }

        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    editingAssignmentId == null
                            ? "Teaching assignment registered successfully!"
                            : "Teaching assignment updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

            refreshData();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save teaching assignment.\n\n"
                            + "Possible reasons:\n"
                            + "- The staff member or course unit does not exist.\n"
                            + "- This assignment already exists for the selected year and semester.\n"
                            + "- The database connection failed.",
                    "Operation Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }



    // Load Assignment


    private void loadAssignments() {

        tableModel.setRowCount(0);

        Map<String, String> staffMembers =
                assignmentDAO.getAllStaff();

        List<CourseUnit> courseUnits =
                courseUnitDAO.getAllCourseUnits();

        Map<String, String> courseNames =
                new java.util.HashMap<>();

        for (CourseUnit courseUnit : courseUnits) {

            courseNames.put(
                    courseUnit.getCode(),
                    courseUnit.getName()
            );
        }

        List<TeachingAssignment> assignments =
                assignmentDAO.getAllTeachingAssignments();

        for (TeachingAssignment assignment : assignments) {

            String staffName = staffMembers.getOrDefault(
                    assignment.getStaffId(),
                    "Unknown Staff"
            );

            String courseName = courseNames.getOrDefault(
                    assignment.getCourseCode(),
                    "Unknown Course"
            );

            tableModel.addRow(new Object[]{

                    assignment.getAssignmentId(),

                    assignment.getStaffId(),

                    staffName,

                    assignment.getCourseCode(),

                    courseName,

                    assignment.getAcademicYear(),

                    assignment.getSemester()
            });
        }
    }



    // Edit Assignment


    private void editAssignment() {

        int selectedRow = assignmentTable.getSelectedRow();

        if (selectedRow == -1) {

            showWarning("Please select an assignment to edit.");

            return;
        }

        int modelRow =
                assignmentTable.convertRowIndexToModel(selectedRow);

        int assignmentId = Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString()
        );

        TeachingAssignment assignment =
                assignmentDAO.getTeachingAssignmentById(
                        assignmentId
                );

        if (assignment == null) {

            showWarning(
                    "Could not retrieve the selected assignment."
            );

            return;
        }

        for (int i = 0; i < cmbStaff.getItemCount(); i++) {

            StaffItem item = cmbStaff.getItemAt(i);

            if (assignment.getStaffId().equals(item.getId())) {

                cmbStaff.setSelectedIndex(i);

                break;
            }
        }

        for (int i = 0; i < cmbCourse.getItemCount(); i++) {

            CourseItem item = cmbCourse.getItemAt(i);

            if (assignment.getCourseCode().equals(item.getCode())) {

                cmbCourse.setSelectedIndex(i);

                break;
            }
        }

        txtAcademicYear.setText(
                assignment.getAcademicYear()
        );

        cmbSemester.setSelectedItem(
                assignment.getSemester()
        );

        editingAssignmentId = assignmentId;

        btnSave.setText("Update Assignment");
    }



    // Delete Asignment


    private void deleteAssignment() {

        int selectedRow = assignmentTable.getSelectedRow();

        if (selectedRow == -1) {

            showWarning("Please select an assignment to delete.");

            return;
        }

        int modelRow =
                assignmentTable.convertRowIndexToModel(selectedRow);

        int assignmentId = Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString()
        );

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete assignment #"
                        + assignmentId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            boolean success =
                    assignmentDAO.deleteTeachingAssignment(
                            assignmentId
                    );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Teaching assignment deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                if (editingAssignmentId != null
                        && editingAssignmentId == assignmentId) {

                    clearFields();
                }

                refreshData();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not delete the teaching assignment.",
                        "Deletion Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }



    // Table panel


    private JPanel createTablePanel() {

        RoundedPanel panel = new RoundedPanel(20);

        panel.setLayout(new BorderLayout(10, 15));

        panel.setBackground(Theme.PANEL);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20
                )
        );

        JPanel header = new JPanel(new BorderLayout(15, 0));

        header.setBackground(Theme.PANEL);

        JLabel heading = new JLabel(
                "Registered Teaching Assignments"
        );

        heading.setForeground(Theme.TEXT);

        heading.setFont(Theme.HEADING);

        txtSearch = createTextField("Search assignments...");

        txtSearch.setPreferredSize(
                new Dimension(260, 40)
        );

        header.add(heading, BorderLayout.WEST);

        header.add(txtSearch, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        String[] columns = {

                "Assignment ID",
                "Staff ID",
                "Staff Name",
                "Course Code",
                "Course Name",
                "Academic Year",
                "Semester"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        assignmentTable = new JTable(tableModel);

        sorter = new TableRowSorter<>(tableModel);

        assignmentTable.setRowSorter(sorter);

        assignmentTable.setBackground(Theme.BG);

        assignmentTable.setForeground(Theme.TEXT);

        assignmentTable.setFont(Theme.BASE);

        assignmentTable.setRowHeight(38);

        assignmentTable.setGridColor(Theme.PANEL);

        assignmentTable.setSelectionBackground(Theme.ACCENT);

        assignmentTable.setSelectionForeground(Theme.BG);

        assignmentTable.setShowVerticalLines(false);

        JTableHeader tableHeader =
                assignmentTable.getTableHeader();

        tableHeader.setBackground(Theme.PANEL);

        tableHeader.setForeground(Theme.ACCENT);

        tableHeader.setFont(Theme.BUTTON);

        tableHeader.setPreferredSize(
                new Dimension(0, 40)
        );

        JScrollPane scrollPane = new JScrollPane(assignmentTable);

        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollPane.getViewport().setBackground(Theme.BG);

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 5)
        );

        actions.setBackground(Theme.PANEL);

        JButton editButton = createButton(
                "Edit Selected",
                Theme.BLUE
        );

        JButton deleteButton = createButton(
                "Delete Selected",
                Theme.DANGER
        );

        editButton.addActionListener(e -> editAssignment());

        deleteButton.addActionListener(e -> deleteAssignment());

        actions.add(editButton);

        actions.add(deleteButton);

        panel.add(actions, BorderLayout.SOUTH);

        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filterAssignments();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filterAssignments();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filterAssignments();
                    }
                }
        );

        return panel;
    }



    // SEARCH


    private void filterAssignments() {

        String searchText = txtSearch.getText().trim();

        if (searchText.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(searchText)
                    )
            );
        }
    }



    // Field Creation


    private JPanel createField(
            String labelText,
            JComponent component
    ) {

        JPanel panel = new JPanel(new BorderLayout(5, 8));

        panel.setBackground(Theme.PANEL);

        JLabel label = new JLabel(labelText);

        label.setForeground(Theme.TEXT);

        label.setFont(Theme.BASE);

        panel.add(label, BorderLayout.NORTH);

        panel.add(component, BorderLayout.CENTER);

        return panel;
    }



    // Text field


    private JTextField createTextField(String placeholder) {

        JTextField field = new JTextField();

        field.setBackground(Theme.BG);

        field.setForeground(Theme.TEXT);

        field.setCaretColor(Theme.ACCENT);

        field.setFont(Theme.BASE);

        field.setPreferredSize(
                new Dimension(180, 40)
        );

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(Theme.BORDER, 12),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12
                        )
                )
        );

        field.putClientProperty(
                "JTextField.placeholderText",
                placeholder
        );

        return field;
    }



    // Combo box


    private void styleComboBox(JComboBox<?> comboBox) {

        comboBox.setBackground(Theme.BG);

        comboBox.setForeground(Theme.TEXT);

        comboBox.setFont(Theme.BASE);

        comboBox.setPreferredSize(
                new Dimension(180, 40)
        );

        comboBox.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }



    // Button


    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);

        button.setForeground(Theme.BG);

        button.setFont(Theme.BUTTON);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setOpaque(true);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 18, 10, 18
                )
        );

        return button;
    }



    // Clear fields


    private void clearFields() {

        cmbStaff.setSelectedIndex(0);

        cmbCourse.setSelectedIndex(0);

        txtAcademicYear.setText("");

        cmbSemester.setSelectedIndex(0);

        editingAssignmentId = null;

        btnSave.setText("Register Assignment");
    }



    // Refresh data


    public void refreshData() {

        loadStaff();

        loadCourseUnits();

        loadAssignments();
    }



    // Warning


    private void showWarning(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Validation",
                JOptionPane.WARNING_MESSAGE
        );
    }



    // Staff item


    private static class StaffItem {

        private final String id;

        private final String name;

        public StaffItem(String id, String name) {

            this.id = id;

            this.name = name;
        }

        public String getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }



    // Course item


    private static class CourseItem {

        private final String code;

        private final String name;

        public CourseItem(String code, String name) {

            this.code = code;

            this.name = name;
        }

        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return name;
        }
    }



    // Rounded Border


    private static class RoundedBorder extends AbstractBorder {

        private final Color color;

        private final int radius;

        public RoundedBorder(Color color, int radius) {

            this.color = color;

            this.radius = radius;
        }

        @Override
        public void paintBorder(
                Component c,
                Graphics g,
                int x,
                int y,
                int width,
                int height
        ) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);

            g2.drawRoundRect(
                    x, y,
                    width - 1,
                    height - 1,
                    radius, radius
            );

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {

            return new Insets(5, 10, 5, 10);
        }
    }


    // Border radius pannel

    private static class RoundedPanel extends JPanel {

        private final int radius;

        public RoundedPanel(int radius) {

            this.radius = radius;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(getBackground());

            g2.fillRoundRect(
                    0, 0,
                    getWidth(),
                    getHeight(),
                    radius, radius
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}