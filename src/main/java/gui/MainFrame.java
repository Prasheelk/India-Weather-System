package gui;

import model.City;
import model.WeatherData;
import model.EnvironmentalData;
import service.DataAggregator;
import database.DataDAO;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private DataAggregator aggregator;
    private DataDAO dataDAO;
    private MapPanel mapPanel;
    private WeatherDisplayPanel weatherPanel;
    private JComboBox<City> cityComboBox;
    private List<City> cities;
    private JLabel statusLabel;
    
    // Modern color scheme
    public static final Color DARK_BG = new Color(18, 22, 33);
    public static final Color CARD_BG = new Color(28, 34, 48);
    public static final Color ACCENT_COLOR = new Color(0, 184, 148);
    public static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    public static final Color TEXT_SECONDARY = new Color(160, 174, 192);
    public static final Color HOVER_COLOR = new Color(40, 48, 68);
    
    public MainFrame() {
        this.aggregator = new DataAggregator();
        this.dataDAO = new DataDAO();
        
        setupFrame();
        initUI();
        loadCities();
    }
    
    private void setupFrame() {
        setTitle("🌍 Environmental Monitoring System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        setBackground(DARK_BG);
        
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("ComboBox.background", CARD_BG);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
            UIManager.put("ComboBox.selectionBackground", HOVER_COLOR);
            UIManager.put("ComboBox.selectionForeground", TEXT_PRIMARY);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        
        // ===== TOP NAVIGATION BAR =====
        JPanel navBar = createNavBar();
        add(navBar, BorderLayout.NORTH);
        
        // ===== MAIN CONTENT (Split Pane) =====
        JSplitPane splitPane = new JSplitPane();
        splitPane.setBackground(DARK_BG);
        splitPane.setBorder(null);
        splitPane.setDividerSize(2);
        splitPane.setResizeWeight(0.7); // 70% map, 30% panel
        
        // Map Panel (70% width)
        mapPanel = new MapPanel(this);
        mapPanel.setBackground(DARK_BG);
        JPanel mapContainer = createMapContainer();
        mapContainer.add(mapPanel, BorderLayout.CENTER);
        splitPane.setLeftComponent(mapContainer);
        
// Weather Panel
weatherPanel = new WeatherDisplayPanel();
JPanel weatherContainer = createWeatherContainer();
weatherContainer.add(weatherPanel, BorderLayout.CENTER);
splitPane.setRightComponent(weatherContainer);
        
        add(splitPane, BorderLayout.CENTER);
        
        // ===== STATUS BAR =====
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);
    }
    
    private JPanel createNavBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(CARD_BG);
        navBar.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        
        // Left side - Logo and Title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);
        
        JLabel logoLabel = new JLabel("🌍");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        logoLabel.setForeground(ACCENT_COLOR);
        leftPanel.add(logoLabel);
        
        JLabel titleLabel = new JLabel("EcoWatch");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);
        leftPanel.add(titleLabel);
        
        JLabel versionLabel = new JLabel("v2.0");
        versionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        versionLabel.setForeground(TEXT_SECONDARY);
        versionLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        leftPanel.add(versionLabel);
        
        navBar.add(leftPanel, BorderLayout.WEST);
        
        // Center - Search/City Selector
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setOpaque(false);
        
        cityComboBox = new JComboBox<>();
        cityComboBox.setPreferredSize(new Dimension(300, 40));
        cityComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        cityComboBox.setBackground(CARD_BG);
        cityComboBox.setForeground(TEXT_PRIMARY);
        cityComboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 70, 90)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        cityComboBox.addActionListener(e -> citySelected());
        centerPanel.add(cityComboBox);
        
        navBar.add(centerPanel, BorderLayout.CENTER);
        
        // Right side - Refresh button and time
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);
        
        JButton refreshBtn = createModernButton("⟳ Refresh Data", ACCENT_COLOR);
        refreshBtn.addActionListener(e -> refreshData());
        rightPanel.add(refreshBtn);
        
        JLabel timeLabel = new JLabel(new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date()));
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        timeLabel.setForeground(TEXT_SECONDARY);
        rightPanel.add(timeLabel);
        
        navBar.add(rightPanel, BorderLayout.EAST);
        
        return navBar;
    }
    
    private JButton createModernButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(TEXT_PRIMARY);
        button.setBackground(bgColor);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private JPanel createMapContainer() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(DARK_BG);
        container.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 10));
        
        // Map header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel mapTitle = new JLabel("🗺️ Interactive World Map");
        mapTitle.setFont(new Font("Arial", Font.BOLD, 16));
        mapTitle.setForeground(TEXT_PRIMARY);
        header.add(mapTitle, BorderLayout.WEST);
        
        JLabel legendLabel = new JLabel("● Cities  |  🔍 Click for details");
        legendLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        legendLabel.setForeground(TEXT_SECONDARY);
        header.add(legendLabel, BorderLayout.EAST);
        
        container.add(header, BorderLayout.NORTH);
        return container;
    }
    
    private JPanel createWeatherContainer() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(DARK_BG);
        container.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 20));
        
        // Weather header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel weatherTitle = new JLabel("📊 Live Environmental Data");
        weatherTitle.setFont(new Font("Arial", Font.BOLD, 16));
        weatherTitle.setForeground(TEXT_PRIMARY);
        header.add(weatherTitle, BorderLayout.WEST);
        
        JLabel updateLabel = new JLabel("REAL-TIME");
        updateLabel.setFont(new Font("Arial", Font.BOLD, 10));
        updateLabel.setForeground(ACCENT_COLOR);
        updateLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));
        header.add(updateLabel, BorderLayout.EAST);
        
        container.add(header, BorderLayout.NORTH);
        return container;
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(CARD_BG);
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
        
        statusLabel = new JLabel("🌍 Ready • Click on cities to see real-time data");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_SECONDARY);
        statusBar.add(statusLabel, BorderLayout.WEST);
        
        JLabel sourceLabel = new JLabel("Data source: OpenWeatherMap • Live Updates");
        sourceLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        sourceLabel.setForeground(TEXT_SECONDARY);
        statusBar.add(sourceLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    private void loadCities() {
        cities = dataDAO.getAllCities();
        if (cities.isEmpty()) {
            cities = aggregator.getSampleCities();
            for (City city : cities) {
                dataDAO.addCity(city);
            }
        }
        
        cityComboBox.removeAllItems();
        for (City city : cities) {
            cityComboBox.addItem(city);
        }
        
        mapPanel.setCities(cities);
        
        // Automatically select and load first city
        if (cities.size() > 0) {
            cityComboBox.setSelectedIndex(0);
        }
    }
    
    private void citySelected() {
        City selected = (City) cityComboBox.getSelectedItem();
        if (selected != null) {
            mapPanel.highlightCity(selected);
            fetchAndDisplayData(selected);
            statusLabel.setText("📍 Loading data for: " + selected.getName() + ", " + selected.getCountry());
        }
    }
    
    private void refreshData() {
        City selected = (City) cityComboBox.getSelectedItem();
        if (selected != null) {
            statusLabel.setText("🔄 Refreshing data for " + selected.getName() + "...");
            fetchAndDisplayData(selected);
        }
    }
    
    public void fetchAndDisplayData(City city) {
    System.out.println("========== FETCHING DATA FOR: " + city.getName() + " ==========");
    
    // Show loading in weather panel
    weatherPanel.showLoading(true);
    
    // Fetch data in background thread
    SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
        @Override
        protected Void doInBackground() {
            try {
                System.out.println("📡 Fetching real-time data for: " + city.getName());
                
                // Get weather data from API
                WeatherData weatherData = aggregator.getWeatherData(city);
                System.out.println("✅ Weather data received: " + 
                    (weatherData != null ? weatherData.getTemperature() + "°C" : "null"));
                
                if (weatherData != null) {
                    System.out.println("   Temperature: " + weatherData.getTemperature());
                    System.out.println("   Humidity: " + weatherData.getHumidity());
                    System.out.println("   Condition: " + weatherData.getWeatherCondition());
                }
                
                // Get environmental data from API
                EnvironmentalData envData = aggregator.getEnvironmentalData(city);
                System.out.println("✅ Environmental data received: AQI=" + 
                    (envData != null ? envData.getAqi() : "null"));
                
                // Update the weather panel with the data
                if (weatherData != null || envData != null) {
                    System.out.println("📤 Sending data to weather panel...");
                    weatherPanel.updateData(weatherData, envData);
                    System.out.println("✅ Data sent to panel");
                } else {
                    System.out.println("❌ No data received from API");
                }
                
            } catch (Exception e) {
                System.out.println("❌ Error fetching data: " + e.getMessage());
                e.printStackTrace();
            }
            return null;
        }
        
        @Override
        protected void done() {
            weatherPanel.showLoading(false);
            System.out.println("========== DONE FETCHING ==========");
        }
    };
    worker.execute();
}
    
    public void updateStatus(String message) {
        statusLabel.setText(message);
    }
    
    public List<City> getCities() {
        return cities;
    }
}