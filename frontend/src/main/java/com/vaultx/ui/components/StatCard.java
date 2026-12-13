package com.vaultx.ui.components;

import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * World-class metric stat card with icon gradient badge, large number, and trend badge.
 */
public class StatCard extends RoundedPanel {

    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtextLabel;
    private final JPanel iconContainer;

    public StatCard(String title, String value, String subtext, Icon icon, Color iconBg) {
        super(12, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        setLayout(new BorderLayout(14, 0));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Left Icon Badge with subtle gradient
        iconContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.applyQualityRendering(g2);
                Color c = iconBg != null ? iconBg : Theme.BG_PANEL_HOVER;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(255, 255, 255, 25));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconContainer.setOpaque(false);
        iconContainer.setPreferredSize(new Dimension(42, 42));
        iconContainer.setMinimumSize(new Dimension(42, 42));
        iconContainer.setLayout(new GridBagLayout());
        iconContainer.add(new JLabel(icon));

        // Center Text
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_SMALL_BOLD);
        titleLabel.setForeground(Theme.TEXT_MUTED);

        valueLabel = new JLabel(value);
        valueLabel.setFont(new Font(Theme.FONT_DISPLAY.getFamily(), Font.BOLD, 26));
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        subtextLabel = new JLabel(subtext);
        subtextLabel.setFont(Theme.FONT_SMALL);
        subtextLabel.setForeground(Theme.TEXT_SECONDARY);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(valueLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(subtextLabel);

        add(iconContainer, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackgroundColor(Theme.BG_PANEL_HOVER);
                setBorderColor(Theme.BORDER_LIGHT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackgroundColor(Theme.BG_PANEL);
                setBorderColor(Theme.BORDER_SUBTLE);
            }
        });
    }

    public void updateValues(String value, String subtext) {
        valueLabel.setText(value);
        if (subtext != null) subtextLabel.setText(subtext);
        repaint();
    }
}
