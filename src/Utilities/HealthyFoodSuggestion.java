package Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class HealthyFoodSuggestion extends JFrame {
    private JComboBox<String> mealTypeDropdown;
    private JComboBox<String> dietaryPreferenceDropdown;
    private JButton getSuggestionButton, viewHistoryButton;
    private JTextArea suggestionArea;
    private Connection con;
    private int userId;
    private final Map<String, String[]> foodSuggestions;

    public HealthyFoodSuggestion(String userEmail) {
        setTitle("Healthy Food Suggestions");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Initialize food suggestions
        foodSuggestions = initializeFoodSuggestions();

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        // Title
        JLabel lblTitle = new JLabel("Healthy Food Suggestion System");
        lblTitle.setBounds(30, 20, 540, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(30, 144, 255));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblTitle);

        // Meal Type Selection
        JLabel lblMealType = new JLabel("Meal Type:");
        lblMealType.setBounds(50, 70, 100, 25);
        lblMealType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblMealType);

        String[] mealTypes = {"Breakfast", "Lunch", "Dinner", "Snack"};
        mealTypeDropdown = new JComboBox<>(mealTypes);
        mealTypeDropdown.setBounds(180, 70, 350, 30);
        mealTypeDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(mealTypeDropdown);

        // Dietary Preference
        JLabel lblDietaryPref = new JLabel("Dietary Preference:");
        lblDietaryPref.setBounds(50, 120, 120, 25);
        lblDietaryPref.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblDietaryPref);

        String[] preferences = {"Regular", "Vegetarian", "Vegan", "Low-Carb", "Gluten-Free"};
        dietaryPreferenceDropdown = new JComboBox<>(preferences);
        dietaryPreferenceDropdown.setBounds(180, 120, 350, 30);
        dietaryPreferenceDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(dietaryPreferenceDropdown);

        // Get Suggestion Button
        getSuggestionButton = new JButton("Get Suggestion");
        getSuggestionButton.setBounds(100, 170, 180, 40);
        getSuggestionButton.setBackground(new Color(52, 152, 219));
        getSuggestionButton.setForeground(Color.BLACK);
        getSuggestionButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        getSuggestionButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        getSuggestionButton.setFocusPainted(false);
        getSuggestionButton.addActionListener(e -> generateSuggestion());
        panel.add(getSuggestionButton);

        // View History Button
        viewHistoryButton = new JButton("View History");
        viewHistoryButton.setBounds(300, 170, 180, 40);
        viewHistoryButton.setBackground(new Color(52, 152, 219));
        viewHistoryButton.setForeground(Color.BLACK);
        viewHistoryButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        viewHistoryButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewHistoryButton.setFocusPainted(false);
        viewHistoryButton.addActionListener(e -> viewSuggestionHistory());
        panel.add(viewHistoryButton);

        // Suggestion Area
        JLabel lblSuggestion = new JLabel("Suggested Meals and Nutrition Information:");
        lblSuggestion.setBounds(50, 230, 300, 25);
        lblSuggestion.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblSuggestion);

        suggestionArea = new JTextArea();
        suggestionArea.setEditable(false);
        suggestionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        suggestionArea.setLineWrap(true);
        suggestionArea.setWrapStyleWord(true);
        suggestionArea.setBackground(new Color(245, 245, 245));
        suggestionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JScrollPane scrollPane = new JScrollPane(suggestionArea);
        scrollPane.setBounds(50, 260, 480, 350);
        panel.add(scrollPane);

        add(panel);
        initializeUser(userEmail);
    }

    private Map<String, String[]> initializeFoodSuggestions() {
        Map<String, String[]> suggestions = new HashMap<>();
        
        // Breakfast suggestions
        suggestions.put("Breakfast_Regular", new String[]{
            "Oatmeal with fruits and nuts\nCalories: 300-350\nProtein: 10g\nFiber: 8g",
            "Whole grain toast with eggs and avocado\nCalories: 400-450\nProtein: 15g\nHealthy fats: 20g",
            "Greek yogurt parfait\nCalories: 250-300\nProtein: 12g\nCalcium: 20% DV"
        });
        
        suggestions.put("Breakfast_Vegetarian", new String[]{
            "Overnight oats with almond milk and berries\nCalories: 280-320\nProtein: 8g\nFiber: 7g",
            "Smoothie bowl with granola and seeds\nCalories: 350-400\nProtein: 12g\nVitamin C: 80% DV",
            "Whole grain pancakes with fruit compote\nCalories: 400-450\nProtein: 10g\nFiber: 6g"
        });

        suggestions.put("Lunch_Regular", new String[]{
            "Grilled chicken salad with quinoa\nCalories: 400-450\nProtein: 30g\nFiber: 8g",
            "Turkey and avocado wrap\nCalories: 450-500\nProtein: 25g\nHealthy fats: 15g",
            "Tuna sandwich with vegetables\nCalories: 350-400\nProtein: 20g\nOmega-3: 1000mg"
        });

        suggestions.put("Dinner_Regular", new String[]{
            "Baked salmon with roasted vegetables\nCalories: 450-500\nProtein: 35g\nOmega-3: 2000mg",
            "Lean beef stir-fry with brown rice\nCalories: 500-550\nProtein: 30g\nIron: 30% DV",
            "Grilled chicken with sweet potato\nCalories: 400-450\nProtein: 35g\nVitamin A: 100% DV"
        });
        
        // Add more meal suggestions for different types and preferences
        return suggestions;
    }

    private void initializeUser(String userEmail) {
        try {
            // Use DatabaseConnector to get connection
            con = DatabaseConnector.connect();
            if (con != null) {
                PreparedStatement pst = con.prepareStatement("SELECT user_id FROM users WHERE email = ?");
                pst.setString(1, userEmail);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    userId = rs.getInt("user_id");
                } else {
                    JOptionPane.showMessageDialog(this, "User not found!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error initializing user: " + e.getMessage());
        }
    }

    private void generateSuggestion() {
        String mealType = (String) mealTypeDropdown.getSelectedItem();
        String dietaryPreference = (String) dietaryPreferenceDropdown.getSelectedItem();
        
        // Generate suggestion based on selections
        String suggestion = generateFoodSuggestion(mealType, dietaryPreference);
        
        // Save suggestion to database
        try {
            if (con != null) {
                PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO food_suggestions (user_id, meal_type, dietary_preference, suggestion, date) " +
                    "VALUES (?, ?, ?, ?, NOW())"
                );
                pst.setInt(1, userId);
                pst.setString(2, mealType);
                pst.setString(3, dietaryPreference);
                pst.setString(4, suggestion);
                pst.executeUpdate();
                
                // Display the suggestion
                displaySuggestion(suggestion);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error saving suggestion: " + e.getMessage());
        }
    }

    private String generateFoodSuggestion(String mealType, String dietaryPreference) {
        String key = mealType + "_" + dietaryPreference;
        String[] options = foodSuggestions.get(key);
        
        if (options == null || options.length == 0) {
            return "No specific suggestions available for " + mealType + " with " + dietaryPreference + " preference.\n\n" +
                   "General healthy eating tips:\n" +
                   "- Include plenty of vegetables\n" +
                   "- Choose whole grains\n" +
                   "- Include lean protein sources\n" +
                   "- Stay hydrated\n" +
                   "- Control portion sizes";
        }
        
        // Randomly select a suggestion
        return options[(int)(Math.random() * options.length)];
    }

    private void viewSuggestionHistory() {
        try {
            if (con != null) {
                PreparedStatement pst = con.prepareStatement(
                    "SELECT meal_type, dietary_preference, suggestion, date " +
                    "FROM food_suggestions " +
                    "WHERE user_id = ? " +
                    "ORDER BY date DESC LIMIT 10"
                );
                pst.setInt(1, userId);
                ResultSet rs = pst.executeQuery();

                StringBuilder history = new StringBuilder();
                history.append("Recent Food Suggestions:\n\n");

                while (rs.next()) {
                    history.append("Date: ").append(rs.getString("date")).append("\n");
                    history.append("Meal: ").append(rs.getString("meal_type")).append("\n");
                    history.append("Preference: ").append(rs.getString("dietary_preference")).append("\n");
                    history.append("Suggestion: ").append(rs.getString("suggestion")).append("\n");
                    history.append("----------------------------------------\n");
                }

                displaySuggestion(history.toString());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error fetching history: " + e.getMessage());
        }
    }

    private void displaySuggestion(String suggestion) {
        suggestionArea.setText(suggestion);
        suggestionArea.setCaretPosition(0);
    }

    // Clean up resources when closing the window
    @Override
    public void dispose() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
        super.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new HealthyFoodSuggestion("test@example.com").setVisible(true);
        });
    }
}
