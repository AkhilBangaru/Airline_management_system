package com.airline;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;

public class BookTicket {
    public String[] getAvailableSeats(int flightId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT seats_layout FROM flights WHERE flight_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, flightId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String seatsLayout = rs.getString("seats_layout");
                if (seatsLayout == null || seatsLayout.isEmpty()) {
                    return new String[0];
                }
                String[] allSeats = seatsLayout.split(",");
                String sql2 = "SELECT seat_number FROM bookings WHERE flight_id = ? AND status = 'CONFIRMED'";
                PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                pstmt2.setInt(1, flightId);
                ResultSet rs2 = pstmt2.executeQuery();
                java.util.List<String> bookedSeats = new java.util.ArrayList<>();
                while (rs2.next()) {
                    bookedSeats.add(rs2.getString("seat_number"));
                }
                return Arrays.stream(allSeats)
                             .filter(seat -> !bookedSeats.contains(seat))
                             .toArray(String[]::new);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String[0];
    }

    public void book(int flightId, String passengerName, String seatNumber, int userId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            String sql = "SELECT available_seats FROM flights WHERE flight_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, flightId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getInt("available_seats") > 0) {
                String pnr = "PNR" + String.format("%07d", System.currentTimeMillis() % 10000000);
                String sql2 = "INSERT INTO bookings (flight_id, passenger_name, booking_date, user_id, pnr, seat_number, status) " +
                              "VALUES (?, ?, CURDATE(), ?, ?, ?, 'CONFIRMED')";
                PreparedStatement pstmt2 = conn.prepareStatement(sql2);
                pstmt2.setInt(1, flightId);
                pstmt2.setString(2, passengerName);
                pstmt2.setInt(3, userId);
                pstmt2.setString(4, pnr);
                pstmt2.setString(5, seatNumber);
                pstmt2.executeUpdate();

                String sql3 = "UPDATE flights SET available_seats = available_seats - 1 WHERE flight_id = ?";
                PreparedStatement pstmt3 = conn.prepareStatement(sql3);
                pstmt3.setInt(1, flightId);
                pstmt3.executeUpdate();

                generateETicket(flightId, passengerName, pnr, seatNumber);
                conn.commit();
                JOptionPane.showMessageDialog(null, "Ticket booked! PNR: " + pnr);
            } else {
                JOptionPane.showMessageDialog(null, "No seats available!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error booking ticket: " + e.getMessage());
        }
    }

    private void generateETicket(int flightId, String passengerName, String pnr, String seatNumber) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT flight_number, origin, destination, departure_date, price, airline " +
                         "FROM flights WHERE flight_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, flightId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String flightNumber = rs.getString("flight_number");
                String origin = rs.getString("origin");
                String destination = rs.getString("destination");
                String date = rs.getString("departure_date");
                String airline = rs.getString("airline");

                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream("e-ticket_" + pnr + ".pdf"));
                document.open();
                document.add(new Paragraph("E-Ticket: " + pnr));
                document.add(new Paragraph("Flight: " + flightNumber));
                document.add(new Paragraph("Passenger: " + passengerName));
                document.add(new Paragraph("From: " + origin + " To: " + destination));
                document.add(new Paragraph("Date: " + date));
                document.add(new Paragraph("Seat: " + seatNumber));
                document.add(new Paragraph("Airline: " + airline));

                String qrData = "PNR: " + pnr + ", Flight: " + flightNumber + ", Seat: " + seatNumber;
                BitMatrix matrix = new MultiFormatWriter().encode(qrData, BarcodeFormat.QR_CODE, 200, 200);
                MatrixToImageWriter.writeToPath(matrix, "PNG", Paths.get("qr_" + pnr + ".png"));
                Image qrImage = Image.getInstance("qr_" + pnr + ".png");
                document.add(qrImage);

                document.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}