package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SleepLogger extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(SleepLogger.class.getName());

    private final String userEmail;
    private JTextField sleepHoursField;
    private JComboBox<String> sleepQualityDropdown;
    private JButton submitButton, viewButton;
    private JTextArea logArea;

    public SleepLogger(String userEmail) {
        this.userEmail = userEmail;
        setTitle("Sleep Duration & Quality Log");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel lblTitle = new JLabel("Sleep Tracking System");
        lblTitle.setBounds(30, 20, 400, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 144, 255));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblTitle);

        JLabel label1 = new JLabel("Sleep Duration (hrs):");
        label1.setBounds(50, 70, 120, 25);
        label1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(label1);

        sleepHoursField = new JTextField();
        sleepHoursField.setBounds(180, 70, 250, 30);
        sleepHoursField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(sleepHoursField);

        JLabel label2 = new JLabel("Sleep Quality:");
        label2.setBounds(50, 110, 120, 25);
        label2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(label2);

        sleepQualityDropdown = new JComboBox<>(new String[]{"Good", "Average", "Poor"});
        sleepQualityDropdown.setBounds(180, 110, 250, 30);
        sleepQualityDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(sleepQualityDropdown);

        submitButton = new JButton("Log Sleep");
        submitButton.setBounds(100, 160, 120, 40);
        submitButton.setBackground(new Color(52, 152, 219));
        submitButton.setForeground(Color.BLACK);
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitButton.setFocusPainted(false);
        submitButton.setBorderPainted(false);
        submitButton.addActionListener(e -> logSleep());
        panel.add(submitButton);

        viewButton = new JButton("View Logs");
        viewButton.setBounds(250, 160, 120, 40);
        viewButton.setBackground(new Color(52, 152, 219));
        viewButton.setForeground(Color.BLACK);
        viewButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        viewButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewButton.setFocusPainted(false);
        viewButton.setBorderPainted(false);
        viewButton.addActionListener(e -> fetchSleepLogs());
        panel.add(viewButton);

        JLabel lblLogs = new JLabel("Your Sleep History:");
        lblLogs.setBounds(50, 220, 200, 25);
        lblLogs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblLogs);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        logArea.setBackground(new Color(245, 245, 245));
        logArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBounds(50, 250, 380, 280);
        panel.add(scrollPane);

        add(panel);
    }

    private int fetchUserId(Connection con) throws SQLException {
        try (PreparedStatement pst = con.prepareStatement("SELECT user_id FROM users WHERE email = ?")) {
            pst.setString(1, userEmail);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt("user_id") : -1;
            }
        }
    }

    private void logSleep() {
        double hours;
        try {
            hours = Double.parseDouble(sleepHoursField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for sleep hours!");
            return;
        }

        if (hours < 0 || hours > 24) {
            JOptionPane.showMessageDialog(this, "Please enter valid sleep hours (0–24)!");
            return;
        }

        String quality = (String) sleepQualityDropdown.getSelectedItem();

        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con);
            if (userId < 0) { JOptionPane.showMessageDialog(this, "User not found!"); return; }

            try (PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO sleep_log (user_id, sleep_hours, sleep_quality, date) VALUES (?, ?, ?, NOW())")) {
                pst.setInt(1, userId);
                pst.setDouble(2, hours);
                pst.setString(3, quality);
                pst.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Sleep data logged successfully!");
            sleepHoursField.setText("");
            fetchSleepLogs();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error logging sleep data", e);
            JOptionPane.showMessageDialog(this, "Error logging sleep data: " + e.getMessage());
        }
    }

    private void fetchSleepLogs() {
        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con);
            if (userId < 0) { JOptionPane.showMessageDialog(this, "User not found!"); return; }

            try (PreparedStatement pst = con.prepareStatement(
                    "SELECT sleep_hours, sleep_quality, date FROM sleep_log " +
                    "WHERE user_id = ? AND date >= NOW() - INTERVAL 7 DAY ORDER BY date DESC")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    StringBuilder logText = new StringBuilder("Sleep History (Last 7 Days):\n\n");
                    double totalHours = 0;
                    int count = 0, goodSleepCount = 0;

                    while (rs.next()) {
                        double h = rs.getDouble("sleep_hours");
                        String q = rs.getString("sleep_quality");
                        logText.append(String.format("%s - %.1f hours - %s\n", rs.getString("date"), h, q));
                        totalHours += h;
                        if ("Good".equals(q)) goodSleepCount++;
                        count++;
                    }

                    if (count > 0) {
                        double avgHours = totalHours / count;
                        double goodPct  = (goodSleepCount * 100.0) / count;
                        logText.append("\nAnalysis:\n");
                        logText.append(String.format("Average Sleep: %.1f hours\n", avgHours));
                        logText.append(String.format("Good Sleep Percentage: %.1f%%\n", goodPct));
                        logText.append("\nRecommendation:\n").append(analyzeSleepPattern(avgHours, goodPct));
                    }

                    logArea.setText(logText.toString());
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error fetching sleep logs", e);
            JOptionPane.showMessageDialog(this, "Error fetching sleep logs: " + e.getMessage());
        }
    }

    private String analyzeSleepPattern(double avgHours, double goodPct) {
        if (avgHours < 6) return "Your average sleep is below recommended levels. Aim for 7-9 hours of sleep.";
        if (avgHours > 9) return "You're sleeping more than average. Consider if this affects your daily activities.";
        if (goodPct < 50)  return "While your sleep duration is good, focus on improving sleep quality through better sleep hygiene.";
        return "Great sleep patterns! Keep maintaining this healthy routine.";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new SleepLogger("test@example.com").setVisible(true);
        });
    }
}
