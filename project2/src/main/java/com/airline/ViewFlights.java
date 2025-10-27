package com.airline;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ViewFlights {
    public List<String[]> getFlights(String origin, String destination, String dateFrom, String dateTo, double minPrice, double maxPrice, String airline, boolean showOnlyAvailable) {
        List<String[]> flights = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sql = new StringBuilder("SELECT flight_id, flight_number, origin, destination, departure_date, available_seats, status, price, airline " +
                                                 "FROM flights WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (!origin.isEmpty()) {
                sql.append(" AND origin LIKE ?");
                params.add("%" + origin + "%");
            }
            if (!destination.isEmpty()) {
                sql.append(" AND destination LIKE ?");
                params.add("%" + destination + "%");
            }
            if (!dateFrom.isEmpty()) {
                sql.append(" AND departure_date >= ?");
                params.add(dateFrom);
            }
            if (!dateTo.isEmpty()) {
                sql.append(" AND departure_date <= ?");
                params.add(dateTo);
            }
            if (minPrice >= 0) {
                sql.append(" AND price >= ?");
                params.add(minPrice);
            }
            if (maxPrice >= 0) {
                sql.append(" AND price <= ?");
                params.add(maxPrice);
            }
            if (!airline.isEmpty()) {
                sql.append(" AND airline LIKE ?");
                params.add("%" + airline + "%");
            }
            if (showOnlyAvailable) {
                sql.append(" AND available_seats > 0");
            }
            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                flights.add(new String[]{
                    String.valueOf(rs.getInt("flight_id")),
                    rs.getString("flight_number"),
                    rs.getString("origin"),
                    rs.getString("destination"),
                    rs.getString("departure_date"),
                    String.valueOf(rs.getInt("available_seats")),
                    rs.getString("status"),
                    String.valueOf(rs.getDouble("price")),
                    rs.getString("airline")
                });
            }
            System.out.println("Flights fetched: " + flights.size());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flights;
    }
}