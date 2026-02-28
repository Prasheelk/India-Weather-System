package database;

import service.APIConfig;
import java.sql.*;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private String url = "jdbc:mysql://localhost:3306/";
    private String databaseName = "env_monitoring";
    
    private DatabaseConnection() {
        initializeDatabase();
    }
    
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    private void initializeDatabase() {
        try {
            // Get credentials from APIConfig
            String username = APIConfig.getDbUsername();
            String password = APIConfig.getDbPassword();
            
            System.out.println("🔌 Connecting to MySQL with:");
            System.out.println("  URL: " + url);
            System.out.println("  Database: " + databaseName);
            System.out.println("  Username: " + username);
            System.out.println("  Password: " + (password.isEmpty() ? "EMPTY" : "✓ SET (" + "*".repeat(password.length()) + ")"));
            
            // First, connect to MySQL server (without database)
            Connection tempConn = DriverManager.getConnection(url, username, password);
            System.out.println("✅ Connected to MySQL server successfully");
            
            // Create database if it doesn't exist
            Statement stmt = tempConn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + databaseName);
            System.out.println("✅ Database checked/created: " + databaseName);
            
            stmt.close();
            tempConn.close();
            
            // Now connect to our specific database
            connection = DriverManager.getConnection(url + databaseName, username, password);
            System.out.println("✅ Connected to database: " + databaseName);
            
            // Create tables
            createTables();
            
        } catch (SQLException e) {
            System.out.println("❌ Database connection error: " + e.getMessage());
            System.out.println("❌ Error Code: " + e.getErrorCode());
            System.out.println("❌ SQL State: " + e.getSQLState());
            e.printStackTrace();
        }
    }
    
    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();
        
        // Create cities table
        String createCitiesTable = "CREATE TABLE IF NOT EXISTS cities (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "name VARCHAR(100) NOT NULL, " +
            "country VARCHAR(100) NOT NULL, " +
            "latitude DOUBLE NOT NULL, " +
            "longitude DOUBLE NOT NULL, " +
            "population INT, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";
        stmt.execute(createCitiesTable);
        System.out.println("✅ Cities table ready");
        
        // Create weather_data table
        String createWeatherTable = "CREATE TABLE IF NOT EXISTS weather_data (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "city_id INT NOT NULL, " +
            "temperature DOUBLE NOT NULL, " +
            "feels_like DOUBLE, " +
            "humidity DOUBLE, " +
            "pressure DOUBLE, " +
            "wind_speed DOUBLE, " +
            "wind_direction VARCHAR(10), " +
            "weather_condition VARCHAR(50), " +
            "weather_description VARCHAR(100), " +
            "clouds DOUBLE, " +
            "visibility DOUBLE, " +
            "uv_index DOUBLE, " +
            "sunrise TIMESTAMP, " +
            "sunset TIMESTAMP, " +
            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (city_id) REFERENCES cities(id)" +
            ")";
        stmt.execute(createWeatherTable);
        System.out.println("✅ Weather table ready");
        
        // Create environmental_data table
        String createEnvironmentalTable = "CREATE TABLE IF NOT EXISTS environmental_data (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "city_id INT NOT NULL, " +
            "aqi DOUBLE, " +
            "pm25 DOUBLE, " +
            "pm10 DOUBLE, " +
            "ozone DOUBLE, " +
            "nitrogen_dioxide DOUBLE, " +
            "sulfur_dioxide DOUBLE, " +
            "carbon_monoxide DOUBLE, " +
            "deforestation_risk DOUBLE, " +
            "glacier_melt_rate DOUBLE, " +
            "sea_level_rise DOUBLE, " +
            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (city_id) REFERENCES cities(id)" +
            ")";
        stmt.execute(createEnvironmentalTable);
        System.out.println("✅ Environmental table ready");
        
        stmt.close();
    }
    
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("🔄 Reconnecting to database...");
                String username = APIConfig.getDbUsername();
                String password = APIConfig.getDbPassword();
                connection = DriverManager.getConnection(url + databaseName, username, password);
                System.out.println("✅ Reconnected successfully");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting connection: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Database connection closed");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error closing connection: " + e.getMessage());
            e.printStackTrace();
        }
    }
}