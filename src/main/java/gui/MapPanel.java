package gui;

import model.City;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapPanel extends JPanel {
    private List<City> cities;
    private City highlightedCity;
    private City hoveredCity;
    private Point hoverPoint;
    private MainFrame mainFrame;
    private Map<City, Rectangle> cityBounds;
    private Timer animationTimer;
    private float pulsePhase = 0;
    
    // Professional color scheme
    private Color oceanColor = new Color(18, 52, 77);
    private Color oceanShallow = new Color(26, 68, 98);
    private Color oceanDeep = new Color(10, 35, 55);
    private Color landColor = new Color(46, 62, 46);
    private Color landLight = new Color(68, 88, 68);
    private Color landDark = new Color(30, 45, 30);
    private Color cityGlow = new Color(0, 184, 148, 180);
    private Color cityPulse = new Color(255, 107, 107, 200);
    
    // Constructor - FIXED: This was probably the issue at line 36
    public MapPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.cityBounds = new HashMap<>();
        
        setBackground(oceanDeep);
        setPreferredSize(new Dimension(900, 600));
        
        // Smooth animations
        animationTimer = new Timer(50, e -> {
            pulsePhase += 0.1f;
            if (pulsePhase > Math.PI * 2) pulsePhase = 0;
            repaint();
        });
        animationTimer.start();
        
        setupMouseListeners();
    }
    
    private void setupMouseListeners() {
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                checkCityHover(e.getX(), e.getY());
                hoverPoint = e.getPoint();
                repaint();
            }
        });
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                checkCityClick(e.getX(), e.getY());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredCity = null;
                hoverPoint = null;
                repaint();
                if (mainFrame != null) {
                    mainFrame.updateStatus("Ready - Hover over cities to see details");
                }
            }
        });
    }
    
    public void setCities(List<City> cities) {
        this.cities = cities;
        repaint();
    }
    
    public void highlightCity(City city) {
        this.highlightedCity = city;
        repaint();
    }
    
    private void checkCityHover(int x, int y) {
        if (cities == null) return;
        
        City previousHover = hoveredCity;
        hoveredCity = null;
        
        for (Map.Entry<City, Rectangle> entry : cityBounds.entrySet()) {
            Rectangle bounds = entry.getValue();
            if (bounds.contains(x, y)) {
                hoveredCity = entry.getKey();
                if (mainFrame != null) {
                    mainFrame.updateStatus("📍 " + hoveredCity.getName() + ", " + 
                        hoveredCity.getCountry() + " • Population: " + 
                        String.format("%,d", hoveredCity.getPopulation()));
                }
                break;
            }
        }
        
        if (previousHover != hoveredCity && hoveredCity != null && mainFrame != null) {
            mainFrame.fetchAndDisplayData(hoveredCity);
        }
    }
    
    private void checkCityClick(int x, int y) {
        if (cities == null) return;
        
        for (Map.Entry<City, Rectangle> entry : cityBounds.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                highlightCity(entry.getKey());
                if (mainFrame != null) {
                    mainFrame.fetchAndDisplayData(entry.getKey());
                }
                break;
            }
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Enable anti-aliasing for smooth graphics
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw professional world map
        drawOceanGradient(g2d);
        drawContinents(g2d);
        drawGrid(g2d);
        
        // Draw city markers
        if (cities != null) {
            drawCityMarkers(g2d);
        }
        
        // Draw hover tooltip
        if (hoveredCity != null && hoverPoint != null) {
            drawModernTooltip(g2d, hoveredCity, hoverPoint.x, hoverPoint.y);
        }
    }
    
    private void drawOceanGradient(Graphics2D g2d) {
        GradientPaint gradient = new GradientPaint(
            0, 0, oceanDeep,
            getWidth(), getHeight(), oceanShallow
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Add subtle wave pattern
        g2d.setColor(new Color(255, 255, 255, 10));
        for (int i = 0; i < getWidth(); i += 40) {
            for (int j = 0; j < getHeight(); j += 40) {
                int wave = (int)(Math.sin(i * 0.1 + pulsePhase) * 5);
                g2d.fillOval(i + wave, j, 2, 2);
            }
        }
    }
    
    private void drawContinents(Graphics2D g2d) {
        // Draw main land masses with realistic shapes
        drawNorthAmerica(g2d);
        drawSouthAmerica(g2d);
        drawEurope(g2d);
        drawAfrica(g2d);
        drawAsia(g2d);
        drawAustralia(g2d);
        drawAntarctica(g2d);
    }
    
    private void drawNorthAmerica(Graphics2D g2d) {
        Path2D.Float path = new Path2D.Float();
        path.moveTo(100, 80);
        path.lineTo(280, 60);
        path.lineTo(320, 120);
        path.lineTo(300, 200);
        path.lineTo(240, 230);
        path.lineTo(160, 240);
        path.lineTo(120, 200);
        path.lineTo(80, 150);
        path.closePath();
        
        fillContinent(g2d, path);
    }
    
    private void drawSouthAmerica(Graphics2D g2d) {
        Path2D.Float path = new Path2D.Float();
        path.moveTo(220, 250);
        path.lineTo(280, 270);
        path.lineTo(320, 350);
        path.lineTo(280, 420);
        path.lineTo(200, 400);
        path.lineTo(180, 320);
        path.closePath();
        
        fillContinent(g2d, path);
    }
    
    private void drawEurope(Graphics2D g2d) {
        Path2D.Float path = new Path2D.Float();
        path.moveTo(420, 90);
        path.lineTo(480, 80);
        path.lineTo(540, 110);
        path.lineTo(550, 160);
        path.lineTo(500, 190);
        path.lineTo(440, 180);
        path.lineTo(410, 140);
        path.closePath();
        
        fillContinent(g2d, path);
    }
    
    private void drawAfrica(Graphics2D g2d) {
        Path2D.Float path = new Path2D.Float();
        path.moveTo(450, 180);
        path.lineTo(520, 170);
        path.lineTo(590, 220);
        path.lineTo(580, 320);
        path.lineTo(510, 360);
        path.lineTo(440, 330);
        path.lineTo(420, 260);
        path.closePath();
        
        fillContinent(g2d, path);
    }
    
    private void drawAsia(Graphics2D g2d) {
        Path2D.Float path = new Path2D.Float();
        path.moveTo(560, 70);
        path.lineTo(700, 50);
        path.lineTo(790, 100);
        path.lineTo(780, 200);
        path.lineTo(720, 260);
        path.lineTo(620, 240);
        path.lineTo(580, 180);
        path.lineTo(560, 120);
        path.closePath();
        
        fillContinent(g2d, path);
    }
    
    private void drawAustralia(Graphics2D g2d) {
        Path2D.Float path = new Path2D.Float();
        path.moveTo(720, 330);
        path.lineTo(790, 310);
        path.lineTo(840, 360);
        path.lineTo(800, 410);
        path.lineTo(730, 400);
        path.closePath();
        
        fillContinent(g2d, path);
    }
    
    private void drawAntarctica(Graphics2D g2d) {
        Path2D.Float path = new Path2D.Float();
        path.moveTo(200, 500);
        path.lineTo(400, 480);
        path.lineTo(600, 490);
        path.lineTo(700, 520);
        path.lineTo(500, 540);
        path.lineTo(300, 530);
        path.closePath();
        
        fillContinent(g2d, path);
    }
    
    private void fillContinent(Graphics2D g2d, Shape shape) {
        // Base land color with gradient
        GradientPaint gradient = new GradientPaint(
            0, 0, landDark,
            getWidth(), getHeight(), landLight
        );
        g2d.setPaint(gradient);
        g2d.fill(shape);
        
        // Add border
        g2d.setColor(new Color(30, 40, 30));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.draw(shape);
        
        // Add subtle texture
        g2d.setColor(new Color(255, 255, 255, 20));
        for (int i = 0; i < shape.getBounds().width; i += 10) {
            for (int j = 0; j < shape.getBounds().height; j += 10) {
                if (shape.contains(shape.getBounds().x + i, shape.getBounds().y + j)) {
                    g2d.fillRect(shape.getBounds().x + i, shape.getBounds().y + j, 2, 1);
                }
            }
        }
    }
    
    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(new Color(255, 255, 255, 30));
        g2d.setStroke(new BasicStroke(0.5f));
        
        // Draw latitude lines
        for (int i = 0; i <= 180; i += 30) {
            int y = (i * getHeight()) / 180;
            g2d.drawLine(0, y, getWidth(), y);
        }
        
        // Draw longitude lines
        for (int i = 0; i <= 360; i += 30) {
            int x = (i * getWidth()) / 360;
            g2d.drawLine(x, 0, x, getHeight());
        }
    }
    
    private void drawCityMarkers(Graphics2D g2d) {
        cityBounds.clear();
        
        for (City city : cities) {
            // Convert lat/long to screen coordinates with proper projection
            int x = (int) ((city.getLongitude() + 180) * getWidth() / 360);
            int y = (int) ((90 - city.getLatitude()) * getHeight() / 180);
            
            // Ensure within bounds
            x = Math.max(30, Math.min(getWidth() - 30, x));
            y = Math.max(30, Math.min(getHeight() - 30, y));
            
            // Determine marker style based on state
            boolean isHighlighted = city.equals(highlightedCity);
            boolean isHovered = city.equals(hoveredCity);
            
            // Draw glow effect for highlighted/hovered cities
            if (isHighlighted || isHovered) {
                drawCityGlow(g2d, x, y, isHighlighted);
            }
            
            // Draw city marker
            drawCityMarker(g2d, x, y, isHighlighted, isHovered);
            
            // Draw city name for highlighted/hovered cities
            if (isHighlighted || isHovered) {
                drawCityName(g2d, city.getName(), x, y - 15);
            }
            
            // Store hit area
            cityBounds.put(city, new Rectangle(x - 15, y - 15, 30, 30));
        }
    }
    
    private void drawCityMarker(Graphics2D g2d, int x, int y, boolean highlighted, boolean hovered) {
        int size = highlighted ? 14 : (hovered ? 12 : 8);
        float pulse = highlighted ? (float)(Math.sin(pulsePhase) * 2) : 0;
        
        // Draw outer ring
        g2d.setColor(new Color(255, 255, 255, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(new Ellipse2D.Double(x - size/2 - 1, y - size/2 - 1, size + 2, size + 2));
        
        // Draw inner circle
        if (highlighted) {
            g2d.setColor(cityPulse);
        } else if (hovered) {
            g2d.setColor(cityGlow);
        } else {
            g2d.setColor(landLight);
        }
        
        g2d.fill(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
        
        // Draw center dot
        g2d.setColor(Color.WHITE);
        g2d.fill(new Ellipse2D.Double(x - 2, y - 2, 4, 4));
    }
    
    private void drawCityGlow(Graphics2D g2d, int x, int y, boolean highlighted) {
        Color glowColor = highlighted ? cityPulse : cityGlow;
        int maxRadius = highlighted ? 40 : 30;
        
        for (int i = maxRadius; i > 0; i -= 5) {
            int alpha = (int)((1 - (double)i / maxRadius) * 100);
            g2d.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), 
                glowColor.getBlue(), alpha));
            g2d.fill(new Ellipse2D.Double(x - i/2, y - i/2, i, i));
        }
    }
    
    private void drawCityName(Graphics2D g2d, String name, int x, int y) {
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.setColor(Color.WHITE);
        g2d.drawString(name, x + 10, y);
    }
    
    private void drawModernTooltip(Graphics2D g2d, City city, int x, int y) {
        // Tooltip text
        String title = city.getName() + ", " + city.getCountry();
        String pop = "Population: " + String.format("%,d", city.getPopulation());
        String coord = String.format("📍 %.2f°, %.2f°", city.getLatitude(), city.getLongitude());
        
        // Calculate tooltip size
        FontMetrics fm = g2d.getFontMetrics(new Font("Arial", Font.BOLD, 12));
        int width = Math.max(fm.stringWidth(title), 
                    Math.max(fm.stringWidth(pop), fm.stringWidth(coord))) + 30;
        int height = 85;
        
        // Position tooltip above cursor
        int tooltipX = x - width/2;
        int tooltipY = y - 60;
        
        // Keep tooltip on screen
        tooltipX = Math.max(10, Math.min(getWidth() - width - 10, tooltipX));
        tooltipY = Math.max(10, tooltipY);
        
        // Draw tooltip background with rounded corners
        g2d.setColor(new Color(28, 34, 48, 240));
        g2d.fill(new RoundRectangle2D.Float(tooltipX, tooltipY, width, height, 15, 15));
        
        // Draw border
        g2d.setColor(new Color(0, 184, 148));
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(new RoundRectangle2D.Float(tooltipX, tooltipY, width, height, 15, 15));
        
        // Draw text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 13));
        g2d.drawString(title, tooltipX + 15, tooltipY + 25);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 11));
        g2d.setColor(new Color(160, 174, 192));
        g2d.drawString(pop, tooltipX + 15, tooltipY + 45);
        g2d.drawString(coord, tooltipX + 15, tooltipY + 65);
    }
}