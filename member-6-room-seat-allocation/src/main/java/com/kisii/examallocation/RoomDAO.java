package com.kisii.examallocation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    // Add a new examination room
    public boolean addRoom(Room room) throws SQLException {

        String sql = """
                INSERT INTO room (room_name, capacity)
                VALUES (?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, room.getRoomName());
            stmt.setInt(2, room.getCapacity());

            return stmt.executeUpdate() == 1;
        }
    }

    // Retrieve all examination rooms
    public List<Room> getAllRooms() throws SQLException {

        List<Room> rooms = new ArrayList<>();

        String sql = """
                SELECT room_id, room_name, capacity
                FROM room
                ORDER BY room_id
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Room room = new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_name"),
                        rs.getInt("capacity")
                );

                rooms.add(room);
            }
        }

        return rooms;
    }

    // Update an existing examination room
    public boolean updateRoom(Room room) throws SQLException {

        String sql = """
                UPDATE room
                SET room_name = ?, capacity = ?
                WHERE room_id = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, room.getRoomName());
            stmt.setInt(2, room.getCapacity());
            stmt.setInt(3, room.getRoomId());

            return stmt.executeUpdate() == 1;
        }
    }

    // Delete an examination room
    public boolean deleteRoom(int roomId) throws SQLException {

        String sql = """
                DELETE FROM room
                WHERE room_id = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomId);

            return stmt.executeUpdate() == 1;
        }
    }
}