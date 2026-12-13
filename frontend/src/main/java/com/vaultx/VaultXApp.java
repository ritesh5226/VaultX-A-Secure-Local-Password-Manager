package com.vaultx;

import com.vaultx.service.AuthService;
import com.vaultx.service.PasswordGeneratorService;
import com.vaultx.service.VaultService;
import com.vaultx.service.impl.DefaultPasswordGeneratorService;
import com.vaultx.service.impl.MockAuthService;
import com.vaultx.service.impl.MockVaultService;
import com.vaultx.ui.MainFrame;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;

/**
 * VaultX Desktop Application Launcher.
 * Sets up High-DPI graphics rendering, modern FlatLaf dark look & feel,
 * and dependency injection for services.
 */
public class VaultXApp {

    public static void main(String[] args) {
        // High-DPI display hints and smooth font rasterization
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Initialize modern FlatLaf dark theme
        Theme.setupFlatLaf();

        // Launch UI on the Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Dependency Injection: Service layer
                PasswordGeneratorService generatorService = new DefaultPasswordGeneratorService();
                VaultService vaultService = new MockVaultService(generatorService);
                AuthService authService = new MockAuthService();

                // Initialize Main Application Frame
                MainFrame frame = new MainFrame(authService, vaultService, generatorService);
                frame.setVisible(true);

                System.out.println("=================================================");
                System.out.println("  VaultX Enterprise Desktop Frontend v2.4.0 Started");
                System.out.println("  Demo Master Password: " + MockAuthService.DEFAULT_MASTER_PASSWORD);
                System.out.println("=================================================");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to launch VaultX Desktop: " + e.getMessage(),
                        "Initialization Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
