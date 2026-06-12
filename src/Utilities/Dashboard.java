package Utilities;

import Utility.*;
import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {
    private final String userEmail;
    private static final Color TEXT_DARK = new Color(33, 33, 33);
    private JPanel overviewPanel; // Added field to access overview panel
    private JButton refreshButton;
    private JLabel waterIntakeTodayLabel;
    private JLabel waterIntakeYesterdayLabel;
    private JLabel waterIntakeWeeklyLabel;
    private JLabel waterIntakeStreakLabel;
    private JLabel waterIntakeGoalLabel;
    private JProgressBar waterIntakeProgressBar; // Optional
    
    public Dashboard(String email) {
        this.userEmail = email;
        setTitle("Health Monitoring System Dashboard");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = createSidebar();
        JPanel mainPanel = createMainPanel();

        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(15, 1, 10, 10));
        sidebar.setBackground(new Color(0, 115, 152));
        sidebar.setPreferredSize(new Dimension(250, 600));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] buttonLabels = {
            "Profile", "BMI Calculator", "Calorie Counter", "Daily Mood Log", "Stress Level",
            "Sleep Duration & Consistency", "Healthy Food Suggestion",
            "Habit Tracker", "Water Intake Tracker", "Medication Reminder",
            "Vitamins Checkup & Tips", "Health Awareness Warnings", "Search Reports"
        };

        for (String label : buttonLabels) {
            JButton button = createStyledButton(label);
            sidebar.add(button);
            
            if (label.equals("Profile")) {
                button.addActionListener(e -> {
                    UserProfile profile = new UserProfile(userEmail);
                    profile.setVisible(true);
                });  
            } 
            else if (label.equals("BMI Calculator")) {
                button.addActionListener(e -> {
                    BMICalculator calculator = new BMICalculator(userEmail, this);
                    calculator.setVisible(true);
                });
            } 
            else if (label.equals("Calorie Counter")) {
                button.addActionListener(e -> {
                    CalorieCounter counter = new CalorieCounter(userEmail, this);
                    counter.setVisible(true);
                });
            }   else if (label.equals("Daily Mood Log")) {
                button.addActionListener(e -> {
                    MoodLog moodlog = new MoodLog(userEmail);
                    moodlog.setVisible(true);
                });
             } else if (label.equals("Stress Level")) {
                button.addActionListener(e -> {
                    StressLevel stresslevel = new StressLevel(userEmail);
                    stresslevel.setVisible(true);
                });
            } else if (label.equals("Sleep Duration & Consistency")) {
                button.addActionListener(e -> {
                    SleepLogger sleeplogger = new SleepLogger(userEmail);
                    sleeplogger.setVisible(true);
                });
            }
            else if (label.equals("Water Intake Tracker")) {
                button.addActionListener(e -> {
                    WaterIntake waterintake = new WaterIntake(userEmail,this);
                    waterintake.setVisible(true);
                });
            }
            else if (label.equals("Medicine Reminder")) {
                 button.addActionListener(e -> {
                 MedicineReminder medicineReminder = new MedicineReminder(userEmail, this);
                 medicineReminder.setVisible(true);
               });
           }

             else {
                button.addActionListener(e -> 
                    JOptionPane.showMessageDialog(null, 
                        label + " Feature Coming Soon!", 
                        "Information", 
                        JOptionPane.INFORMATION_MESSAGE));
            }
        }

        JButton btnLogout = createStyledButton("Logout");
        btnLogout.setBackground(new Color(220, 20, 60));
        btnLogout.addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(null, 
                "Are you sure you want to logout?", 
                "Confirm Logout", 
                JOptionPane.YES_NO_OPTION);
            if (response == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginForm().setVisible(true);
            }
        });
        sidebar.add(btnLogout);

        return sidebar;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 115, 152));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFont(new Font("Arial", Font.BOLD, 12));
    
        if (text.equals("Logout")) {
            button.setHorizontalAlignment(SwingConstants.CENTER);
            button.setHorizontalTextPosition(SwingConstants.CENTER);
            button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        } else {
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setHorizontalTextPosition(SwingConstants.LEFT);
            button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        }
    
        final boolean[] isSelected = {false};
    
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                isSelected[0] = !isSelected[0];
                if (isSelected[0]) {
                    button.setBackground(Color.WHITE);
                    button.setForeground(TEXT_DARK);
                } else {
                    button.setBackground(new Color(0, 115, 152));
                    button.setForeground(Color.WHITE);
                }
            }
            
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!isSelected[0]) {
                    button.setBackground(new Color(249, 250, 251));
                    button.setForeground(TEXT_DARK);
                }
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!isSelected[0]) {
                    if (text.equals("Logout")) {
                        button.setBackground(new Color(220, 20, 60));
                    } else {
                        button.setBackground(new Color(0, 115, 152));
                    }
                    button.setForeground(Color.WHITE);
                }
            }
        });
        
        return button;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        
        JLabel title = new JLabel("Welcome to Your Health Dashboard", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 144, 255));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // Align to bottom-right
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(new Color(0, 115, 152));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorderPainted(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> refreshDashboard());

        bottomPanel.add(refreshButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH); // Add it to the bottom
        
        JTabbedPane tabbedPane = createTabbedPane(userEmail);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        return mainPanel;
    }

    private JTabbedPane createTabbedPane(String userEmail) {
        JTabbedPane tabbedPane = new JTabbedPane();

        // Initialize overviewPanel as class field
        overviewPanel = new JPanel(new GridLayout(3, 3, 20, 20));
        overviewPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        overviewPanel.setBackground(Color.WHITE);

        // Fetch Latest BMI Data
        String[] bmiData = BMIDataFetcher.getLatestBmiData(userEmail); 
        String[] moodData = MoodDataFetcher.getLatestMoodData(userEmail);
        String[] waterData = WaterIntakeDataFetcher.getLatestWaterData(userEmail);
        String[] calorieData = CalorieDataFetcher.getLatestCalorieData(userEmail);
        String nextMedicine = MedicineReminderFetcher.getNextMedicineReminder(userEmail);

        addMetricPanel(overviewPanel, "BMI Status", bmiData[0], bmiData[1],new Color(132, 189, 0));
        addMetricPanel(overviewPanel, "Water Intake", waterData[0], waterData[1], new Color(0, 172, 121));
        addMetricPanel(overviewPanel, "Sleep Duration", "7.5 hrs", "Goal: 8 hrs", new Color(255, 187, 0));
        addMetricPanel(overviewPanel, "Mood Status", moodData[0], moodData[1], new Color(178, 34, 34));
        addMetricPanel(overviewPanel, "Stress Level", "High", "Manage with relaxation", new Color(255, 69, 0));
        addMetricPanel(overviewPanel, "Calorie Intake", calorieData[0], calorieData[1], new Color(132, 189, 0));
        addMetricPanel(overviewPanel, "Exercise", "30 mins", "Goal: 45 mins", new Color(30, 144, 255));
        addMetricPanel(overviewPanel, "Blood Pressure", "120/80 mmHg", "Normal Range", new Color(139, 0, 139));
        addMetricPanel(overviewPanel, "Medicine Reminder", nextMedicine, "Today's upcoming medicine", new Color(0, 172, 121));
        // Analytics Panel
        JPanel analyticsPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        analyticsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        analyticsPanel.setBackground(Color.WHITE);
        
        addMetricPanel(analyticsPanel, "Weekly Progress", "75%", "Target: 100%", new Color(204, 204, 255));
        addMetricPanel(analyticsPanel, "Mood Trend", "Positive", "Last 7 days", new Color(255, 204, 229));
        addMetricPanel(analyticsPanel, "Stress Level", "Medium", "Managing well", new Color(255, 255, 204));
        addMetricPanel(analyticsPanel, "Activity Score", "82/100", "Above average", new Color(204, 255, 229));
        
       tabbedPane.addTab("Overview", overviewPanel);
       tabbedPane.addTab("Analytics", analyticsPanel);
        
       tabbedPane.setFont(new Font("Arial", Font.BOLD, 18));
       
        return tabbedPane;
    }
    

    private void addMetricPanel(JPanel parent, String title, String value, String subtitle, Color backgroundColor) {
    RoundedPanel panel = new RoundedPanel(25, backgroundColor); // 25px rounded corners
    panel.setLayout(new GridBagLayout()); // Use GridBagLayout for centering
    panel.setPreferredSize(new Dimension(200, 100)); // Adjust size as needed
    panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = GridBagConstraints.RELATIVE; // Stack elements vertically
    gbc.insets = new Insets(3, 0, 3, 0); // Add spacing
    gbc.anchor = GridBagConstraints.CENTER; // Ensure center alignment
    gbc.weighty = 1; // Distribute space evenly
    gbc.fill = GridBagConstraints.NONE;

    // Title Label (Centered)
    JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
    titleLabel.setForeground(Color.WHITE);

    // Value Label (Larger & Centered)
    JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
    valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
    valueLabel.setForeground(Color.WHITE);

    // Subtitle Label (Smaller & Centered)
    JLabel subtitleLabel = new JLabel(subtitle, SwingConstants.CENTER);
    subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
    subtitleLabel.setForeground(Color.WHITE);

    // Add components to panel
    panel.add(titleLabel, gbc);
    panel.add(valueLabel, gbc);
    panel.add(subtitleLabel, gbc);

    // Add rounded panel to parent
    parent.add(panel);
}


    // New method to update BMI metrics
    public void updateBMIMetrics(String userEmail) {
        String[] bmiData = BMIDataFetcher.getLatestBmiData(userEmail);
        SwingUtilities.invokeLater(() -> {
            boolean updated = false;
            for (Component comp : overviewPanel.getComponents()) {
                if (comp instanceof JPanel) {
                    JPanel panel = (JPanel) comp;
                    boolean isPanelUpdated = false;
                    
                    for (Component c : panel.getComponents()) {
                        if (c instanceof JLabel) {
                            JLabel label = (JLabel) c;
                            if (label.getText().equals("BMI Status")) {
                                // Found the BMI panel, now update its siblings
                                for (Component sibling : panel.getComponents()) {
                                    if (sibling instanceof JLabel) {
                                        JLabel siblingLabel = (JLabel) sibling;
                                        // Update value label (24pt font)
                                        if (siblingLabel.getFont().getSize() == 24) {
                                            siblingLabel.setText(bmiData[0]);
                                            isPanelUpdated = true;
                                        }
                                        // Update category label (12pt font)
                                        else if (siblingLabel.getFont().getSize() == 12) {
                                            siblingLabel.setText(bmiData[1]);
                                            isPanelUpdated = true;
                                        }
                                    }
                                }
                                break;
                            }
                        }
                    }
                    if (isPanelUpdated) {
                        updated = true;
                        panel.revalidate();
                        panel.repaint();
                    }
                }
            }
            
            if (updated) {
                overviewPanel.revalidate();
                overviewPanel.repaint();
                // Force the entire frame to refresh
                this.revalidate();
                this.repaint();
            }
        });
    }
    
    public void updateMoodMetrics(String userEmail) {
    String[] moodData = MoodDataFetcher.getLatestMoodData(userEmail);
    SwingUtilities.invokeLater(() -> {
        boolean updated = false;
        for (Component comp : overviewPanel.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                boolean isPanelUpdated = false;
                
                for (Component c : panel.getComponents()) {
                    if (c instanceof JLabel) {
                        JLabel label = (JLabel) c;
                        if (label.getText().equals("Mood Status")) {
                            // Found the Mood panel, now update its siblings
                            for (Component sibling : panel.getComponents()) {
                                if (sibling instanceof JLabel) {
                                    JLabel siblingLabel = (JLabel) sibling;
                                    // Update value label (24pt font)
                                    if (siblingLabel.getFont().getSize() == 24) {
                                        siblingLabel.setText(moodData[0]);
                                        isPanelUpdated = true;
                                    }
                                    // Update category label (12pt font)
                                    else if (siblingLabel.getFont().getSize() == 12) {
                                        siblingLabel.setText(moodData[1]);
                                        isPanelUpdated = true;
                                    }
                                }
                            }
                            break;
                        }
                    }
                }
                if (isPanelUpdated) {
                    updated = true;
                    panel.revalidate();
                    panel.repaint();
                }
            }
        }
        
        if (updated) {
            overviewPanel.revalidate();
            overviewPanel.repaint();
            this.revalidate();
            this.repaint();
        }
    });
}
    
    public void updateWaterIntakeMetrics(String userEmail) {
    SwingUtilities.invokeLater(() -> {
        String[] waterData = WaterIntakeDataFetcher.getLatestWaterData(userEmail);
        
        for (Component comp : overviewPanel.getComponents()) {
            if (comp instanceof RoundedPanel) {
                for (Component c : ((RoundedPanel) comp).getComponents()) {
                    if (c instanceof JLabel) {
                        JLabel label = (JLabel) c;
                        if (label.getText().equals("Water Intake")) {
                            // Update the value and subtitle labels
                            Container panel = label.getParent();
                            for (Component sibling : panel.getComponents()) {
                                if (sibling instanceof JLabel) {
                                    JLabel siblingLabel = (JLabel) sibling;
                                    // Update value label (22pt font)
                                    if (siblingLabel.getFont().getSize() == 22) {
                                        siblingLabel.setText(waterData[0]);
                                    }
                                    // Update subtitle label (12pt font)
                                    else if (siblingLabel.getFont().getSize() == 12) {
                                        siblingLabel.setText(waterData[1]);
                                    }
                                }
                            }
                            panel.revalidate();
                            panel.repaint();
                            break;
                        }
                    }
                }
            }
        }
        overviewPanel.revalidate();
        overviewPanel.repaint();
    });
}
    
    public void updateCalorieMetrics(String userEmail) {
    String[] calorieData = CalorieDataFetcher.getLatestCalorieData(userEmail);

    SwingUtilities.invokeLater(() -> {
        for (Component comp : overviewPanel.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                boolean isUpdated = false;

                for (Component c : panel.getComponents()) {
                    if (c instanceof JLabel) {
                        JLabel label = (JLabel) c;
                        if (label.getText().equals("Calorie Intake")) {
                            for (Component sibling : panel.getComponents()) {
                                if (sibling instanceof JLabel) {
                                    JLabel siblingLabel = (JLabel) sibling;
                                    if (siblingLabel.getFont().getSize() == 22) {
                                        siblingLabel.setText(calorieData[0]);
                                        isUpdated = true;
                                    } else if (siblingLabel.getFont().getSize() == 12) {
                                        siblingLabel.setText(calorieData[1]);
                                        isUpdated = true;
                                    }
                                }
                            }
                            break;
                        }
                    }
                }

                if (isUpdated) {
                    panel.revalidate();
                    panel.repaint();
                }
            }
        }

        overviewPanel.revalidate();
        overviewPanel.repaint();
        this.revalidate();
        this.repaint();
    });
  }
    
    
    private void updateMedicineReminder(String userEmail) {
    String nextMedicine = MedicineReminderFetcher.getNextMedicineReminder(userEmail);

    SwingUtilities.invokeLater(() -> {
        for (Component comp : overviewPanel.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                boolean isUpdated = false;

                for (Component c : panel.getComponents()) {
                    if (c instanceof JLabel) {
                        JLabel label = (JLabel) c;
                        if (label.getText().equals("Medicine Reminder")) {
                            for (Component sibling : panel.getComponents()) {
                                if (sibling instanceof JLabel) {
                                    JLabel siblingLabel = (JLabel) sibling;
                                    if (siblingLabel.getFont().getSize() == 22) {
                                        siblingLabel.setText(nextMedicine);
                                        isUpdated = true;
                                    }
                                }
                            }
                            break;
                        }
                    }
                }

                if (isUpdated) {
                    panel.revalidate();
                    panel.repaint();
                }
            }
        }
        
        overviewPanel.revalidate();
        overviewPanel.repaint();
    });
}


    // Helper method to update metric values
    private void updateMetricValues(JPanel panel, String value, String subtitle) {
        Component[] components = panel.getComponents();
        for (int i = 0; i < components.length; i++) {
            if (components[i] instanceof JLabel) {
                JLabel label = (JLabel) components[i];
                if (label.getFont().getSize() == 24) { // Value label
                    label.setText(value);
                } else if (label.getFont().getSize() == 12) { // Subtitle label
                    label.setText(subtitle);
                }
            }
        }
    }
    private void refreshDashboard() {
    // Fetch and update all metrics
    updateWaterIntakeMetrics(userEmail);
    updateBMIMetrics(userEmail);
    updateMoodMetrics(userEmail);
    updateCalorieMetrics(userEmail);

    // Show a confirmation message (optional)
    JOptionPane.showMessageDialog(this, "Dashboard refreshed successfully!", "Refresh", JOptionPane.INFORMATION_MESSAGE);
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new Dashboard("test@example.com").setVisible(true);
        });
    }
}