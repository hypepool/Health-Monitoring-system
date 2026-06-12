package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MoodLog extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(MoodLog.class.getName());

    private final String userEmail;
    private JComboBox<String> moodDropdown;
    private JButton submitButton, viewButton;
    private JTextArea logArea;

    public MoodLog(String userEmail) {
        this.userEmail = userEmail;
        setTitle("Daily Mood Log");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel lblTitle = new JLabel("Daily Mood Tracking System");
        lblTitle.setBounds(30, 20, 400, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 144, 255));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblTitle);

        JLabel lblMood = new JLabel("Select Mood:");
        lblMood.setBounds(50, 70, 100, 25);
        lblMood.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblMood);

        String[] moods = {"Happy", "Sad", "Anxious", "Excited", "Neutral", "Stressed"};
        moodDropdown = new JComboBox<>(moods);
        moodDropdown.setBounds(180, 70, 250, 30);
        moodDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(moodDropdown);

        submitButton = new JButton("Log Mood");
        submitButton.setBounds(100, 120, 120, 40);
        submitButton.setBackground(new Color(52, 152, 219));
        submitButton.setForeground(Color.BLACK);
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitButton.setFocusPainted(false);
        submitButton.setBorderPainted(false);
        submitButton.addActionListener(e -> logMood());
        panel.add(submitButton);

        viewButton = new JButton("View Logs");
        viewButton.setBounds(250, 120, 120, 40);
        viewButton.setBackground(new Color(52, 152, 219));
        viewButton.setForeground(Color.BLACK);
        viewButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        viewButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewButton.setFocusPainted(false);
        viewButton.setBorderPainted(false);
        viewButton.addActionListener(e -> fetchMoodLogs());
        panel.add(viewButton);

        JLabel lblLogs = new JLabel("Your Mood History:");
        lblLogs.setBounds(50, 180, 200, 25);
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
        scrollPane.setBounds(50, 210, 380, 320);
        panel.add(scrollPane);

        add(panel);
    }

    private int fetchUserId(Connection con) throws SQLException {
        try (PreparedStatement pst = con.prepareStatement("SELECT user_id FROM users WHERE email = ?")) {
            pst.setString(1, userEmail);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getInt("user_id");
            }
        }
        return -1;
    }

    private void logMood() {
        String mood = (String) moodDropdown.getSelectedItem();
        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con);
            if (userId < 0) {
                JOptionPane.showMessageDialog(this, "User not found!");
                return;
            }
            try (PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO mood_log (user_id, mood, date) VALUES (?, ?, NOW())")) {
                pst.setInt(1, userId);
                pst.setString(2, mood);
                pst.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Mood logged successfully!");
            fetchMoodLogs();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error logging mood", e);
            JOptionPane.showMessageDialog(this, "Error logging mood: " + e.getMessage());
        }
    }

    private void fetchMoodLogs() {
        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con);
            if (userId < 0) {
                JOptionPane.showMessageDialog(this, "User not found!");
                return;
            }

            try (PreparedStatement pst = con.prepareStatement(
                    "SELECT mood, date FROM mood_log WHERE user_id = ? " +
                    "AND date >= NOW() - INTERVAL 7 DAY ORDER BY date DESC")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    StringBuilder logText = new StringBuilder("Mood History (Last 7 Days):\n\n");
                    int happyCount = 0, sadCount = 0, stressedCount = 0, total = 0;

                    while (rs.next()) {
                        String mood = rs.getString("mood");
                        logText.append(String.format("%s - %s\n", rs.getString("date"), mood));
                        switch (mood) {
                            case "Happy"   -> happyCount++;
                            case "Sad"     -> sadCount++;
                            case "Stressed"-> stressedCount++;
                        }
                        total++;
                    }

                    logArea.setText(logText.toString());

                    if (total > 0) {
                        String message = analyzeMoodTrend(happyCount, sadCount, stressedCount, total);
                        JOptionPane.showMessageDialog(this, message, "Mood Analysis", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error fetching mood logs", e);
            JOptionPane.showMessageDialog(this, "Error fetching logs: " + e.getMessage());
        }
    }

    private String analyzeMoodTrend(int happy, int sad, int stressed, int total) {
        double happyPct = (happy * 100.0) / total;
        double sadPct = (sad * 100.0) / total;
        double stressedPct = (stressed * 100.0) / total;

        if (happyPct > 60)    return "Great! You've been mostly happy this week. Keep it up!";
        if (sadPct > 50)      return "You've been feeling down lately. Consider talking to a friend or practicing self-care.";
        if (stressedPct > 50) return "High stress levels detected. Try relaxation techniques or take breaks.";
        return "Your mood has been balanced. Keep monitoring it for improvements!";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new MoodLog("test@example.com").setVisible(true);
        });
    }
}
