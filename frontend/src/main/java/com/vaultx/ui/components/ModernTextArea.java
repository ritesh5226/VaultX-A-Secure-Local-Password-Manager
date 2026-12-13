package com.vaultx.ui.components;

import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Modern multiline text area with dark background and focus borders.
 */
public class ModernTextArea extends JPanel {

    private final JTextArea textArea;
    private boolean isFocused = false;
    private final int cornerRadius = 8;

    public ModernTextArea(int rows, int cols, String placeholder) {
        setLayout(new BorderLayout());
        setOpaque(false);

        textArea = new JTextArea(rows, cols) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty() && !isFocused) {
                    Graphics2D gText = (Graphics2D) g.create();
                    Theme.applyQualityRendering(gText);
                    gText.setColor(Theme.TEXT_MUTED);
                    gText.setFont(getFont());
                    gText.drawString(placeholder, getInsets().left, getInsets().top + gText.getFontMetrics().getAscent());
                    gText.dispose();
                }
            }
        };

        textArea.setFont(Theme.FONT_REGULAR);
        textArea.setForeground(Theme.TEXT_PRIMARY);
        textArea.setCaretColor(Theme.TEXT_PRIMARY);
        textArea.setBackground(Theme.BG_INPUT);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setOpaque(false);
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        textArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });

        add(textArea, BorderLayout.CENTER);
    }

    public String getText() {
        return textArea.getText();
    }

    public void setText(String text) {
        textArea.setText(text);
    }

    public JTextArea getTextArea() {
        return textArea;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.applyQualityRendering(g2);

        int w = getWidth();
        int h = getHeight();

        // Background
        g2.setColor(isFocused ? Theme.BG_INPUT_HOVER : Theme.BG_INPUT);
        g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);

        // Border
        Color border = isFocused ? Theme.BORDER_FOCUS : Theme.BORDER_SUBTLE;
        g2.setColor(border);
        g2.setStroke(new BasicStroke(isFocused ? 1.5f : 1.0f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
    }
}
