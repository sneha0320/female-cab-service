import java.sql.*;

public class TestDB {
    public static void main(String[] args) {
        System.out.println("Testing Database Connection...");
        
        String url = "jdbc:mysql://localhost:3306/";
        String user = "root";
        String password = "root"; // CHANGE THIS TO YOUR MYSQL PASSWORD
        
        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✓ Driver loaded");
            
            // Connect
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✓ Connected to MySQL!");
            
            // Show databases
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SHOW DATABASES");
            System.out.println("\nDatabases:");
            while (rs.next()) {
                System.out.println("  - " + rs.getString(1));
            }
            
            conn.close();
            System.out.println("\n✓ Database test passed!");
            
        } catch (ClassNotFoundException e) {
            System.out.println("✗ Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("✗ Connection failed: " + e.getMessage());
            System.out.println("\nTroubleshooting:");
            System.out.println("1. Check if password is correct");
            System.out.println("2. Make sure MySQL is running");
            System.out.println("3. Check if user 'root' exists");
        }
    }
}