package com.femalecab.gui;

import com.femalecab.dao.RideDAO;
import com.femalecab.dao.UserDAO;
import com.femalecab.models.Ride;
import com.femalecab.models.User;
import com.femalecab.utils.SessionManager;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PassengerDashboard extends JFrame {
    private JLabel welcomeLabel;
    private RideDAO rideDAO;
    private UserDAO userDAO;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JPanel sidebar;
    private JButton[] menuButtons;
    private String currentPanel = "book";
    
    public PassengerDashboard() {
        rideDAO = new RideDAO();
        userDAO = new UserDAO();
        
        setTitle("Female Cab Service - Passenger Dashboard");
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
        
        contentPanel.add(createBookCabPanel(), "book");
        contentPanel.add(createMyRidesPanel(), "rides");
        contentPanel.add(createProfilePanel(), "profile");
        contentPanel.add(createFeedbackPanel(), "feedback");
        contentPanel.add(createSOSPanel(), "sos");
        
        add(contentPanel, BorderLayout.CENTER);
        
        cardLayout.show(contentPanel, "book");
        highlightButton(0);
    }
    
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(1300, 60));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 240)));
        
        String userName = SessionManager.getInstance().getUserName();
        welcomeLabel = new JLabel("Welcome back, " + userName + "! 👋");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(51, 51, 51));
        welcomeLabel.setBorder(new EmptyBorder(0, 25, 0, 0));
        topBar.add(welcomeLabel, BorderLayout.WEST);
        
        JPanel titleBarBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        titleBarBtns.setBackground(Color.WHITE);
        
        JButton minimizeBtn = new JButton("━");
        JButton closeBtn = new JButton("✕");
        
        styleTitleButton(minimizeBtn);
        styleTitleButton(closeBtn);
        
        minimizeBtn.addActionListener(e -> setState(JFrame.ICONIFIED));
        closeBtn.addActionListener(e -> System.exit(0));
        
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
        logoCircle.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        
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
        
        JLabel logoSub = new JLabel("Safe Travel for Women");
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
        
        String[] menuTexts = {"📚 Book a Cab", "🚗 My Rides", "👤 My Profile", "⭐ Give Feedback", "🚨 SOS Emergency"};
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
            case 0: return "book";
            case 1: return "rides";
            case 2: return "profile";
            case 3: return "feedback";
            case 4: return "sos";
            default: return "book";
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
    
    private JPanel createBookCabPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 249, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 240), 1),
            new EmptyBorder(35, 45, 35, 45)
        ));
        card.setLayout(new GridBagLayout());
        
        JLabel title = new JLabel("Book Your Safe Ride");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(255, 105, 180));
        
        JTextField pickupField = new JTextField(20);
        JTextField dropField = new JTextField(20);
        JTextField distanceField = new JTextField(10);
        JLabel fareLabel = new JLabel("₹0.00");
        fareLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        fareLabel.setForeground(new Color(255, 105, 180));
        
        styleTextField(pickupField);
        styleTextField(dropField);
        styleTextField(distanceField);
        
        JButton calcBtn = new JButton("Calculate Fare");
        styleButton(calcBtn, new Color(100, 150, 200));
        
        JButton bookBtn = new JButton("Confirm Booking");
        styleButton(bookBtn, new Color(255, 105, 180));
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(12, 12, 12, 12);
        int row = 0;
        
        fgbc.gridx = 0; fgbc.gridy = row; fgbc.gridwidth = 2;
        card.add(title, fgbc);
        row++;
        
        fgbc.gridwidth = 1;
        addFormField(card, "📍 Pickup Location:", pickupField, fgbc, row++);
        addFormField(card, "🏁 Drop Location:", dropField, fgbc, row++);
        addFormField(card, "📏 Distance (km):", distanceField, fgbc, row++);
        
        fgbc.gridx = 1; fgbc.gridy = row;
        card.add(calcBtn, fgbc);
        row++;
        
        fgbc.gridx = 0; fgbc.gridy = row;
        card.add(new JLabel("💰 Estimated Fare:"), fgbc);
        fgbc.gridx = 1; card.add(fareLabel, fgbc);
        row++;
        
        fgbc.gridx = 0; fgbc.gridy = row; fgbc.gridwidth = 2;
        card.add(bookBtn, fgbc);
        
        calcBtn.addActionListener(e -> {
            try {
                double distance = Double.parseDouble(distanceField.getText());
                double fare = distance * 15;
                fareLabel.setText("₹" + String.format("%.2f", fare));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please enter valid distance", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        bookBtn.addActionListener(e -> {
            String pickup = pickupField.getText();
            String drop = dropField.getText();
            String fareText = fareLabel.getText().replace("₹", "");
            
            if (pickup.isEmpty() || drop.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Please enter pickup and drop locations", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                double fare = Double.parseDouble(fareText);
                int passengerId = SessionManager.getInstance().getUserId();
                Ride ride = new Ride(passengerId, pickup, drop, fare);
                int rideId = rideDAO.createRide(ride);
                
                if (rideId > 0) {
                    JOptionPane.showMessageDialog(panel, "✅ Ride booked successfully!\nRide ID: " + rideId);
                    pickupField.setText("");
                    dropField.setText("");
                    distanceField.setText("");
                    fareLabel.setText("₹0.00");
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to book ride!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please calculate fare first!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(card, gbc);
        return panel;
    }
    
    private void addFormField(JPanel panel, String label, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }
    
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(250, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
    }
    
    private void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(250, 42));
    }
    
    private JPanel createMyRidesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        String[] columns = {"Ride ID", "Pickup", "Drop", "Fare", "Status", "Booking Time", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(255, 105, 180));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(100, 40));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 5));
        
        refreshRidesTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(new Color(248, 249, 250));
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        styleButton(refreshBtn, new Color(100, 150, 200));
        refreshBtn.setPreferredSize(new Dimension(120, 35));
        refreshBtn.addActionListener(e -> refreshRidesTable(model));
        topBar.add(refreshBtn);
        panel.add(topBar, BorderLayout.NORTH);
        
        // Add button renderer and editor
        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), model, table, this));
        
        return panel;
    }
    
    private void refreshRidesTable(DefaultTableModel model) {
        model.setRowCount(0);
        int passengerId = SessionManager.getInstance().getUserId();
        List<Ride> rides = rideDAO.getRidesByPassenger(passengerId);
        
        for (Ride ride : rides) {
            String status;
            switch(ride.getRideStatus()) {
                case "pending": status = "⏳ Pending"; break;
                case "accepted": status = "✓ Accepted"; break;
                case "started": status = "🚗 In Progress"; break;
                case "completed": status = "✅ Completed"; break;
                case "cancelled": status = "❌ Cancelled"; break;
                default: status = ride.getRideStatus();
            }
            String action = ride.getRideStatus().equals("pending") ? "Cancel" : 
                           (ride.getRideStatus().equals("completed") || ride.getRideStatus().equals("cancelled")) ? "View" : "Track";
            model.addRow(new Object[]{
                ride.getRideId(),
                ride.getPickupLocation(),
                ride.getDropLocation(),
                "₹" + String.format("%.2f", ride.getFare()),
                status,
                ride.getBookingTime() != null ? ride.getBookingTime().toString() : "N/A",
                action
            });
        }
    }
    
    private void cancelRide(int rideId, DefaultTableModel model) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this ride?", "Cancel Ride", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = rideDAO.cancelRide(rideId, "Cancelled by passenger", "passenger");
            if (success) {
                JOptionPane.showMessageDialog(this, "Ride cancelled successfully!");
                refreshRidesTable(model);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to cancel ride!");
            }
        }
    }
    
    private void trackRide(int rideId) {
        Ride ride = rideDAO.getRideById(rideId);
        if (ride == null) {
            JOptionPane.showMessageDialog(this, "Ride not found!");
            return;
        }
        
        JDialog trackDialog = new JDialog(this, "Track Ride", true);
        trackDialog.setSize(450, 350);
        trackDialog.setLocationRelativeTo(this);
        trackDialog.setLayout(new BorderLayout());
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        panel.add(new JLabel("Ride ID:"));
        panel.add(new JLabel(String.valueOf(ride.getRideId())));
        panel.add(new JLabel("Pickup:"));
        panel.add(new JLabel(ride.getPickupLocation()));
        panel.add(new JLabel("Drop:"));
        panel.add(new JLabel(ride.getDropLocation()));
        panel.add(new JLabel("Fare:"));
        panel.add(new JLabel("₹" + String.format("%.2f", ride.getFare())));
        panel.add(new JLabel("Status:"));
        panel.add(new JLabel(ride.getRideStatus().toUpperCase()));
        
        JButton closeBtn = new JButton("Close");
        styleButton(closeBtn, new Color(255, 105, 180));
        closeBtn.addActionListener(e -> trackDialog.dispose());
        
        trackDialog.add(panel, BorderLayout.CENTER);
        trackDialog.add(closeBtn, BorderLayout.SOUTH);
        trackDialog.setVisible(true);
    }
    
    private void viewRideDetails(int rideId) {
        Ride ride = rideDAO.getRideById(rideId);
        if (ride == null) {
            JOptionPane.showMessageDialog(this, "Ride not found!");
            return;
        }
        
        JDialog detailDialog = new JDialog(this, "Ride Details", true);
        detailDialog.setSize(500, 450);
        detailDialog.setLocationRelativeTo(this);
        detailDialog.setLayout(new BorderLayout());
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        panel.add(new JLabel("Ride ID:"));
        panel.add(new JLabel(String.valueOf(ride.getRideId())));
        panel.add(new JLabel("Pickup:"));
        panel.add(new JLabel(ride.getPickupLocation()));
        panel.add(new JLabel("Drop:"));
        panel.add(new JLabel(ride.getDropLocation()));
        panel.add(new JLabel("Fare:"));
        panel.add(new JLabel("₹" + String.format("%.2f", ride.getFare())));
        panel.add(new JLabel("Status:"));
        panel.add(new JLabel(ride.getRideStatus().toUpperCase()));
        panel.add(new JLabel("Booking Time:"));
        panel.add(new JLabel(ride.getBookingTime() != null ? ride.getBookingTime().toString() : "N/A"));
        
        if (ride.getRideStartTime() != null) {
            panel.add(new JLabel("Start Time:"));
            panel.add(new JLabel(ride.getRideStartTime().toString()));
        }
        if (ride.getRideEndTime() != null) {
            panel.add(new JLabel("End Time:"));
            panel.add(new JLabel(ride.getRideEndTime().toString()));
        }
        
        JButton closeBtn = new JButton("Close");
        styleButton(closeBtn, new Color(255, 105, 180));
        closeBtn.addActionListener(e -> detailDialog.dispose());
        
        detailDialog.add(panel, BorderLayout.CENTER);
        detailDialog.add(closeBtn, BorderLayout.SOUTH);
        detailDialog.setVisible(true);
    }
    
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        int userId = SessionManager.getInstance().getUserId();
        User user = userDAO.getUserById(userId);
        
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 240), 1),
            new EmptyBorder(35, 45, 35, 45)
        ));
        card.setLayout(new GridBagLayout());
        
        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(255, 105, 180));
        
        JLabel nameLabel = new JLabel("👤 " + (user != null ? user.getFullName() : SessionManager.getInstance().getUserName()));
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JLabel emailLabel = new JLabel("📧 " + (user != null ? user.getEmail() : SessionManager.getInstance().getEmail()));
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        int row = 0;
        
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        card.add(title, gbc);
        row++;
        
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row;
        card.add(nameLabel, gbc);
        row++;
        
        gbc.gridx = 0; gbc.gridy = row;
        card.add(emailLabel, gbc);
        
        panel.add(card);
        return panel;
    }
    
