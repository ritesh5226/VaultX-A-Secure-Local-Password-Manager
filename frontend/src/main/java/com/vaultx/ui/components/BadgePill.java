package com.vaultx.ui.components;

import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Modern badge pill with tinted background, colored text, and rounded ends.
 */
public class BadgePill extends JLabel {

    private Color pillBackground;
    private Color pillBorderColor;

    public BadgePill(String text, Color textColor, Color bgColor) {
        this(text, textColor, bgColor, null);
    }

    public BadgePill(String text, Color textColor, Color bgColor, Color borderColor) {
        super(text, SwingConstants.CENTER);
        this.pillBackground = bgColor;
        this.pillBorderColor = borderColor;
        setFont(Theme.FONT_SMALL_BOLD);
        setForeground(textColor);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
    }

    public void setColors(Color textColor, Color bgColor, Color borderColor) {
        setForeground(textColor);
        this.pillBackground = bgColor;
        this.pillBorderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.applyQualityRendering(g2);

        int w = getWidth();
        int h = getHeight();

        // Fill pill
        if (pillBackground != null) {
            g2.setColor(pillBackground);
            g2.fillRoundRect(0, 0, w, h, h, h);
        }

        // Draw border if set
        if (pillBorderColor != null) {
            g2.setColor(pillBorderColor);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
