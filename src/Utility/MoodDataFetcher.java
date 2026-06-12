package Utility;

import Utilities.DatabaseConnector;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MoodDataFetcher {
    private static final Logger LOGGER = Logger.getLogger(MoodDataFetcher.class.getName());

    public static String[] getLatestMoodData(String userEmail) {
        String[] moodData = {"No Data", "No recent logs"};

        try (Connection con = DatabaseConnector.connect()) {
            int userId = fetchUserId(con, userEmail);
            if (userId < 0) return moodData;

            String currentMood = fetchLatestMood(con, userId);
            if (currentMood == null) return moodData;
            moodData[0] = currentMood;

            moodData[1] = fetchWeeklyPercentage(con, userId, currentMood);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error fetching mood data", e);
        }
        return moodData;
    }

    private static int fetchUserId(Connection con, String email) throws SQLException {
        try (PreparedStatement stmt = con.prepareStatement("SELECT user_id FROM users WHERE email = ?")) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("user_id") : -1;
            }
        }
    }

    private static String fetchLatestMood(Connection con, int userId) throws SQLException {
        try (PreparedStatement stmt = con.prepareStatement(
                "SELECT mood FROM mood_log WHERE user_id = ? ORDER BY date DESC LIMIT 1")) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getString("mood") : null;
            }
        }
    }

    private static String fetchWeeklyPercentage(Connection con, int userId, String mood) throws SQLException {
        int moodCount = 0;
        try (PreparedStatement stmt = con.prepareStatement(
                "SELECT COUNT(*) FROM mood_log WHERE user_id = ? AND mood = ? " +
                "AND date >= DATE_SUB(NOW(), INTERVAL 7 DAY)")) {
            stmt.setInt(1, userId);
            stmt.setString(2, mood);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) moodCount = rs.getInt(1);
            }
        }

        try (PreparedStatement stmt = con.prepareStatement(
                "SELECT COUNT(*) FROM mood_log WHERE user_id = ? AND date >= DATE_SUB(NOW(), INTERVAL 7 DAY)")) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt(1);
                    if (total > 0) {
                        return String.format("%.1f%% this week", (moodCount * 100.0) / total);
                    }
                }
            }
        }
        return "No recent logs";
    }

    public static String getMoodEmoji(String mood) {
        return switch (mood.toLowerCase()) {
            case "happy"   -> "😊";
            case "sad"     -> "😢";
            case "anxious" -> "😰";
            case "excited" -> "🤗";
            case "neutral" -> "😐";
            case "stressed"-> "😫";
            default        -> "";
        };
    }

    public static String getMoodAnalysis(String mood, double percentage) {
        if (percentage > 70) {
            return switch (mood.toLowerCase()) {
                case "happy"   -> "Great week! Keep it up!";
                case "sad"     -> "Consider talking to someone";
                case "anxious" -> "Try some relaxation techniques";
                case "excited" -> "Fantastic energy levels!";
                case "neutral" -> "Maintaining balance";
                case "stressed"-> "Take time for self-care";
                default        -> "Status normal";
            };
        }
        return "Mixed moods this week";
    }
}
