package model;

// This class represents a City with its basic information
public class City {
    // Private variables (encapsulation - data hiding)
    private int id;
    private String name;
    private String country;
    private double latitude;
    private double longitude;
    private int population;
    
    // Constructor 1: With all details including ID
    public City(int id, String name, String country, double latitude, 
                double longitude, int population) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.population = population;
    }
    
    // Constructor 2: Without ID (for new cities)
    public City(String name, String country, double latitude, 
                double longitude, int population) {
        this.name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.population = population;
    }
    
    // Getter and Setter methods (to access private variables)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    
    public int getPopulation() { return population; }
    public void setPopulation(int population) { this.population = population; }
    
    // This method is called when we print a City object
    @Override
    public String toString() {
        return name + ", " + country;
    }
}