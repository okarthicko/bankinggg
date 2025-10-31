import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/bankdb";
    private static final String USER = "postgres"; // your pgAdmin username
    private static final String PASSWORD = "newpass1"; // replace this with your password

    public static Connection getConnection() {
        try {
            Class.forName("org.postgresql.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connected to PostgreSQL database!");
            return conn;
        } catch (Exception e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
            return null;
        }
    }
}
