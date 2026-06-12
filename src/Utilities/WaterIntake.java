package Utilities;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WaterIntake extends JFrame {
    // Constants for colors and styling
    private static final Color PRIMARY_COLOR = new Color(64, 164, 223);
    private static final Color BACKGROUND_COLOR = new Color(240, 242, 245);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font CARD_TITLE_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    // UI Components
    private final String userEmail;
    private final Dashboard dashboard;
    private JTextField amountField;
    private JLabel dailyTotalLabel;
    private JLabel goalValueLabel;
    private JLabel remainingValueLabel;
    private JProgressBar progressBar;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JLabel progressValueLabel;
    private JButton setGoalButton;
    
    private static final int GLASS_SIZE = 250; // Standard glass size in ml

    public WaterIntake(String email, Dashboard dashboard) {
        this.userEmail = email;
        this.dashboard = dashboard;
        setupMainFrame();
        createAndShowGUI();
        loadWaterIntakeHistory();
        updateDailyMetrics();
        startAutoRefresh();
    }

    private void setupMainFrame() {
        setTitle("Water Intake Tracker");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20));
    }

    private void createAndShowGUI() {
        add(createHeaderPanel(), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        contentPanel.add(createMetricsPanel(), BorderLayout.NORTH);
        contentPanel.add(createCenterPanel(), BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_BACKGROUND);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(224, 224, 224)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("Water Intake Tracker");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Track your daily hydration");
        subtitleLabel.setFont(REGULAR_FONT);
        subtitleLabel.setForeground(TEXT_SECONDARY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(CARD_BACKGROUND);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        return headerPanel;
    }

    private JPanel createMetricsPanel() {
        JPanel metricsPanel = new JPanel(new GridLayout(1, 5, 20, 0));
        metricsPanel.setBackground(BACKGROUND_COLOR);

        metricsPanel.add(createMetricCard("Daily Goal", "2,000", "ml/day"));
        metricsPanel.add(createMetricCard("Consumed", "0", "ml today"));
        metricsPanel.add(createMetricCard("Remaining", "2,000", "ml left"));
        metricsPanel.add(createProgressCard("Progress", "0%"));

        setGoalButton = createStyledButton("Set Goal");
        setGoalButton.addActionListener(e -> showSetGoalDialog());
        JPanel goalButtonPanel = new JPanel(new BorderLayout());
        goalButtonPanel.setBackground(BACKGROUND_COLOR);
        goalButtonPanel.add(setGoalButton, BorderLayout.CENTER);
        metricsPanel.add(goalButtonPanel);

        return metricsPanel;
    }

    private JPanel createMetricCard(String title, String value, String subtitle) {
        JPanel card = new JPanel(new GridBagLayout());
        styleCard(card);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 15, 0, 15);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(REGULAR_FONT);
        titleLabel.setForeground(TEXT_SECONDARY);
        card.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 15, 5, 15);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(CARD_TITLE_FONT);
        valueLabel.setForeground(TEXT_PRIMARY);
        card.add(valueLabel, gbc);

        if (title.equals("Daily Goal")) {
            goalValueLabel = valueLabel;
        } else if (title.equals("Consumed")) {
            dailyTotalLabel = valueLabel;
        } else if (title.equals("Remaining")) {
            remainingValueLabel = valueLabel;
        }

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 15, 15, 15);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        card.add(subtitleLabel, gbc);

        return card;
    }

    private JPanel createProgressCard(String title, String value) {
        JPanel card = new JPanel(new GridBagLayout());
        styleCard(card);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 15, 0, 15);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(REGULAR_FONT);
        titleLabel.setForeground(TEXT_SECONDARY);
        card.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 15, 10, 15);
        progressValueLabel = new JLabel(value);
        progressValueLabel.setFont(CARD_TITLE_FONT);
        progressValueLabel.setForeground(TEXT_PRIMARY);
        card.add(progressValueLabel, gbc);

        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 15, 15, 15);
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setForeground(PRIMARY_COLOR);
        progressBar.setBackground(new Color(237, 242, 247));
        card.add(progressBar, gbc);

        return card;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BACKGROUND_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 10);
        centerPanel.add(createWaterEntryPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        gbc.insets = new Insets(0, 10, 0, 0);
        centerPanel.add(createHistoryPanel(), gbc);

        return centerPanel;
    }

    private JPanel createWaterEntryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        styleCard(panel);

        JLabel titleLabel = new JLabel("Add Water Intake");
        titleLabel.setFont(CARD_TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);

        amountField = new JTextField(10);
        amountField.setFont(REGULAR_FONT);

        JButton glassButton = createStyledButton("Add Glass (" + GLASS_SIZE + "ml)");
        JButton bottleButton = createStyledButton("Add Bottle (" + (GLASS_SIZE * 2) + "ml)");

        glassButton.addActionListener(e -> {
            amountField.setText(String.valueOf(GLASS_SIZE));
            logWaterIntake();
        });

        bottleButton.addActionListener(e -> {
            amountField.setText(String.valueOf(GLASS_SIZE * 2));
            logWaterIntake();
        });

        JButton addButton = createStyledButton("Log Water Intake");
        addButton.addActionListener(e -> logWaterIntake());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(15, 15, 15, 15);
        panel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(new JLabel("Amount (ml):"), gbc);

        gbc.gridy = 2;
        panel.add(amountField, gbc);

        gbc.gridy = 3;
        panel.add(glassButton, gbc);

        gbc.gridy = 4;
        panel.add(bottleButton, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(20, 15, 15, 15);
        panel.add(addButton, gbc);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        styleCard(panel);

        JLabel titleLabel = new JLabel("Today's Water Intake Log");
        titleLabel.setFont(CARD_TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Time", "Amount (ml)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(tableModel);
        styleTable(historyTable);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void showSetGoalDialog() {
    JDialog dialog = new JDialog(this, "Set Daily Water Goal", true);
    dialog.setLayout(new BorderLayout(10, 10));
    dialog.setSize(300, 150);
    dialog.setLocationRelativeTo(this);

    JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    JLabel label = new JLabel("Daily Water Goal (ml):");
    
    SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1000, 500, 5000, 100);
    JSpinner goalSpinner = new JSpinner(spinnerModel);

    inputPanel.add(label);
    inputPanel.add(goalSpinner);

    JButton saveButton = createStyledButton("Save");
    saveButton.addActionListener(e -> {
        saveWaterGoal((Integer) goalSpinner.getValue());
        dialog.dispose();
    });

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.add(saveButton);

    dialog.add(inputPanel, BorderLayout.CENTER);
    dialog.add(buttonPanel, BorderLayout.SOUTH);
    dialog.setVisible(true);
}


    private void saveWaterGoal(int goal) {
    try (Connection conn = DatabaseConnector.connect()) {
        String updateQuery = "UPDATE user_preferences SET water_goal = ? WHERE user_email = ?";
        PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
        updateStmt.setInt(1, goal);
        updateStmt.setString(2, userEmail);
        int updated = updateStmt.executeUpdate();

        if (updated == 0) {
            String insertQuery = "INSERT INTO user_preferences (user_email, water_goal) VALUES (?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
            insertStmt.setString(1, userEmail);
            insertStmt.setInt(2, goal);
            insertStmt.executeUpdate();
        }

        updateDailyMetrics();
        JOptionPane.showMessageDialog(this,
            "Water intake goal updated successfully!",
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException ex) {
        showErrorDialog("Error saving water goal", ex);
    }
}


    private void updateDailyMetrics() {
    try (Connection conn = DatabaseConnector.connect()) {
        // Get user's goal
        String goalQuery = "SELECT water_goal FROM user_preferences WHERE user_email = ?";
        PreparedStatement goalStmt = conn.prepareStatement(goalQuery);
        goalStmt.setString(1, userEmail);
        ResultSet goalRs = goalStmt.executeQuery();

        Integer tempDailyGoal = null;
        if (goalRs.next()) {
            tempDailyGoal = goalRs.getInt("water_goal");
            if (goalRs.wasNull()) {
                tempDailyGoal = null; // If goal is NULL, set to null
            }
        }
        final Integer dailyGoal = tempDailyGoal; // Make it final

        // Get today's total water intake
        String totalQuery = "SELECT SUM(amount_ml) as total FROM water_intake " +
                            "WHERE email = ? AND DATE(intake_date) = CURRENT_DATE";
        PreparedStatement totalStmt = conn.prepareStatement(totalQuery);
        totalStmt.setString(1, userEmail);
        ResultSet totalRs = totalStmt.executeQuery();

        final int consumedAmount = totalRs.next() ? totalRs.getInt("total") : 0;
        
        // Ensure remaining amount doesn't go below 0
        final int remainingAmount = (dailyGoal != null) ? Math.max(dailyGoal - consumedAmount, 0) : 0;

        // Calculate progress percentage but cap it at 100%
        final int progressPercentage = (dailyGoal != null && dailyGoal > 0) 
            ? Math.min((int) ((double) consumedAmount / dailyGoal * 100), 100)
            : 0;

        // Now, use these final variables in the lambda expression
        SwingUtilities.invokeLater(() -> {
            goalValueLabel.setText(dailyGoal != null ? String.format("%,d", dailyGoal) : "Not Set");
            dailyTotalLabel.setText(String.format("%,d", consumedAmount));
            remainingValueLabel.setText(dailyGoal != null ? String.format("%,d", remainingAmount) : "N/A");
            progressBar.setValue(progressPercentage);
            progressValueLabel.setText(dailyGoal != null ? progressPercentage + "%" : "N/A");
        });

    } catch (SQLException ex) {
        showErrorDialog("Error updating metrics", ex);
    }
}



    private void logWaterIntake() {
    try {
        int amount = Integer.parseInt(amountField.getText());

        if (amount <= 0) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid positive amount.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        saveWaterIntake(amount);
        loadWaterIntakeHistory();
        updateDailyMetrics();
        amountField.setText("");

        if (dashboard != null) {
            SwingUtilities.invokeLater(() -> dashboard.updateWaterIntakeMetrics(userEmail));
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
            "Please enter a valid number for water intake.",
            "Invalid Input",
            JOptionPane.ERROR_MESSAGE);
    }
}


    private void saveWaterIntake(int amount) {
        try (Connection conn = DatabaseConnector.connect()) {
            String sql = "INSERT INTO water_intake (email, amount_ml, intake_date, intake_time) " +
                        "VALUES (?, ?, ?, ?)";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userEmail);
            pstmt.setInt(2, amount);
            pstmt.setDate(3, Date.valueOf(LocalDate.now()));
            pstmt.setTime(4, new Time(System.currentTimeMillis()));
            
            pstmt.executeUpdate();
            
        } catch (SQLException ex) {
            Logger.getLogger(WaterIntake.class.getName())
                  .log(Level.SEVERE, "Error saving water intake record", ex);
            JOptionPane.showMessageDialog(this,
                "Error saving water intake record: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadWaterIntakeHistory() {
        tableModel.setRowCount(0);
        
        try (Connection conn = DatabaseConnector.connect()) {
            String sql = "SELECT intake_date, amount_ml, intake_time " +
                        "FROM water_intake WHERE email = ? " +
                        "ORDER BY intake_date DESC, intake_time DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userEmail);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getTime("intake_time").toString(),
                    rs.getInt("amount_ml")
                };
                tableModel.addRow(row);
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(WaterIntake.class.getName())
                  .log(Level.SEVERE, "Error loading water intake history", ex);
        }
    }

    private void startAutoRefresh() {
        Timer timer = new Timer(30000, e -> {
            loadWaterIntakeHistory();
            updateDailyMetrics();
        });
        timer.start();
    }

    private void styleTable(JTable table) {
        table.setFont(REGULAR_FONT);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(247, 250, 252));
        header.setForeground(TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(224, 224, 224)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void styleCard(JPanel card) {
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(10, 10, 10, 10),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
            )
        ));
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(REGULAR_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_COLOR);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });

        return button;
    }

    private static final java.util.logging.Logger LOGGER =
        java.util.logging.Logger.getLogger(WaterIntake.class.getName());

    private void showErrorDialog(String title, Exception e) {
        LOGGER.log(java.util.logging.Level.WARNING, title, e);
        JOptionPane.showMessageDialog(this,
            "An error occurred: " + e.getMessage(),
            title,
            JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new WaterIntake("test@example.com", null).setVisible(true);
        });
    }
}