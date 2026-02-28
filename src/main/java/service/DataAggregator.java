package service;

import model.City;
import model.WeatherData;
import model.EnvironmentalData;
import database.DataDAO;

import java.util.*;

public class DataAggregator {
    private WeatherAPIService apiService;
    private DataDAO dataDAO;
    private Map<String, WeatherData> weatherCache;
    private Map<String, EnvironmentalData> environmentalCache;
    
    public DataAggregator() {
        System.out.println("🔧 Initializing DataAggregator...");
        this.apiService = new WeatherAPIService();
        this.dataDAO = new DataDAO();
        this.weatherCache = new HashMap<>();
        this.environmentalCache = new HashMap<>();
        System.out.println("✅ DataAggregator initialized");
    }
    
    public WeatherData getWeatherData(City city) {
        System.out.println("\n🔍 DataAggregator.getWeatherData for: " + city.getName() + ", " + city.getCountry());
        
        String cacheKey = city.getName() + "_" + city.getCountry();
        
        // Check cache first (cache for 10 minutes)
        if (weatherCache.containsKey(cacheKey)) {
            WeatherData cached = weatherCache.get(cacheKey);
            // If cache is less than 10 minutes old, return it
            if (cached.getTimestamp().plusMinutes(10).isAfter(java.time.LocalDateTime.now())) {
                System.out.println("   📦 Returning CACHED weather data for " + city.getName());
                System.out.println("   Cached temp: " + cached.getTemperature() + "°C");
                return cached;
            } else {
                System.out.println("   ⏰ Cache expired for " + city.getName());
            }
        }
        
        try {
            System.out.println("   🌐 Fetching FRESH weather data for " + city.getName());
            WeatherData freshData = apiService.getCurrentWeather(city);
            
            if (freshData != null) {
                System.out.println("   ✅ Fresh data received:");
                System.out.println("      Temperature: " + freshData.getTemperature() + "°C");
                System.out.println("      Humidity: " + freshData.getHumidity() + "%");
                System.out.println("      Condition: " + freshData.getWeatherCondition());
                System.out.println("      Description: " + freshData.getWeatherDescription());
                
                weatherCache.put(cacheKey, freshData);
                
                // Save to database
                try {
                    dataDAO.saveWeatherData(freshData);
                    System.out.println("   💾 Saved to database");
                } catch (Exception e) {
                    System.out.println("   ⚠️ Failed to save to database: " + e.getMessage());
                }
                
                return freshData;
            } else {
                System.out.println("   ❌ Received null weather data from API");
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ Error fetching weather data: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Try to get from database if API fails
        System.out.println("   📂 Trying database for " + city.getName());
        WeatherData dbData = dataDAO.getLatestWeatherData(city.getId());
        if (dbData != null) {
            System.out.println("   ✅ Found database data for " + city.getName());
            System.out.println("      DB Temp: " + dbData.getTemperature() + "°C");
            return dbData;
        }
        
        System.out.println("   ❌ No weather data available for " + city.getName());
        return null;
    }
    
    public EnvironmentalData getEnvironmentalData(City city) {
        System.out.println("\n🔍 DataAggregator.getEnvironmentalData for: " + city.getName());
        
        String cacheKey = city.getName() + "_" + city.getCountry();
        
        // Check cache (30 minutes cache for environmental data)
        if (environmentalCache.containsKey(cacheKey)) {
            EnvironmentalData cached = environmentalCache.get(cacheKey);
            if (cached.getTimestamp().plusMinutes(30).isAfter(java.time.LocalDateTime.now())) {
                System.out.println("   📦 Returning CACHED environmental data for " + city.getName());
                System.out.println("   Cached AQI: " + cached.getAqi());
                return cached;
            }
        }
        
        try {
            System.out.println("   🌐 Fetching FRESH environmental data for " + city.getName());
            EnvironmentalData freshData = apiService.getAirQuality(city);
            
            if (freshData != null) {
                System.out.println("   ✅ Fresh environmental data received:");
                System.out.println("      AQI: " + freshData.getAqi());
                System.out.println("      PM2.5: " + freshData.getPm25());
                System.out.println("      PM10: " + freshData.getPm10());
                
                environmentalCache.put(cacheKey, freshData);
                
                // Save to database
                try {
                    dataDAO.saveEnvironmentalData(freshData);
                    System.out.println("   💾 Saved to database");
                } catch (Exception e) {
                    System.out.println("   ⚠️ Failed to save to database: " + e.getMessage());
                }
                
                return freshData;
            }
            
        } catch (Exception e) {
            System.out.println("   ❌ Error fetching environmental data: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Try database
        System.out.println("   📂 Trying database for environmental data");
        EnvironmentalData dbData = dataDAO.getLatestEnvironmentalData(city.getId());
        if (dbData != null) {
            System.out.println("   ✅ Found database environmental data");
            return dbData;
        }
        
        System.out.println("   ❌ No environmental data available");
        return null;
    }
    
    public List<City> getSampleCities() {
        List<City> cities = new ArrayList<>();
        
        cities.add(new City(1, "Mumbai", "India", 19.0760, 72.8777, 20400000));
        cities.add(new City(2, "Delhi", "India", 28.6139, 77.2090, 16700000));
        cities.add(new City(3, "Bangalore", "India", 12.9716, 77.5946, 12400000));
        cities.add(new City(4, "Chennai", "India", 13.0827, 80.2707, 10400000));
        cities.add(new City(5, "Kolkata", "India", 22.5726, 88.3639, 14900000));
        cities.add(new City(6, "New York", "USA", 40.7128, -74.0060, 8419000));
        cities.add(new City(7, "London", "UK", 51.5074, -0.1278, 8982000));
        cities.add(new City(8, "Tokyo", "Japan", 35.6762, 139.6503, 37400000));
        cities.add(new City(9, "Sydney", "Australia", -33.8688, 151.2093, 5312000));
        cities.add(new City(10, "Cairo", "Egypt", 30.0444, 31.2357, 20400000));
        
        System.out.println("📋 Loaded " + cities.size() + " sample cities");
        return cities;
    }
}