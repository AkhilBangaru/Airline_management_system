package com.airline;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class UpdateFlightStatus {
    public void update(int flightId, String status) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE flights SET status = ? WHERE flight_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, flightId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(null, "Flight status updated to " + status);
            } else {
                JOptionPane.showMessageDialog(null, "Flight not found!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error updating status: " + e.getMessage());
        }
    }
}