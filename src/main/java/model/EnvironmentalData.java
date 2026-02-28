package model;

import java.time.LocalDateTime;

// This class stores environmental data (air quality, etc.)
public class EnvironmentalData {
    private int id;
    private int cityId;
    private String cityName;
    private double aqi;              // Air Quality Index
    private double pm25;              // PM2.5 concentration
    private double pm10;              // PM10 concentration
    private double ozone;              // O3 concentration
    private double nitrogenDioxide;    // NO2 concentration
    private double sulfurDioxide;      // SO2 concentration
    private double carbonMonoxide;     // CO concentration
    private double deforestationRisk;  // 0-100 scale
    private double glacierMeltRate;    // meters per year
    private double seaLevelRise;       // mm per year
    private LocalDateTime timestamp;
    
    // Constructor
    public EnvironmentalData(int cityId, String cityName, double aqi, double pm25,
                            double pm10, double ozone, double nitrogenDioxide,
                            double sulfurDioxide, double carbonMonoxide,
                            double deforestationRisk, double glacierMeltRate,
                            double seaLevelRise) {
        this.cityId = cityId;
        this.cityName = cityName;
        this.aqi = aqi;
        this.pm25 = pm25;
        this.pm10 = pm10;
        this.ozone = ozone;
        this.nitrogenDioxide = nitrogenDioxide;
        this.sulfurDioxide = sulfurDioxide;
        this.carbonMonoxide = carbonMonoxide;
        this.deforestationRisk = deforestationRisk;
        this.glacierMeltRate = glacierMeltRate;
        this.seaLevelRise = seaLevelRise;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getCityId() { return cityId; }
    public void setCityId(int cityId) { this.cityId = cityId; }
    
    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }
    
    public double getAqi() { return aqi; }
    public void setAqi(double aqi) { this.aqi = aqi; }
    
    public double getPm25() { return pm25; }
    public void setPm25(double pm25) { this.pm25 = pm25; }
    
    public double getPm10() { return pm10; }
    public void setPm10(double pm10) { this.pm10 = pm10; }
    
    public double getOzone() { return ozone; }
    public void setOzone(double ozone) { this.ozone = ozone; }
    
    public double getNitrogenDioxide() { return nitrogenDioxide; }
    public void setNitrogenDioxide(double nitrogenDioxide) { this.nitrogenDioxide = nitrogenDioxide; }
    
    public double getSulfurDioxide() { return sulfurDioxide; }
    public void setSulfurDioxide(double sulfurDioxide) { this.sulfurDioxide = sulfurDioxide; }
    
    public double getCarbonMonoxide() { return carbonMonoxide; }
    public void setCarbonMonoxide(double carbonMonoxide) { this.carbonMonoxide = carbonMonoxide; }
    
    public double getDeforestationRisk() { return deforestationRisk; }
    public void setDeforestationRisk(double deforestationRisk) { this.deforestationRisk = deforestationRisk; }
    
    public double getGlacierMeltRate() { return glacierMeltRate; }
    public void setGlacierMeltRate(double glacierMeltRate) { this.glacierMeltRate = glacierMeltRate; }
    
    public double getSeaLevelRise() { return seaLevelRise; }
    public void setSeaLevelRise(double seaLevelRise) { this.seaLevelRise = seaLevelRise; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    // Get AQI level description based on value
    public String getAQILevel() {
        if (aqi <= 50) return "Good";
        else if (aqi <= 100) return "Moderate";
        else if (aqi <= 150) return "Unhealthy for Sensitive Groups";
        else if (aqi <= 200) return "Unhealthy";
        else if (aqi <= 300) return "Very Unhealthy";
        else return "Hazardous";
    }
    
    // Get color code for AQI display
    public String getAQIColor() {
        if (aqi <= 50) return "#00E400";      // Green
        else if (aqi <= 100) return "#FFFF00"; // Yellow
        else if (aqi <= 150) return "#FF7E00"; // Orange
        else if (aqi <= 200) return "#FF0000"; // Red
        else if (aqi <= 300) return "#8F3F97"; // Purple
        else return "#7E0023";                  // Maroon
    }
}