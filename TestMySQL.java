import java.sql.*;

public class TestMySQL {
    public static void main(String[] args) {
        System.out.println("Testing MySQL Connection...");
        
        String url = "jdbc:mysql://localhost:3306/female_cab_service?useSSL=false&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "root"; // CHANGE THIS TO YOUR MYSQL PASSWORD
        
        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✓ MySQL JDBC Driver loaded!");
            
            // Connect
            System.out.println("Attempting to connect to database...");
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✓ Connected to MySQL successfully!");
            
            // Check database
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT DATABASE()");
            if (rs.next()) {
                System.out.println("✓ Current database: " + rs.getString(1));
            }
            
            // Check tables
            rs = stmt.executeQuery("SHOW TABLES");
            System.out.println("\nTables in database:");
            while (rs.next()) {
                System.out.println("  - " + rs.getString(1));
            }
            
            conn.close();
            System.out.println("\n✓ All tests passed! Database is working.");
            
        } catch (ClassNotFoundException e) {
            System.out.println("✗ MySQL JDBC Driver not found!");
            System.out.println("Make sure mysql-connector-j-9.6.0.jar is in the lib folder");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("✗ Database connection failed!");
            System.out.println("Error: " + e.getMessage());
            System.out.println("\nPossible issues:");
            System.out.println("1. Wrong password - Check your MySQL password");
            System.out.println("2. Database 'female_cab_service' doesn't exist");
            System.out.println("3. MySQL service not running");
            e.printStackTrace();
        }
    }
}