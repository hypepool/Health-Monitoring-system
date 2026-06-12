package Utility;

import Utilities.DatabaseConnector;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BMIDataFetcher {
    private static final Logger LOGGER = Logger.getLogger(BMIDataFetcher.class.getName());

    public static String[] getLatestBmiData(String userEmail) {
        String[] bmiData = {"N/A", "No Data"};
        String query = "SELECT bmi_value, bmi_category FROM bmi_records WHERE email = ? " +
                       "ORDER BY measurement_date DESC, created_at DESC LIMIT 1";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, userEmail);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    bmiData[0] = String.format("%.1f", rs.getDouble("bmi_value"));
                    bmiData[1] = rs.getString("bmi_category");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error fetching BMI data", e);
        }
        return bmiData;
    }
}
