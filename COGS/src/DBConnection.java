import java.sql.*;

public class DBConnection {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/cogs";
    private static final String USER = "root";
    private static final String PASSWORD = "1234"; // based ony your MySQL password. Phil - 1234, Basti - pw

    public static Connection getConnection() throws SQLException {
        return (Connection) DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
