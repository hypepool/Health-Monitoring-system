package Utility;

import Utilities.DatabaseConnector;
import java.sql.*;
import java.time.LocalTime;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MedicineReminderFetcher {
    private static final Logger LOGGER = Logger.getLogger(MedicineReminderFetcher.class.getName());

    public static String getNextMedicineReminder(String userEmail) {
        String sql = "SELECT mr.medicine_name, mr.time " +
                     "FROM medicine_reminders mr " +
                     "JOIN users u ON mr.user_id = u.user_id " +
                     "WHERE u.email = ? AND mr.time >= ? " +
                     "ORDER BY mr.time ASC LIMIT 1";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            pstmt.setString(2, LocalTime.now().toString().substring(0, 5));
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("medicine_name") + " at " + rs.getString("time");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error fetching medicine reminder", e);
        }
        return "No medicine today";
    }
}
