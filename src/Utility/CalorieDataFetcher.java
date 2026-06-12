package Utility;

import Utilities.DatabaseConnector;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CalorieDataFetcher {
    private static final Logger LOGGER = Logger.getLogger(CalorieDataFetcher.class.getName());

    public static String[] getLatestCalorieData(String userEmail) {
        String[] calorieData = {"0 kcal", "Daily Goal: 2000 kcal"};

        try (Connection conn = DatabaseConnector.connect()) {
            int dailyGoal = 2000;
            try (PreparedStatement goalStmt = conn.prepareStatement(
                    "SELECT calorie_goal FROM user_preferences WHERE user_email = ?")) {
                goalStmt.setString(1, userEmail);
                try (ResultSet goalRs = goalStmt.executeQuery()) {
                    if (goalRs.next()) dailyGoal = goalRs.getInt("calorie_goal");
                }
            }

            double consumedCalories = 0;
            try (PreparedStatement consumedStmt = conn.prepareStatement(
                    "SELECT SUM(total_calories) as consumed FROM user_calories " +
                    "WHERE user_email = ? AND DATE(entry_date) = CURRENT_DATE")) {
                consumedStmt.setString(1, userEmail);
                try (ResultSet consumedRs = consumedStmt.executeQuery()) {
                    if (consumedRs.next()) consumedCalories = consumedRs.getDouble("consumed");
                }
            }

            calorieData[0] = String.format("%.0f kcal", consumedCalories);
            calorieData[1] = String.format("Daily Goal: %,d kcal", dailyGoal);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error fetching calorie data", e);
        }
        return calorieData;
    }
}
