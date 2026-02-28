package service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class APIConfig {
    private static final String CONFIG_FILE = "/config.properties";
    private static Properties properties = new Properties();
    
    static {
        System.out.println("🔍 Looking for config.properties...");
        
        // Print current directory
        System.out.println("Current directory: " + System.getProperty("user.dir"));
        
        // Try to load from classpath
        try (InputStream input = APIConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                System.out.println("❌ config.properties not found in classpath!");
                System.out.println("Search path: " + APIConfig.class.getResource(CONFIG_FILE));
                
                // Try without leading slash
                try (InputStream input2 = APIConfig.class.getResourceAsStream("config.properties")) {
                    if (input2 == null) {
                        System.out.println("❌ Also not found without slash");
                    } else {
                        System.out.println("✅ Found without slash!");
                        properties.load(input2);
                    }
                }
            } else {
                System.out.println("✅ config.properties found successfully!");
                properties.load(input);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        
        // Print loaded properties (without showing password)
        System.out.println("📋 Properties loaded:");
        System.out.println("  openweather.api.key: " + properties.getProperty("openweather.api.key", "NOT SET"));
        System.out.println("  openweather.api.url: " + properties.getProperty("openweather.api.url", "NOT SET"));
        System.out.println("  db.url: " + properties.getProperty("db.url", "NOT SET"));
        System.out.println("  db.username: " + properties.getProperty("db.username", "NOT SET"));
        System.out.println("  db.password: " + (properties.getProperty("db.password") != null ? "✓ SET" : "❌ NOT SET"));
        
        // Set default values if properties are empty
        if (properties.isEmpty()) {
            System.out.println("⚠️ Using default values");
            properties.setProperty("openweather.api.key", "YOUR_API_KEY_HERE");
            properties.setProperty("openweather.api.url", "https://api.openweathermap.org/data/2.5");
            properties.setProperty("db.url", "jdbc:mysql://localhost:3306/env_monitoring?useSSL=false&serverTimezone=UTC");
            properties.setProperty("db.username", "root");
            properties.setProperty("db.password", "");
        }
    }
    
    public static String getWeatherApiKey() {
        return properties.getProperty("openweather.api.key", "YOUR_API_KEY_HERE");
    }
    
    public static String getWeatherApiUrl() {
        return properties.getProperty("openweather.api.url", "https://api.openweathermap.org/data/2.5");
    }
    
    public static String getDbUrl() {
        return properties.getProperty("db.url", "jdbc:mysql://localhost:3306/env_monitoring?useSSL=false&serverTimezone=UTC");
    }
    
    public static String getDbUsername() {
        return properties.getProperty("db.username", "root");
    }
    
    public static String getDbPassword() {
        return properties.getProperty("db.password", "");
    }
}