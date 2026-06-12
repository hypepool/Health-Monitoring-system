package Utilities;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseConnector {
    private static final Logger LOGGER = Logger.getLogger(DatabaseConnector.class.getName());

    private static final String url;
    private static final String user;
    private static final String password;

    static {
        Properties props = new Properties();
        String loadedUrl = "jdbc:mysql://localhost:3306/health_monitoring";
        String loadedUser = "root";
        String loadedPassword = "";

        try (InputStream in = DatabaseConnector.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
                loadedUrl = props.getProperty("db.url", loadedUrl);
                loadedUser = props.getProperty("db.user", loadedUser);
                loadedPassword = props.getProperty("db.password", loadedPassword);
            } else {
                LOGGER.warning("db.properties not found on classpath; using default connection settings");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load db.properties", e);
        }

        url = loadedUrl;
        user = loadedUser;
        password = loadedPassword;
    }

    public static Connection connect() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Database connection failed", ex);
            javax.swing.JOptionPane.showMessageDialog(null,
                "Cannot connect to the database.\n\n" +
                "Check that MySQL is running and that the credentials in\n" +
                "db.properties are correct.\n\nDetails: " + ex.getMessage(),
                "Database Connection Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
