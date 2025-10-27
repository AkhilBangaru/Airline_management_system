package com.airline;

import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class ExportBookings {
    public void exportToCSV(String filePath) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT b.booking_id, b.pnr, f.flight_number, b.passenger_name, b.seat_number, b.booking_date, b.status " +
                        "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            FileWriter writer = new FileWriter(filePath);
            writer.write("Booking ID,PNR,Flight Number,Passenger Name,Seat Number,Booking Date,Status\n");
            while (rs.next()) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s,%s\n",
                    rs.getInt("booking_id"),
                    rs.getString("pnr"),
                    rs.getString("flight_number"),
                    rs.getString("passenger_name"),
                    rs.getString("seat_number"),
                    rs.getString("booking_date"),
                    rs.getString("status")));
            }
            writer.close();
            JOptionPane.showMessageDialog(null, "Bookings exported to " + filePath);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error exporting bookings: " + e.getMessage());
        }
    }
}