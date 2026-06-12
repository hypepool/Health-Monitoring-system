package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MedicineReminder extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(MedicineReminder.class.getName());

    private final String userEmail;
    private JTextField medicineNameField, dosageField, timeField;
    private JTextArea reminderArea;
    private JButton addButton, viewButton;

    public MedicineReminder(String userEmail, Dashboard dashboard) {
        this.userEmail = userEmail;
        setTitle("Medicine Reminder");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel lblTitle = new JLabel("Medicine Reminder System");
        lblTitle.setBounds(30, 20, 400, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 144, 255));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblTitle);

        JLabel lblMedicine = new JLabel("Medicine Name:");
        lblMedicine.setBounds(50, 70, 120, 25);
        lblMedicine.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblMedicine);

        medicineNameField = new JTextField();
        medicineNameField.setBounds(180, 70, 250, 30);
        medicineNameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(medicineNameField);

        JLabel lblDosage = new JLabel("Dosage:");
        lblDosage.setBounds(50, 110, 120, 25);
        lblDosage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblDosage);

        dosageField = new JTextField();
        dosageField.setBounds(180, 110, 250, 30);
        dosageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(dosageField);

        JLabel lblTime = new JLabel("Time (HH:MM):");
        lblTime.setBounds(50, 150, 120, 25);
        lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblTime);

        timeField = new JTextField();
        timeField.setBounds(180, 150, 250, 30);
        timeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(timeField);

        addButton = new JButton("Add Reminder");
        addButton.setBounds(100, 200, 130, 40);
        addButton.setBackground(new Color(52, 152, 219));
        addButton.setForeground(Color.BLACK);
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.setFocusPainted(false);
        addButton.setBorderPainted(false);
        addButton.addActionListener(e -> addReminder());
        panel.add(addButton);

        viewButton = new JButton("View Reminders");
        viewButton.setBounds(250, 200, 150, 40);
        viewButton.setBackground(new Color(52, 152, 219));
        viewButton.setForeground(Color.BLACK);
        viewButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        viewButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewButton.setFocusPainted(false);
        viewButton.setBorderPainted(false);
        viewButton.addActionListener(e -> loadReminders());
        panel.add(viewButton);

        JLabel lblReminders = new JLabel("Your Medicine Reminders:");
        lblReminders.setBounds(50, 260, 200, 25);
        lblReminders.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblReminders);

        reminderArea = new JTextArea();
        reminderArea.setEditable(false);
        reminderArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reminderArea.setBackground(new Color(245, 245, 245));
        reminderArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        JScrollPane scrollPane = new JScrollPane(reminderArea);
        scrollPane.setBounds(50, 290, 380, 240);
        panel.add(scrollPane);

        add(panel);
        loadReminders();
    }

    private int fetchUserId(Connection con) throws SQLException {
        try (PreparedStatement pst = con.prepareStatement("SELECT user_id FROM users WHERE email = ?")) {
            pst.setString(1, userEmail);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt("user_id") : -1;
            }
        }
    }

    private void addReminder() {
        String medicineName = medicineNameField.getText().trim();
        String dosage = dosageField.getText().trim();
        String time = timeField.getText().trim();

        if (medicineName.isEmpty() || dosage.isEmpty() || time.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }

        try {
            LocalTime.parse(time, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter time in HH:MM format!");
            return;
        }

        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con);
            if (userId < 0) { JOptionPane.showMessageDialog(this, "User not found!"); return; }

            try (PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO medicine_reminders (user_id, user_email, medicine_name, dosage, time) VALUES (?, ?, ?, ?, ?)")) {
                pst.setInt(1, userId);
                pst.setString(2, userEmail);
                pst.setString(3, medicineName);
                pst.setString(4, dosage);
                pst.setString(5, time);
                pst.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Reminder added successfully!");
            clearFields();
            loadReminders();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error adding reminder", e);
            JOptionPane.showMessageDialog(this, "Error adding reminder: " + e.getMessage());
        }
    }

    private void clearFields() {
        medicineNameField.setText("");
        dosageField.setText("");
        timeField.setText("");
    }

    private void loadReminders() {
        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con);
            if (userId < 0) return;

            try (PreparedStatement pst = con.prepareStatement(
                    "SELECT medicine_name, dosage, time FROM medicine_reminders " +
                    "WHERE user_id = ? ORDER BY time ASC")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    StringBuilder text = new StringBuilder("Daily Medicine Schedule:\n\n");
                    while (rs.next()) {
                        text.append(String.format("⏰ %s - %s (%s)\n",
                            rs.getString("time"),
                            rs.getString("medicine_name"),
                            rs.getString("dosage")));
                    }
                    reminderArea.setText(text.toString());
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error loading reminders", e);
            JOptionPane.showMessageDialog(this, "Error loading reminders: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new MedicineReminder("test@example.com", null).setVisible(true);
        });
    }
}
