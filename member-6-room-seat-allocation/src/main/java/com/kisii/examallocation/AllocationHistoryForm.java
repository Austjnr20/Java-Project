package com.kisii.examallocation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class AllocationHistoryForm extends JFrame {

    private final SeatAllocationService service =
            new SeatAllocationService();

    private JTable allocationTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;
    private JLabel recordCountLabel;

    public AllocationHistoryForm() {

        initializeUI();
        loadAllocationHistory();
    }

    // ---------------------------------------------------------
    // INITIALIZE USER INTERFACE
    // ---------------------------------------------------------

    private void initializeUI() {

        setTitle("Examination Allocation Management");
        setSize(1200, 720);
        setMinimumSize(new java.awt.Dimension(950, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));

        root.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel heading = new JLabel(
                "EXAMINATION ALLOCATION MANAGEMENT",
                SwingConstants.CENTER
        );

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );

        JLabel subtitle = new JLabel(
                "View, search, manage and inspect saved examination allocations.",
                SwingConstants.CENTER
        );

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 5, 5));

        titlePanel.add(heading);
        titlePanel.add(subtitle);

        JButton dashboardButton = new JButton("Dashboard");
        JButton newAllocationButton = new JButton("New Allocation");

        JPanel navigationPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        navigationPanel.add(dashboardButton);
        navigationPanel.add(newAllocationButton);

        JPanel header = new JPanel(new BorderLayout(5, 8));

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(navigationPanel, BorderLayout.SOUTH);

        // Search panel

        searchField = new JTextField();

        searchField.setToolTipText(
                "Search by allocation ID, course, room or date"
        );

        JPanel searchPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        searchPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Search Examination Allocations"
                )
        );

        searchPanel.add(
                new JLabel("Search:"),
                BorderLayout.WEST
        );

        searchPanel.add(
                searchField,
                BorderLayout.CENTER
        );

        // Allocation table

        String[] columns = {
            "Allocation ID",
            "Course Code",
            "Course Name",
            "Examination Room",
            "Exam Date",
            "Start Time",
            "End Time",
            "Candidates",
            "Room Capacity"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        allocationTable = new JTable(tableModel);

        allocationTable.setRowHeight(28);

        allocationTable.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        allocationTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        allocationTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        sorter = new TableRowSorter<>(tableModel);

        allocationTable.setRowSorter(sorter);

        allocationTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF
        );

        int[] widths = {
            90, 110, 190, 160, 110, 100, 100, 90, 110
        };

        for (int i = 0; i < widths.length; i++) {

            allocationTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JScrollPane tableScrollPane =
                new JScrollPane(allocationTable);

        tableScrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Saved Examination Allocations"
                )
        );

        // Action buttons

        JButton viewButton = new JButton("View Seating Results");

        JButton deleteButton = new JButton("Delete Allocation");

        JButton refreshButton = new JButton("Refresh History");

        JButton closeButton = new JButton("Close");

        recordCountLabel = new JLabel(
                "Total allocations: 0"
        );

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 8)
        );

        actionPanel.add(viewButton);
        actionPanel.add(deleteButton);
        actionPanel.add(refreshButton);
        actionPanel.add(closeButton);

        JPanel bottomPanel = new JPanel(
                new BorderLayout()
        );

        bottomPanel.add(
                recordCountLabel,
                BorderLayout.WEST
        );

        bottomPanel.add(
                actionPanel,
                BorderLayout.CENTER
        );

        JPanel centerPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        centerPanel.add(
                tableScrollPane,
                BorderLayout.CENTER
        );

        root.add(header, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        root.add(bottomPanel, BorderLayout.SOUTH);

        add(root);

        // Navigation actions

        dashboardButton.addActionListener(e -> {

            new DashboardForm().setVisible(true);
            dispose();
        });

        newAllocationButton.addActionListener(e -> {

            new SeatAllocationForm().setVisible(true);
            dispose();
        });

        // Table actions

        viewButton.addActionListener(e -> viewSelectedAllocation());

        deleteButton.addActionListener(e -> deleteSelectedAllocation());

        refreshButton.addActionListener(e -> loadAllocationHistory());

        closeButton.addActionListener(e -> dispose());

        // Double-click to view seating results

        allocationTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseClicked(
                    java.awt.event.MouseEvent e) {

                if (e.getClickCount() == 2) {
                    viewSelectedAllocation();
                }
            }
        });

        // Search filtering

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filterAllocations();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterAllocations();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterAllocations();
            }
        });
    }

    // ---------------------------------------------------------
    // LOAD ALLOCATION HISTORY
    // ---------------------------------------------------------

    private void loadAllocationHistory() {

        tableModel.setRowCount(0);

        try {

            List<AllocationSummary> history =
                    service.getAllocationHistory();

            for (AllocationSummary allocation : history) {

                tableModel.addRow(
                        new Object[]{
                            allocation.getAllocationId(),
                            allocation.getCourseCode(),
                            allocation.getCourseName(),
                            allocation.getRoomName(),
                            allocation.getExamDate(),
                            allocation.getStartTime(),
                            allocation.getEndTime(),
                            allocation.getCandidateCount(),
                            allocation.getRoomCapacity()
                        }
                );
            }

            recordCountLabel.setText(
                    "Total allocations: " + history.size()
            );

        } catch (SQLException e) {

            showError(
                    "Could not load allocation history:\n"
                    + e.getMessage()
            );
        }
    }

    // ---------------------------------------------------------
    // SEARCH ALLOCATIONS
    // ---------------------------------------------------------

    private void filterAllocations() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(search)
                    )
            );
        }
    }

    // ---------------------------------------------------------
    // VIEW SELECTED ALLOCATION
    // ---------------------------------------------------------

    private void viewSelectedAllocation() {

        int selectedRow = allocationTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an allocation to view.",
                    "No Allocation Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow =
                allocationTable.convertRowIndexToModel(selectedRow);

        int allocationId = Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString()
        );

        AllocationResultsForm resultsForm =
                new AllocationResultsForm(allocationId);

        resultsForm.setVisible(true);
    }

    // ---------------------------------------------------------
    // DELETE SELECTED ALLOCATION
    // ---------------------------------------------------------

    private void deleteSelectedAllocation() {

        int selectedRow = allocationTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an allocation to delete.",
                    "No Allocation Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow =
                allocationTable.convertRowIndexToModel(selectedRow);

        int allocationId = Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString()
        );

        String courseCode =
                tableModel.getValueAt(modelRow, 1).toString();

        String roomName =
                tableModel.getValueAt(modelRow, 3).toString();

        String examDate =
                tableModel.getValueAt(modelRow, 4).toString();

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this allocation?\n\n"
                + "Allocation ID: " + allocationId
                + "\nCourse: " + courseCode
                + "\nRoom: " + roomName
                + "\nExam Date: " + examDate
                + "\n\nAll associated student seat records "
                + "will also be deleted.\n"
                + "This action cannot be undone.",
                "Confirm Allocation Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean deleted =
                    service.deleteAllocation(allocationId);

            if (deleted) {

                JOptionPane.showMessageDialog(
                        this,
                        "Allocation and its seat records "
                        + "have been deleted successfully.",
                        "Deletion Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadAllocationHistory();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "The selected allocation could not be found.",
                        "Allocation Not Found",
                        JOptionPane.WARNING_MESSAGE
                );

                loadAllocationHistory();
            }

        } catch (SQLException e) {

            showError(
                    "Could not delete the allocation:\n"
                    + e.getMessage()
            );
        }
    }

    // ---------------------------------------------------------
    // DISPLAY ERRORS
    // ---------------------------------------------------------

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Allocation Management",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ---------------------------------------------------------
    // MAIN METHOD
    // ---------------------------------------------------------

    public static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(() ->
                new AllocationHistoryForm().setVisible(true)
        );
    }
}