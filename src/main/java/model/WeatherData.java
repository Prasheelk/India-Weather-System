package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// This class stores weather information for a city
public class WeatherData {
    // All the weather properties
    private int id;
    private int cityId;
    private String cityName;
    private double temperature;      // in Celsius
    private double feelsLike;        // Feels like temperature
    private double humidity;          // Percentage
    private double pressure;          // hPa
    private double windSpeed;         // m/s
    private String windDirection;     // N, NE, E, etc.
    private String weatherCondition;  // Clear, Clouds, Rain, etc.
    private String weatherDescription;// Detailed description
    private double clouds;            // Cloudiness percentage
    private double visibility;        // in km
    private double uvIndex;           // UV index (0-11+)
    private LocalDateTime timestamp;  // When data was fetched
    private LocalDateTime sunrise;    // Sunrise time
    private LocalDateTime sunset;     // Sunset time
    
    // Constructor
    public WeatherData(int cityId, String cityName, double temperature, 
                      double feelsLike, double humidity, double pressure,
                      double windSpeed, String windDirection, String weatherCondition,
                      String weatherDescription, double clouds, double visibility,
                      double uvIndex, LocalDateTime sunrise, LocalDateTime sunset) {
        this.cityId = cityId;
        this.cityName = cityName;
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.pressure = pressure;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.weatherCondition = weatherCondition;
        this.weatherDescription = weatherDescription;
        this.clouds = clouds;
        this.visibility = visibility;
        this.uvIndex = uvIndex;
        this.timestamp = LocalDateTime.now(); // Set to current time
        this.sunrise = sunrise;
        this.sunset = sunset;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getCityId() { return cityId; }
    public void setCityId(int cityId) { this.cityId = cityId; }
    
    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }
    
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    
    public double getFeelsLike() { return feelsLike; }
    public void setFeelsLike(double feelsLike) { this.feelsLike = feelsLike; }
    
    public double getHumidity() { return humidity; }
    public void setHumidity(double humidity) { this.humidity = humidity; }
    
    public double getPressure() { return pressure; }
    public void setPressure(double pressure) { this.pressure = pressure; }
    
    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
    
    public String getWindDirection() { return windDirection; }
    public void setWindDirection(String windDirection) { this.windDirection = windDirection; }
    
    public String getWeatherCondition() { return weatherCondition; }
    public void setWeatherCondition(String weatherCondition) { this.weatherCondition = weatherCondition; }
    
    public String getWeatherDescription() { return weatherDescription; }
    public void setWeatherDescription(String weatherDescription) { this.weatherDescription = weatherDescription; }
    
    public double getClouds() { return clouds; }
    public void setClouds(double clouds) { this.clouds = clouds; }
    
    public double getVisibility() { return visibility; }
    public void setVisibility(double visibility) { this.visibility = visibility; }
    
    public double getUvIndex() { return uvIndex; }
    public void setUvIndex(double uvIndex) { this.uvIndex = uvIndex; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public LocalDateTime getSunrise() { return sunrise; }
    public void setSunrise(LocalDateTime sunrise) { this.sunrise = sunrise; }
    
    public LocalDateTime getSunset() { return sunset; }
    public void setSunset(LocalDateTime sunset) { this.sunset = sunset; }
    
    // Helper method to get formatted temperature with degree symbol
    public String getFormattedTemperature() {
        return String.format("%.1f°C", temperature);
    }
    
    // Helper method to get weather emoji based on condition
    public String getWeatherIcon() {
        if (weatherCondition == null) return "🌡️";
        
        switch(weatherCondition.toLowerCase()) {
            case "clear": return "☀️";
            case "clouds": return "☁️";
            case "rain": return "🌧️";
            case "thunderstorm": return "⛈️";
            case "snow": return "❄️";
            case "mist":
            case "fog": return "🌫️";
            default: return "🌡️";
        }
    }
    
    // This is called when we print WeatherData
    @Override
    public String toString() {
        return String.format("%s %s: %.1f°C, %s", 
            getWeatherIcon(), cityName, temperature, weatherDescription);
    }
}