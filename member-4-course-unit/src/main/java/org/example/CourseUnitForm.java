package org.example;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.util.Map;
import java.util.regex.Pattern;

public class CourseUnitForm extends JPanel {


    // Database Access


    private final DepartmentDAO departmentDAO =
            new DepartmentDAO();

    private final CourseUnitDAO courseUnitDAO =
            new CourseUnitDAO();

    private final DashboardDAO dashboardDAO =
            new DashboardDAO();



    // Form componenets


    private JTextField txtCode;
    private JTextField txtName;
    private JTextField txtCreditUnits;
    private JTextField txtSearch;

    private JComboBox<DepartmentItem> cmbDepartment;

    private JButton saveButton;

    private JTable courseUnitTable;

    private DefaultTableModel tableModel;

    private TableRowSorter<DefaultTableModel> sorter;

    private String editingCode = null;



    // Dashbord statistic


    private JLabel lblTotalCourseUnits;
    private JLabel lblTotalCreditUnits;
    private JLabel lblTotalDepartments;
    private JLabel lblTotalTeachingAssignments;



    // Constructor


    public CourseUnitForm() {

        setLayout(new BorderLayout(20, 20));

        setBackground(Theme.BG);

        setBorder(
                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25
                )
        );

        add(createHeader(), BorderLayout.NORTH);

        JPanel mainSection = new JPanel();

        mainSection.setBackground(Theme.BG);

        mainSection.setLayout(
                new BoxLayout(
                        mainSection,
                        BoxLayout.Y_AXIS
                )
        );

        JPanel statisticsPanel = createStatisticsPanel();

        JPanel registrationPanel = createRegistrationPanel();

        JPanel tablePanel = createTablePanel();


        statisticsPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 115)
        );

        statisticsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);


        registrationPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 230)
        );

        registrationPanel.setAlignmentX(Component.LEFT_ALIGNMENT);


        tablePanel.setAlignmentX(Component.LEFT_ALIGNMENT);


        mainSection.add(statisticsPanel);

        mainSection.add(Box.createVerticalStrut(20));

        mainSection.add(registrationPanel);

        mainSection.add(Box.createVerticalStrut(25));

        mainSection.add(tablePanel);


        JScrollPane scrollPane = new JScrollPane(mainSection);

        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollPane.getViewport().setBackground(Theme.BG);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        add(scrollPane, BorderLayout.CENTER);


        refreshData();
    }



    // HEADER


    private JPanel createHeader() {

        JPanel header = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        header.setBackground(Theme.BG);

        JLabel heading = new JLabel(
                "Course Unit Management"
        );

        heading.setForeground(Theme.TEXT);

        heading.setFont(Theme.TITLE);


        JLabel subtitle = new JLabel(
                "Register, manage and monitor academic course units"
        );

        subtitle.setForeground(Theme.MUTED);

        subtitle.setFont(Theme.SUBTITLE);


        header.add(heading);

        header.add(subtitle);

        return header;
    }



    // Statistic card


    private JPanel createStatisticsPanel() {

        JPanel statisticsPanel = new JPanel(
                new GridLayout(1, 4, 15, 0)
        );

        statisticsPanel.setBackground(Theme.BG);

        statisticsPanel.setOpaque(true);


        JPanel courseUnitsCard = createStatCard(
                "TOTAL COURSE UNITS",
                "0",
                Theme.ACCENT
        );

        lblTotalCourseUnits = getStatValue(courseUnitsCard);


        JPanel creditUnitsCard = createStatCard(
                "TOTAL CREDIT UNITS",
                "0",
                Theme.BLUE
        );

        lblTotalCreditUnits = getStatValue(creditUnitsCard);


        JPanel departmentsCard = createStatCard(
                "DEPARTMENTS",
                "0",
                Theme.PURPLE
        );

        lblTotalDepartments = getStatValue(departmentsCard);


        JPanel assignmentsCard = createStatCard(
                "TEACHING ASSIGNMENTS",
                "0",
                Theme.SUCCESS
        );

        lblTotalTeachingAssignments = getStatValue(assignmentsCard);


        statisticsPanel.add(courseUnitsCard);

        statisticsPanel.add(creditUnitsCard);

        statisticsPanel.add(departmentsCard);

        statisticsPanel.add(assignmentsCard);


        return statisticsPanel;
    }



    // Create Individual Stat card


    private JPanel createStatCard(
            String heading,
            String value,
            Color accent
    ) {

        RoundedPanel card = new RoundedPanel(18);

        card.setLayout(new BorderLayout(5, 8));

        card.setBackground(Theme.PANEL);

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 18, 15, 18
                )
        );


        JLabel title = new JLabel(heading);

        title.setForeground(Theme.MUTED);

        title.setFont(Theme.SMALL);


        JLabel number = new JLabel(value);

        number.setForeground(accent);

        number.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        25
                )
        );


        card.add(title, BorderLayout.NORTH);

        card.add(number, BorderLayout.CENTER);


        return card;
    }



    // Get Stat Value


    private JLabel getStatValue(JPanel card) {

        Component[] components = card.getComponents();

        for (Component component : components) {

            if (component instanceof JLabel) {

                JLabel label = (JLabel) component;

                if (label.getFont().getSize() == 25) {

                    return label;
                }
            }
        }

        return new JLabel("0");
    }



    // Refresh Dashboard statistic


    private void refreshDashboardStats() {

        lblTotalCourseUnits.setText(
                String.valueOf(
                        dashboardDAO.getTotalCourseUnits()
                )
        );


        lblTotalCreditUnits.setText(
                String.valueOf(
                        dashboardDAO.getTotalCreditUnits()
                )
        );


        lblTotalDepartments.setText(
                String.valueOf(
                        dashboardDAO.getTotalDepartments()
                )
        );


        lblTotalTeachingAssignments.setText(
                String.valueOf(
                        dashboardDAO.getTotalTeachingAssignments()
                )
        );
    }



    // Registration Panel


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
                "Register New Course Unit"
        );

        heading.setForeground(Theme.TEXT);

        heading.setFont(Theme.HEADING);

        panel.add(heading, BorderLayout.NORTH);


        JPanel fields = new JPanel(
                new GridLayout(1, 4, 15, 12)
        );

        fields.setBackground(Theme.PANEL);


        txtCode = createTextField("e.g. COMP330");

        txtName = createTextField("Enter course name");

        txtCreditUnits = createTextField("e.g. 3");

        cmbDepartment = new JComboBox<>();

        styleComboBox(cmbDepartment);


        fields.add(createField("Course Code", txtCode));

        fields.add(createField("Course Name", txtName));

        fields.add(createField("Credit Units", txtCreditUnits));

        fields.add(createField("Home Department", cmbDepartment));


        panel.add(fields, BorderLayout.CENTER);


        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        buttons.setBackground(Theme.PANEL);


        JButton clearButton = createButton(
                "Clear Fields",
                Theme.DANGER
        );


        saveButton = createButton(
                "Save Course Unit",
                Theme.ACCENT
        );


        clearButton.addActionListener(e -> clearFields());

        saveButton.addActionListener(e -> saveCourseUnit());


        buttons.add(clearButton);

        buttons.add(saveButton);


        panel.add(buttons, BorderLayout.SOUTH);


        return panel;
    }



    // Load Depaartment


    private void loadDepartments() {

        cmbDepartment.removeAllItems();

        cmbDepartment.addItem(
                new DepartmentItem(
                        null,
                        "Select Department"
                )
        );


        Map<String, String> departments =
                departmentDAO.getAllDepartments();


        for (Map.Entry<String, String> entry : departments.entrySet()) {

            cmbDepartment.addItem(
                    new DepartmentItem(
                            entry.getKey(),
                            entry.getValue()
                    )
            );
        }
    }



    // Save Course Unit


    private void saveCourseUnit() {

        String code = txtCode.getText().trim();

        String name = txtName.getText().trim();

        String creditText = txtCreditUnits.getText().trim();


        DepartmentItem department =
                (DepartmentItem) cmbDepartment.getSelectedItem();


        if (code.isEmpty() ||
                name.isEmpty() ||
                creditText.isEmpty()) {

            showMessage(
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        if (department == null ||
                department.getId() == null) {

            showMessage(
                    "Please select a home department.",
                    "Department Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        int creditUnits;

        try {

            creditUnits = Integer.parseInt(creditText);

            if (creditUnits <= 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showMessage(
                    "Credit units must be a positive whole number.",
                    "Invalid Credit Units",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        if (editingCode != null) {

            code = editingCode;
        }


        CourseUnit courseUnit = new CourseUnit(
                code,
                name,
                creditUnits,
                department.getId()
        );


        boolean success;


        if (editingCode == null) {

            success = courseUnitDAO.addCourseUnit(courseUnit);

        } else {

            success = courseUnitDAO.updateCourseUnit(courseUnit);
        }


        if (success) {

            showMessage(
                    editingCode == null
                            ? "Course unit registered successfully!"
                            : "Course unit updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );


            clearFields();

            refreshData();

        } else {

            showMessage(
                    "Could not save course unit. Check the course code "
                            + "and database connection.",
                    "Operation Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }



    // Load Course unit


    private void loadCourseUnits() {

        tableModel.setRowCount(0);


        Map<String, String> departments =
                departmentDAO.getAllDepartments();


        for (CourseUnit courseUnit :
                courseUnitDAO.getAllCourseUnits()) {

            String departmentName = departments.getOrDefault(
                    courseUnit.getHomeDept(),
                    courseUnit.getHomeDept()
            );


            tableModel.addRow(
                    new Object[]{
                            courseUnit.getCode(),
                            courseUnit.getName(),
                            courseUnit.getCreditUnits(),
                            departmentName
                    }
            );
        }
    }



    // Edit Course unit


    private void editSelectedCourseUnit() {

        int selectedRow = courseUnitTable.getSelectedRow();


        if (selectedRow == -1) {

            showMessage(
                    "Please select a course unit to edit.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        int modelRow = courseUnitTable.convertRowIndexToModel(selectedRow);


        String code = tableModel.getValueAt(modelRow, 0).toString();


        CourseUnit courseUnit =
                courseUnitDAO.getCourseUnitByCode(code);


        if (courseUnit == null) {

            showMessage(
                    "Could not retrieve the selected course unit.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }


        txtCode.setText(courseUnit.getCode());

        txtName.setText(courseUnit.getName());

        txtCreditUnits.setText(
                String.valueOf(courseUnit.getCreditUnits())
        );


        for (int i = 0; i < cmbDepartment.getItemCount(); i++) {

            DepartmentItem item = cmbDepartment.getItemAt(i);


            if (courseUnit.getHomeDept().equals(item.getId())) {

                cmbDepartment.setSelectedIndex(i);

                break;
            }
        }


        editingCode = code;

        txtCode.setEditable(false);

        saveButton.setText("Update Course Unit");
    }



    // Delete Course Unit function


    private void deleteSelectedCourseUnit() {

        int selectedRow = courseUnitTable.getSelectedRow();


        if (selectedRow == -1) {

            showMessage(
                    "Please select a course unit to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        int modelRow = courseUnitTable.convertRowIndexToModel(selectedRow);


        String code = tableModel.getValueAt(modelRow, 0).toString();


        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete course unit " + code + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );


        if (confirmation == JOptionPane.YES_OPTION) {

            boolean deleted = courseUnitDAO.deleteCourseUnit(code);


            if (deleted) {

                showMessage(
                        "Course unit deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );


                if (code.equals(editingCode)) {

                    clearFields();
                }


                refreshData();

            } else {

                showMessage(
                        "Could not delete course unit. It may be "
                                + "referenced by another database record.",
                        "Deletion Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }



    // Table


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
                "Registered Course Units"
        );

        heading.setForeground(Theme.TEXT);

        heading.setFont(Theme.HEADING);


        txtSearch = createTextField("Search course units...");

        txtSearch.setPreferredSize(new Dimension(260, 40));


        header.add(heading, BorderLayout.WEST);

        header.add(txtSearch, BorderLayout.EAST);


        panel.add(header, BorderLayout.NORTH);


        String[] columns = {
                "Course Code",
                "Course Name",
                "Credit Units",
                "Home Department"
        };


        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };


        courseUnitTable = new JTable(tableModel);

        sorter = new TableRowSorter<>(tableModel);

        courseUnitTable.setRowSorter(sorter);


        courseUnitTable.setBackground(Theme.BG);

        courseUnitTable.setForeground(Theme.TEXT);

        courseUnitTable.setFont(Theme.BASE);

        courseUnitTable.setRowHeight(38);

        courseUnitTable.setGridColor(Theme.PANEL);

        courseUnitTable.setSelectionBackground(Theme.ACCENT);

        courseUnitTable.setSelectionForeground(Theme.BG);

        courseUnitTable.setShowVerticalLines(false);


        JTableHeader tableHeader = courseUnitTable.getTableHeader();

        tableHeader.setBackground(Theme.PANEL);

        tableHeader.setForeground(Theme.ACCENT);

        tableHeader.setFont(Theme.BUTTON);

        tableHeader.setPreferredSize(new Dimension(0, 40));


        JScrollPane scrollPane = new JScrollPane(courseUnitTable);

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


        editButton.addActionListener(e -> editSelectedCourseUnit());

        deleteButton.addActionListener(e -> deleteSelectedCourseUnit());


        actions.add(editButton);

        actions.add(deleteButton);


        panel.add(actions, BorderLayout.SOUTH);


        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {

                        filterCourseUnits();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {

                        filterCourseUnits();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {

                        filterCourseUnits();
                    }
                }
        );


        return panel;
    }



    // Search


    private void filterCourseUnits() {

        String search = txtSearch.getText().trim();


        if (search.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(search)
                    )
            );
        }
    }



    // Field creation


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


    // ==========================================
    // TEXT FIELD
    // ==========================================

    private JTextField createTextField(String placeholder) {

        JTextField field = new JTextField();


        field.setBackground(Theme.BG);

        field.setForeground(Theme.TEXT);

        field.setCaretColor(Theme.ACCENT);

        field.setFont(Theme.BASE);

        field.setPreferredSize(new Dimension(180, 40));


        field.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(Theme.BORDER, 12),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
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

        comboBox.setPreferredSize(new Dimension(180, 40));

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
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        );


        return button;
    }



    // Clear Field


    private void clearFields() {

        txtCode.setText("");

        txtName.setText("");

        txtCreditUnits.setText("");


        if (cmbDepartment.getItemCount() > 0) {

            cmbDepartment.setSelectedIndex(0);
        }


        editingCode = null;

        txtCode.setEditable(true);

        saveButton.setText("Save Course Unit");
    }



    // Refresh Data


    public void refreshData() {

        loadDepartments();

        loadCourseUnits();

        refreshDashboardStats();
    }



    // Messages


    private void showMessage(
            String message,
            String title,
            int type
    ) {

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                type
        );
    }



    //  Bodre radius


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
                    x,
                    y,
                    width - 1,
                    height - 1,
                    radius,
                    radius
            );


            g2.dispose();
        }


        @Override
        public Insets getBorderInsets(Component c) {

            return new Insets(5, 10, 5, 10);
        }
    }



    //  Panel border radius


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
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    radius,
                    radius
            );


            g2.dispose();


            super.paintComponent(g);
        }
    }
}