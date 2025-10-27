package com.airline;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

public class MainApp extends JFrame {
    private User currentUser;

    public MainApp() {
        showLoginWindow();
    }

    private void showLoginWindow() {
        JFrame loginFrame = new JFrame("Login");
        loginFrame.setSize(300, 200);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLayout(new GridLayout(5, 2));
        loginFrame.getContentPane().setBackground(new Color(240, 248, 255));

        JLabel header = new JLabel("Airline System Login", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        loginFrame.add(header);
        loginFrame.add(new JLabel("")); // Spacer

        loginFrame.add(new JLabel("Username:"));
        JTextField usernameField = new JTextField();
        loginFrame.add(usernameField);

        loginFrame.add(new JLabel("Password:"));
        JPasswordField passwordField = new JPasswordField();
        loginFrame.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(100, 149, 237));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            UserAuthentication auth = new UserAuthentication();
            currentUser = auth.login(username, password);
            if (currentUser != null) {
                loginFrame.dispose();
                showMainMenu();
            } else {
                JOptionPane.showMessageDialog(loginFrame, "Invalid credentials!");
            }
        });
        loginFrame.add(loginButton);

        JButton signUpButton = new JButton("Sign Up");
        signUpButton.setBackground(new Color(60, 179, 113));
        signUpButton.setForeground(Color.WHITE);
        signUpButton.addActionListener(e -> showSignUpWindow());
        loginFrame.add(signUpButton);

        JButton pnrButton = new JButton("PNR Lookup");
        pnrButton.setBackground(new Color(60, 179, 113));
        pnrButton.setForeground(Color.WHITE);
        pnrButton.addActionListener(e -> showPNRLookupWindow());
        loginFrame.add(pnrButton);

        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }

    private void showSignUpWindow() {
        JFrame frame = new JFrame("Sign Up");
        frame.setSize(300, 200);
        frame.setLayout(new GridLayout(4, 2));
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        frame.add(new JLabel("Username:"));
        JTextField usernameField = new JTextField();
        frame.add(usernameField);

        frame.add(new JLabel("Password:"));
        JPasswordField passwordField = new JPasswordField();
        frame.add(passwordField);

        frame.add(new JLabel("Role (ADMIN/CUSTOMER):"));
        JTextField roleField = new JTextField();
        frame.add(roleField);

        JButton submit = new JButton("Register");
        submit.setBackground(new Color(60, 179, 113));
        submit.setForeground(Color.WHITE);
        submit.addActionListener(e -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, usernameField.getText());
                pstmt.setString(2, new String(passwordField.getPassword()));
                pstmt.setString(3, roleField.getText().toUpperCase());
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(frame, "User registered successfully!");
                frame.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });
        frame.add(submit);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void showPNRLookupWindow() {
        JFrame frame = new JFrame("PNR Lookup");
        frame.setSize(300, 150);
        frame.setLayout(new GridLayout(2, 2));
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        frame.add(new JLabel("PNR Number:"));
        JTextField pnrField = new JTextField();
        frame.add(pnrField);

        JButton submit = new JButton("Lookup");
        submit.setBackground(new Color(60, 179, 113));
        submit.setForeground(Color.WHITE);
        submit.addActionListener(e -> {
            ViewBookings view = new ViewBookings();
            String[] booking = view.getBookingByPNR(pnrField.getText());
            if (booking != null) {
                JOptionPane.showMessageDialog(frame,
                    "Booking ID: " + booking[0] +
                    "\nPNR: " + booking[1] +
                    "\nFlight: " + booking[2] +
                    "\nFrom: " + booking[3] +
                    "\nTo: " + booking[4] +
                    "\nDate: " + booking[5] +
                    "\nPassenger: " + booking[6] +
                    "\nSeat: " + booking[7] +
                    "\nStatus: " + booking[8]);
            } else {
                JOptionPane.showMessageDialog(frame, "PNR not found!");
            }
        });
        frame.add(submit);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void showMainMenu() {
        setTitle("Airline System - " + currentUser.getRole());
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Welcome, " + currentUser.getUsername(), SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        add(header, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(currentUser.getRole().equals("ADMIN") ? 6 : 4, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buttonPanel.setBackground(new Color(240, 248, 255));

        if (currentUser.getRole().equals("ADMIN")) {
            JButton dashboardBtn = new JButton("Admin Dashboard");
            dashboardBtn.setBackground(new Color(100, 149, 237));
            dashboardBtn.setForeground(Color.WHITE);
            dashboardBtn.addActionListener(e -> showDashboardWindow());
            buttonPanel.add(dashboardBtn);

            JButton addFlightBtn = new JButton("Add Flight");
            addFlightBtn.setBackground(new Color(100, 149, 237));
            addFlightBtn.setForeground(Color.WHITE);
            addFlightBtn.addActionListener(e -> addFlightWindow());
            buttonPanel.add(addFlightBtn);

            JButton updateStatusBtn = new JButton("Update Flight Status");
            updateStatusBtn.setBackground(new Color(100, 149, 237));
            updateStatusBtn.setForeground(Color.WHITE);
            updateStatusBtn.addActionListener(e -> updateFlightStatusWindow());
            buttonPanel.add(updateStatusBtn);

            JButton viewAllFlightsBtn = new JButton("View All Flights");
            viewAllFlightsBtn.setBackground(new Color(100, 149, 237));
            viewAllFlightsBtn.setForeground(Color.WHITE);
            viewAllFlightsBtn.addActionListener(e -> viewFlightsWindow("", "", "", "", -1, -1, "", false));
            buttonPanel.add(viewAllFlightsBtn);

            JButton viewBookingsBtn = new JButton("View All Bookings");
            viewBookingsBtn.setBackground(new Color(100, 149, 237));
            viewBookingsBtn.setForeground(Color.WHITE);
            viewBookingsBtn.addActionListener(e -> viewBookingsWindow(null));
            buttonPanel.add(viewBookingsBtn);

            JButton exportBookingsBtn = new JButton("Export Bookings to CSV");
            exportBookingsBtn.setBackground(new Color(100, 149, 237));
            exportBookingsBtn.setForeground(Color.WHITE);
            exportBookingsBtn.addActionListener(e -> exportBookingsWindow());
            buttonPanel.add(exportBookingsBtn);
        }

        if (currentUser.getRole().equals("CUSTOMER")) {
            JButton searchFlightsBtn = new JButton("Search Flights");
            searchFlightsBtn.setBackground(new Color(60, 179, 113));
            searchFlightsBtn.setForeground(Color.WHITE);
            searchFlightsBtn.addActionListener(e -> searchFlightsWindow());
            buttonPanel.add(searchFlightsBtn);

            JButton bookTicketBtn = new JButton("Book Ticket");
            bookTicketBtn.setBackground(new Color(60, 179, 113));
            bookTicketBtn.setForeground(Color.WHITE);
            bookTicketBtn.addActionListener(e -> bookTicketWindow());
            buttonPanel.add(bookTicketBtn);

            JButton viewMyBookingsBtn = new JButton("View My Bookings");
            viewMyBookingsBtn.setBackground(new Color(60, 179, 113));
            viewMyBookingsBtn.setForeground(Color.WHITE);
            viewMyBookingsBtn.addActionListener(e -> viewBookingsWindow(currentUser.getUserId()));
            buttonPanel.add(viewMyBookingsBtn);

            JButton cancelBookingBtn = new JButton("Cancel My Booking");
            cancelBookingBtn.setBackground(new Color(60, 179, 113));
            cancelBookingBtn.setForeground(Color.WHITE);
            cancelBookingBtn.addActionListener(e -> cancelBookingWindow(currentUser.getUserId()));
            buttonPanel.add(cancelBookingBtn);
        }

        add(buttonPanel, BorderLayout.CENTER);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void showDashboardWindow() {
        JFrame frame = new JFrame("Admin Dashboard");
        frame.setSize(800, 600);
        frame.setLayout(new GridLayout(3, 2));
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        Dashboard dashboard = new Dashboard();
        JLabel bookingsLabel = new JLabel("Total Bookings: " + dashboard.getTotalBookings());
        bookingsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        frame.add(bookingsLabel);

        JLabel flightsLabel = new JLabel("Active Flights: " + dashboard.getActiveFlights());
        flightsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        frame.add(flightsLabel);

        JFreeChart bookingsChart = dashboard.getBookingsChart();
        ChartPanel bookingsPanel = new ChartPanel(bookingsChart);
        frame.add(bookingsPanel);

        JFreeChart routesChart = dashboard.getRoutesChart();
        ChartPanel routesPanel = new ChartPanel(routesChart);
        frame.add(routesPanel);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void addFlightWindow() {
        JFrame frame = new JFrame("Add Flight");
        frame.setSize(300, 300);
        frame.setLayout(new GridLayout(7, 2));
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        frame.add(new JLabel("Flight Number:"));
        JTextField numField = new JTextField();
        frame.add(numField);

        frame.add(new JLabel("Origin:"));
        JTextField originField = new JTextField();
        frame.add(originField);

        frame.add(new JLabel("Destination:"));
        JTextField destField = new JTextField();
        frame.add(destField);

        frame.add(new JLabel("Date (YYYY-MM-DD):"));
        JTextField dateField = new JTextField();
        frame.add(dateField);

        frame.add(new JLabel("Total Seats:"));
        JTextField seatsField = new JTextField();
        frame.add(seatsField);

        frame.add(new JLabel("Price:"));
        JTextField priceField = new JTextField();
        frame.add(priceField);

        frame.add(new JLabel("Airline:"));
        JTextField airlineField = new JTextField();
        frame.add(airlineField);

        JButton submit = new JButton("Add");
        submit.setBackground(new Color(100, 149, 237));
        submit.setForeground(Color.WHITE);
        submit.addActionListener(e -> {
            try {
                AddFlight add = new AddFlight();
                add.add(numField.getText(), originField.getText(), destField.getText(),
        dateField.getText(), Integer.parseInt(seatsField.getText()),
        Double.parseDouble(priceField.getText()), airlineField.getText());
                frame.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter valid numbers for seats and price!");
            }
        });
        frame.add(submit);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void updateFlightStatusWindow() {
        JFrame frame = new JFrame("Update Flight Status");
        frame.setSize(300, 150);
        frame.setLayout(new GridLayout(3, 2));
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        frame.add(new JLabel("Flight ID:"));
        JTextField idField = new JTextField();
        frame.add(idField);

        frame.add(new JLabel("Status (ON_TIME/DELAYED/CANCELLED):"));
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"ON_TIME", "DELAYED", "CANCELLED"});
        frame.add(statusBox);

        JButton submit = new JButton("Update");
        submit.setBackground(new Color(100, 149, 237));
        submit.setForeground(Color.WHITE);
        submit.addActionListener(e -> {
            try {
                UpdateFlightStatus update = new UpdateFlightStatus();
                update.update(Integer.parseInt(idField.getText()), (String) statusBox.getSelectedItem());
                frame.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid flight ID!");
            }
        });
        frame.add(submit);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void viewFlightsWindow(String origin, String destination, String dateFrom, String dateTo, double minPrice, double maxPrice, String airline, boolean showOnlyAvailable) {
        JFrame frame = new JFrame("View Flights");
        frame.setSize(800, 400);
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        String[] columns = {"ID", "Flight Number", "Origin", "Destination", "Date", "Seats Available", "Status", "Price", "Airline"};
        ViewFlights view = new ViewFlights();
        List<String[]> dataList = view.getFlights(origin, destination, dateFrom, dateTo, minPrice, maxPrice, airline, showOnlyAvailable);
        String[][] data = dataList.toArray(new String[0][]);
        JTable table = new JTable(data, columns);
        table.setFillsViewportHeight(true);
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        table.setGridColor(Color.GRAY);
        table.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(table);
        frame.add(scroll);

        if (dataList.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No flights found.");
        }

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void searchFlightsWindow() {
        JFrame frame = new JFrame("Search Flights");
        frame.setSize(400, 300);
        frame.setLayout(new GridLayout(6, 2));
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        frame.add(new JLabel("Origin:"));
        JTextField originField = new JTextField();
        frame.add(originField);

        frame.add(new JLabel("Destination:"));
        JTextField destField = new JTextField();
        frame.add(destField);

        frame.add(new JLabel("Date From (YYYY-MM-DD, optional):"));
        JTextField dateFromField = new JTextField();
        frame.add(dateFromField);

        frame.add(new JLabel("Date To (YYYY-MM-DD, optional):"));
        JTextField dateToField = new JTextField();
        frame.add(dateToField);

        frame.add(new JLabel("Price Range (Min-Max):"));
        JPanel pricePanel = new JPanel(new GridLayout(1, 2));
        JTextField minPriceField = new JTextField();
        JTextField maxPriceField = new JTextField();
        pricePanel.add(minPriceField);
        pricePanel.add(maxPriceField);
        frame.add(pricePanel);

        frame.add(new JLabel("Airline (optional):"));
        JTextField airlineField = new JTextField();
        frame.add(airlineField);

        JButton submit = new JButton("Search");
        submit.setBackground(new Color(60, 179, 113));
        submit.setForeground(Color.WHITE);
        submit.addActionListener(e -> {
            try {
                double minPrice = minPriceField.getText().isEmpty() ? -1 : Double.parseDouble(minPriceField.getText());
                double maxPrice = maxPriceField.getText().isEmpty() ? -1 : Double.parseDouble(maxPriceField.getText());
                viewFlightsWindow(originField.getText(), destField.getText(), dateFromField.getText(), dateToField.getText(),
                                 minPrice, maxPrice, airlineField.getText(), false);
                frame.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter valid price values!");
            }
        });
        frame.add(submit);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void bookTicketWindow() {
        JFrame frame = new JFrame("Book Ticket");
        frame.setSize(300, 200);
        frame.setLayout(new GridLayout(4, 2));
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        frame.add(new JLabel("Flight ID:"));
        JTextField idField = new JTextField();
        frame.add(idField);

        frame.add(new JLabel("Passenger Name:"));
        JTextField nameField = new JTextField();
        frame.add(nameField);

        frame.add(new JLabel("Seat Number:"));
        JComboBox<String> seatBox = new JComboBox<>();
        frame.add(seatBox);

        idField.addActionListener(e -> {
            try {
                int flightId = Integer.parseInt(idField.getText());
                BookTicket book = new BookTicket();
                String[] seats = book.getAvailableSeats(flightId);
                seatBox.removeAllItems();
                for (String seat : seats) {
                    seatBox.addItem(seat);
                }
                if (seats.length == 0) {
                    JOptionPane.showMessageDialog(frame, "No seats available for this flight!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid flight ID!");
            }
        });

        JButton submit = new JButton("Book");
        submit.setBackground(new Color(60, 179, 113));
        submit.setForeground(Color.WHITE);
        submit.addActionListener(e -> {
            try {
                BookTicket book = new BookTicket();
                String seat = (String) seatBox.getSelectedItem();
                if (seat == null) {
                    JOptionPane.showMessageDialog(frame, "Please select a seat!");
                    return;
                }
                book.book(Integer.parseInt(idField.getText()), nameField.getText(), seat, currentUser.getUserId());
                frame.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid flight ID!");
            }
        });
        frame.add(submit);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void viewBookingsWindow(Integer userId) {
        JFrame frame = new JFrame(userId == null ? "View All Bookings" : "View My Bookings");
        frame.setSize(700, 400);
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        String[] columns = {"Booking ID", "PNR", "Flight Number", "Passenger Name", "Seat Number", "Booking Date", "Status"};
        ViewBookings view = new ViewBookings();
        List<String[]> dataList = view.getBookings(userId);
        String[][] data = dataList.toArray(new String[0][]);
        JTable table = new JTable(data, columns);
        table.setFillsViewportHeight(true);
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        table.setGridColor(Color.GRAY);
        table.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(table);
        frame.add(scroll);

        if (dataList.isEmpty()) {
            JOptionPane.showMessageDialog(frame, userId == null ? "No bookings found." : "No bookings found for you.");
        }

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void cancelBookingWindow(Integer userId) {
        JFrame frame = new JFrame("Cancel Booking");
        frame.setSize(300, 100);
        frame.setLayout(new GridLayout(2, 2));
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        frame.add(new JLabel("Booking ID:"));
        JTextField idField = new JTextField();
        frame.add(idField);

        JButton submit = new JButton("Cancel");
        submit.setBackground(new Color(100, 149, 237));
        submit.setForeground(Color.WHITE);
        submit.addActionListener(e -> {
            try {
                CancelBooking cancel = new CancelBooking();
                cancel.cancel(Integer.parseInt(idField.getText()), userId);
                frame.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid booking ID!");
            }
        });
        frame.add(submit);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void exportBookingsWindow() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Bookings CSV");
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filePath = file.getAbsolutePath().endsWith(".csv") ? file.getAbsolutePath() : file.getAbsolutePath() + ".csv";
            ExportBookings export = new ExportBookings();
            export.exportToCSV(filePath);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp());
    }
}