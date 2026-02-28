package database;

import model.City;
import model.WeatherData;
import model.EnvironmentalData;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// This class handles all database operations
public class DataDAO {
    private DatabaseConnection dbConnection;
    
    public DataDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    // ==================== CITY OPERATIONS ====================
    
    // Add a new city to database
    public boolean addCity(City city) {
        String sql = "INSERT INTO cities (name, country, latitude, longitude, population) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, city.getName());
            pstmt.setString(2, city.getCountry());
            pstmt.setDouble(3, city.getLatitude());
            pstmt.setDouble(4, city.getLongitude());
            pstmt.setInt(5, city.getPopulation());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    city.setId(rs.getInt(1));
                }
                System.out.println("City added: " + city.getName());
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Error adding city: " + e.getMessage());
        }
        return false;
    }
    
    // Get all cities from database
    public List<City> getAllCities() {
        List<City> cities = new ArrayList<>();
        String sql = "SELECT * FROM cities ORDER BY name";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                City city = new City(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("country"),
                    rs.getDouble("latitude"),
                    rs.getDouble("longitude"),
                    rs.getInt("population")
                );
                cities.add(city);
            }
            System.out.println("Loaded " + cities.size() + " cities from database");
            
        } catch (SQLException e) {
            System.out.println("Error getting cities: " + e.getMessage());
        }
        return cities;
    }
    
    // Get city by ID
    public City getCityById(int id) {
        String sql = "SELECT * FROM cities WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new City(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("country"),
                    rs.getDouble("latitude"),
                    rs.getDouble("longitude"),
                    rs.getInt("population")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error getting city: " + e.getMessage());
        }
        return null;
    }
    
    // ==================== WEATHER DATA OPERATIONS ====================
    
    // Save weather data to database
    public boolean saveWeatherData(WeatherData data) {
        String sql = "INSERT INTO weather_data (city_id, temperature, feels_like, humidity, " +
            "pressure, wind_speed, wind_direction, weather_condition, weather_description, " +
            "clouds, visibility, uv_index, sunrise, sunset) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, data.getCityId());
            pstmt.setDouble(2, data.getTemperature());
            pstmt.setDouble(3, data.getFeelsLike());
            pstmt.setDouble(4, data.getHumidity());
            pstmt.setDouble(5, data.getPressure());
            pstmt.setDouble(6, data.getWindSpeed());
            pstmt.setString(7, data.getWindDirection());
            pstmt.setString(8, data.getWeatherCondition());
            pstmt.setString(9, data.getWeatherDescription());
            pstmt.setDouble(10, data.getClouds());
            pstmt.setDouble(11, data.getVisibility());
            pstmt.setDouble(12, data.getUvIndex());
            pstmt.setTimestamp(13, Timestamp.valueOf(data.getSunrise()));
            pstmt.setTimestamp(14, Timestamp.valueOf(data.getSunset()));
            
            boolean result = pstmt.executeUpdate() > 0;
            if (result) {
                System.out.println("Weather data saved for city ID: " + data.getCityId());
            }
            return result;
            
        } catch (SQLException e) {
            System.out.println("Error saving weather data: " + e.getMessage());
        }
        return false;
    }
    
    // Get latest weather data for a city
    public WeatherData getLatestWeatherData(int cityId) {
        String sql = "SELECT * FROM weather_data WHERE city_id = ? ORDER BY timestamp DESC LIMIT 1";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, cityId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                City city = getCityById(cityId);
                if (city != null) {
                    WeatherData data = new WeatherData(
                        cityId,
                        city.getName(),
                        rs.getDouble("temperature"),
                        rs.getDouble("feels_like"),
                        rs.getDouble("humidity"),
                        rs.getDouble("pressure"),
                        rs.getDouble("wind_speed"),
                        rs.getString("wind_direction"),
                        rs.getString("weather_condition"),
                        rs.getString("weather_description"),
                        rs.getDouble("clouds"),
                        rs.getDouble("visibility"),
                        rs.getDouble("uv_index"),
                        rs.getTimestamp("sunrise").toLocalDateTime(),
                        rs.getTimestamp("sunset").toLocalDateTime()
                    );
                    data.setId(rs.getInt("id"));
                    data.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                    return data;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting weather data: " + e.getMessage());
        }
        return null;
    }
    
    // ==================== ENVIRONMENTAL DATA OPERATIONS ====================
    
    // Save environmental data to database
    public boolean saveEnvironmentalData(EnvironmentalData data) {
        String sql = "INSERT INTO environmental_data (city_id, aqi, pm25, pm10, ozone, " +
            "nitrogen_dioxide, sulfur_dioxide, carbon_monoxide, " +
            "deforestation_risk, glacier_melt_rate, sea_level_rise) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, data.getCityId());
            pstmt.setDouble(2, data.getAqi());
            pstmt.setDouble(3, data.getPm25());
            pstmt.setDouble(4, data.getPm10());
            pstmt.setDouble(5, data.getOzone());
            pstmt.setDouble(6, data.getNitrogenDioxide());
            pstmt.setDouble(7, data.getSulfurDioxide());
            pstmt.setDouble(8, data.getCarbonMonoxide());
            pstmt.setDouble(9, data.getDeforestationRisk());
            pstmt.setDouble(10, data.getGlacierMeltRate());
            pstmt.setDouble(11, data.getSeaLevelRise());
            
            boolean result = pstmt.executeUpdate() > 0;
            if (result) {
                System.out.println("Environmental data saved for city ID: " + data.getCityId());
            }
            return result;
            
        } catch (SQLException e) {
            System.out.println("Error saving environmental data: " + e.getMessage());
        }
        return false;
    }
    
    // Get latest environmental data for a city
    public EnvironmentalData getLatestEnvironmentalData(int cityId) {
        String sql = "SELECT * FROM environmental_data WHERE city_id = ? ORDER BY timestamp DESC LIMIT 1";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, cityId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                City city = getCityById(cityId);
                if (city != null) {
                    EnvironmentalData data = new EnvironmentalData(
                        cityId,
                        city.getName(),
                        rs.getDouble("aqi"),
                        rs.getDouble("pm25"),
                        rs.getDouble("pm10"),
                        rs.getDouble("ozone"),
                        rs.getDouble("nitrogen_dioxide"),
                        rs.getDouble("sulfur_dioxide"),
                        rs.getDouble("carbon_monoxide"),
                        rs.getDouble("deforestation_risk"),
                        rs.getDouble("glacier_melt_rate"),
                        rs.getDouble("sea_level_rise")
                    );
                    data.setId(rs.getInt("id"));
                    data.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                    return data;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting environmental data: " + e.getMessage());
        }
        return null;
    }
}