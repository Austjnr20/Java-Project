package com.kisii.examallocation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class AllocationResultsForm extends JFrame {

    private final SeatAllocationService service =
            new SeatAllocationService();

    private final int allocationId;

    private AllocationSummary summary;
    private List<AllocatedSeat> allocatedSeats;

    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    private JPanel seatGrid;

    public AllocationResultsForm(int allocationId) {
        this.allocationId = allocationId;

        setTitle("Examination Seating Plan");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        loadAllocationData();

        if (summary == null) {
            dispose();
            return;
        }

        initializeUI();
        loadResults();
    }

    private void loadAllocationData() {
        try {
            summary = service.getAllocationSummary(allocationId);

            if (summary != null) {
                allocatedSeats =
                        service.getAllocatedSeats(allocationId);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load seating plan:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        if (summary == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "No allocation record was found.",
                    "Allocation Not Found",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel heading = new JLabel(
                "EXAMINATION SEATING PLAN",
                JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 23));

        JPanel topPanel = new JPanel(new BorderLayout(5, 10));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(createSummaryPanel(), BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(
                createSeatGridPanel(),
                BorderLayout.CENTER
        );

        centerPanel.add(
                createStudentTablePanel(),
                BorderLayout.SOUTH
        );

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 3, 12, 8));

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Examination Information"
                )
        );

        addSummaryLabel(panel,
                "Allocation ID: " + summary.getAllocationId());

        addSummaryLabel(panel,
                "Course Code: " + summary.getCourseCode());

        addSummaryLabel(panel,
                "Course Name: " + summary.getCourseName());

        addSummaryLabel(panel,
                "Room: " + summary.getRoomName());

        addSummaryLabel(panel,
                "Room Capacity: " + summary.getRoomCapacity());

        addSummaryLabel(panel,
                "Candidates: " + summary.getCandidateCount());

        addSummaryLabel(panel,
                "Exam Date: " + summary.getExamDate());

        addSummaryLabel(panel,
                "Start Time: " + summary.getStartTime());

        addSummaryLabel(panel,
                "End Time: " + summary.getEndTime());

        return panel;
    }

    private void addSummaryLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        panel.add(label);
    }

    private JPanel createSeatGridPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout());

        outerPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Three-Row Room Seating Arrangement"
                )
        );

        seatGrid = new JPanel(new GridLayout(3, 0, 8, 8));

        seatGrid.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        JScrollPane scrollPane = new JScrollPane(seatGrid);

        scrollPane.setPreferredSize(new Dimension(700, 280));

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        outerPanel.add(scrollPane, BorderLayout.CENTER);

        return outerPanel;
    }

    private JPanel createStudentTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Allocated Student List"
                )
        );

        searchField = new JTextField();

        searchField.setToolTipText(
                "Search using registration number or student name"
        );

        JPanel searchPanel = new JPanel(new BorderLayout(8, 8));

        searchPanel.add(
                new JLabel("Search Student:"),
                BorderLayout.WEST
        );

        searchPanel.add(searchField, BorderLayout.CENTER);

        String[] columns = {
            "Seat Number",
            "Registration Number",
            "First Name",
            "Last Name"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);

        resultsTable.setRowHeight(25);
        resultsTable.setFont(new Font("Arial", Font.PLAIN, 13));

        sorter = new TableRowSorter<>(tableModel);

        resultsTable.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    private void filter() {
                        String text = searchField.getText().trim();

                        if (text.isEmpty()) {
                            sorter.setRowFilter(null);
                        } else {
                            sorter.setRowFilter(
                                    RowFilter.regexFilter(
                                            "(?i)" +
                                            java.util.regex.Pattern.quote(text)
                                    )
                            );
                        }
                    }

                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filter();
                    }

                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filter();
                    }

                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filter();
                    }
                }
        );

        panel.add(searchPanel, BorderLayout.NORTH);

        panel.add(
                new JScrollPane(resultsTable),
                BorderLayout.CENTER
        );

        panel.setPreferredSize(new Dimension(700, 230));

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();

        JButton printButton = new JButton("Print Results");
        JButton dashboardButton = new JButton("Dashboard");
        JButton closeButton = new JButton("Close");

        printButton.addActionListener(e -> printResults());

        dashboardButton.addActionListener(e -> {
            new DashboardForm().setVisible(true);
            dispose();
        });

        closeButton.addActionListener(e -> dispose());

        panel.add(printButton);
        panel.add(dashboardButton);
        panel.add(closeButton);

        return panel;
    }

    private void loadResults() {
        tableModel.setRowCount(0);
        seatGrid.removeAll();

        if (allocatedSeats == null) {
            allocatedSeats = List.of();
        }

        // Map each occupied seat number to its student.
        Map<Integer, AllocatedSeat> occupiedSeats =
                new HashMap<>();

        for (AllocatedSeat seat : allocatedSeats) {

            occupiedSeats.put(
                    seat.getSeatNumber(),
                    seat
            );

            tableModel.addRow(new Object[]{
                seat.getSeatNumber(),
                seat.getRegistrationNumber(),
                seat.getFirstName(),
                seat.getLastName()
            });
        }

        // Display every physical seat in the selected room.
        int capacity = summary.getRoomCapacity();

        for (int seatNumber = 1;
                seatNumber <= capacity;
                seatNumber++) {

            AllocatedSeat student =
                    occupiedSeats.get(seatNumber);

            JPanel seatCard = new JPanel(new BorderLayout(3, 3));

            seatCard.setBorder(
                    BorderFactory.createLineBorder(Color.GRAY)
            );

            seatCard.setPreferredSize(
                    new Dimension(115, 65)
            );

            JLabel numberLabel = new JLabel(
                    "SEAT " + seatNumber,
                    JLabel.CENTER
            );

            numberLabel.setFont(
                    new Font("Arial", Font.BOLD, 12)
            );

            seatCard.add(numberLabel, BorderLayout.NORTH);

            if (student != null) {

                seatCard.setBackground(
                        new Color(205, 235, 215)
                );

                JLabel studentLabel = new JLabel(
                        student.getRegistrationNumber(),
                        JLabel.CENTER
                );

                studentLabel.setFont(
                        new Font("Arial", Font.PLAIN, 10)
                );

                seatCard.add(
                        studentLabel,
                        BorderLayout.CENTER
                );

                seatCard.setToolTipText(
                        student.getFullName()
                );

            } else {

                seatCard.setBackground(
                        new Color(235, 235, 235)
                );

                JLabel availableLabel = new JLabel(
                        "AVAILABLE",
                        JLabel.CENTER
                );

                availableLabel.setFont(
                        new Font("Arial", Font.PLAIN, 10)
                );

                seatCard.add(
                        availableLabel,
                        BorderLayout.CENTER
                );
            }

            seatCard.setOpaque(true);

            seatGrid.add(seatCard);
        }

        seatGrid.revalidate();
        seatGrid.repaint();
    }

    private void printResults() {
        try {
            boolean complete = resultsTable.print();

            if (complete) {
                JOptionPane.showMessageDialog(
                        this,
                        "Student allocation list printed successfully."
                );
            }

        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to print results:\n" + ex.getMessage(),
                    "Printing Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}