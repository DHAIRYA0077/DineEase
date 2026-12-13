import database.DatabaseConnection;
import ui.MainFrame;
import utils.AppConstants;

import javax.swing.*;
import java.awt.*;

/**
 * RestaurantManagement - Core Application Launcher.
 * Sets up Swing UI Look & Feel, checks initial database connectivity,
 * and launches the MainFrame.
 */
public class RestaurantManagement {

    public static void main(String[] args) {
        // Apply system look and feel for native typography and controls
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Launch UI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Initialize Main Application Frame
                MainFrame appFrame = new MainFrame();
                appFrame.setVisible(true);

                // Check MySQL connectivity asynchronously to provide user feedback
                new Thread(() -> {
                    StringBuilder statusMsg = new StringBuilder();
                    boolean connected = DatabaseConnection.testConnection(statusMsg);
                    SwingUtilities.invokeLater(() -> {
                        appFrame.setConnectionStatus(connected);
                        if (connected) {
                            appFrame.navigateTo(MainFrame.SCREEN_DASHBOARD);
                        } else {
                            int choice = JOptionPane.showConfirmDialog(
                                    appFrame,
                                    "Could not connect to MySQL database (" + statusMsg + ").\n\n" +
                                            "Make sure MySQL Server is running and you have imported database.sql.\n" +
                                            "Would you like to configure your database connection credentials now?",
                                    "Database Connection Warning",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.WARNING_MESSAGE
                            );
                            if (choice == JOptionPane.YES_OPTION) {
                                appFrame.showDatabaseConfigDialog();
                            }
                        }
                    });
                }).start();

            } catch (Exception ex) {
                System.err.println("Fatal error starting application: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Failed to launch application:\n" + ex.getMessage(),
                        "Initialization Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
