package Utilities;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import com.toedter.calendar.JDateChooser;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.Timer;

public class CalorieCounter extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(CalorieCounter.class.getName());

    private static final Color PRIMARY_COLOR = new Color(51, 153, 255);
    private static final Color BACKGROUND_COLOR = new Color(240, 242, 245);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font CARD_TITLE_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    // UI Components
    private final String userEmail;
    private JComboBox<String> foodComboBox;
    private JSpinner portionSpinner;
    private JLabel caloriesLabel;
    private JLabel goalValueLabel;
    private JLabel consumedValueLabel;
    private JLabel remainingValueLabel;
    private JProgressBar progressBar;
    private JTable foodLogTable;
    private JDateChooser dateChooser;
    private JButton setGoalButton;
    private final JFrame parentFrame;
    private JLabel progressValueLabel;

    public CalorieCounter(String userEmail, JFrame parentFrame) {
        this.userEmail = userEmail;
        this.parentFrame = parentFrame;

        setupMainFrame();
        createAndShowGUI();
        loadFoodItems();

        updateDailyGoalBasedOnBMI();

        updateDailyMetrics();
        refreshHistory();
        startAutoRefresh(); // Add this line
    }

    private void setupMainFrame() {
        setTitle("Calorie Counter Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentFrame);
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
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel titleLabel = new JLabel("Calorie Counter Dashboard");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Track your daily nutrition");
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
        JPanel metricsPanel = new JPanel(new GridLayout(1, 5, 20, 0)); // Changed to 5 columns
        metricsPanel.setBackground(BACKGROUND_COLOR);

        metricsPanel.add(createMetricCard("Daily Goal", "2,000", "calories/day"));
        metricsPanel.add(createMetricCard("Consumed", "0", "calories today"));
        metricsPanel.add(createMetricCard("Remaining", "2,000", "calories left"));
        metricsPanel.add(createProgressCard("Progress", "0%"));

        // Add Set Goal button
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
            consumedValueLabel = valueLabel;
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
        centerPanel.add(createFoodEntryPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        gbc.insets = new Insets(0, 10, 0, 0);
        centerPanel.add(createFoodHistoryPanel(), gbc);

        return centerPanel;
    }

    private void showSetGoalDialog() {
        JDialog dialog = new JDialog(this, "Set Daily Calorie Goal", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(this);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JLabel label = new JLabel("Daily Calorie Goal:");
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(2000, 500, 10000, 50);
        JSpinner goalSpinner = new JSpinner(spinnerModel);

        inputPanel.add(label);
        inputPanel.add(goalSpinner);

        JButton saveButton = createStyledButton("Save");
        saveButton.addActionListener(e -> {
            int newGoal = (Integer) goalSpinner.getValue();
            saveCalorieGoal(newGoal);
            dialog.dispose();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(saveButton);

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void updateDailyGoalBasedOnBMI() {
        int dailyGoal = 2000; // Default value

        try (Connection conn = getConnection()) {
            String query = "SELECT bmi_value FROM bmi_records WHERE email = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, userEmail);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                double bmi = rs.getDouble("bmi_value");

                if (bmi < 18.5) {
                    dailyGoal = 2500;
                } else if (bmi < 24.9) {
                    dailyGoal = 2000;
                } else if (bmi < 29.9) {
                    dailyGoal = 1800;
                } else {
                    dailyGoal = 1500;
                }
            }

            // Update or insert into user_preferences
            String updateQuery = "UPDATE user_preferences SET calorie_goal = ? WHERE user_email = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
            updateStmt.setInt(1, dailyGoal);
            updateStmt.setString(2, userEmail);
            int updated = updateStmt.executeUpdate();

            if (updated == 0) {
                String insertQuery = "INSERT INTO user_preferences (user_email, calorie_goal) VALUES (?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                insertStmt.setString(1, userEmail);
                insertStmt.setInt(2, dailyGoal);
                insertStmt.executeUpdate();
            }

            final int finalDailyGoal = dailyGoal;
            SwingUtilities.invokeLater(() -> {
                goalValueLabel.setText(finalDailyGoal + " calories");
                JOptionPane.showMessageDialog(this, "Daily calorie goal updated!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            });

        } catch (SQLException e) {
            showErrorDialog("Error updating calorie goal", e);
        }
    }

    private void saveCalorieGoal(int goal) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = getConnection()) {
                    // First try to update existing goal
                    String updateQuery = "UPDATE user_preferences SET calorie_goal = ? WHERE user_email = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                    updateStmt.setInt(1, goal);
                    updateStmt.setString(2, userEmail);
                    int updated = updateStmt.executeUpdate();

                    // If no existing record, insert new one
                    if (updated == 0) {
                        String insertQuery = "INSERT INTO user_preferences (user_email, calorie_goal) VALUES (?, ?)";
                        PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                        insertStmt.setString(1, userEmail);
                        insertStmt.setInt(2, goal);
                        insertStmt.executeUpdate();
                    }

                    // Update the UI
                    SwingUtilities.invokeLater(() -> {
                        updateDailyMetrics();
                        JOptionPane.showMessageDialog(CalorieCounter.this,
                                "Calorie goal updated successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    });
                } catch (SQLException e) {
                    showErrorDialog("Error saving calorie goal", e);
                }
                return null;
            }
        }.execute();
    }

    private JPanel createFoodEntryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        styleCard(panel);

        JLabel titleLabel = new JLabel("Add Food Entry");
        titleLabel.setFont(CARD_TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);

        foodComboBox = new JComboBox<>();
        foodComboBox.setFont(REGULAR_FONT);
        foodComboBox.setToolTipText("Select a food item from the list");

        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(100, 1, 1000, 10);
        portionSpinner = new JSpinner(spinnerModel);
        portionSpinner.setFont(REGULAR_FONT);
        portionSpinner.setToolTipText("Enter the portion size in grams");

        dateChooser = new JDateChooser();
        dateChooser.setFont(REGULAR_FONT);
        dateChooser.setToolTipText("Select the date of the food entry");

        caloriesLabel = new JLabel("0 calories");
        caloriesLabel.setFont(REGULAR_FONT);
        caloriesLabel.setForeground(TEXT_SECONDARY);

        JButton addButton = createStyledButton("Add Entry");
        addButton.addActionListener(e -> submitFoodEntry());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(15, 15, 15, 15);
        panel.add(titleLabel, gbc);

        addFormField(panel, "Date:", dateChooser, 1);
        addFormField(panel, "Food:", foodComboBox, 2);
        addFormField(panel, "Portion (g):", portionSpinner, 3);
        addFormField(panel, "Calories:", caloriesLabel, 4);

        foodComboBox.addActionListener(e -> updateCalories());
        portionSpinner.addChangeListener(e -> updateCalories());

        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 15, 15, 15);
        panel.add(addButton, gbc);

        return panel;
    }

    private void addFormField(JPanel panel, String label, JComponent field, int row) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 15, 5, 5);

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(REGULAR_FONT);
        labelComponent.setForeground(TEXT_SECONDARY);
        panel.add(labelComponent, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 5, 5, 15);
        panel.add(field, gbc);
    }

    private JPanel createFoodHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        styleCard(panel);

        JLabel titleLabel = new JLabel("Today's Food Log");
        titleLabel.setFont(CARD_TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = { "Time", "Food", "Portion (g)", "Calories" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        foodLogTable = new JTable(model);
        styleTable(foodLogTable);

        JScrollPane scrollPane = new JScrollPane(foodLogTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(CARD_BACKGROUND);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = createStyledButton("Refresh");
        refreshButton.addActionListener(e -> refreshHistory());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(CARD_BACKGROUND);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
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

    private void styleCard(JPanel card) {
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(10, 10, 10, 10),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(224, 224, 224), 1),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5))));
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
            table.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value,
                            isSelected, hasFocus, row, column);

                    if (isSelected) {
                        c.setBackground(new Color(232, 240, 254));
                        c.setForeground(TEXT_PRIMARY);
                    } else {
                        c.setBackground(row % 2 == 0 ? CARD_BACKGROUND : new Color(250, 250, 250));
                        c.setForeground(TEXT_PRIMARY);
                    }

                    setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                    return c;
                }
            });
        }
    }

    private void loadFoodItems() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = getConnection()) {
                    String query = "SELECT food_name FROM foods ORDER BY food_name";
                    PreparedStatement pstmt = conn.prepareStatement(query);
                    ResultSet rs = pstmt.executeQuery();

                    foodComboBox.removeAllItems();
                    while (rs.next()) {
                        foodComboBox.addItem(rs.getString("food_name"));
                    }

                    if (foodComboBox.getItemCount() > 0) {
                        foodComboBox.setSelectedIndex(0);
                        updateCalories();
                    }
                } catch (SQLException e) {
                    showErrorDialog("Error loading food items", e);
                }
                return null;
            }
        }.execute();
    }

    private void updateCalories() {
        if (foodComboBox.getSelectedItem() == null)
            return;

        String selectedFood = foodComboBox.getSelectedItem().toString();
        int portion = (Integer) portionSpinner.getValue();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = getConnection()) {
                    String query = "SELECT calories_per_100g FROM foods WHERE food_name = ?";
                    PreparedStatement pstmt = conn.prepareStatement(query);
                    pstmt.setString(1, selectedFood);
                    ResultSet rs = pstmt.executeQuery();

                    if (rs.next()) {
                        double caloriesPer100g = rs.getDouble("calories_per_100g");
                        double calories = (caloriesPer100g * portion) / 100.0;
                        caloriesLabel.setText(String.format("%.1f calories", calories));
                    }
                } catch (SQLException e) {
                    showErrorDialog("Error calculating calories", e);
                }
                return null;
            }
        }.execute();
    }

    private void submitFoodEntry() {
        if (foodComboBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a food item.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int portion = (Integer) portionSpinner.getValue();
        if (portion <= 0) {
            JOptionPane.showMessageDialog(this, "Portion size must be greater than 0.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate entryDate = dateChooser.getDate() != null
                ? dateChooser.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                : LocalDate.now();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = getConnection()) {
                    String foodQuery = "SELECT food_id, calories_per_100g FROM foods WHERE food_name = ?";
                    PreparedStatement foodStmt = conn.prepareStatement(foodQuery);
                    foodStmt.setString(1, foodComboBox.getSelectedItem().toString());
                    ResultSet foodRs = foodStmt.executeQuery();

                    if (foodRs.next()) {
                        int foodId = foodRs.getInt("food_id");
                        double caloriesPer100g = foodRs.getDouble("calories_per_100g");
                        double totalCalories = (caloriesPer100g * portion) / 100.0;

                        String insertQuery = "INSERT INTO user_calories (user_email, food_id, entry_date, entry_time, "
                                +
                                "portion_grams, total_calories) VALUES (?, ?, ?, ?, ?, ?)";
                        PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                        insertStmt.setString(1, userEmail);
                        insertStmt.setInt(2, foodId);
                        insertStmt.setDate(3, java.sql.Date.valueOf(entryDate));
                        insertStmt.setTime(4, java.sql.Time.valueOf(LocalTime.now()));
                        insertStmt.setInt(5, portion);
                        insertStmt.setDouble(6, totalCalories);

                        insertStmt.executeUpdate();

                        portionSpinner.setValue(100);
                        dateChooser.setDate(null);

                        refreshHistory();
                        updateDailyMetrics();

                        JOptionPane.showMessageDialog(CalorieCounter.this,
                                "Food entry added successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (SQLException e) {
                    showErrorDialog("Error adding food entry", e);
                }
                return null;
            }
        }.execute();
    }

    private void updateDailyMetrics() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = getConnection()) {
                    String goalQuery = "SELECT calorie_goal FROM user_preferences WHERE user_email = ?";
                    PreparedStatement goalStmt = conn.prepareStatement(goalQuery);
                    goalStmt.setString(1, userEmail);
                    ResultSet goalRs = goalStmt.executeQuery();

                    int dailyGoal = goalRs.next() ? goalRs.getInt("calorie_goal") : 2000;

                    String consumedQuery = "SELECT SUM(total_calories) as consumed FROM user_calories " +
                            "WHERE user_email = ? AND DATE(entry_date) = CURRENT_DATE";
                    PreparedStatement consumedStmt = conn.prepareStatement(consumedQuery);
                    consumedStmt.setString(1, userEmail);
                    ResultSet consumedRs = consumedStmt.executeQuery();

                    double consumedCalories = consumedRs.next() ? consumedRs.getDouble("consumed") : 0;
                    double remainingCalories = dailyGoal - consumedCalories;
                    int progressPercentage = (int) ((consumedCalories / dailyGoal) * 100);

                    SwingUtilities.invokeLater(() -> {
                        goalValueLabel.setText(String.format("%,d", dailyGoal));
                        consumedValueLabel.setText(String.format("%,.0f", consumedCalories));
                        remainingValueLabel.setText(String.format("%,.0f", remainingCalories));
                        progressBar.setValue(Math.min(progressPercentage, 100));
                        progressValueLabel.setText(progressPercentage + "%");
                    });
                } catch (SQLException e) {
                    showErrorDialog("Error updating metrics", e);
                }
                return null;
            }
        }.execute();
    }

    private void refreshHistory() {
        new SwingWorker<Void, Object[]>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (Connection conn = getConnection()) {
                    // Modified query to get entries for current date with proper time formatting
                    String query = "SELECT f.food_name, uc.portion_grams, uc.total_calories, " +
                            "TIME_FORMAT(uc.entry_time, '%H:%i') as formatted_time " +
                            "FROM user_calories uc " +
                            "JOIN foods f ON uc.food_id = f.food_id " +
                            "WHERE uc.user_email = ? " +
                            "AND DATE(uc.entry_date) = CURRENT_DATE " +
                            "ORDER BY uc.entry_time DESC";

                    PreparedStatement pstmt = conn.prepareStatement(query);
                    pstmt.setString(1, userEmail);
                    ResultSet rs = pstmt.executeQuery();

                    // Clear existing table data
                    SwingUtilities.invokeLater(() -> {
                        DefaultTableModel model = (DefaultTableModel) foodLogTable.getModel();
                        model.setRowCount(0);
                    });

                    // Process and publish each row
                    while (rs.next()) {
                        Object[] row = {
                                rs.getString("formatted_time"),
                                rs.getString("food_name"),
                                rs.getInt("portion_grams"),
                                String.format("%.1f", rs.getDouble("total_calories"))
                        };
                        publish(row);
                    }
                } catch (SQLException e) {
                    showErrorDialog("Error refreshing history", e);
                }
                return null;
            }

            @Override
            protected void process(List<Object[]> chunks) {
                DefaultTableModel model = (DefaultTableModel) foodLogTable.getModel();
                for (Object[] row : chunks) {
                    model.addRow(row);
                }
            }

            @Override
            protected void done() {
                // Update metrics after refresh is complete
                updateDailyMetrics();

                // Notify user of successful refresh
                SwingUtilities.invokeLater(() -> {
                    // Update table UI
                    foodLogTable.revalidate();
                    foodLogTable.repaint();
                });
            }
        }.execute();
    }

    private void startAutoRefresh() {
        Timer timer = new Timer(30000, e -> { // Refresh every 30 seconds
            refreshHistory();
        });
        timer.start();
    }

    private void showErrorDialog(String title, Exception e) {
        LOGGER.log(Level.WARNING, title, e);
        JOptionPane.showMessageDialog(this,
                "An error occurred: " + e.getMessage(),
                title,
                JOptionPane.ERROR_MESSAGE);
    }

    private Connection getConnection() throws SQLException {
        return DatabaseConnector.connect();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new CalorieCounter("test@example.com", null).setVisible(true);
        });
    }
}