package finance; 

import java.sql.*;

public class DBConnection {
    private static final String DB_PATH = "FinanceTracker.accdb"; // In project root

    public static Connection getConnection() {
        try {
            // UCanAccess JDBC URL – points to .accdb in current directory
            String url = "jdbc:ucanaccess://" + System.getProperty("user.dir") + "/" + DB_PATH;
            return DriverManager.getConnection(url);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Database connection failed. Ensure .accdb and lib JARs are in place.");
            return null;
        }
    }
}