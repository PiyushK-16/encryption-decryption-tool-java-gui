package main;

import gui.MainWindow;

import javax.swing.*;

/**
 * Main - application entry point.
 * Sets the system look and feel (falls back gracefully if unavailable)
 * and launches the GUI on the Swing Event Dispatch Thread, as required
 * for thread-safe Swing applications.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Not fatal - fall back to the default cross-platform look and feel.
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            try {
                new MainWindow().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "The application failed to start: " + e.getMessage(),
                        "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
