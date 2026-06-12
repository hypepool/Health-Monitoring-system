package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.table.DefaultTableModel;

public class BMICalculator extends JFrame {
    private final String userEmail;
    private final Dashboard dashboard;
    private JTextField weightField;
    private JTextField feetField;
    private JTextField inchesField;
    private JTextField heightField;
    private JLabel bmiLabel;
    private JLabel categoryLabel;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    
    private static final double UNDERWEIGHT_THRESHOLD = 18.5;
    private static final double NORMAL_THRESHOLD = 24.9;
    private static final double OVERWEIGHT_THRESHOLD = 29.9;

    public BMICalculator(String email, Dashboard dashboard) {
        this.userEmail = email;
        this.dashboard = dashboard;
        setupFrame();
        createComponents();
        loadBMIHistory();
    }

    private void setupFrame() {
        setTitle("BMI Calculator");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    private void createComponents() {
    // Header Panel
    JPanel headerPanel = createHeaderPanel();
    add(headerPanel, BorderLayout.NORTH);

    // Create a main center panel to hold both input and history panels
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    
    // Add input panel to the top of main panel
    JPanel inputPanel = createInputPanel();
    mainPanel.add(inputPanel, BorderLayout.NORTH);
    
    // Add history panel to the center of main panel
    JPanel historyPanel = createHistoryPanel();
    mainPanel.add(historyPanel, BorderLayout.CENTER);
    
    // Add the main panel to the frame's center
    add(mainPanel, BorderLayout.CENTER);
    
    // Add bottom panel with back button to the frame's south
    JPanel bottomPanel = createBottomPanel();
    add(bottomPanel, BorderLayout.SOUTH);
}
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 144, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("BMI Calculator");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        return headerPanel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Weight input
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Weight (kg):"), gbc);

        gbc.gridx = 1;
        weightField = new JTextField(10);
        panel.add(weightField, gbc);

        // Height input in feet and inches
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Height (Feet):"), gbc);
        
        gbc.gridx = 1;
        feetField = new JTextField(5);
        panel.add(feetField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Inches:"), gbc);
        
        gbc.gridx = 3;
        inchesField = new JTextField(5);
        panel.add(inchesField, gbc);
        
        // Convert button
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 4;
        JButton convertButton = new JButton("Convert to Meters");
        convertButton.addActionListener(e -> convertHeight());
        panel.add(convertButton, gbc);
        
        // Height in meters
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Height (m):"), gbc);

        gbc.gridx = 1;
        heightField = new JTextField(10);
        heightField.setEditable(false);
        panel.add(heightField, gbc);

        // Calculate BMI button
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 4;
        JButton calculateButton = new JButton("Calculate BMI");
        calculateButton.addActionListener(e -> calculateAndSaveBMI());
        panel.add(calculateButton, gbc);

        // Results
        gbc.gridy = 5;
        bmiLabel = new JLabel("BMI: ");
        panel.add(bmiLabel, gbc);

        gbc.gridy = 6;
        categoryLabel = new JLabel("Category: ");
        panel.add(categoryLabel, gbc);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("BMI History"));

        String[] columns = {"Date", "Weight (kg)", "Height (m)", "BMI", "Category"};
        tableModel = new DefaultTableModel(columns, 0);
        historyTable = new JTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setPreferredSize(new Dimension(750, 200));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> {
        dispose();  // Close the BMI Calculator window
        dashboard.setVisible(true);  // Show the Dashboard
    });
    
    panel.add(backButton);
    return panel;
}

    private void convertHeight() {
        try {
            int feet = Integer.parseInt(feetField.getText());
            int inches = Integer.parseInt(inchesField.getText());
            
            try {
                double meters = HeightConverter.convertToMeters(feet, inches);
                heightField.setText(String.format("%.2f", meters));
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, 
                    e.getMessage(), 
                    "Invalid Input", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid numbers for feet and inches.", 
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculateAndSaveBMI() {
        try {
            double weight = Double.parseDouble(weightField.getText());
            double height = Double.parseDouble(heightField.getText());

            if (weight <= 0 || height <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Please enter valid positive values for weight and height.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            double bmi = calculateBMI(weight, height);
            String category = getBMICategory(bmi);

            bmiLabel.setText(String.format("BMI: %.1f", bmi));
            categoryLabel.setText("Category: " + category);

            saveBMIResult(weight, height, bmi, category);
            loadBMIHistory();

            if (dashboard != null) {
                SwingUtilities.invokeLater(() -> dashboard.updateBMIMetrics(userEmail));
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter valid numbers for weight and height.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private double calculateBMI(double weightKg, double heightM) {
        return Math.round((weightKg / (heightM * heightM)) * 10.0) / 10.0;
    }

    private String getBMICategory(double bmi) {
        if (bmi < UNDERWEIGHT_THRESHOLD) return "Underweight";
        else if (bmi <= NORMAL_THRESHOLD) return "Normal Weight";
        else if (bmi <= OVERWEIGHT_THRESHOLD) return "Overweight";
        else return "Obese";
    }

    private void saveBMIResult(double weight, double height, double bmi, String category) {
        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO bmi_records (email, weight_kg, height_m, bmi_value, " +
                "bmi_category, measurement_date) VALUES (?, ?, ?, ?, ?, ?)")) {
            pstmt.setString(1, userEmail);
            pstmt.setDouble(2, weight);
            pstmt.setDouble(3, height);
            pstmt.setDouble(4, bmi);
            pstmt.setString(5, category);
            pstmt.setDate(6, Date.valueOf(LocalDate.now()));
            pstmt.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(BMICalculator.class.getName())
                  .log(Level.SEVERE, "Error saving BMI record", ex);
            JOptionPane.showMessageDialog(this,
                "Error saving BMI record: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBMIHistory() {
    tableModel.setRowCount(0); // Clear the existing data in the table

    // Check if the user is logged in (userEmail is not null or empty)
    if (userEmail == null || userEmail.isEmpty()) {
        JOptionPane.showMessageDialog(this, 
            "You must be logged in to view BMI history.", 
            "Not Logged In", 
            JOptionPane.WARNING_MESSAGE);
        return; // Exit the method if the user is not logged in
    }

    try (Connection conn = DatabaseConnector.connect();
         PreparedStatement pstmt = conn.prepareStatement(
            "SELECT measurement_date, weight_kg, height_m, bmi_value, " +
            "bmi_category FROM bmi_records WHERE email = ? ORDER BY measurement_date DESC")) {
        pstmt.setString(1, userEmail);
        try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
            Object[] row = {
                rs.getDate("measurement_date"),
                rs.getDouble("weight_kg"),
                rs.getDouble("height_m"),
                rs.getDouble("bmi_value"),
                rs.getString("bmi_category")
            };
            tableModel.addRow(row);
        }
        } // end try ResultSet

    } catch (SQLException ex) {
        Logger.getLogger(BMICalculator.class.getName())
              .log(Level.SEVERE, "Error loading BMI history", ex);
        JOptionPane.showMessageDialog(this,
            "Error loading BMI history: " + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
}