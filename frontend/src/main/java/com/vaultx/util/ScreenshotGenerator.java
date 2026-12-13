package com.vaultx.util;

import com.vaultx.model.Credential;
import com.vaultx.service.impl.DefaultPasswordGeneratorService;
import com.vaultx.service.impl.MockAuthService;
import com.vaultx.service.impl.MockVaultService;
import com.vaultx.ui.MainFrame;
import com.vaultx.ui.dialogs.AddEditCredentialDialog;
import com.vaultx.ui.theme.Theme;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Utility that programmatically renders each screen of VaultX into high-res PNG images.
 */
public class ScreenshotGenerator {

    private static final String ARTIFACT_DIR = "C:/Users/Kaush/.gemini/antigravity/brain/8c82379b-5524-4cf7-8d34-8d063841e90e";
    private static final String LOCAL_DIR = "screenshots";

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "false");
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        Theme.setupFlatLaf();

        File localFolder = new File(LOCAL_DIR);
        if (!localFolder.exists()) localFolder.mkdirs();

        File artifactFolder = new File(ARTIFACT_DIR);
        if (!artifactFolder.exists()) artifactFolder.mkdirs();

        try {
            DefaultPasswordGeneratorService genService = new DefaultPasswordGeneratorService();
            MockVaultService vaultService = new MockVaultService(genService);
            MockAuthService authService = new MockAuthService();

            MainFrame frame = new MainFrame(authService, vaultService, genService);
            frame.addNotify();
            frame.setSize(1280, 820);
            frame.validate();

            // 1. Capture Login Screen
            saveFrameImage(frame, "01_login_screen.png");

            // Unlock vault to reveal main screens
            frame.showMainApp();
            frame.validate();

            // 2. Capture Dashboard
            frame.navigateToView("Dashboard");
            frame.validate();
            saveFrameImage(frame, "02_dashboard_screen.png");

            // 3. Capture My Vault
            frame.navigateToView("My Vault");
            frame.validate();
            saveFrameImage(frame, "03_vault_screen.png");

            // 4. Capture Password Generator
            frame.navigateToView("Password Generator");
            frame.validate();
            saveFrameImage(frame, "04_generator_screen.png");

            // 5. Capture Security Center
            frame.navigateToView("Security Center");
            frame.validate();
            saveFrameImage(frame, "05_security_center_screen.png");

            // 6. Capture Settings
            frame.navigateToView("Settings");
            frame.validate();
            saveFrameImage(frame, "06_settings_screen.png");

            // 7. Capture Add / Edit Credential Dialog
            Credential sampleCred = vaultService.getAllCredentials().get(0);
            AddEditCredentialDialog dialog = new AddEditCredentialDialog(frame, sampleCred, genService);
            dialog.addNotify();
            dialog.pack();
            dialog.validate();
            saveDialogImage(dialog, "07_add_edit_dialog.png");
            dialog.dispose();

            frame.dispose();
            System.out.println("ALL SCREENSHOTS GENERATED SUCCESSFULLY!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void saveFrameImage(MainFrame frame, String filename) {
        try {
            Container pane = frame.getContentPane();
            pane.setSize(1280, 820);
            layoutRecursively(pane);

            BufferedImage img = new BufferedImage(1280, 820, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            Theme.applyQualityRendering(g2);
            g2.setColor(Theme.BG_DARKEST);
            g2.fillRect(0, 0, 1280, 820);

            pane.printAll(g2);
            g2.dispose();

            File localFile = new File(LOCAL_DIR, filename);
            ImageIO.write(img, "png", localFile);
            System.out.println("Saved local: " + localFile.getAbsolutePath() + " (" + localFile.length() + " bytes)");

            File artifactFile = new File(ARTIFACT_DIR, filename);
            ImageIO.write(img, "png", artifactFile);
        } catch (Exception e) {
            System.err.println("Failed to capture " + filename + ": " + e.getMessage());
        }
    }

    private static void saveDialogImage(JDialog dialog, String filename) {
        try {
            Container pane = dialog.getContentPane();
            Dimension pref = pane.getPreferredSize();
            int w = Math.max(pref.width, 520);
            int h = Math.max(pref.height, 640);
            pane.setSize(w, h);
            layoutRecursively(pane);

            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            Theme.applyQualityRendering(g2);
            g2.setColor(Theme.BG_DARKEST);
            g2.fillRect(0, 0, w, h);

            pane.printAll(g2);
            g2.dispose();

            File localFile = new File(LOCAL_DIR, filename);
            ImageIO.write(img, "png", localFile);
            System.out.println("Saved dialog local: " + localFile.getAbsolutePath() + " (" + localFile.length() + " bytes)");

            File artifactFile = new File(ARTIFACT_DIR, filename);
            ImageIO.write(img, "png", artifactFile);
        } catch (Exception e) {
            System.err.println("Failed to capture dialog: " + e.getMessage());
        }
    }

    private static void layoutRecursively(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) {
            if (child instanceof Container) {
                layoutRecursively((Container) child);
            }
        }
    }
}
