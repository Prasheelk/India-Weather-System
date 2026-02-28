package gui;

import model.WeatherData;
import model.EnvironmentalData;
import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

public class WeatherDisplayPanel extends JPanel {
    private JLabel cityLabel;
    private JLabel temperatureLabel;
    private JLabel weatherIconLabel;
    private JLabel weatherDescLabel;
    private JLabel feelsLikeLabel;
    private JLabel humidityLabel;
    private JLabel windLabel;
    private JLabel pressureLabel;
    private JLabel aqiLabel;
    private JProgressBar aqiProgressBar;
    private JLabel lastUpdatedLabel;
    
    private Color bgColor = new Color(18, 22, 33);
    private Color cardColor = new Color(28, 34, 48);
    private Color accentColor = new Color(0, 184, 148);
    private Color textColor = Color.WHITE;
    private Color textSecondary = new Color(160, 174, 192);
    
    public WeatherDisplayPanel() {
        setBackground(bgColor);
        setPreferredSize(new Dimension(380, 600));
        setLayout(new BorderLayout());
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(cardColor);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // City Name
        cityLabel = new JLabel("Select a City");
        cityLabel.setFont(new Font("Arial", Font.BOLD, 24));
        cityLabel.setForeground(textColor);
        cityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(cityLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Weather Icon and Temperature
        JPanel weatherRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        weatherRow.setBackground(cardColor);
        
        weatherIconLabel = new JLabel("🌡️");
        weatherIconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        weatherIconLabel.setForeground(accentColor);
        weatherRow.add(weatherIconLabel);
        
        temperatureLabel = new JLabel("--°C");
        temperatureLabel.setFont(new Font("Arial", Font.BOLD, 48));
        temperatureLabel.setForeground(textColor);
        weatherRow.add(temperatureLabel);
        
        mainPanel.add(weatherRow);
        
        // Weather Description
        weatherDescLabel = new JLabel("Loading...");
        weatherDescLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        weatherDescLabel.setForeground(textSecondary);
        weatherDescLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(weatherDescLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Weather Details Grid
        JPanel grid = new JPanel(new GridLayout(2, 2, 15, 15));
        grid.setBackground(cardColor);
        
        feelsLikeLabel = createValueLabel("--°C");
        grid.add(createDetailPanel("Feels Like", "🌡️", feelsLikeLabel));
        
        humidityLabel = createValueLabel("--%");
        grid.add(createDetailPanel("Humidity", "💧", humidityLabel));
        
        windLabel = createValueLabel("-- m/s");
        grid.add(createDetailPanel("Wind", "💨", windLabel));
        
        pressureLabel = createValueLabel("-- hPa");
        grid.add(createDetailPanel("Pressure", "📊", pressureLabel));
        
        mainPanel.add(grid);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Air Quality Section
        JLabel aqiTitle = new JLabel("Air Quality Index");
        aqiTitle.setFont(new Font("Arial", Font.BOLD, 18));
        aqiTitle.setForeground(textColor);
        aqiTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(aqiTitle);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        aqiLabel = new JLabel("-- (--)", SwingConstants.CENTER);
        aqiLabel.setFont(new Font("Arial", Font.BOLD, 24));
        aqiLabel.setForeground(textColor);
        aqiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(aqiLabel);
        
        aqiProgressBar = new JProgressBar(0, 300);
        aqiProgressBar.setPreferredSize(new Dimension(300, 10));
        aqiProgressBar.setForeground(accentColor);
        aqiProgressBar.setBackground(new Color(60, 70, 90));
        aqiProgressBar.setBorderPainted(false);
        aqiProgressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(aqiProgressBar);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Last Updated
        lastUpdatedLabel = new JLabel("Last updated: --", SwingConstants.CENTER);
        lastUpdatedLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        lastUpdatedLabel.setForeground(textSecondary);
        lastUpdatedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(lastUpdatedLabel);
        
        // Add main panel to scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(textColor);
        return label;
    }
    
    private JPanel createDetailPanel(String title, String icon, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout(5, 2));
        panel.setBackground(cardColor);
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        iconLabel.setForeground(textSecondary);
        panel.add(iconLabel, BorderLayout.WEST);
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(cardColor);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        titleLabel.setForeground(textSecondary);
        textPanel.add(titleLabel);
        
        textPanel.add(valueLabel);
        
        panel.add(textPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    public void updateData(WeatherData weather, EnvironmentalData env) {
        System.out.println("📊 UPDATING WEATHER PANEL with data");
        
        if (weather != null) {
            cityLabel.setText(weather.getCityName());
            weatherIconLabel.setText(weather.getWeatherIcon());
            temperatureLabel.setText(String.format("%.1f°C", weather.getTemperature()));
            weatherDescLabel.setText(weather.getWeatherDescription());
            feelsLikeLabel.setText(String.format("%.1f°C", weather.getFeelsLike()));
            humidityLabel.setText(String.format("%.1f%%", weather.getHumidity()));
            windLabel.setText(String.format("%.1f m/s", weather.getWindSpeed()));
            pressureLabel.setText(String.format("%.1f hPa", weather.getPressure()));
        }
        
        if (env != null) {
            String aqiText = String.format("%.0f (%s)", env.getAqi(), env.getAQILevel());
            aqiLabel.setText(aqiText);
            aqiProgressBar.setValue((int)env.getAqi());
            
            // Color code the AQI
            if (env.getAqi() <= 50) aqiProgressBar.setForeground(new Color(0, 228, 0));
            else if (env.getAqi() <= 100) aqiProgressBar.setForeground(Color.YELLOW);
            else if (env.getAqi() <= 150) aqiProgressBar.setForeground(Color.ORANGE);
            else if (env.getAqi() <= 200) aqiProgressBar.setForeground(Color.RED);
            else aqiProgressBar.setForeground(new Color(143, 63, 151));
        }
        
        LocalDateTime now = LocalDateTime.now();
        lastUpdatedLabel.setText("Last updated: " + now.format(DateTimeFormatter.ofPattern("hh:mm a")));
        
        // Force UI refresh
        revalidate();
        repaint();
        
        System.out.println("✅ Panel updated with: " + 
            (weather != null ? weather.getTemperature() + "°C" : "no weather") + ", " +
            (env != null ? "AQI=" + env.getAqi() : "no env"));
    }
    
    public void showLoading(boolean show) {
        // Simple implementation
        if (show) {
            weatherDescLabel.setText("Loading data...");
        }
    }
    
    public void clearData() {
        cityLabel.setText("Select a City");
        weatherIconLabel.setText("🌡️");
        temperatureLabel.setText("--°C");
        weatherDescLabel.setText("--");
        feelsLikeLabel.setText("--°C");
        humidityLabel.setText("--%");
        windLabel.setText("-- m/s");
        pressureLabel.setText("-- hPa");
        aqiLabel.setText("-- (--)");
        aqiProgressBar.setValue(0);
        lastUpdatedLabel.setText("Last updated: --");
        repaint();
    }
}