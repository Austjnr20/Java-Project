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
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class RoomForm extends JFrame {

    private final RoomDAO roomDAO = new RoomDAO();

    private JTextField roomNameField;
    private JTextField capacityField;
    private JTable roomTable;
    private DefaultTableModel tableModel;

    private int selectedRoomId = -1;

    public RoomForm() {
        initializeUI();
        loadRooms();
    }

    private void initializeUI() {
        setTitle("Room Management");
        setSize(1000, 650);
        setMinimumSize(new java.awt.Dimension(800, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel(
                "EXAMINATION ROOM MANAGEMENT",
                SwingConstants.CENTER
        );
        heading.setFont(new Font("SansSerif", Font.BOLD, 23));

        JButton dashboardButton = new JButton("Dashboard");
        JButton allocationButton = new JButton("Seat Allocation");

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navigation.add(dashboardButton);
        navigation.add(allocationButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.CENTER);
        top.add(navigation, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Room Details"));

        roomNameField = new JTextField();
        capacityField = new JTextField();

        formPanel.add(new JLabel("Room Name:"));
        formPanel.add(roomNameField);
        formPanel.add(new JLabel("Room Capacity:"));
        formPanel.add(capacityField);

        JButton addButton = new JButton("Add Room");
        JButton updateButton = new JButton("Update Room");
        JButton deleteButton = new JButton("Delete Room");
        JButton clearButton = new JButton("Clear");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        JPanel editor = new JPanel(new BorderLayout(10, 10));
        editor.add(formPanel, BorderLayout.CENTER);
        editor.add(actions, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Room ID", "Room Name", "Capacity"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        roomTable = new JTable(tableModel);
        roomTable.setRowHeight(27);
        roomTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Registered Rooms"));
        tablePanel.add(new JScrollPane(roomTable), BorderLayout.CENTER);

        root.add(top, BorderLayout.NORTH);
        root.add(editor, BorderLayout.CENTER);
        root.add(tablePanel, BorderLayout.SOUTH);

        // Give the room table more vertical space.
        tablePanel.setPreferredSize(new java.awt.Dimension(700, 270));

        add(root);

        addButton.addActionListener(e -> addRoom());
        updateButton.addActionListener(e -> updateRoom());
        deleteButton.addActionListener(e -> deleteRoom());
        clearButton.addActionListener(e -> clearForm());

        roomTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedRoom();
            }
        });

        dashboardButton.addActionListener(e -> {
            new DashboardForm().setVisible(true);
            dispose();
        });

        allocationButton.addActionListener(e -> {
            new SeatAllocationForm().setVisible(true);
            dispose();
        });
    }

    private void loadRooms() {
        try {
            tableModel.setRowCount(0);

            List<Room> rooms = roomDAO.getAllRooms();

            for (Room room : rooms) {
                tableModel.addRow(new Object[]{
                    room.getRoomId(),
                    room.getRoomName(),
                    room.getCapacity()
                });
            }
        } catch (SQLException e) {
            showError("Could not load rooms: " + e.getMessage());
        }
    }

    private void addRoom() {
        String name = roomNameField.getText().trim();
        String capacityText = capacityField.getText().trim();

        if (name.isEmpty() || capacityText.isEmpty()) {
            showError("Please enter both the room name and capacity.");
            return;
        }

        try {
            int capacity = Integer.parseInt(capacityText);

            if (capacity <= 0) {
                showError("Room capacity must be greater than zero.");
                return;
            }

            boolean saved = roomDAO.addRoom(new Room(name, capacity));

            if (saved) {
                JOptionPane.showMessageDialog(this, "Room added successfully.");
                clearForm();
                loadRooms();
            }
        } catch (NumberFormatException e) {
            showError("Capacity must be a valid whole number.");
        } catch (SQLException e) {
            showError("Could not add room: " + e.getMessage());
        }
    }

    private void updateRoom() {
        if (selectedRoomId == -1) {
            showError("Select a room from the table first.");
            return;
        }

        String name = roomNameField.getText().trim();
        String capacityText = capacityField.getText().trim();

        if (name.isEmpty() || capacityText.isEmpty()) {
            showError("Please enter both the room name and capacity.");
            return;
        }

        try {
            int capacity = Integer.parseInt(capacityText);

            if (capacity <= 0) {
                showError("Room capacity must be greater than zero.");
                return;
            }

            Room room = new Room(selectedRoomId, name, capacity);

            if (roomDAO.updateRoom(room)) {
                JOptionPane.showMessageDialog(this, "Room updated successfully.");
                clearForm();
                loadRooms();
            } else {
                showError("The room could not be updated.");
            }
        } catch (NumberFormatException e) {
            showError("Capacity must be a valid whole number.");
        } catch (SQLException e) {
            showError("Could not update room: " + e.getMessage());
        }
    }

    private void deleteRoom() {
        if (selectedRoomId == -1) {
            showError("Select a room from the table first.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this room?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (roomDAO.deleteRoom(selectedRoomId)) {
                JOptionPane.showMessageDialog(this, "Room deleted successfully.");
                clearForm();
                loadRooms();
            } else {
                showError("The room could not be deleted.");
            }
        } catch (SQLException e) {
            showError(
                    "This room may already be used in an allocation.\n"
                    + "Database message: " + e.getMessage()
            );
        }
    }

    private void displaySelectedRoom() {
        int row = roomTable.getSelectedRow();

        if (row < 0) {
            return;
        }

        selectedRoomId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        roomNameField.setText(tableModel.getValueAt(row, 1).toString());
        capacityField.setText(tableModel.getValueAt(row, 2).toString());
    }

    private void clearForm() {
        selectedRoomId = -1;
        roomNameField.setText("");
        capacityField.setText("");
        roomTable.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Room Management",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() ->
                new RoomForm().setVisible(true)
        );
    }
}