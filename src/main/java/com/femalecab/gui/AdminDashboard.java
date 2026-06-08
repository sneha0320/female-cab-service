package com.femalecab.gui;
import com.femalecab.dao.DriverDAO;
import com.femalecab.dao.RideDAO;
import com.femalecab.dao.UserDAO;
import com.femalecab.models.Driver;
import com.femalecab.models.Ride;
import com.femalecab.models.User;
import com.femalecab.utils.SessionManager;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard extends JFrame {
    private DriverDAO driverDAO;
    private UserDAO userDAO;
    private RideDAO rideDAO;
    private JTabbedPane tabbedPane;
    
    public AdminDashboard() {
        driverDAO = new DriverDAO();
        userDAO = new UserDAO();
        rideDAO = new RideDAO();
        
        setTitle("Female Cab Service - Admin Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(255, 192, 203));
        topPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        
        JLabel welcomeLabel = new JLabel("Welcome, Admin!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(welcomeLabel);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            SessionManager.getInstance().clearSession();
            new LoginFrame().setVisible(true);
            dispose();
        });
        topPanel.add(logoutButton);
        
        add(topPanel, BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Verify Drivers", createVerifyDriversPanel());
        tabbedPane.addTab("Manage Passengers", createManagePassengersPanel());
        tabbedPane.addTab("Manage Drivers", createManageDriversPanel());
        tabbedPane.addTab("View Reports", createReportsPanel());
        tabbedPane.addTab("Statistics", createStatisticsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createVerifyDriversPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"ID", "Name", "Email", "Phone", "License", "Vehicle", "Documents", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable driverTable = new JTable(model);
        
        refreshPendingDrivers(model);
        
        JScrollPane scrollPane = new JScrollPane(driverTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        
        JButton verifyButton = new JButton("Verify Selected Driver");
        verifyButton.setBackground(new Color(255, 105, 180));
        verifyButton.setForeground(Color.WHITE);
        verifyButton.addActionListener(e -> {
            int selectedRow = driverTable.getSelectedRow();
            if (selectedRow >= 0) {
                int driverId = (int) model.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Verify driver " + model.getValueAt(selectedRow, 1) + "?", 
                    "Confirm Verification", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (driverDAO.verifyDriver(driverId)) {
                        JOptionPane.showMessageDialog(this, "Driver verified successfully!");
                        refreshPendingDrivers(model);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to verify driver!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a driver to verify!");
            }
        });
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshPendingDrivers(model));
        
        buttonPanel.add(verifyButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add double-click to view documents
        driverTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = driverTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        int driverId = (int) model.getValueAt(selectedRow, 0);
                        String driverName = (String) model.getValueAt(selectedRow, 1);
                        showDriverDocuments(driverId, driverName);
                    }
                }
            }
        });
        
        return panel;
    }
    
    private void refreshPendingDrivers(DefaultTableModel model) {
        model.setRowCount(0);
        List<Driver> pendingDrivers = driverDAO.getAllPendingDrivers();
        for (Driver driver : pendingDrivers) {
            // Check which documents are uploaded
            String docs = "";
            if (driver.getDriverPhoto() != null && !driver.getDriverPhoto().isEmpty()) docs += "📷 ";
            if (driver.getLicenseImage() != null && !driver.getLicenseImage().isEmpty()) docs += "📄 ";
            if (driver.getAadharImage() != null && !driver.getAadharImage().isEmpty()) docs += "🪪 ";
            if (docs.isEmpty()) docs = "No docs";
            
            model.addRow(new Object[]{
                driver.getDriverId(),
                driver.getFullName(),
                driver.getEmail(),
                driver.getPhone(),
                driver.getLicenseNumber(),
                driver.getVehicleNumber(),
                docs,
                driver.isVerified() ? "Verified" : "Pending"
            });
        }
    }
    private String getStarRating(int rating) {
    String stars = "";
    for (int i = 0; i < rating; i++) {
        stars += "★";
    }
    for (int i = rating; i < 5; i++) {
        stars += "☆";
    }
    return stars;
}
    
    private void showDriverDocuments(int driverId, String driverName) {
        Driver driver = driverDAO.getDriverById(driverId);
        if (driver == null) {
            JOptionPane.showMessageDialog(this, "Driver not found!");
            return;
        }
        
        JDialog docDialog = new JDialog(this, "Driver Documents - " + driverName, true);
        docDialog.setSize(1300, 750);
        docDialog.setLocationRelativeTo(this);
        docDialog.setLayout(new BorderLayout());
        
        // Create panel for 3 images (Driver Photo, License, Aadhar)
        JPanel mainPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);
        
        // Create all three document panels
        JPanel photoPanel = createDocumentPanel("📷 Driver Photo", driver.getDriverPhoto());
        JPanel licensePanel = createDocumentPanel("📄 License Image", driver.getLicenseImage());
        JPanel aadharPanel = createDocumentPanel("🪪 Aadhar Image", driver.getAadharImage());
        
        mainPanel.add(photoPanel);
        mainPanel.add(licensePanel);
        mainPanel.add(aadharPanel);
        
    // Driver details panel
