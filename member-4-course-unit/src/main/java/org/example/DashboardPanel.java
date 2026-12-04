package org.example;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private JLabel courseUnitsValue;
    private JLabel creditUnitsValue;
    private JLabel departmentsValue;
    private JLabel assignmentsValue;

    public DashboardPanel() {

        setLayout(new BorderLayout(20, 25));

        setBackground(Theme.BG);

        setBorder(
                BorderFactory.createEmptyBorder(35, 40, 35, 40)
        );

        createHeader();

        createStatistics();

        refreshStatistics();
    }


    // Header


    private void createHeader() {

        JPanel header = new JPanel();

        header.setBackground(Theme.BG);

        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        JLabel heading = new JLabel(
                "University Examination Management System"
        );

        heading.setFont(Theme.TITLE);

        heading.setForeground(Theme.TEXT);

        JLabel description = new JLabel(
                "Manage academic information from one central location."
        );

        description.setFont(Theme.SUBTITLE);

        description.setForeground(Theme.MUTED);

        header.add(heading);

        header.add(Box.createVerticalStrut(10));

        header.add(description);

        add(header, BorderLayout.NORTH);
    }


    // Statistic creation


    private void createStatistics() {

        JPanel container = new JPanel(new BorderLayout(15, 20));

        container.setBackground(Theme.BG);

        JPanel cards = new JPanel(
                new GridLayout(2, 2, 20, 20)
        );

        cards.setBackground(Theme.BG);

        courseUnitsValue = new JLabel("0");

        creditUnitsValue = new JLabel("0");

        departmentsValue = new JLabel("0");

        assignmentsValue = new JLabel("0");

        cards.add(
                createStatCard(
                        "TOTAL COURSE UNITS",
                        courseUnitsValue,
                        Theme.ACCENT
                )
        );

        cards.add(
                createStatCard(
                        "TOTAL CREDIT UNITS",
                        creditUnitsValue,
                        Theme.BLUE
                )
        );

        cards.add(
                createStatCard(
                        "DEPARTMENTS",
                        departmentsValue,
                        Theme.PURPLE
                )
        );

        cards.add(
                createStatCard(
                        "TEACHING ASSIGNMENTS",
                        assignmentsValue,
                        Theme.SUCCESS
                )
        );

        container.add(cards, BorderLayout.NORTH);

        JPanel welcome = new JPanel();

        welcome.setBackground(Theme.PANEL);

        welcome.setLayout(
                new BoxLayout(welcome, BoxLayout.Y_AXIS)
        );

        welcome.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(
                                35, 40, 35, 40
                        )
                )
        );

        JLabel welcomeTitle = new JLabel("System Overview");

        welcomeTitle.setFont(Theme.HEADING);

        welcomeTitle.setForeground(Theme.ACCENT);

        JLabel message = new JLabel(
                "<html>Welcome to the University Examination Management System."
                        + "<br><br>"
                        + "Use the navigation panel to manage course units "
                        + "and teaching assignments."
                        + "</html>"
        );

        message.setFont(Theme.BASE);

        message.setForeground(Theme.TEXT);

        welcome.add(welcomeTitle);

        welcome.add(Box.createVerticalStrut(20));

        welcome.add(message);

        container.add(welcome, BorderLayout.CENTER);

        add(container, BorderLayout.CENTER);
    }


    // Statistic card


    private JPanel createStatCard(
            String heading,
            JLabel value,
            Color accent
    ) {

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setBackground(Theme.PANEL);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(
                                25, 25, 25, 25
                        )
                )
        );

        JLabel title = new JLabel(heading);

        title.setFont(Theme.SMALL);

        title.setForeground(Theme.MUTED);

        value.setFont(
                new Font("SansSerif", Font.BOLD, 32)
        );

        value.setForeground(accent);

        card.add(title, BorderLayout.NORTH);

        card.add(value, BorderLayout.CENTER);

        return card;
    }


    // Refresh  Statistic


    public void refreshStatistics() {

        courseUnitsValue.setText(
                String.valueOf(dashboardDAO.getTotalCourseUnits())
        );

        creditUnitsValue.setText(
                String.valueOf(dashboardDAO.getTotalCreditUnits())
        );

        departmentsValue.setText(
                String.valueOf(dashboardDAO.getTotalDepartments())
        );

        assignmentsValue.setText(
                String.valueOf(
                        dashboardDAO.getTotalTeachingAssignments()
                )
        );
    }
}
