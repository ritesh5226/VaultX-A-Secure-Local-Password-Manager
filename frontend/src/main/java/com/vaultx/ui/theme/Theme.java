package com.vaultx.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * World-Class Design System, Color Palette, Typography and FlatLaf Styling for VaultX.
 * Inspired by Linear, 1Password 8, Raycast, and SentinelOne.
 */
public class Theme {

    // --- Color Palette: Deep Obsidian & Midnight Slate ---
    public static final Color BG_DARKEST        = new Color(0x0A, 0x0D, 0x14); // Canvas
    public static final Color BG_SIDEBAR        = new Color(0x0E, 0x12, 0x1B); // Sidebar
    public static final Color BG_HEADER         = new Color(0x0C, 0x10, 0x18); // Header
    public static final Color BG_PANEL          = new Color(0x13, 0x18, 0x24); // Surface Cards
    public static final Color BG_PANEL_HOVER    = new Color(0x1A, 0x21, 0x32); // Card Hover
    public static final Color BG_INPUT          = new Color(0x16, 0x1C, 0x2A); // Inputs
    public static final Color BG_INPUT_HOVER    = new Color(0x1C, 0x24, 0x36); // Input Hover

    // --- Borders & Dividers ---
    public static final Color BORDER_SUBTLE     = new Color(0x22, 0x2B, 0x3E); // Cards
    public static final Color BORDER_LIGHT      = new Color(0x32, 0x3F, 0x58); // Hover
    public static final Color BORDER_FOCUS      = new Color(0x63, 0x66, 0xF1); // Active Ring

    // --- Accents & Gradients ---
    public static final Color ACCENT_PRIMARY    = new Color(0x63, 0x66, 0xF1); // Electric Indigo
    public static final Color ACCENT_HOVER      = new Color(0x4F, 0x46, 0xE5); // Deep Indigo
    public static final Color ACCENT_PURPLE     = new Color(0x8B, 0x5C, 0xF6); // Violet
    public static final Color ACCENT_CYAN       = new Color(0x06, 0xB6, 0xD4); // Cyber Cyan

    // --- Semantic Status Colors ---
    public static final Color SUCCESS           = new Color(0x10, 0xB9, 0x81); // Emerald
    public static final Color SUCCESS_BG        = new Color(0x06, 0x4E, 0x3B); // Emerald tint
    public static final Color WARNING           = new Color(0xF5, 0x9E, 0x0B); // Amber
    public static final Color WARNING_BG        = new Color(0x78, 0x35, 0x0F); // Amber tint
    public static final Color DANGER            = new Color(0xEF, 0x44, 0x44); // Crimson
    public static final Color DANGER_BG         = new Color(0x7F, 0x1D, 0x1D); // Crimson tint
    public static final Color INFO              = new Color(0x38, 0xBD, 0xF8); // Sky Blue

    // --- Typography Colors ---
    public static final Color TEXT_PRIMARY      = new Color(0xF8, 0xFA, 0xFC); // Slate 50
    public static final Color TEXT_SECONDARY    = new Color(0x94, 0xA3, 0xB8); // Slate 400
    public static final Color TEXT_MUTED        = new Color(0x64, 0x74, 0x8B); // Slate 500
    public static final Color TEXT_ACCENT       = new Color(0xA5, 0xB4, 0xFC); // Indigo 200

    // --- Typography Fonts ---
    private static final String FONT_FAMILY = getPreferredFontFamily();

    public static final Font FONT_DISPLAY       = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_TITLE         = new Font(FONT_FAMILY, Font.BOLD, 17);
    public static final Font FONT_SUBTITLE      = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_REGULAR       = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_MEDIUM        = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL         = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD    = new Font(FONT_FAMILY, Font.BOLD, 11);
    public static final Font FONT_MONO          = new Font("Consolas", Font.BOLD, 14);
    public static final Font FONT_MONO_LARGE    = new Font("Consolas", Font.BOLD, 19);

    private static String getPreferredFontFamily() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] fontNames = ge.getAvailableFontFamilyNames();
        for (String f : fontNames) {
            if ("Segoe UI".equalsIgnoreCase(f)) return "Segoe UI";
            if ("Inter".equalsIgnoreCase(f)) return "Inter";
            if ("San Francisco".equalsIgnoreCase(f)) return "San Francisco";
        }
        return "Dialog";
    }

    public static void setupFlatLaf() {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            System.err.println("FlatLaf warning: " + e.getMessage());
        }

        UIManager.put("Panel.background", BG_PANEL);
        UIManager.put("Viewport.background", BG_DARKEST);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", BG_DARKEST);
        UIManager.put("ScrollBar.thumb", BORDER_SUBTLE);
        UIManager.put("ScrollBar.hoverThumbColor", BORDER_LIGHT);

        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);

        UIManager.put("ToolTip.background", BG_PANEL_HOVER);
        UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(BORDER_SUBTLE));
    }

    public static void applyQualityRendering(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }
}
