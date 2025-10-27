package com.airline;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class CancelBooking {
    public void cancel(int bookingId, Integer userId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            String sql = userId == null ?
                "SELECT flight_id FROM bookings WHERE booking_id = ? AND status = 'CONFIRMED'" :
                "SELECT flight_id FROM bookings WHERE booking_id = ? AND user_id = ? AND status = 'CONFIRMED'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bookingId);
            if (userId != null) {
                pstmt.setInt(2, userId);
            }
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int flightId = rs.getInt("flight_id");
                String sql2 = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?";
                PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                pstmt2.setInt(1, bookingId);
                pstmt2.executeUpdate();

                String sql3 = "UPDATE flights SET available_seats = available_seats + 1 WHERE flight_id = ?";
                PreparedStatement pstmt3 = conn.prepareStatement(sql3);
                pstmt3.setInt(1, flightId);
                pstmt3.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(null, "Booking cancelled successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "Booking not found or already cancelled!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error cancelling booking: " + e.getMessage());
        }
    }
}