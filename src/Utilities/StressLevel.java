package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StressLevel extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(StressLevel.class.getName());

    private final String userEmail;
    private JComboBox<String> stressDropdown;
    private JTextArea stressCauseField;
    private JButton submitButton, viewButton;
    private JTextArea logArea;

    public StressLevel(String userEmail) {
        this.userEmail = userEmail;
        setTitle("Stress Level Logger");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel lblTitle = new JLabel("Stress Monitoring System");
        lblTitle.setBounds(30, 20, 400, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 144, 255));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblTitle);

        JLabel label = new JLabel("Stress Level:");
        label.setBounds(50, 70, 120, 25);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(label);

        stressDropdown = new JComboBox<>(new String[]{"Low", "Moderate", "High"});
        stressDropdown.setBounds(180, 70, 250, 30);
        stressDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(stressDropdown);

        JLabel causeLabel = new JLabel("Cause (Optional):");
        causeLabel.setBounds(50, 110, 120, 25);
        causeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(causeLabel);

        stressCauseField = new JTextArea();
        stressCauseField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        stressCauseField.setLineWrap(true);
        stressCauseField.setWrapStyleWord(true);
        JScrollPane causeScrollPane = new JScrollPane(stressCauseField);
        causeScrollPane.setBounds(180, 110, 250, 60);
        panel.add(causeScrollPane);

        submitButton = new JButton("Log Stress");
        submitButton.setBounds(100, 190, 120, 40);
        submitButton.setBackground(new Color(52, 152, 219));
        submitButton.setForeground(Color.BLACK);
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitButton.setFocusPainted(false);
        submitButton.setBorderPainted(false);
        submitButton.addActionListener(e -> logStressLevel());
        panel.add(submitButton);

        viewButton = new JButton("View Logs");
        viewButton.setBounds(250, 190, 120, 40);
        viewButton.setBackground(new Color(52, 152, 219));
        viewButton.setForeground(Color.BLACK);
        viewButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        viewButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewButton.setFocusPainted(false);
        viewButton.setBorderPainted(false);
        viewButton.addActionListener(e -> fetchStressLogs());
        panel.add(viewButton);

        JLabel lblLogs = new JLabel("Your Stress History:");
        lblLogs.setBounds(50, 250, 200, 25);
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
        scrollPane.setBounds(50, 280, 380, 250);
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

    private void logStressLevel() {
        String level = (String) stressDropdown.getSelectedItem();
        String cause = stressCauseField.getText().trim();

        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con);
            if (userId < 0) { JOptionPane.showMessageDialog(this, "User not found!"); return; }

            try (PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO stress_log (user_id, stress_level, cause, date) VALUES (?, ?, ?, NOW())")) {
                pst.setInt(1, userId);
                pst.setString(2, level);
                pst.setString(3, cause.isEmpty() ? null : cause);
                pst.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Stress level logged successfully!");
            stressCauseField.setText("");
            fetchStressLogs();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error logging stress level", e);
            JOptionPane.showMessageDialog(this, "Error logging stress level: " + e.getMessage());
        }
    }

    private void fetchStressLogs() {
        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con);
            if (userId < 0) { JOptionPane.showMessageDialog(this, "User not found!"); return; }

            try (PreparedStatement pst = con.prepareStatement(
                    "SELECT stress_level, cause, date FROM stress_log " +
                    "WHERE user_id = ? AND date >= NOW() - INTERVAL 7 DAY ORDER BY date DESC")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    StringBuilder logText = new StringBuilder("Stress History (Last 7 Days):\n\n");
                    int high = 0, moderate = 0, low = 0, total = 0;

                    while (rs.next()) {
                        String lvl = rs.getString("stress_level");
                        String c = rs.getString("cause");
                        logText.append(String.format("%s - %s\n", rs.getString("date"), lvl));
                        if (c != null && !c.isEmpty()) logText.append("  Cause: ").append(c).append("\n");
                        logText.append("\n");
                        switch (lvl) {
                            case "High"     -> high++;
                            case "Moderate" -> moderate++;
                            case "Low"      -> low++;
                        }
                        total++;
                    }

                    if (total > 0) {
                        double highPct = (high * 100.0) / total;
                        double modPct  = (moderate * 100.0) / total;
                        logText.append("\nAnalysis:\n");
                        logText.append(String.format("High Stress Days: %.1f%%\n", highPct));
                        logText.append(String.format("Moderate Stress Days: %.1f%%\n", modPct));
                        logText.append(String.format("Low Stress Days: %.1f%%\n", (low * 100.0) / total));
                        logText.append("\nRecommendation:\n").append(analyzeStressPattern(highPct, modPct));
                    }

                    logArea.setText(logText.toString());
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error fetching stress logs", e);
            JOptionPane.showMessageDialog(this, "Error fetching stress logs: " + e.getMessage());
        }
    }

    private String analyzeStressPattern(double highPct, double modPct) {
        if (highPct > 50)
            return "High stress levels detected frequently. Consider:\n" +
                   "- Professional counseling or support\n" +
                   "- Stress management techniques\n" +
                   "- Regular exercise and meditation";
        if (highPct + modPct > 70)
            return "Elevated stress levels observed. Try:\n" +
                   "- Regular breaks during work\n" +
                   "- Breathing exercises\n" +
                   "- Better time management";
        if (highPct < 20 && modPct < 30)
            return "Good job managing stress! Keep:\n" +
                   "- Maintaining healthy boundaries\n" +
                   "- Practicing self-care\n" +
                   "- Using effective coping strategies";
        return "Moderate stress levels are normal. Continue:\n" +
               "- Monitoring your stress triggers\n" +
               "- Taking regular breaks\n" +
               "- Maintaining work-life balance";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new StressLevel("test@example.com").setVisible(true);
        });
    }
}
