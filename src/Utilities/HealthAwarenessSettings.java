package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.awt.event.ActionEvent;
import java.net.URI;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HealthAwarenessSettings extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(HealthAwarenessSettings.class.getName());
    private JCheckBox hydrationReminder, exerciseReminder, postureReminder;
    private JSlider sleepGoalSlider, waterIntakeSlider;
    private JTextField emergencyContactField;
    private JButton saveButton, resetButton, videoButton1, videoButton2, videoButton3;
    private Connection connection;
    private String userEmail;

    public HealthAwarenessSettings(String userEmail) {
        this.userEmail = userEmail;
        setTitle("Health Awareness Settings");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(10, 2, 5, 5));

        // Establish database connection
        connection = DatabaseConnector.connect();
        if (connection == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Checkboxes for reminders
        hydrationReminder = new JCheckBox("Hydration Reminder");
        exerciseReminder = new JCheckBox("Exercise Reminder");
        postureReminder = new JCheckBox("Posture Reminder");

        // Sliders for setting goals
        sleepGoalSlider = new JSlider(4, 10, 7);
        configureSlider(sleepGoalSlider, " hrs");

        waterIntakeSlider = new JSlider(1, 5, 3);
        configureSlider(waterIntakeSlider, " L");

        // Emergency contact input
        emergencyContactField = new JTextField();

        // Buttons
        saveButton = new JButton("Save Settings");
        resetButton = new JButton("Reset");
        styleButton(saveButton);
        styleButton(resetButton);

        videoButton1 = new JButton("Healthy Diet Tips 🍏");
        videoButton2 = new JButton("Best Exercises for Beginners 🏋‍♂");
        videoButton3 = new JButton("Meditation for Stress Relief 🧘");

        videoButton1.addActionListener(e -> openYouTube("https://www.youtube.com/watch?v=xyz123"));
        videoButton2.addActionListener(e -> openYouTube("https://www.youtube.com/watch?v=abc456"));
        videoButton3.addActionListener(e -> openYouTube("https://www.youtube.com/watch?v=def789"));

        // Load saved settings from database
        loadSettingsFromDatabase();

        // Action Listeners
        saveButton.addActionListener(e -> saveSettingsToDatabase());
        resetButton.addActionListener(e -> resetSettings());

        // Layout setup
        add(new JLabel("Enable Reminders:"));
        add(new JLabel(""));
        add(hydrationReminder);
        add(exerciseReminder);
        add(postureReminder);
        add(new JLabel("Sleep Goal (hours):"));
        add(sleepGoalSlider);
        add(new JLabel("Water Intake Goal (liters):"));
        add(waterIntakeSlider);
        add(new JLabel("Emergency Contact:"));
        add(emergencyContactField);
        add(saveButton);
        add(resetButton);
        add(new JLabel("Recommended Health Videos:"));
        add(new JLabel(""));
        add(videoButton1);
        add(videoButton2);
        add(videoButton3);
    }

    private void configureSlider(JSlider slider, String unit) {
        slider.setMajorTickSpacing(1);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setLabelTable(slider.createStandardLabels(1));
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(0, 115, 152));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Sans Serif", Font.BOLD, 12));
        button.setFocusPainted(false);
    }

    private void openYouTube(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to open YouTube.");
        }
    }

    private void saveSettingsToDatabase() {
        String query = "REPLACE INTO health_settings (user_email, hydration_reminder, exercise_reminder, posture_reminder, sleep_goal, water_goal, emergency_contact) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, userEmail);
            stmt.setBoolean(2, hydrationReminder.isSelected());
            stmt.setBoolean(3, exerciseReminder.isSelected());
            stmt.setBoolean(4, postureReminder.isSelected());
            stmt.setInt(5, sleepGoalSlider.getValue());
            stmt.setInt(6, waterIntakeSlider.getValue());
            stmt.setString(7, emergencyContactField.getText());
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Settings saved successfully!");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database error in HealthAwarenessSettings", e);
        }
    }

    private void loadSettingsFromDatabase() {
        String query = "SELECT hydration_reminder, exercise_reminder, posture_reminder, sleep_goal, water_goal, emergency_contact FROM health_settings WHERE user_email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, userEmail);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                hydrationReminder.setSelected(rs.getBoolean("hydration_reminder"));
                exerciseReminder.setSelected(rs.getBoolean("exercise_reminder"));
                postureReminder.setSelected(rs.getBoolean("posture_reminder"));
                sleepGoalSlider.setValue(rs.getInt("sleep_goal"));
                waterIntakeSlider.setValue(rs.getInt("water_goal"));
                emergencyContactField.setText(rs.getString("emergency_contact"));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database error in HealthAwarenessSettings", e);
        }
    }

    private void resetSettings() {
        hydrationReminder.setSelected(false);
        exerciseReminder.setSelected(false);
        postureReminder.setSelected(false);
        sleepGoalSlider.setValue(7);
        waterIntakeSlider.setValue(3);
        emergencyContactField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HealthAwarenessSettings("test@example.com").setVisible(true));
    }
}