private JPanel createFeedbackPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(new Color(248, 249, 250));
    
    JPanel card = new JPanel();
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(230, 230, 240), 1),
        new EmptyBorder(35, 45, 35, 45)
    ));
    card.setLayout(new GridBagLayout());
    
    JLabel title = new JLabel("Share Your Feedback");
    title.setFont(new Font("Segoe UI", Font.BOLD, 26));
    title.setForeground(new Color(255, 105, 180));
    
    JLabel ratingLabel = new JLabel("Rate your experience (1-5):");
    ratingLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
    
    // Number Rating Panel with Buttons 1-5
    JPanel ratingPanel = new JPanel();
    ratingPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
    ratingPanel.setBackground(Color.WHITE);
    
    JButton[] ratingButtons = new JButton[5];
    int[] selectedRating = {0};
    
    for (int i = 0; i < 5; i++) {
        final int ratingValue = i + 1;
        ratingButtons[i] = new JButton(String.valueOf(ratingValue));
        ratingButtons[i].setFont(new Font("Segoe UI", Font.BOLD, 16));
        ratingButtons[i].setBackground(new Color(240, 240, 240));
        ratingButtons[i].setForeground(new Color(80, 80, 80));
        ratingButtons[i].setPreferredSize(new Dimension(50, 40));
        ratingButtons[i].setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        ratingButtons[i].setFocusPainted(false);
        ratingButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        ratingButtons[i].addActionListener(e -> {
            selectedRating[0] = ratingValue;
            // Reset all buttons
            for (int j = 0; j < 5; j++) {
                ratingButtons[j].setBackground(new Color(240, 240, 240));
                ratingButtons[j].setForeground(new Color(80, 80, 80));
            }
            // Highlight selected button
            ratingButtons[ratingValue - 1].setBackground(new Color(255, 105, 180));
            ratingButtons[ratingValue - 1].setForeground(Color.WHITE);
        });
        
        ratingPanel.add(ratingButtons[i]);
    }
    
    JLabel ratingText = new JLabel("(1 = Poor, 5 = Excellent)");
    ratingText.setFont(new Font("Segoe UI", Font.ITALIC, 11));
    ratingText.setForeground(Color.GRAY);
    
    JTextArea commentArea = new JTextArea(5, 35);
    commentArea.setLineWrap(true);
    commentArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    commentArea.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
    JScrollPane scrollPane = new JScrollPane(commentArea);
    
    JButton submitBtn = new JButton("Submit Feedback");
    submitBtn.setBackground(new Color(255, 105, 180));
    submitBtn.setForeground(Color.WHITE);
    submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    submitBtn.setBorderPainted(false);
    submitBtn.setFocusPainted(false);
    submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    submitBtn.setPreferredSize(new Dimension(200, 42));
    
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(15, 15, 15, 15);
    int row = 0;
    
    gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
    card.add(title, gbc);
    row++;
    
    gbc.gridwidth = 1;
    gbc.gridx = 0; gbc.gridy = row;
    card.add(ratingLabel, gbc);
    gbc.gridx = 1; card.add(ratingPanel, gbc);
    row++;
    
    gbc.gridx = 1; gbc.gridy = row;
    card.add(ratingText, gbc);
    row++;
    
    gbc.gridx = 0; gbc.gridy = row;
    card.add(new JLabel("Your Feedback:"), gbc);
    gbc.gridx = 1; card.add(scrollPane, gbc);
    row++;
    
    gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
    card.add(submitBtn, gbc);
    
    submitBtn.addActionListener(e -> {
        String comment = commentArea.getText().trim();
        int rating = selectedRating[0];
        
        if (rating == 0) {
            JOptionPane.showMessageDialog(panel, "Please select a rating (1-5)", "Rating Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (comment.isEmpty()) {
            JOptionPane.showMessageDialog(panel, "Please enter your feedback", "Feedback Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Show success message
        JOptionPane.showMessageDialog(panel, 
            "✅ Thank you for your feedback!\n\nYour rating: " + rating + "/5\n\nWe value your opinion!", 
            "Feedback Submitted", JOptionPane.INFORMATION_MESSAGE);
        
        // Reset form
        for (int i = 0; i < 5; i++) {
            ratingButtons[i].setBackground(new Color(240, 240, 240));
            ratingButtons[i].setForeground(new Color(80, 80, 80));
        }
        selectedRating[0] = 0;
        commentArea.setText("");
    });
    
    panel.add(card);
    return panel;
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
        callBtn.setPreferredSize(new Dimension(250, 60));
        callBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(panel, "This will call emergency number 108. Do you want to proceed?", "SOS Emergency", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    Runtime.getRuntime().exec("cmd /c start tel:108");
                    JOptionPane.showMessageDialog(panel, "Dialing emergency services (108)...\nStay calm and explain your situation.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, "Please call 108 immediately!", "Emergency", JOptionPane.WARNING_MESSAGE);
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
    
    // Button Renderer for Table
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            if (value != null && value.toString().equals("Cancel")) {
                setBackground(new Color(220, 53, 69));
            } else if (value != null && value.toString().equals("Track")) {
                setBackground(new Color(40, 167, 69));
            } else {
                setBackground(new Color(0, 123, 255));
            }
            setForeground(Color.WHITE);
            return this;
        }
    }
    
    // Button Editor for Table
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private JTable table;
        private DefaultTableModel model;
        private PassengerDashboard dashboard;
        
        public ButtonEditor(JCheckBox checkBox, DefaultTableModel model, JTable table, PassengerDashboard dashboard) {
            super(checkBox);
            this.model = model;
            this.table = table;
            this.dashboard = dashboard;
            button = new JButton();
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.addActionListener(e -> {
                fireEditingStopped();
                int row = table.getSelectedRow();
                int rideId = (int) model.getValueAt(row, 0);
                String action = (String) model.getValueAt(row, 6);
                
                if (action.equals("Cancel")) {
                    dashboard.cancelRide(rideId, model);
                } else if (action.equals("Track")) {
                    dashboard.trackRide(rideId);
                } else if (action.equals("View")) {
                    dashboard.viewRideDetails(rideId);
                }
            });
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            if (label.equals("Cancel")) {
                button.setBackground(new Color(220, 53, 69));
            } else if (label.equals("Track")) {
                button.setBackground(new Color(40, 167, 69));
            } else {
                button.setBackground(new Color(0, 123, 255));
            }
            button.setForeground(Color.WHITE);
            return button;
        }
        
        @Override
        public Object getCellEditorValue() { return label; }
        @Override
        public boolean stopCellEditing() { return super.stopCellEditing(); }
    }
}