JPanel detailsPanel = new JPanel(new GridLayout(8, 2, 10, 8));
detailsPanel.setBorder(BorderFactory.createTitledBorder(
    BorderFactory.createLineBorder(new Color(255, 105, 180), 2),
    "Driver Details",
    javax.swing.border.TitledBorder.CENTER,
    javax.swing.border.TitledBorder.TOP,
    new Font("Arial", Font.BOLD, 14),
    new Color(255, 105, 180)
));
detailsPanel.setBackground(Color.WHITE);
        
        detailsPanel.add(createLabel("Full Name:"));
        detailsPanel.add(createValueLabel(driver.getFullName()));
        detailsPanel.add(createLabel("Email:"));
        detailsPanel.add(createValueLabel(driver.getEmail()));
        detailsPanel.add(createLabel("Phone:"));
        detailsPanel.add(createValueLabel(driver.getPhone()));
        detailsPanel.add(createLabel("License Number:"));
        detailsPanel.add(createValueLabel(driver.getLicenseNumber()));
        detailsPanel.add(createLabel("Aadhar Number:"));
        detailsPanel.add(createValueLabel(driver.getAadharNumber()));
        detailsPanel.add(createLabel("Vehicle:"));
        detailsPanel.add(createValueLabel(driver.getVehicleModel() + " (" + driver.getVehicleNumber() + ")"));
        detailsPanel.add(createLabel("Vehicle Color:"));
        detailsPanel.add(createValueLabel(driver.getVehicleColor()));
        detailsPanel.add(createLabel("Address:"));
        detailsPanel.add(createValueLabel(driver.getAddress()));
        
        docDialog.add(detailsPanel, BorderLayout.NORTH);
        docDialog.add(mainPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        buttonPanel.setBackground(new Color(255, 192, 203));
        
        JButton verifyFromDocButton = new JButton("✓ Verify This Driver");
        verifyFromDocButton.setBackground(new Color(255, 105, 180));
        verifyFromDocButton.setForeground(Color.WHITE);
        verifyFromDocButton.setFont(new Font("Arial", Font.BOLD, 12));
        verifyFromDocButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(docDialog, 
                "Verify driver " + driver.getFullName() + "?", 
                "Confirm Verification", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (driverDAO.verifyDriver(driverId)) {
                    JOptionPane.showMessageDialog(docDialog, "Driver verified successfully!");
                    docDialog.dispose();
                    refreshPendingDrivers((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) tabbedPane.getComponentAt(0)).getComponent(0)).getViewport().getView()).getModel());
                } else {
                    JOptionPane.showMessageDialog(docDialog, "Failed to verify driver!");
                }
            }
        });
        
        JButton closeButton = new JButton("✖ Close");
        closeButton.setBackground(new Color(100, 100, 100));
        closeButton.setForeground(Color.WHITE);
        closeButton.addActionListener(e -> docDialog.dispose());
        
        buttonPanel.add(verifyFromDocButton);
        buttonPanel.add(closeButton);
        docDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        docDialog.setVisible(true);
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(new Color(80, 80, 80));
        return label;
    }
    
    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text != null && !text.isEmpty() ? text : "N/A");
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(new Color(50, 50, 50));
        return label;
    }
    
 private JPanel createDocumentPanel(String title, String imagePath) {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
        title,
        javax.swing.border.TitledBorder.CENTER,
        javax.swing.border.TitledBorder.TOP,
        new Font("Arial", Font.BOLD, 12),
        new Color(255, 105, 180)
    ));
    panel.setBackground(Color.WHITE);
    panel.setPreferredSize(new Dimension(380, 420));
    
    if (imagePath != null && !imagePath.isEmpty()) {
        File imageFile = new File(imagePath);
        if (imageFile.exists()) {
            try {
                ImageIcon originalIcon = new ImageIcon(imagePath);
                Image image = originalIcon.getImage();
                
                int maxWidth = 340;
                int maxHeight = 340;
                int imgWidth = originalIcon.getIconWidth();
                int imgHeight = originalIcon.getIconHeight();
                
                double scale = Math.min((double) maxWidth / imgWidth, (double) maxHeight / imgHeight);
                int scaledWidth = (int) (imgWidth * scale);
                int scaledHeight = (int) (imgHeight * scale);
                
                Image scaledImage = image.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
                ImageIcon scaledIcon = new ImageIcon(scaledImage);
                
                JLabel imageLabel = new JLabel(scaledIcon);
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                imageLabel.setVerticalAlignment(JLabel.CENTER);
                
                JScrollPane scrollPane = new JScrollPane(imageLabel);
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                
                panel.add(scrollPane, BorderLayout.CENTER);
                
                JPanel infoPanel = new JPanel(new FlowLayout());
                infoPanel.setBackground(Color.WHITE);
                JLabel infoLabel = new JLabel("📁 " + imageFile.getName());
                infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));
                infoPanel.add(infoLabel);
                
                long fileSize = imageFile.length() / 1024;
                JLabel sizeLabel = new JLabel(String.format("📊 %d KB", fileSize));
                sizeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
                infoPanel.add(sizeLabel);
                
                panel.add(infoPanel, BorderLayout.SOUTH);
                
            } catch (Exception e) {
                JLabel errorLabel = new JLabel("❌ Error loading image");
                errorLabel.setHorizontalAlignment(JLabel.CENTER);
                panel.add(errorLabel, BorderLayout.CENTER);
            }
        } else {
            JLabel notFoundLabel = new JLabel("❌ File not found");
            notFoundLabel.setHorizontalAlignment(JLabel.CENTER);
            panel.add(notFoundLabel, BorderLayout.CENTER);
        }
    } else {
        JPanel noDocPanel = new JPanel();
        noDocPanel.setLayout(new BoxLayout(noDocPanel, BoxLayout.Y_AXIS));
        noDocPanel.setBackground(Color.WHITE);
        
        JLabel iconLabel = new JLabel("📄");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel noDocLabel = new JLabel("No document uploaded");
        noDocLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        noDocLabel.setForeground(Color.GRAY);
        noDocLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        noDocPanel.add(Box.createVerticalGlue());
        noDocPanel.add(iconLabel);
        noDocPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        noDocPanel.add(noDocLabel);
        noDocPanel.add(Box.createVerticalGlue());
        
        panel.add(noDocPanel, BorderLayout.CENTER);
    }
    
    return panel;
}
    
    private JPanel createManagePassengersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"ID", "Name", "Email", "Phone", "Verified", "Registered Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable userTable = new JTable(model);
        
        refreshPassengersTable(model);
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        
        JButton deleteButton = new JButton("Delete Selected Passenger");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (int) model.getValueAt(selectedRow, 0);
                String userName = (String) model.getValueAt(selectedRow, 1);
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Delete passenger: " + userName + "?", 
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (userDAO.deleteUser(userId)) {
                        JOptionPane.showMessageDialog(this, "Passenger deleted!");
                        refreshPassengersTable(model);
                    } else {
                        JOptionPane.showMessageDialog(this, "Delete failed!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a passenger to delete!");
            }
        });
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshPassengersTable(model));
        
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void refreshPassengersTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<User> users = userDAO.getAllUsers();
        for (User user : users) {
            model.addRow(new Object[]{
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.isVerified() ? "✓ Verified" : "✗ Not Verified",
                user.getCreatedAt() != null ? user.getCreatedAt().toString().substring(0, 10) : "N/A"
            });
        }
    }
    
    private JPanel createManageDriversPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"ID", "Name", "Email", "Phone", "License", "Vehicle", "Documents", "Status", "Rating"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable driverTable = new JTable(model);
        
        refreshAllDriversTable(model);
        
        // Add double-click to view documents
        driverTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = driverTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        int driverId = (int) model.getValueAt(selectedRow, 0);
                        String driverName = (String) model.getValueAt(selectedRow, 1);
                        showDriverDocuments(driverId, driverName);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(driverTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        
        JButton viewDocsButton = new JButton("View Documents");
        viewDocsButton.setBackground(new Color(100, 150, 200));
        viewDocsButton.setForeground(Color.WHITE);
        viewDocsButton.addActionListener(e -> {
            int selectedRow = driverTable.getSelectedRow();
            if (selectedRow >= 0) {
                int driverId = (int) model.getValueAt(selectedRow, 0);
                String driverName = (String) model.getValueAt(selectedRow, 1);
                showDriverDocuments(driverId, driverName);
            } else {
                JOptionPane.showMessageDialog(panel, "Please select a driver first!");
            }
        });
        
        JButton deleteButton = new JButton("Delete Selected Driver");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> {
            int selectedRow = driverTable.getSelectedRow();
            if (selectedRow >= 0) {
                int driverId = (int) model.getValueAt(selectedRow, 0);
                String driverName = (String) model.getValueAt(selectedRow, 1);
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Delete driver: " + driverName + "?", 
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (driverDAO.deleteDriver(driverId)) {
                        JOptionPane.showMessageDialog(this, "Driver deleted!");
                        refreshAllDriversTable(model);
                    } else {
                        JOptionPane.showMessageDialog(this, "Delete failed!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a driver to delete!");
            }
        });
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshAllDriversTable(model));
        
        buttonPanel.add(viewDocsButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void refreshAllDriversTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Driver> allDrivers = driverDAO.getAllDrivers();
        for (Driver driver : allDrivers) {
            // Check which documents are uploaded
            String docs = "";
            if (driver.getDriverPhoto() != null && !driver.getDriverPhoto().isEmpty()) docs += "📷 ";
            if (driver.getLicenseImage() != null && !driver.getLicenseImage().isEmpty()) docs += "📄 ";
            if (driver.getAadharImage() != null && !driver.getAadharImage().isEmpty()) docs += "🪪 ";
            if (docs.isEmpty()) docs = "No docs";
            
            model.addRow(new Object[]{
                driver.getDriverId(),
                driver.getFullName(),
                driver.getEmail(),
                driver.getPhone(),
                driver.getLicenseNumber(),
                driver.getVehicleNumber(),
                docs,
                driver.isVerified() ? "✓ Verified" : "⏳ Pending",
                driver.getRating()
            });
        }
    }
    
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton rideReportButton = new JButton("Generate Ride Report");
        rideReportButton.setBackground(new Color(255, 105, 180));
        rideReportButton.setForeground(Color.WHITE);
        
        JButton earningReportButton = new JButton("Generate Earning Report");
        earningReportButton.setBackground(new Color(255, 105, 180));
        earningReportButton.setForeground(Color.WHITE);
        
        earningReportButton.addActionListener(e -> {
            double totalEarnings = rideDAO.getTotalRevenue();
            JOptionPane.showMessageDialog(this, 
                "Earning Report Generated!\n\n" +
                "Total Revenue: ₹" + String.format("%.2f", totalEarnings) + "\n" +
                "Platform Commission (10%): ₹" + String.format("%.2f", totalEarnings * 0.10) + "\n" +
                "Driver Payout: ₹" + String.format("%.2f", totalEarnings * 0.90),
                "Earning Report", JOptionPane.INFORMATION_MESSAGE);
        });
        
        JButton userReportButton = new JButton("Generate User Report");
        userReportButton.setBackground(new Color(255, 105, 180));
        userReportButton.setForeground(Color.WHITE);
        
        JButton allRidesButton = new JButton("View All Rides");
        allRidesButton.setBackground(new Color(100, 150, 200));
        allRidesButton.setForeground(Color.WHITE);
        
        panel.add(rideReportButton);
        panel.add(earningReportButton);
        panel.add(userReportButton);
        panel.add(allRidesButton);
        
        rideReportButton.addActionListener(e -> {
            int totalRides = rideDAO.getTotalRidesCount();
            int completedRides = rideDAO.getCompletedRidesCount();
            int cancelledRides = rideDAO.getCancelledRidesCount();
            JOptionPane.showMessageDialog(this, 
                "Ride Report\n\nTotal Rides: " + totalRides + 
                "\nCompleted: " + completedRides + 
                "\nCancelled: " + cancelledRides +
                "\nPending: " + (totalRides - completedRides - cancelledRides),
                "Ride Report", JOptionPane.INFORMATION_MESSAGE);
        });
        
        userReportButton.addActionListener(e -> {
            int totalUsers = userDAO.getAllUsers().size();
            int totalDrivers = driverDAO.getAllDrivers().size();
            JOptionPane.showMessageDialog(this, 
                "User Report\n\nPassengers: " + totalUsers + 
                "\nDrivers: " + totalDrivers +
                "\nTotal Users: " + (totalUsers + totalDrivers),
                "User Report", JOptionPane.INFORMATION_MESSAGE);
        });
        
        allRidesButton.addActionListener(e -> showAllRides());
        
        return panel;
    }
    
    private void showAllRides() {
        JDialog ridesDialog = new JDialog(this, "All Rides", true);
        ridesDialog.setSize(900, 500);
        ridesDialog.setLocationRelativeTo(this);
        
        String[] columns = {"Ride ID", "Passenger", "Pickup", "Drop", "Fare", "Status", "Time"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable ridesTable = new JTable(model);
        
        List<Ride> rides = rideDAO.getAllRides();
        for (Ride ride : rides) {
            model.addRow(new Object[]{
                ride.getRideId(),
                ride.getPassengerName() != null ? ride.getPassengerName() : "N/A",
                ride.getPickupLocation(),
                ride.getDropLocation(),
                "₹" + String.format("%.2f", ride.getFare()),
                ride.getRideStatus(),
                ride.getBookingTime() != null ? ride.getBookingTime().toString() : "N/A"
            });
        }
        
        JScrollPane scrollPane = new JScrollPane(ridesTable);
        ridesDialog.add(scrollPane);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> ridesDialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        ridesDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        ridesDialog.setVisible(true);
    }
    
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        int totalUsers = userDAO.getAllUsers().size();
        int totalDrivers = driverDAO.getAllDrivers().size();
        int pendingDrivers = driverDAO.getAllPendingDrivers().size();
        int verifiedDrivers = totalDrivers - pendingDrivers;
        int totalRides = rideDAO.getTotalRidesCount();
        int completedRides = rideDAO.getCompletedRidesCount();
        double totalRevenue = rideDAO.getTotalRevenue();
        
        panel.add(new JLabel("Total Passengers:"));
        panel.add(new JLabel(String.valueOf(totalUsers)));
        
        panel.add(new JLabel("Total Drivers:"));
        panel.add(new JLabel(String.valueOf(totalDrivers)));
        
        panel.add(new JLabel("Verified Drivers:"));
        panel.add(new JLabel(String.valueOf(verifiedDrivers)));
        
        panel.add(new JLabel("Pending Verification:"));
        panel.add(new JLabel(String.valueOf(pendingDrivers)));
        
        panel.add(new JLabel("Total Rides:"));
        panel.add(new JLabel(String.valueOf(totalRides)));
        
        panel.add(new JLabel("Completed Rides:"));
        panel.add(new JLabel(String.valueOf(completedRides)));
        
        panel.add(new JLabel("Total Revenue:"));
        panel.add(new JLabel("₹" + String.format("%.2f", totalRevenue)));
        
        return panel;
    }
}