package com.airline;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ViewBookings {
    public List<String[]> getBookings(Integer userId) {
        List<String[]> bookings = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = userId == null ?
                "SELECT b.booking_id, b.pnr, f.flight_number, b.passenger_name, b.seat_number, b.booking_date, b.status " +
                "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id WHERE b.status = 'CONFIRMED'" :
                "SELECT b.booking_id, b.pnr, f.flight_number, b.passenger_name, b.seat_number, b.booking_date, b.status " +
                "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id WHERE b.user_id = ? AND b.status = 'CONFIRMED'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            if (userId != null) {
                pstmt.setInt(1, userId);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(new String[]{
                    String.valueOf(rs.getInt("booking_id")),
                    rs.getString("pnr"),
                    rs.getString("flight_number"),
                    rs.getString("passenger_name"),
                    rs.getString("seat_number"),
                    rs.getString("booking_date"),
                    rs.getString("status")
                });
            }
            System.out.println("Bookings fetched: " + bookings.size());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public String[] getBookingByPNR(String pnr) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT b.booking_id, b.pnr, f.flight_number, f.origin, f.destination, f.departure_date, " +
                         "b.passenger_name, b.seat_number, b.status " +
                         "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id WHERE b.pnr = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, pnr);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new String[]{
                    String.valueOf(rs.getInt("booking_id")),
                    rs.getString("pnr"),
                    rs.getString("flight_number"),
                    rs.getString("origin"),
                    rs.getString("destination"),
                    rs.getString("departure_date"),
                    rs.getString("passenger_name"),
                    rs.getString("seat_number"),
                    rs.getString("status")
                };
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}