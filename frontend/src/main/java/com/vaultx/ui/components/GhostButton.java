package com.vaultx.ui.components;

import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Secondary ghost button with subtle border and translucent hover fill.
 */
public class GhostButton extends JButton {

    private boolean isHovered = false;
    private boolean isPressed = false;
    private int cornerRadius = 8;
    private Color borderColor = Theme.BORDER_SUBTLE;
    private Color hoverBorderColor = Theme.BORDER_LIGHT;
    private Color hoverFill = Theme.BG_PANEL_HOVER;

    public GhostButton(String text) {
        this(text, null);
    }

    public GhostButton(String text, Icon icon) {
        super(text, icon);
        initButton();
    }

    private void initButton() {
        setFont(Theme.FONT_MEDIUM);
        setForeground(Theme.TEXT_PRIMARY);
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

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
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
            g2.setColor(hoverFill);
            g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
        }

        // Border
        Color border = isHovered ? hoverBorderColor : borderColor;
        if (!isEnabled()) border = Theme.BORDER_SUBTLE;
        g2.setColor(border);
        g2.setStroke(new BasicStroke(1));
        g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
    }
}
