package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HabitTracker extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(HabitTracker.class.getName());

    private List<Habit> habits;
    private JPanel habitPanel;
    private JTextArea progressArea;
    private JLabel calendarLabel;
    private Connection connection;

    public HabitTracker() {
        habits = new ArrayList<>();
        setTitle("Habit Tracker with SQL");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Establish database connection
        connection = DatabaseConnector.connect();
        if (connection == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create background panel with gradient
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(173, 216, 230); // Light blue
                Color color2 = new Color(255, 255, 255); // White
                GradientPaint gradient = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new BorderLayout());

        // Habit input panel
        JPanel inputPanel = new JPanel();
        inputPanel.setOpaque(false);
        JTextField habitField = new JTextField(20);
        JButton addButton = new JButton("Add Habit");
        styleButton(addButton);
        inputPanel.add(new JLabel("Enter Habit:"));
        inputPanel.add(habitField);
        inputPanel.add(addButton);

        // Habit list panel
        habitPanel = new JPanel();
        habitPanel.setOpaque(false);
        habitPanel.setLayout(new BoxLayout(habitPanel, BoxLayout.Y_AXIS));

        // Progress display
        progressArea = new JTextArea(5, 20);
        progressArea.setEditable(false);
        progressArea.setOpaque(false);

        // Calendar label
        calendarLabel = new JLabel();
        calendarLabel.setFont(new Font("Sans Serif", Font.PLAIN, 14));

        // Bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(progressArea, BorderLayout.WEST);
        bottomPanel.add(calendarLabel, BorderLayout.EAST);

        // Add components to main panel
        backgroundPanel.add(inputPanel, BorderLayout.NORTH);
        backgroundPanel.add(new JScrollPane(habitPanel), BorderLayout.CENTER);
        backgroundPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(backgroundPanel);

        // Add habit action listener
        addButton.addActionListener(e -> {
            String habitName = habitField.getText().trim();
            if (!habitName.isEmpty()) {
                Habit newHabit = new Habit(habitName);
                habits.add(newHabit);
                addHabitToPanel(newHabit);
                saveHabitToDatabase(newHabit);
                habitField.setText("");
                updateProgress();
            }
        });

        // Load existing habits from database
        loadHabitsFromDatabase();
    }

    private void saveHabitToDatabase(Habit habit) {
        String query = "INSERT INTO habits (name, completed_date) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, habit.getName());
            statement.setDate(2, Date.valueOf(LocalDate.now()));
            statement.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database error in HabitTracker", e);
        }
    }

    private void removeHabitFromDatabase(Habit habit) {
        String query = "DELETE FROM habits WHERE name = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, habit.getName());
            statement.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database error in HabitTracker", e);
        }
    }

    private void loadHabitsFromDatabase() {
        String query = "SELECT name, completed_date FROM habits";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                LocalDate completedDate = resultSet.getDate("completed_date").toLocalDate();
                Habit habit = new Habit(name);
                habit.markCompleted(completedDate);
                habits.add(habit);
                addHabitToPanel(habit);
            }
            updateProgress();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database error in HabitTracker", e);
        }
    }

    private void addHabitToPanel(Habit habit) {
        JCheckBox checkBox = new JCheckBox(habit.getName());
        checkBox.setOpaque(false);
        checkBox.setFont(new Font("Sans Serif", Font.PLAIN, 14));
        checkBox.setSelected(habit.isCompleted());

        checkBox.addActionListener(e -> {
            LocalDate today = LocalDate.now();
            if (checkBox.isSelected()) {
                habit.markCompleted(today);
                saveHabitToDatabase(habit);
            } else {
                habit.markIncomplete(today);
                removeHabitFromDatabase(habit);
            }
            updateProgress();
        });

        habitPanel.add(checkBox);
        habitPanel.revalidate();
        habitPanel.repaint();
    }

    private void updateProgress() {
        StringBuilder progressText = new StringBuilder("Progress:\n");
        for (Habit habit : habits) {
            progressText.append(habit.getName()).append(": Streak = ").append(habit.getStreak()).append(" days\n");
        }
        progressArea.setText(progressText.toString());
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Sans Serif", Font.BOLD, 14));
        button.setBackground(new Color(100, 150, 200));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HabitTracker().setVisible(true));
    }
}

class Habit {
    private String name;
    private int streak;
    private List<LocalDate> completionDates;

    public Habit(String name) {
        this.name = name;
        this.streak = 0;
        this.completionDates = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public int getStreak() {
        return streak;
    }

    public boolean isCompleted() {
        return !completionDates.isEmpty();
    }

    public void markCompleted(LocalDate date) {
        if (!completionDates.contains(date)) {
            completionDates.add(date);
            streak++;
        }
    }

    public void markIncomplete(LocalDate date) {
        if (completionDates.contains(date)) {
            completionDates.remove(date);
            streak--;
        }
    }
}
