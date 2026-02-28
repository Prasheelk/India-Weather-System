package service;

import model.City;
import model.WeatherData;
import model.EnvironmentalData;
import utils.DataParser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

// This class handles all API calls to weather services
public class WeatherAPIService {
    private final String API_KEY;
    private final String BASE_URL;
    private final DataParser parser;
    
    public WeatherAPIService() {
        this.API_KEY = APIConfig.getWeatherApiKey();
        this.BASE_URL = APIConfig.getWeatherApiUrl();
        this.parser = new DataParser();
    }
    
    // Fetch current weather for a city
    public WeatherData getCurrentWeather(City city) throws Exception {
        // Build the API URL
        String urlString = String.format(
            "%s/weather?lat=%f&lon=%f&appid=%s&units=metric",
            BASE_URL, city.getLatitude(), city.getLongitude(), API_KEY
        );
        
        System.out.println("Calling API: " + urlString); // For debugging
        
        // Make the API request
        String response = makeApiRequest(urlString);
        
        // Parse and return the data
        return parser.parseWeatherData(response, city);
    }
    
    // Fetch air quality data for a city
    public EnvironmentalData getAirQuality(City city) throws Exception {
        String urlString = String.format(
            "%s/air_pollution?lat=%f&lon=%f&appid=%s",
            BASE_URL, city.getLatitude(), city.getLongitude(), API_KEY
        );
        
        String response = makeApiRequest(urlString);
        return parser.parseAirQualityData(response, city);
    }
    
    // Generic method to make API requests
    private String makeApiRequest(String urlString) throws Exception {
        // Create URL object
        URL url = new URL(urlString);
        
        // Open connection
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        
        // Set request method and timeouts
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);  // 5 seconds timeout
        conn.setReadTimeout(5000);
        
        // Check response code
        int responseCode = conn.getResponseCode();
        System.out.println("Response Code: " + responseCode); // For debugging
        
        if (responseCode == 200) { // HTTP OK
            // Read the response
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            
            return response.toString();
        } else {
            throw new Exception("API request failed with response code: " + responseCode);
        }
    }
}