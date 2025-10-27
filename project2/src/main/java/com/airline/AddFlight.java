package com.airline;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class AddFlight {
    public void add(String flightNumber, String origin, String destination, String date, int totalSeats, double price, String airline) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO flights (flight_number, origin, destination, departure_date, total_seats, available_seats, status, price, airline, seats_layout) " +
                         "VALUES (?, ?, ?, ?, ?, ?, 'ON_TIME', ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, flightNumber);
            pstmt.setString(2, origin);
            pstmt.setString(3, destination);
            pstmt.setString(4, date);
            pstmt.setInt(5, totalSeats);
            pstmt.setInt(6, totalSeats);
            pstmt.setDouble(7, price);
            pstmt.setString(8, airline);
            pstmt.setString(9, "A1,A2,A3,A4,B1,B2,B3,B4");
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Flight added successfully!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding flight: " + e.getMessage());
        }
    }
}