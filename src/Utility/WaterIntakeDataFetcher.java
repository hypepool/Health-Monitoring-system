package Utility;

import Utilities.DatabaseConnector;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WaterIntakeDataFetcher {
    private static final Logger LOGGER = Logger.getLogger(WaterIntakeDataFetcher.class.getName());

    public static String[] getLatestWaterData(String userEmail) {
        String[] result = {"0 ml", "No goal set"};
        String query = "SELECT w.amount_ml, w.water_goal FROM water_intake w " +
                       "WHERE w.email = ? AND DATE(w.intake_date) = CURRENT_DATE()";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, userEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int dailyIntake = rs.getInt("amount_ml");
                    int waterGoal = rs.getInt("water_goal");
                    int pct = waterGoal > 0 ? (dailyIntake * 100) / waterGoal : 0;
                    result[0] = dailyIntake + " ml";
                    result[1] = pct + "% of " + waterGoal + " ml goal";
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error fetching water intake data", e);
            result[0] = "Error";
            result[1] = "Database error";
        }
        return result;
    }
}
