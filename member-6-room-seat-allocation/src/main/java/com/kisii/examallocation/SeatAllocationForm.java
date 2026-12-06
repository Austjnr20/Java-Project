package com.kisii.examallocation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class SeatAllocationForm extends JFrame {

    private final RoomDAO roomDAO = new RoomDAO();

    private final SeatAllocationService allocationService =
            new SeatAllocationService();

    private JComboBox<CourseOption> courseCombo;
    private JComboBox<RoomOption> roomCombo;

    private JTextField dateField;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextField searchField;

    private JLabel capacityLabel;
    private JLabel selectedCountLabel;

    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JButton allocateButton;

    public SeatAllocationForm() {
        initializeUI();
        loadCourses();
        loadRooms();
        loadStudents();
        updateRoomCapacity();
    }

    private void initializeUI() {

        setTitle("Examination Seat Allocation");
        setSize(1150, 750);
        setMinimumSize(new java.awt.Dimension(900, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel heading = new JLabel(
                "EXAMINATION SEAT ALLOCATION",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("SansSerif", Font.BOLD, 23));

        JButton dashboardButton = new JButton("Dashboard");
        JButton roomsButton = new JButton("Room Management");

        JPanel navigation = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        navigation.add(dashboardButton);
        navigation.add(roomsButton);

        JPanel header = new JPanel(new BorderLayout());
        header.add(heading, BorderLayout.CENTER);
        header.add(navigation, BorderLayout.SOUTH);

        // Examination details

        JPanel detailsPanel = new JPanel(
                new GridLayout(3, 4, 10, 10)
        );

        detailsPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Examination Details"
                )
        );

        courseCombo = new JComboBox<>();
        roomCombo = new JComboBox<>();

        dateField = new JTextField(LocalDate.now().toString());
        startTimeField = new JTextField("09:00");
        endTimeField = new JTextField("11:00");

        capacityLabel = new JLabel("Room capacity: --");

        detailsPanel.add(new JLabel("Course Unit:"));
        detailsPanel.add(courseCombo);

        detailsPanel.add(new JLabel("Examination Room:"));
        detailsPanel.add(roomCombo);

        detailsPanel.add(
                new JLabel("Examination Date (YYYY-MM-DD):")
        );

        detailsPanel.add(dateField);

        detailsPanel.add(new JLabel("Room Capacity:"));
        detailsPanel.add(capacityLabel);

        detailsPanel.add(new JLabel("Start Time (HH:MM):"));
        detailsPanel.add(startTimeField);

        detailsPanel.add(new JLabel("End Time (HH:MM):"));
        detailsPanel.add(endTimeField);

        // Student selection

        JPanel studentPanel = new JPanel(
                new BorderLayout(8, 8)
        );

        studentPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Select Students Sitting This Examination"
                )
        );

        JLabel instruction = new JLabel(
                "Tick the checkbox beside each student "
                + "who will sit this examination."
        );

        searchField = new JTextField();

        searchField.setToolTipText(
                "Search by registration number or student name"
        );

        JPanel searchPanel = new JPanel(
                new BorderLayout(8, 8)
        );

        searchPanel.add(
                new JLabel("Search students:"),
                BorderLayout.WEST
        );

        searchPanel.add(
                searchField,
                BorderLayout.CENTER
        );

        JPanel studentTop = new JPanel(
                new BorderLayout(5, 5)
        );

        studentTop.add(instruction, BorderLayout.NORTH);
        studentTop.add(searchPanel, BorderLayout.SOUTH);

        studentTableModel = new DefaultTableModel(
                new Object[]{
                    "Select",
                    "Student ID",
                    "Registration Number",
                    "First Name",
                    "Last Name"
                },
                0
        ) {

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0
                        ? Boolean.class
                        : Object.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        studentTable = new JTable(studentTableModel);

        studentTable.setRowHeight(27);

        studentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        studentTable.getColumnModel()
                .getColumn(0).setPreferredWidth(55);

        studentTable.getColumnModel()
                .getColumn(1).setPreferredWidth(75);

        studentTable.getColumnModel()
                .getColumn(2).setPreferredWidth(170);

        studentTable.getColumnModel()
                .getColumn(3).setPreferredWidth(140);

        studentTable.getColumnModel()
                .getColumn(4).setPreferredWidth(140);

        sorter = new TableRowSorter<>(studentTableModel);
        studentTable.setRowSorter(sorter);

        JButton selectAllButton = new JButton("Select All");

        JButton clearSelectionButton =
                new JButton("Clear Selection");

        selectedCountLabel = new JLabel(
                "Selected students: 0"
        );

        JPanel selectionActions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        selectionActions.add(selectAllButton);
        selectionActions.add(clearSelectionButton);
        selectionActions.add(selectedCountLabel);

        JPanel tableArea = new JPanel(
                new BorderLayout(5, 5)
        );

        tableArea.add(studentTop, BorderLayout.NORTH);

        tableArea.add(
                new JScrollPane(studentTable),
                BorderLayout.CENTER
        );

        tableArea.add(
                selectionActions,
                BorderLayout.SOUTH
        );

        // Bottom actions

        allocateButton = new JButton(
                "GENERATE RANDOM SEATS"
        );

        JButton refreshButton = new JButton(
                "Refresh Students"
        );

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 8)
        );

        bottom.add(refreshButton);
        bottom.add(allocateButton);

        JPanel center = new JPanel(
                new BorderLayout(12, 12)
        );

        center.add(detailsPanel, BorderLayout.NORTH);
        center.add(tableArea, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        add(root);

        // Navigation

        dashboardButton.addActionListener(e -> {
            new DashboardForm().setVisible(true);
            dispose();
        });

        roomsButton.addActionListener(e -> {
            new RoomForm().setVisible(true);
            dispose();
        });

        // Room capacity

        roomCombo.addActionListener(
                e -> updateRoomCapacity()
        );

        // Checkbox selection count

        studentTableModel.addTableModelListener(
                e -> updateSelectedCount()
        );

        selectAllButton.addActionListener(e -> {

            for (int row = 0;
                    row < studentTableModel.getRowCount();
                    row++) {

                studentTableModel.setValueAt(true, row, 0);
            }

            updateSelectedCount();
        });

        clearSelectionButton.addActionListener(e -> {

            for (int row = 0;
                    row < studentTableModel.getRowCount();
                    row++) {

                studentTableModel.setValueAt(false, row, 0);
            }

            updateSelectedCount();
        });

        // Student search

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filterStudents();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterStudents();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterStudents();
            }
        });

        refreshButton.addActionListener(e -> loadStudents());

        allocateButton.addActionListener(
                e -> allocateSeats()
        );
    }

    // ---------------------------------------------------------
    // LOAD COURSES
    // ---------------------------------------------------------

    private void loadCourses() {

        courseCombo.removeAllItems();

        String sql = """
                SELECT course_code, course_name
                FROM courses
                ORDER BY course_code
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                courseCombo.addItem(
                        new CourseOption(
                                rs.getString("course_code"),
                                rs.getString("course_name")
                        )
                );
            }

        } catch (SQLException e) {

            showError(
                    "Could not load courses: " + e.getMessage()
            );
        }
    }

    // ---------------------------------------------------------
    // LOAD ROOMS
    // ---------------------------------------------------------

    private void loadRooms() {

        roomCombo.removeAllItems();

        try {

            for (Room room : roomDAO.getAllRooms()) {

                roomCombo.addItem(
                        new RoomOption(
                                room.getRoomId(),
                                room.getRoomName(),
                                room.getCapacity()
                        )
                );
            }

        } catch (SQLException e) {

            showError(
                    "Could not load rooms: " + e.getMessage()
            );
        }
    }

    // ---------------------------------------------------------
    // LOAD STUDENTS
    // ---------------------------------------------------------

    private void loadStudents() {

        studentTableModel.setRowCount(0);

        try {

            List<StudentCandidate> students =
                    allocationService.getAllStudents();

            for (StudentCandidate student : students) {

                studentTableModel.addRow(
                        new Object[]{
                            false,
                            student.getStudentId(),
                            student.getRegistrationNumber(),
                            student.getFirstName(),
                            student.getLastName()
                        }
                );
            }

            updateSelectedCount();

        } catch (SQLException e) {

            showError(
                    "Could not load students: " + e.getMessage()
            );
        }
    }

    // ---------------------------------------------------------
    // FILTER STUDENTS
    // ---------------------------------------------------------

    private void filterStudents() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(search),
                            2, 3, 4
                    )
            );
        }
    }

    // ---------------------------------------------------------
    // UPDATE SELECTED STUDENT COUNT
    // ---------------------------------------------------------

    private void updateSelectedCount() {

        int count = 0;

        for (int row = 0;
                row < studentTableModel.getRowCount();
                row++) {

            if (Boolean.TRUE.equals(
                    studentTableModel.getValueAt(row, 0)
            )) {
                count++;
            }
        }

        selectedCountLabel.setText(
                "Selected students: " + count
        );
    }

    // ---------------------------------------------------------
    // UPDATE ROOM CAPACITY
    // ---------------------------------------------------------

    private void updateRoomCapacity() {

        RoomOption room =
                (RoomOption) roomCombo.getSelectedItem();

        if (room == null) {

            capacityLabel.setText("No room selected");
            return;
        }

        capacityLabel.setText(
                room.capacity + " seats available in this room"
        );
    }

    // ---------------------------------------------------------
    // GET SELECTED STUDENTS
    // ---------------------------------------------------------

    private List<StudentCandidate> getSelectedStudents() {

        List<StudentCandidate> selected =
                new ArrayList<>();

        for (int row = 0;
                row < studentTableModel.getRowCount();
                row++) {

            if (Boolean.TRUE.equals(
                    studentTableModel.getValueAt(row, 0)
            )) {

                int studentId = Integer.parseInt(
                        studentTableModel.getValueAt(row, 1)
                                .toString()
                );

                String registrationNumber =
                        studentTableModel.getValueAt(row, 2)
                                .toString();

                String firstName =
                        studentTableModel.getValueAt(row, 3)
                                .toString();

                String lastName =
                        studentTableModel.getValueAt(row, 4)
                                .toString();

                selected.add(
                        new StudentCandidate(
                                studentId,
                                registrationNumber,
                                firstName,
                                lastName,
                                ""
                        )
                );
            }
        }

        return selected;
    }

    // ---------------------------------------------------------
    // ALLOCATE SEATS AND OPEN RESULTS
    // ---------------------------------------------------------

    private void allocateSeats() {

        // Commit any checkbox edit before reading selections.
        if (studentTable.isEditing()) {

            if (!studentTable.getCellEditor().stopCellEditing()) {
                showError("Please complete the current student selection.");
                return;
            }
        }

        CourseOption course =
                (CourseOption) courseCombo.getSelectedItem();

        RoomOption room =
                (RoomOption) roomCombo.getSelectedItem();

        if (course == null) {

            showError("Please select a course unit.");
            return;
        }

        if (room == null) {

            showError("Please select an examination room.");
            return;
        }

        List<StudentCandidate> selectedStudents =
                getSelectedStudents();

        if (selectedStudents.isEmpty()) {

            showError("Please select at least one student.");
            return;
        }

        if (selectedStudents.size() > room.capacity) {

            showError(
                    "The selected students exceed the room capacity.\n"
                    + "Room capacity: " + room.capacity
                    + "\nSelected students: "
                    + selectedStudents.size()
            );

            return;
        }

        try {

            LocalDate examDate =
                    LocalDate.parse(dateField.getText().trim());

            LocalTime startTime =
                    LocalTime.parse(startTimeField.getText().trim());

            LocalTime endTime =
                    LocalTime.parse(endTimeField.getText().trim());

            if (!endTime.isAfter(startTime)) {

                showError(
                        "The examination end time must be after the start time."
                );

                return;
            }

            boolean available =
                    allocationService.isRoomAvailable(
                            room.roomId,
                            selectedStudents.size(),
                            examDate,
                            startTime,
                            endTime
                    );

            if (!available) {

                showError(
                        "This room is unavailable for the selected "
                        + "examination date and time, or it does not "
                        + "have enough capacity."
                );

                return;
            }

            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "Course: " + course.courseCode
                    + "\nRoom: " + room.roomName
                    + "\nDate: " + examDate
                    + "\nTime: " + startTime + " - " + endTime
                    + "\nSelected students: "
                    + selectedStudents.size()
                    + "\n\nGenerate random seat numbers now?",
                    "Confirm Seat Allocation",
                    JOptionPane.YES_NO_OPTION
            );

            if (answer != JOptionPane.YES_OPTION) {
                return;
            }

            // Disable the button to prevent accidental double submission.
            allocateButton.setEnabled(false);

            // Save allocation and retrieve its generated ID.
            int allocationId =
                    allocationService.allocateSeats(
                            room.roomId,
                            course.courseCode,
                            examDate,
                            startTime,
                            endTime,
                            selectedStudents
                    );

            JOptionPane.showMessageDialog(
                    this,
                    "Seat allocation completed successfully!\n"
                    + "Allocation ID: " + allocationId
                    + "\nStudents allocated: "
                    + selectedStudents.size()
                    + "\n\nOpening allocation results...",
                    "Allocation Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Open the results belonging to this exact allocation.
            AllocationResultsForm resultsForm =
                    new AllocationResultsForm(allocationId);

            resultsForm.setVisible(true);

            // Close the allocation form.
            dispose();

        } catch (DateTimeParseException e) {

            showError(
                    "Enter the date as YYYY-MM-DD and time as HH:MM.\n"
                    + "Example date: 2026-12-10\n"
                    + "Example time: 09:00"
            );

        } catch (SQLException e) {

            showError(
                    "Seat allocation failed: " + e.getMessage()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            showError(e.getMessage());

        } catch (RuntimeException e) {

            showError(
                    "An unexpected error occurred: " + e.getMessage()
            );

        } finally {

            if (isDisplayable()) {
                allocateButton.setEnabled(true);
            }
        }
    }

    // ---------------------------------------------------------
    // DISPLAY ERRORS
    // ---------------------------------------------------------

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Seat Allocation",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ---------------------------------------------------------
    // COURSE OPTION
    // ---------------------------------------------------------

    private static class CourseOption {

        private final String courseCode;
        private final String courseName;

        CourseOption(String courseCode, String courseName) {

            this.courseCode = courseCode;
            this.courseName = courseName;
        }

        @Override
        public String toString() {

            return courseCode + " - " + courseName;
        }
    }

    // ---------------------------------------------------------
    // ROOM OPTION
    // ---------------------------------------------------------

    private static class RoomOption {

        private final int roomId;
        private final String roomName;
        private final int capacity;

        RoomOption(int roomId, String roomName, int capacity) {

            this.roomId = roomId;
            this.roomName = roomName;
            this.capacity = capacity;
        }

        @Override
        public String toString() {

            return roomName + " (Capacity: " + capacity + ")";
        }
    }

    // ---------------------------------------------------------
    // MAIN METHOD
    // ---------------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new SeatAllocationForm().setVisible(true)
        );
    }
}