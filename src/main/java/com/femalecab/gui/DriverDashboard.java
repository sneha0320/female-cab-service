package com.femalecab.gui;

import com.femalecab.dao.DriverDAO;
import com.femalecab.dao.RideDAO;
import com.femalecab.models.Driver;
import com.femalecab.models.Ride;
import com.femalecab.utils.SessionManager;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DriverDashboard extends JFrame {
    private JLabel welcomeLabel;
    private JButton availabilityButton;
    private boolean isAvailable = true;
    private RideDAO rideDAO;
    private DriverDAO driverDAO;
    private JDialog availableRidesDialog;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JPanel sidebar;
    private JButton[] menuButtons;
    private String currentPanel = "rides";
    
    public DriverDashboard() {
        rideDAO = new RideDAO();
        driverDAO = new DriverDAO();
        
        setTitle("Female Cab Service - Driver Dashboard");
        setSize(1300, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 1300, 750, 20, 20));
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Top Bar
        JPanel topBar = createTopBar();
        add(topBar, BorderLayout.NORTH);
        
        // Sidebar
        sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);
        
        // Content Panel
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(248, 249, 250));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        contentPanel.add(createAvailableRidesPanel(), "available");
        contentPanel.add(createRideHistoryPanel(), "history");
        contentPanel.add(createEarningsPanel(), "earnings");
        contentPanel.add(createProfilePanel(), "profile");
        contentPanel.add(createSOSPanel(), "sos");
        
        add(contentPanel, BorderLayout.CENTER);
        
        cardLayout.show(contentPanel, "available");
        highlightButton(0);
    }
    
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(1300, 60));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 240)));
        
        String userName = SessionManager.getInstance().getUserName();
        welcomeLabel = new JLabel("Welcome back, Driver " + userName + "! 👋");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(51, 51, 51));
        welcomeLabel.setBorder(new EmptyBorder(0, 25, 0, 0));
        topBar.add(welcomeLabel, BorderLayout.WEST);
        
        // Availability Status
        availabilityButton = new JButton("🟢 Available");
        availabilityButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        availabilityButton.setBackground(new Color(40, 167, 69));
        availabilityButton.setForeground(Color.WHITE);
        availabilityButton.setBorderPainted(false);
        availabilityButton.setFocusPainted(false);
        availabilityButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        availabilityButton.setPreferredSize(new Dimension(120, 35));
        availabilityButton.addActionListener(e -> toggleAvailability());
        
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setBackground(Color.WHITE);
        statusPanel.add(availabilityButton);
        
        // Window Controls
        JButton minimizeBtn = new JButton("━");
        JButton closeBtn = new JButton("✕");
        
        styleTitleButton(minimizeBtn);
        styleTitleButton(closeBtn);
        
        minimizeBtn.addActionListener(e -> setState(JFrame.ICONIFIED));
        closeBtn.addActionListener(e -> System.exit(0));
        
        JPanel titleBarBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        titleBarBtns.setBackground(Color.WHITE);
        titleBarBtns.add(statusPanel);
        titleBarBtns.add(minimizeBtn);
        titleBarBtns.add(closeBtn);
        topBar.add(titleBarBtns, BorderLayout.EAST);
        
        return topBar;
    }
    
    private void styleTitleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(100, 100, 100));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(35, 28));
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(255, 105, 180));
        sidebar.setPreferredSize(new Dimension(280, 750));
        sidebar.setLayout(new BorderLayout());
        
        // Logo Section
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(new Color(255, 105, 180));
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBorder(new EmptyBorder(25, 0, 30, 0));
        
        JPanel logoCircle = new JPanel();
        logoCircle.setBackground(new Color(255, 245, 245));
        logoCircle.setPreferredSize(new Dimension(80, 80));
        logoCircle.setMaximumSize(new Dimension(80, 80));
        logoCircle.setLayout(new GridBagLayout());
        
        JLabel logoIcon = new JLabel("🚕");
        logoIcon.setFont(new Font("Segoe UI", Font.PLAIN, 45));
        logoIcon.setForeground(new Color(255, 105, 180));
        logoCircle.add(logoIcon);
        
        logoCircle.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoPanel.add(logoCircle);
        logoPanel.add(Box.createVerticalStrut(12));
        
        JLabel logoText = new JLabel("Female Cab");
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoText.setForeground(Color.WHITE);
        logoText.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoPanel.add(logoText);
        
        JLabel logoSub = new JLabel("Driver Partner");
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        logoSub.setForeground(new Color(255, 220, 230));
        logoSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoPanel.add(logoSub);
        
        sidebar.add(logoPanel, BorderLayout.NORTH);
        
        // Menu Items
        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(new Color(255, 105, 180));
        menuPanel.setLayout(new GridLayout(5, 1, 0, 8));
        menuPanel.setBorder(new EmptyBorder(20, 15, 20, 15));
        
        String[] menuTexts = {"📚 Available Rides", "🚗 My Rides", "💰 Earnings", "👤 Profile", "🚨 SOS"};
        menuButtons = new JButton[5];
        
        for (int i = 0; i < menuTexts.length; i++) {
            JButton btn = new JButton(menuTexts[i]);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(255, 105, 180));
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(new EmptyBorder(14, 20, 14, 20));
            final int index = i;
            btn.addActionListener(e -> {
                switchPanel(getPanelName(index));
                highlightButton(index);
            });
            menuButtons[i] = btn;
            menuPanel.add(btn);
        }
        
        sidebar.add(menuPanel, BorderLayout.CENTER);
        
        // Logout Button
        JPanel logoutPanel = new JPanel();
        logoutPanel.setBackground(new Color(255, 105, 180));
        logoutPanel.setBorder(new EmptyBorder(10, 15, 25, 15));
        
        JButton logoutBtn = new JButton("🚪 Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutBtn.setBackground(new Color(200, 70, 140));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setBorder(new EmptyBorder(12, 20, 12, 20));
        logoutBtn.addActionListener(e -> {
            SessionManager.getInstance().clearSession();
            new LoginFrame().setVisible(true);
            dispose();
        });
        logoutPanel.add(logoutBtn);
        sidebar.add(logoutPanel, BorderLayout.SOUTH);
        
        return sidebar;
    }
    
    private String getPanelName(int index) {
        switch(index) {
            case 0: return "available";
            case 1: return "history";
            case 2: return "earnings";
            case 3: return "profile";
            case 4: return "sos";
            default: return "available";
        }
    }
    
    private void highlightButton(int index) {
        for (int i = 0; i < menuButtons.length; i++) {
            if (i == index) {
                menuButtons[i].setBackground(new Color(200, 70, 140));
                menuButtons[i].setFont(new Font("Segoe UI", Font.BOLD, 14));
            } else {
                menuButtons[i].setBackground(new Color(255, 105, 180));
                menuButtons[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            }
        }
    }
    
    private void switchPanel(String panelName) {
        cardLayout.show(contentPanel, panelName);
        currentPanel = panelName;
    }
    
    private void toggleAvailability() {
        isAvailable = !isAvailable;
        int driverId = SessionManager.getInstance().getDriverId();
        if (isAvailable) {
            availabilityButton.setText("🟢 Available");
            availabilityButton.setBackground(new Color(40, 167, 69));
            driverDAO.updateDriverAvailability(driverId, true);
            JOptionPane.showMessageDialog(this, "You are now available for rides");
        } else {
            availabilityButton.setText("🔴 Unavailable");
            availabilityButton.setBackground(new Color(220, 53, 69));
            driverDAO.updateDriverAvailability(driverId, false);
            JOptionPane.showMessageDialog(this, "You are now unavailable for rides");
        }
    }
    
    private JPanel createAvailableRidesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        JLabel title = new JLabel("Available Rides");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(255, 105, 180));
        
        String[] columns = {"Ride ID", "Passenger", "Phone", "Pickup", "Drop", "Fare", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        JTable table = new JTable(model);
        styleTable(table);
        
        refreshAvailableRides(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 240)));
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        styleButton(refreshBtn, new Color(100, 150, 200));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(248, 249, 250));
        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(refreshBtn, BorderLayout.EAST);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        refreshBtn.addActionListener(e -> refreshAvailableRides(model));
        table.getColumn("Action").setCellRenderer(new AcceptButtonRenderer());
        table.getColumn("Action").setCellEditor(new AcceptButtonEditor(new JCheckBox(), model, table, this));
        
        return panel;
    }
    
    private void refreshAvailableRides(DefaultTableModel model) {
        model.setRowCount(0);
        List<Ride> availableRides = rideDAO.getAvailableRides();
        for (Ride ride : availableRides) {
            model.addRow(new Object[]{
                ride.getRideId(),
                ride.getPassengerName(),
                ride.getPassengerPhone(),
                ride.getPickupLocation(),
                ride.getDropLocation(),
                "₹" + String.format("%.2f", ride.getFare()),
                "Accept"
            });
        }
    }
    
    private void acceptRide(int rideId) {
        int driverId = SessionManager.getInstance().getDriverId();
        Ride ride = rideDAO.getRideById(rideId);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Accept ride?\n\n👤 Passenger: " + ride.getPassengerName() + 
            "\n📞 Phone: " + ride.getPassengerPhone() +
            "\n📍 Pickup: " + ride.getPickupLocation() +
            "\n🏁 Drop: " + ride.getDropLocation() +
            "\n💰 Fare: ₹" + String.format("%.2f", ride.getFare()),
            "Accept Ride", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (rideDAO.acceptRide(rideId, driverId)) {
                JOptionPane.showMessageDialog(this, "✅ Ride accepted!");
                refreshAvailableRides((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) contentPanel.getComponent(0)).getComponent(1)).getViewport().getView()).getModel());
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed to accept ride!");
            }
        }
    }
    
    private JPanel createRideHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Active Rides Tab
        JPanel activePanel = new JPanel(new BorderLayout());
        activePanel.setBackground(Color.WHITE);
        
        String[] activeColumns = {"Ride ID", "Passenger", "Phone", "Pickup", "Drop", "Fare", "Status", "Action"};
        DefaultTableModel activeModel = new DefaultTableModel(activeColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };
        JTable activeTable = new JTable(activeModel);
        styleTable(activeTable);
        
        refreshActiveRides(activeModel);
        
        JScrollPane activeScroll = new JScrollPane(activeTable);
        activePanel.add(activeScroll, BorderLayout.CENTER);
        
        JButton activeRefreshBtn = new JButton("🔄 Refresh");
        styleButton(activeRefreshBtn, new Color(100, 150, 200));
        activeRefreshBtn.addActionListener(e -> refreshActiveRides(activeModel));
        activePanel.add(activeRefreshBtn, BorderLayout.SOUTH);
        
        activeTable.getColumn("Action").setCellRenderer(new RideActionButtonRenderer());
        activeTable.getColumn("Action").setCellEditor(new RideActionButtonEditor(new JCheckBox(), activeModel, activeTable, this));
        
        // Completed Rides Tab
        JPanel completedPanel = new JPanel(new BorderLayout());
        completedPanel.setBackground(Color.WHITE);
        
        String[] completedColumns = {"Ride ID", "Pickup", "Drop", "Fare", "Status", "Booking Time", "Completed On"};
        DefaultTableModel completedModel = new DefaultTableModel(completedColumns, 0);
        JTable completedTable = new JTable(completedModel);
        styleTable(completedTable);
        
        refreshCompletedRides(completedModel);
        
        JScrollPane completedScroll = new JScrollPane(completedTable);
        completedPanel.add(completedScroll, BorderLayout.CENTER);
        
        JButton completedRefreshBtn = new JButton("🔄 Refresh");
        styleButton(completedRefreshBtn, new Color(100, 150, 200));
        completedRefreshBtn.addActionListener(e -> refreshCompletedRides(completedModel));
        completedPanel.add(completedRefreshBtn, BorderLayout.SOUTH);
        
        tabbedPane.addTab("🟢 Active Rides", activePanel);
        tabbedPane.addTab("📋 Ride History", completedPanel);
        
        panel.add(tabbedPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void refreshActiveRides(DefaultTableModel model) {
        model.setRowCount(0);
        int driverId = SessionManager.getInstance().getDriverId();
        List<Ride> rides = rideDAO.getActiveRidesByDriver(driverId);
        
        for (Ride ride : rides) {
            String action = ride.getRideStatus().equals("accepted") ? "Start Ride" : "Complete Ride";
            model.addRow(new Object[]{
                ride.getRideId(),
                ride.getPassengerName(),
                ride.getPassengerPhone(),
                ride.getPickupLocation(),
                ride.getDropLocation(),
                "₹" + String.format("%.2f", ride.getFare()),
                ride.getRideStatus().toUpperCase(),
                action
            });
        }
    }
    
    private void refreshCompletedRides(DefaultTableModel model) {
        model.setRowCount(0);
        int driverId = SessionManager.getInstance().getDriverId();
        List<Ride> rides = rideDAO.getRidesByDriver(driverId);
        
        for (Ride ride : rides) {
            if (ride.getRideStatus().equals("completed") || ride.getRideStatus().equals("cancelled")) {
                model.addRow(new Object[]{
                    ride.getRideId(),
                    ride.getPickupLocation(),
                    ride.getDropLocation(),
                    "₹" + String.format("%.2f", ride.getFare()),
                    ride.getRideStatus().toUpperCase(),
                    ride.getBookingTime() != null ? ride.getBookingTime().toString() : "N/A",
                    ride.getRideEndTime() != null ? ride.getRideEndTime().toString() : "N/A"
                });
            }
        }
    }
    
    private void startRide(int rideId) {
        int confirm = JOptionPane.showConfirmDialog(this, "Start the ride now?", "Start Ride", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (rideDAO.startRide(rideId)) {
                JOptionPane.showMessageDialog(this, "✅ Ride started!");
                refreshActiveRides((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) ((JTabbedPane) ((JPanel) contentPanel.getComponent(1)).getComponent(0)).getComponentAt(0)).getComponent(1)).getViewport().getView()).getModel());
            }
        }
    }
    
    private void completeRide(int rideId) {
        int confirm = JOptionPane.showConfirmDialog(this, "Complete the ride?", "Complete Ride", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (rideDAO.completeRide(rideId)) {
                JOptionPane.showMessageDialog(this, "✅ Ride completed!");
                refreshActiveRides((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) ((JTabbedPane) ((JPanel) contentPanel.getComponent(1)).getComponent(0)).getComponentAt(0)).getComponent(1)).getViewport().getView()).getModel());
                refreshCompletedRides((DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) ((JTabbedPane) ((JPanel) contentPanel.getComponent(1)).getComponent(0)).getComponentAt(1)).getComponent(1)).getViewport().getView()).getModel());
            }
        }
    }
    
    private JPanel createEarningsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        int driverId = SessionManager.getInstance().getDriverId();
        double total = rideDAO.getTotalFareByDriver(driverId);
        double today = rideDAO.getTodayEarnings(driverId);
        double week = rideDAO.getWeekEarnings(driverId);
        double month = rideDAO.getMonthEarnings(driverId);
        
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 240), 1),
            new EmptyBorder(35, 45, 35, 45)
        ));
        card.setLayout(new GridBagLayout());
        
        JLabel title = new JLabel("💰 Earnings Summary");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(255, 105, 180));
        
        JPanel totalCard = createEarningCard("Total Earnings", total, new Color(255, 105, 180));
        JPanel todayCard = createEarningCard("Today's Earnings", today, new Color(40, 167, 69));
        JPanel weekCard = createEarningCard("This Week", week, new Color(0, 123, 255));
        JPanel monthCard = createEarningCard("This Month", month, new Color(255, 193, 7));
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        styleButton(refreshBtn, new Color(100, 150, 200));
        refreshBtn.addActionListener(e -> {
            double newTotal = rideDAO.getTotalFareByDriver(driverId);
            double newToday = rideDAO.getTodayEarnings(driverId);
            double newWeek = rideDAO.getWeekEarnings(driverId);
            double newMonth = rideDAO.getMonthEarnings(driverId);
            
            ((JLabel) totalCard.getComponent(1)).setText("₹" + String.format("%.2f", newTotal));
            ((JLabel) todayCard.getComponent(1)).setText("₹" + String.format("%.2f", newToday));
            ((JLabel) weekCard.getComponent(1)).setText("₹" + String.format("%.2f", newWeek));
            ((JLabel) monthCard.getComponent(1)).setText("₹" + String.format("%.2f", newMonth));
        });
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(title, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0; card.add(totalCard, gbc);
        gbc.gridx = 1; card.add(todayCard, gbc);
        gbc.gridy = 2; gbc.gridx = 0; card.add(weekCard, gbc);
        gbc.gridx = 1; card.add(monthCard, gbc);
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        card.add(refreshBtn, gbc);
        
        panel.add(card);
        return panel;
    }
    
    private JPanel createEarningCard(String title, double amount, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            new EmptyBorder(20, 25, 20, 25)
        ));
        card.setPreferredSize(new Dimension(280, 100));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(color);
        
        JLabel amountLabel = new JLabel("₹" + String.format("%.2f", amount));
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        amountLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.WEST);
        card.add(amountLabel, BorderLayout.EAST);
        
        return card;
    }
    
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        int driverId = SessionManager.getInstance().getDriverId();
        Driver driver = driverDAO.getDriverById(driverId);
        int completedRides = driverDAO.getCompletedRidesCount(driverId);
        
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 240), 1),
            new EmptyBorder(35, 45, 35, 45)
        ));
        card.setLayout(new GridBagLayout());
        
        JLabel title = new JLabel("👤 My Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(255, 105, 180));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(title, gbc);
        
        gbc.gridwidth = 1;
        int row = 1;
        addProfileRow(card, "📛 Full Name:", driver.getFullName(), gbc, row++);
        addProfileRow(card, "📧 Email:", driver.getEmail(), gbc, row++);
        addProfileRow(card, "📞 Phone:", driver.getPhone(), gbc, row++);
        addProfileRow(card, "📍 Address:", driver.getAddress(), gbc, row++);
        addProfileRow(card, "📄 License:", driver.getLicenseNumber(), gbc, row++);
        addProfileRow(card, "🪪 Aadhar:", driver.getAadharNumber(), gbc, row++);
        addProfileRow(card, "🚗 Vehicle:", driver.getVehicleModel() + " (" + driver.getVehicleNumber() + ")", gbc, row++);
        addProfileRow(card, "🎨 Color:", driver.getVehicleColor(), gbc, row++);
        addProfileRow(card, "🏆 Total Rides:", String.valueOf(completedRides), gbc, row++);
        addProfileRow(card, "⭐ Rating:", String.valueOf(driver.getRating()), gbc, row++);
        addProfileRow(card, "🔒 Status:", driver.isVerified() ? "✓ Verified" : "⏳ Pending", gbc, row++);
        
        JButton closeBtn = new JButton("Close");
        styleButton(closeBtn, new Color(255, 105, 180));
        closeBtn.addActionListener(e -> {});
        
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 2;
        card.add(closeBtn, gbc);
        
        panel.add(card);
        return panel;
    }
    
    private void addProfileRow(JPanel panel, String label, String value, GridBagConstraints gbc, int row) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(labelLabel, gbc);
        
        gbc.gridx = 1;
        JLabel valueLabel = new JLabel(value != null ? value : "N/A");
        valueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        valueLabel.setForeground(new Color(80, 80, 80));
        panel.add(valueLabel, gbc);
    }
    
    private JPanel createSOSPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 53, 69), 2),
            new EmptyBorder(50, 60, 50, 60)
        ));
        card.setLayout(new GridBagLayout());
        
        JLabel sosIcon = new JLabel("🚨");
        sosIcon.setFont(new Font("Segoe UI", Font.PLAIN, 80));
        
        JLabel title = new JLabel("EMERGENCY SOS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(new Color(220, 53, 69));
        
        JLabel message = new JLabel("Click below to call emergency services (108)");
        message.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JButton callBtn = new JButton("📞 CALL 108");
        callBtn.setFont(new Font("Segoe UI", Font.BOLD, 22));
        callBtn.setBackground(new Color(220, 53, 69));
        callBtn.setForeground(Color.WHITE);
        callBtn.setBorderPainted(false);
        callBtn.setFocusPainted(false);
        callBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        callBtn.setPreferredSize(new Dimension(280, 60));
        callBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(panel, "Call emergency number 108?", "SOS", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    Runtime.getRuntime().exec("cmd /c start tel:108");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, "Please call 108 immediately!");
                }
            }
        });
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        
        gbc.gridx = 0; gbc.gridy = 0;
        card.add(sosIcon, gbc);
        gbc.gridy = 1;
        card.add(title, gbc);
        gbc.gridy = 2;
        card.add(message, gbc);
        gbc.gridy = 3;
        card.add(callBtn, gbc);
        
        panel.add(card);
        return panel;
    }
    
    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(255, 105, 180));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(100, 40));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 5));
        table.setSelectionBackground(new Color(255, 220, 230));
    }
    
    private void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 38));
    }
    
    // Button Renderers (keep existing ones)
    class AcceptButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public AcceptButtonRenderer() { setOpaque(true); }
        
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText("Accept");
            setBackground(new Color(40, 167, 69));
            setForeground(Color.WHITE);
            return this;
        }
    }
    
    class AcceptButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private JTable table;
        private DefaultTableModel model;
        private DriverDashboard dashboard;
        
        public AcceptButtonEditor(JCheckBox checkBox, DefaultTableModel model, JTable table, DriverDashboard dashboard) {
            super(checkBox);
            this.model = model;
            this.table = table;
            this.dashboard = dashboard;
            button = new JButton("Accept");
            button.setBackground(new Color(40, 167, 69));
            button.setForeground(Color.WHITE);
            button.addActionListener(e -> {
                fireEditingStopped();
                int row = table.getSelectedRow();
                int rideId = (int) model.getValueAt(row, 0);
                dashboard.acceptRide(rideId);
            });
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            return button;
        }
        
        @Override
        public Object getCellEditorValue() { return "Accept"; }
        @Override
        public boolean stopCellEditing() { return super.stopCellEditing(); }
    }
    
    class RideActionButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public RideActionButtonRenderer() { setOpaque(true); }
        
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value != null ? value.toString() : "");
            if (value != null && value.toString().equals("Start Ride")) {
                setBackground(new Color(40, 167, 69));
            } else {
                setBackground(new Color(0, 123, 255));
            }
            setForeground(Color.WHITE);
            return this;
        }
    }
    
    class RideActionButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private JTable table;
        private DefaultTableModel model;
        private DriverDashboard dashboard;
        
        public RideActionButtonEditor(JCheckBox checkBox, DefaultTableModel model, JTable table, DriverDashboard dashboard) {
            super(checkBox);
            this.model = model;
            this.table = table;
            this.dashboard = dashboard;
            button = new JButton();
            button.addActionListener(e -> {
                fireEditingStopped();
                int row = table.getSelectedRow();
                int rideId = (int) model.getValueAt(row, 0);
                String action = (String) model.getValueAt(row, 7);
                if (action.equals("Start Ride")) {
                    dashboard.startRide(rideId);
                } else {
                    dashboard.completeRide(rideId);
                }
            });
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            button.setText(value != null ? value.toString() : "");
            if (button.getText().equals("Start Ride")) {
                button.setBackground(new Color(40, 167, 69));
            } else {
                button.setBackground(new Color(0, 123, 255));
            }
            button.setForeground(Color.WHITE);
            return button;
        }
        
        @Override
        public Object getCellEditorValue() { return button.getText(); }
        @Override
        public boolean stopCellEditing() { return super.stopCellEditing(); }
    }
}