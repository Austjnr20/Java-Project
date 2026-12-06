package com.kisii.examallocation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class DashboardForm extends JFrame {

    // ---------------------------------------------------------
    // 1. APPLICATION COLORS
    // ---------------------------------------------------------

    private static final Color NAVY =
            new Color(24, 45, 75);

    private static final Color BACKGROUND =
            new Color(245, 247, 250);

    private static final Color TEXT =
            new Color(45, 55, 70);

    // ---------------------------------------------------------
    // 2. CONSTRUCTOR
    // ---------------------------------------------------------

    public DashboardForm() {
        initializeUI();
    }

    // ---------------------------------------------------------
    // 3. INITIALIZE DASHBOARD
    // ---------------------------------------------------------

    private void initializeUI() {

        setTitle("University Examination Management System");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1050, 700);

        setMinimumSize(new Dimension(850, 600));

        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(20, 20));

        root.setBackground(BACKGROUND);

        root.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // -----------------------------------------------------
        // HEADER
        // -----------------------------------------------------

        JPanel header = new JPanel(new BorderLayout(5, 8));

        header.setBackground(NAVY);

        header.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel title = new JLabel(
                "EXAMINATION MANAGEMENT SYSTEM"
        );

        title.setForeground(Color.WHITE);

        title.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        JLabel subtitle = new JLabel(
                "Manage examination rooms, candidates and seating arrangements"
        );

        subtitle.setForeground(
                new Color(215, 225, 240)
        );

        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        JPanel heading = new JPanel(
                new BorderLayout(5, 8)
        );

        heading.setOpaque(false);

        heading.add(title, BorderLayout.NORTH);

        heading.add(subtitle, BorderLayout.SOUTH);

        header.add(heading, BorderLayout.CENTER);

        // -----------------------------------------------------
        // WELCOME SECTION
        // -----------------------------------------------------

        JPanel welcomePanel = new JPanel(
                new BorderLayout(5, 5)
        );

        welcomePanel.setOpaque(false);

        JLabel welcome = new JLabel(
                "Welcome to the Dashboard"
        );

        welcome.setFont(
                new Font("SansSerif", Font.BOLD, 21)
        );

        welcome.setForeground(TEXT);

        JLabel instruction = new JLabel(
                "Choose a module below to continue."
        );

        instruction.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        instruction.setForeground(Color.GRAY);

        welcomePanel.add(
                welcome,
                BorderLayout.NORTH
        );

        welcomePanel.add(
                instruction,
                BorderLayout.SOUTH
        );

        // -----------------------------------------------------
        // NAVIGATION CARDS
        // -----------------------------------------------------

        JPanel cards = new JPanel(
                new GridLayout(2, 2, 20, 20)
        );

        cards.setOpaque(false);

        JButton roomsButton = createModuleButton(
                "ROOM MANAGEMENT",
                "Register, update and manage examination rooms",
                new Color(40, 105, 175)
        );

        JButton allocationButton = createModuleButton(
                "SEAT ALLOCATION",
                "Select examination candidates and generate random seats",
                new Color(35, 135, 90)
        );

        JButton resultsButton = createModuleButton(
                "ALLOCATION RESULTS",
                "View generated examination seating arrangements",
                new Color(110, 85, 165)
        );

        JButton historyButton = createModuleButton(
                "ALLOCATION HISTORY",
                "Review, search and manage previous allocations",
                new Color(100, 110, 125)
        );

        cards.add(roomsButton);

        cards.add(allocationButton);

        cards.add(resultsButton);

        cards.add(historyButton);

        // -----------------------------------------------------
        // FOOTER
        // -----------------------------------------------------

        JLabel footer = new JLabel(
                "University Examination Management System",
                SwingConstants.CENTER
        );

        footer.setForeground(Color.GRAY);

        footer.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        // -----------------------------------------------------
        // CENTER LAYOUT
        // -----------------------------------------------------

        JPanel center = new JPanel(
                new BorderLayout(20, 20)
        );

        center.setOpaque(false);

        center.add(
                welcomePanel,
                BorderLayout.NORTH
        );

        center.add(
                cards,
                BorderLayout.CENTER
        );

        // -----------------------------------------------------
        // ROOT LAYOUT
        // -----------------------------------------------------

        root.add(header, BorderLayout.NORTH);

        root.add(center, BorderLayout.CENTER);

        root.add(footer, BorderLayout.SOUTH);

        add(root);

        // -----------------------------------------------------
        // 4. BUTTON ACTIONS
        // -----------------------------------------------------

        roomsButton.addActionListener(e ->
                openRooms()
        );

        allocationButton.addActionListener(e ->
                openAllocation()
        );

        resultsButton.addActionListener(e ->
                openAllocationResults()
        );

        historyButton.addActionListener(e ->
                openAllocationHistory()
        );
    }

    // ---------------------------------------------------------
    // 5. CREATE DASHBOARD BUTTONS
    // ---------------------------------------------------------

    private JButton createModuleButton(
            String title,
            String description,
            Color color
    ) {

        JButton button = new JButton(
                "<html><div style='text-align:center;'>"
                + "<div style='font-size:16px;font-weight:bold;'>"
                + title
                + "</div><br>"
                + "<div style='font-size:12px;'>"
                + description
                + "</div></div></html>"
        );

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setOpaque(true);

        button.setPreferredSize(
                new Dimension(300, 160)
        );

        button.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        return button;
    }

    // ---------------------------------------------------------
    // 6. OPEN ROOM MANAGEMENT
    // ---------------------------------------------------------

    private void openRooms() {

        try {

            new RoomForm().setVisible(true);

            dispose();

        } catch (Exception e) {

            showNavigationError(
                    "Room Management",
                    e
            );
        }
    }

    // ---------------------------------------------------------
    // 7. OPEN SEAT ALLOCATION
    // ---------------------------------------------------------

    private void openAllocation() {

        try {

            new SeatAllocationForm().setVisible(true);

            dispose();

        } catch (Exception e) {

            showNavigationError(
                    "Seat Allocation",
                    e
            );
        }
    }

    // ---------------------------------------------------------
    // 8. OPEN ALLOCATION RESULTS
    // ---------------------------------------------------------

    private void openAllocationResults() {

        try {

            AllocationHistoryForm historyForm =
                    new AllocationHistoryForm();

            historyForm.setVisible(true);

            dispose();

            JOptionPane.showMessageDialog(
                    historyForm,
                    "Select an examination allocation from the table.\n"
                    + "Then click 'View Seating Results' or "
                    + "double-click the selected row.",
                    "View Examination Results",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            showNavigationError(
                    "Allocation Results",
                    e
            );
        }
    }

    // ---------------------------------------------------------
    // 9. OPEN ALLOCATION HISTORY
    // ---------------------------------------------------------

    private void openAllocationHistory() {

        try {

            new AllocationHistoryForm().setVisible(true);

            dispose();

        } catch (Exception e) {

            showNavigationError(
                    "Allocation History",
                    e
            );
        }
    }

    // ---------------------------------------------------------
    // 10. DISPLAY NAVIGATION ERRORS
    // ---------------------------------------------------------

    private void showNavigationError(
            String module,
            Exception e
    ) {

        JOptionPane.showMessageDialog(
                this,
                "Unable to open " + module + ".\n\n"
                + "Error: " + e.getMessage(),
                "Navigation Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ---------------------------------------------------------
    // 11. MAIN METHOD
    // ---------------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {

                System.err.println(
                        "Unable to apply system appearance: "
                        + e.getMessage()
                );
            }

            new DashboardForm().setVisible(true);
        });
    }
}