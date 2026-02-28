package main;

import gui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // This starts our application on a special thread for GUI
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Make the GUI look like your operating system
                    javax.swing.UIManager.setLookAndFeel(
                        javax.swing.UIManager.getSystemLookAndFeelClassName()
                    );
                } catch (Exception e) {
                    e.printStackTrace(); // Print error if something goes wrong
                }
                
                // Create and show the main window
                new MainFrame().setVisible(true);
            }
        });
    }
}