package utils;

import model.City;
import model.WeatherData;
import model.EnvironmentalData;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

// This class helps parse JSON data from APIs
public class DataParser {
    private JSONParser parser;
    
    public DataParser() {
        this.parser = new JSONParser();
    }
    
    // Convert wind degrees to direction (N, NE, E, etc.)
    private String getWindDirection(double degrees) {
        String[] directions = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", 
                               "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
        int index = (int) Math.round(((degrees % 360) / 22.5));
        return directions[index % 16];
    }
    
    // Parse weather data from API response
    public WeatherData parseWeatherData(String jsonResponse, City city) throws Exception {
        JSONObject json = (JSONObject) parser.parse(jsonResponse);
        
        // Get main weather info
        JSONObject main = (JSONObject) json.get("main");
        double temperature = ((Number) main.get("temp")).doubleValue();
        double feelsLike = ((Number) main.get("feels_like")).doubleValue();
        double humidity = ((Number) main.get("humidity")).doubleValue();
        double pressure = ((Number) main.get("pressure")).doubleValue();
        
        // Get weather condition
        JSONArray weatherArray = (JSONArray) json.get("weather");
        JSONObject weather = (JSONObject) weatherArray.get(0);
        String weatherCondition = (String) weather.get("main");
        String weatherDescription = (String) weather.get("description");
        
        // Get wind info
        JSONObject wind = (JSONObject) json.get("wind");
        double windSpeed = ((Number) wind.get("speed")).doubleValue();
        double windDeg = wind.get("deg") != null ? ((Number) wind.get("deg")).doubleValue() : 0;
        String windDirection = getWindDirection(windDeg);
        
        // Get clouds
        JSONObject clouds = (JSONObject) json.get("clouds");
        double cloudiness = ((Number) clouds.get("all")).doubleValue();
        
        // Get visibility (convert from meters to km)
        double visibility = json.get("visibility") != null ? 
            ((Number) json.get("visibility")).doubleValue() / 1000 : 10.0;
        
        // Get sun times
        JSONObject sys = (JSONObject) json.get("sys");
        long sunrise = ((Number) sys.get("sunrise")).longValue();
        long sunset = ((Number) sys.get("sunset")).longValue();
        
        // Create and return WeatherData object
        WeatherData weatherData = new WeatherData(
            city.getId(), city.getName(), temperature, feelsLike, humidity,
            pressure, windSpeed, windDirection, weatherCondition,
            weatherDescription, cloudiness, visibility, 0, // UV index not available here
            LocalDateTime.ofInstant(Instant.ofEpochSecond(sunrise), ZoneId.systemDefault()),
            LocalDateTime.ofInstant(Instant.ofEpochSecond(sunset), ZoneId.systemDefault())
        );
        
        return weatherData;
    }
    
    // Parse air quality data from API response
    public EnvironmentalData parseAirQualityData(String jsonResponse, City city) throws Exception {
        JSONObject json = (JSONObject) parser.parse(jsonResponse);
        JSONArray list = (JSONArray) json.get("list");
        JSONObject first = (JSONObject) list.get(0);
        JSONObject components = (JSONObject) first.get("components");
        JSONObject main = (JSONObject) first.get("main");
        
        double aqi = ((Number) main.get("aqi")).doubleValue();
        
        // Extract all pollutant values
        double pm25 = getDoubleValue(components, "pm2_5");
        double pm10 = getDoubleValue(components, "pm10");
        double ozone = getDoubleValue(components, "o3");
        double no2 = getDoubleValue(components, "no2");
        double so2 = getDoubleValue(components, "so2");
        double co = getDoubleValue(components, "co");
        
        // For demo purposes, adding some calculated values
        double deforestationRisk = calculateDeforestationRisk(city);
        double glacierMeltRate = calculateGlacierMeltRate(city);
        double seaLevelRise = calculateSeaLevelRise(city);
        
        return new EnvironmentalData(
            city.getId(), city.getName(), aqi, pm25, pm10, ozone, no2, so2, co,
            deforestationRisk, glacierMeltRate, seaLevelRise
        );
    }
    
    // Helper to safely get double from JSON
    private double getDoubleValue(JSONObject obj, String key) {
        Number value = (Number) obj.get(key);
        return value != null ? value.doubleValue() : 0.0;
    }
    
    // Demo calculation methods (in real app, these would come from satellite data)
    private double calculateDeforestationRisk(City city) {
        // Simple calculation based on city location (for demo)
        double lat = Math.abs(city.getLatitude());
        if (lat < 23.5) return 75.0; // Tropical areas
        if (lat < 35) return 50.0;    // Subtropical
        if (lat < 50) return 25.0;    // Temperate
        return 10.0;                    // Polar
    }
    
    private double calculateGlacierMeltRate(City city) {
        // Higher melt rate near poles (for demo)
        double lat = Math.abs(city.getLatitude());
        if (lat > 60) return 2.5;      // Arctic/Antarctic
        if (lat > 45) return 1.5;      // Mountain regions
        return 0.5;                      // Other areas
    }
    
    private double calculateSeaLevelRise(City city) {
        // Coastal cities have higher sea level rise (for demo)
        boolean isCoastal = Math.abs(city.getLongitude()) < 10; // Rough approximation
        return isCoastal ? 3.5 : 1.2;
    }
}