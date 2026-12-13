package com.vaultx.ui.components;

import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * World-class gradient primary button with smooth hover glow and hand cursor.
 */
public class PrimaryButton extends JButton {

    private boolean isHovered = false;
    private boolean isPressed = false;
    private int cornerRadius = 9;

    public PrimaryButton(String text) {
        this(text, null);
    }

    public PrimaryButton(String text, Icon icon) {
        super(text, icon);
        initButton();
    }

    private void initButton() {
        setFont(Theme.FONT_MEDIUM);
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));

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

        if (!isEnabled()) {
            g2.setColor(Theme.BORDER_SUBTLE);
            g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
        } else {
            Color start = isPressed ? new Color(0x43, 0x38, 0xCA) : (isHovered ? new Color(0x4F, 0x46, 0xE5) : Theme.ACCENT_PRIMARY);
            Color end = isPressed ? new Color(0x6D, 0x28, 0xD9) : (isHovered ? new Color(0x7C, 0x3A, 0xED) : Theme.ACCENT_PURPLE);

            GradientPaint gp = new GradientPaint(0, 0, start, w, h, end);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);

            // Subtle top highlight border
            g2.setColor(new Color(255, 255, 255, isHovered ? 70 : 40));
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
