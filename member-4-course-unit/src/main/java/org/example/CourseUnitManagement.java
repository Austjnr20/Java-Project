package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CourseUnitManagement extends JFrame {

    // Side bar


    private JPanel sidebar;
    private JPanel contentPanel;

    private CardLayout cardLayout;

    private JButton dashboardButton;
    private JButton courseUnitButton;
    private JButton teachingAssignmentButton;

    private JButton toggleButton;

    private JLabel brand;
    private JLabel subtitle;
    private JLabel navigationLabel;
    private JLabel footer;

    private boolean sidebarCollapsed = false;



    private static final int SIDEBAR_EXPANDED_WIDTH = 240;
    private static final int SIDEBAR_COLLAPSED_WIDTH = 75;



    private static final String DASHBOARD = "DASHBOARD";
    private static final String COURSE_UNITS = "COURSE_UNITS";
    private static final String TEACHING_ASSIGNMENTS =
            "TEACHING_ASSIGNMENTS";



    // Application Form


    private DashboardPanel dashboardPanel;

    private CourseUnitForm courseUnitForm;

    private TeachingAssignmentForm teachingAssignmentForm;



    private JButton activeButton;



    // Constructor


    public CourseUnitManagement() {

        setTitle("University Examination Management System");

        setSize(1300, 850);

        setMinimumSize(new Dimension(1100, 700));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        getContentPane().setBackground(Theme.BG);

        createPanels();

        createSidebar();

        createContentArea();

        add(sidebar, BorderLayout.WEST);

        add(contentPanel, BorderLayout.CENTER);

        showDashboard();

        setVisible(true);
    }




    private void createPanels() {

        dashboardPanel = new DashboardPanel();

        courseUnitForm = new CourseUnitForm();

        teachingAssignmentForm = new TeachingAssignmentForm();
    }



    // SideBar Creation


    private void createSidebar() {

        sidebar = new JPanel();

        sidebar.setPreferredSize(
                new Dimension(
                        SIDEBAR_EXPANDED_WIDTH,
                        0
                )
        );

        sidebar.setBackground(Theme.SIDEBAR);

        sidebar.setLayout(
                new BoxLayout(
                        sidebar,
                        BoxLayout.Y_AXIS
                )
        );

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 15, 20, 15
                )
        );



        // Toggle Button


        JPanel togglePanel = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        0,
                        0
                )
        );

        togglePanel.setBackground(Theme.SIDEBAR);

        togglePanel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        40
                )
        );

        togglePanel.setAlignmentX(Component.LEFT_ALIGNMENT);


        toggleButton = new JButton("☰");

        toggleButton.setFont(
                new Font("SansSerif", Font.BOLD, 22)
        );

        toggleButton.setForeground(Theme.ACCENT);

        toggleButton.setBackground(Theme.SIDEBAR);

        toggleButton.setFocusPainted(false);

        toggleButton.setBorderPainted(false);

        toggleButton.setContentAreaFilled(false);

        toggleButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        toggleButton.setToolTipText("Collapse Sidebar");

        toggleButton.addActionListener(
                e -> toggleSidebar()
        );

        togglePanel.add(toggleButton);

        sidebar.add(togglePanel);

        sidebar.add(Box.createVerticalStrut(20));


        // ======================================
        // BRAND
        // ======================================

        brand = new JLabel("UNIVERSITY");

        brand.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        23
                )
        );

        brand.setForeground(Theme.ACCENT);

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);


        subtitle = new JLabel("EXAMINATION SYSTEM");

        subtitle.setFont(Theme.SMALL);

        subtitle.setForeground(Theme.MUTED);

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);


        sidebar.add(brand);

        sidebar.add(Box.createVerticalStrut(5));

        sidebar.add(subtitle);

        sidebar.add(Box.createVerticalStrut(55));



        // Navigation heading


        navigationLabel = new JLabel("MAIN NAVIGATION");

        navigationLabel.setFont(Theme.SMALL);

        navigationLabel.setForeground(Theme.MUTED);

        navigationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(navigationLabel);

        sidebar.add(Box.createVerticalStrut(15));



        // Navigation Buttons


        dashboardButton = createNavButton(
                "⌂",
                "Dashboard"
        );

        courseUnitButton = createNavButton(
                "▦",
                "Course Units"
        );

        teachingAssignmentButton = createNavButton(
                "◈",
                "Teaching Assignments"
        );


        // Actions

        dashboardButton.addActionListener(
                e -> showDashboard()
        );

        courseUnitButton.addActionListener(
                e -> showCourseUnits()
        );

        teachingAssignmentButton.addActionListener(
                e -> showTeachingAssignments()
        );


        // Add Buttons

        sidebar.add(dashboardButton);

        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(courseUnitButton);

        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(teachingAssignmentButton);


        // ======================================
        // FOOTER
        // ======================================

        sidebar.add(Box.createVerticalGlue());

        footer = new JLabel("ACADEMIC MANAGEMENT");

        footer.setForeground(Theme.MUTED);

        footer.setFont(Theme.SMALL);

        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(footer);
    }



    // Navigation Button Creation


    private JButton createNavButton(
            String icon,
            String text
    ) {

        JButton button = new JButton(icon + "   " + text) {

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
                        15,
                        15
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };


        button.setFont(Theme.BUTTON);

        button.setForeground(Theme.TEXT);

        button.setBackground(Theme.PANEL);

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        48
                )
        );

        button.setPreferredSize(
                new Dimension(210, 48)
        );

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setContentAreaFilled(false);

        button.setOpaque(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 18, 0, 10
                )
        );

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.putClientProperty("icon", icon);

        button.putClientProperty("fullText", text);

        button.setToolTipText(text);



        // Navigationbar Hover effect


        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (button == activeButton) {
                    return;
                }

                button.setBackground(Theme.PANEL_LIGHT);

                button.setForeground(Theme.ACCENT);

                button.repaint();
            }


            @Override
            public void mouseExited(MouseEvent e) {

                if (button == activeButton) {
                    return;
                }

                button.setBackground(Theme.PANEL);

                button.setForeground(Theme.TEXT);

                button.repaint();
            }
        });


        return button;
    }



    // Active Navigation Update


    private void setActiveButton(JButton button) {

        // Resetting previous Button

        if (activeButton != null) {

            activeButton.setBackground(Theme.PANEL);

            activeButton.setForeground(Theme.TEXT);

            activeButton.repaint();
        }


        // Setting new active button

        activeButton = button;

        activeButton.setBackground(Theme.ACCENT);

        activeButton.setForeground(Theme.BG);

        activeButton.repaint();
    }



    // Collapsing and expanding sidebar


    private void toggleSidebar() {

        sidebarCollapsed = !sidebarCollapsed;


        if (sidebarCollapsed) {

            sidebar.setPreferredSize(
                    new Dimension(
                            SIDEBAR_COLLAPSED_WIDTH,
                            0
                    )
            );

            toggleButton.setToolTipText("Expand Sidebar");


            // Hide text Lebel

            brand.setVisible(false);

            subtitle.setVisible(false);

            navigationLabel.setVisible(false);

            footer.setVisible(false);


            // Update navigation Button

            updateCollapsedButton(dashboardButton);

            updateCollapsedButton(courseUnitButton);

            updateCollapsedButton(teachingAssignmentButton);


            // Center buttons

            setCollapsedAlignment();


        } else {

            sidebar.setPreferredSize(
                    new Dimension(
                            SIDEBAR_EXPANDED_WIDTH,
                            0
                    )
            );

            toggleButton.setToolTipText("Collapse Sidebar");


            // SHOW TEXT LABELS

            brand.setVisible(true);

            subtitle.setVisible(true);

            navigationLabel.setVisible(true);

            footer.setVisible(true);


            // Restore Buttons

            updateExpandedButton(dashboardButton);

            updateExpandedButton(courseUnitButton);

            updateExpandedButton(teachingAssignmentButton);


            // Restore Alignment

            setExpandedAlignment();
        }


        sidebar.revalidate();

        sidebar.repaint();

        revalidate();

        repaint();
    }



    // Collapsed Button designing


    private void updateCollapsedButton(JButton button) {

        String icon = (String) button.getClientProperty("icon");

        String text = (String) button.getClientProperty("fullText");

        button.setText(icon);

        button.setToolTipText(text);

        button.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 5, 0, 5
                )
        );

        button.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        48
                )
        );

        button.setPreferredSize(
                new Dimension(45, 48)
        );
    }



    // Expanded button designing


    private void updateExpandedButton(JButton button) {

        String icon = (String) button.getClientProperty("icon");

        String text = (String) button.getClientProperty("fullText");

        button.setText(icon + "   " + text);

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 18, 0, 10
                )
        );

        button.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        48
                )
        );

        button.setPreferredSize(
                new Dimension(210, 48)
        );
    }



    // Collapsed aligning


    private void setCollapsedAlignment() {

        dashboardButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        courseUnitButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        teachingAssignmentButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    }



    // Expanded aligning


    private void setExpandedAlignment() {

        dashboardButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        courseUnitButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        teachingAssignmentButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    }



    // Content area


    private void createContentArea() {

        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);

        contentPanel.setBackground(Theme.BG);


        contentPanel.add(
                dashboardPanel,
                DASHBOARD
        );


        contentPanel.add(
                courseUnitForm,
                COURSE_UNITS
        );


        contentPanel.add(
                teachingAssignmentForm,
                TEACHING_ASSIGNMENTS
        );
    }



    // Methods for Navigation


    private void showDashboard() {

        dashboardPanel.refreshStatistics();

        cardLayout.show(
                contentPanel,
                DASHBOARD
        );

        setActiveButton(dashboardButton);
    }


    private void showCourseUnits() {

        courseUnitForm.refreshData();

        cardLayout.show(
                contentPanel,
                COURSE_UNITS
        );

        setActiveButton(courseUnitButton);
    }


    private void showTeachingAssignments() {

        teachingAssignmentForm.refreshData();

        cardLayout.show(
                contentPanel,
                TEACHING_ASSIGNMENTS
        );

        setActiveButton(teachingAssignmentButton);
    }



    // Main Method


    public static void main(String[] args) {

        SwingUtilities.invokeLater(CourseUnitManagement::new);
    }
}