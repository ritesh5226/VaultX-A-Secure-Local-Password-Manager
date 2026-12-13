package com.vaultx.ui.components;

import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Destructive action button with red tinted hover for delete/critical operations.
 */
public class DangerButton extends JButton {

    private boolean isHovered = false;
    private int cornerRadius = 8;

    public DangerButton(String text) {
        this(text, null);
    }

    public DangerButton(String text, Icon icon) {
        super(text, icon);
        initButton();
    }

    private void initButton() {
        setFont(Theme.FONT_MEDIUM);
        setForeground(Theme.DANGER);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    isHovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.applyQualityRendering(g2);

        int w = getWidth();
        int h = getHeight();

        if (isHovered && isEnabled()) {
            g2.setColor(Theme.DANGER_BG);
            g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
            g2.setColor(Theme.DANGER);
        } else {
            g2.setColor(new Color(Theme.DANGER.getRed(), Theme.DANGER.getGreen(), Theme.DANGER.getBlue(), 30));
            g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
            g2.setColor(new Color(Theme.DANGER.getRed(), Theme.DANGER.getGreen(), Theme.DANGER.getBlue(), 80));
        }

        g2.setStroke(new BasicStroke(1));
        g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
    }
}
