package com.airline;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Dashboard {
    public int getTotalBookings() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT COUNT(*) AS total FROM bookings WHERE status = 'CONFIRMED'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getActiveFlights() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT COUNT(*) AS total FROM flights WHERE status IN ('ON_TIME', 'DELAYED')";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @SuppressWarnings("unchecked")
    public JFreeChart getBookingsChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT DATE(booking_date) AS booking_day, COUNT(*) AS count " +
                         "FROM bookings WHERE status = 'CONFIRMED' " +
                         "GROUP BY DATE(booking_date) ORDER BY booking_day DESC LIMIT 7";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String day = rs.getString("booking_day");
                int count = rs.getInt("count");
                dataset.addValue(count, "Bookings", day);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ChartFactory.createBarChart(
            "Bookings Per Day",
            "Date",
            "Number of Bookings",
            dataset
        );
    }

    @SuppressWarnings("unchecked")
    public JFreeChart getRoutesChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT CONCAT(f.origin, ' to ', f.destination) AS route, COUNT(b.booking_id) AS count " +
                         "FROM bookings b JOIN flights f ON b.flight_id = f.flight_id " +
                         "WHERE b.status = 'CONFIRMED' GROUP BY f.origin, f.destination ORDER BY count DESC LIMIT 5";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String route = rs.getString("route");
                int count = rs.getInt("count");
                dataset.setValue(route, count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        JFreeChart chart = ChartFactory.createPieChart(
            "Popular Routes",
            dataset,
            true,
            true,
            false
        );
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setLabelFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        return chart;
    }
}