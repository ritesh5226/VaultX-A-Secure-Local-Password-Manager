package com.vaultx.ui.components;

import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern password field with inline eye reveal toggle button.
 */
public class ModernPasswordField extends JPanel {

    private final JPasswordField passwordField;
    private final JLabel eyeButton;
    private boolean isRevealed = false;
    private boolean isFocused = false;
    private final int cornerRadius = 8;
    private final char defaultEchoChar;

    public ModernPasswordField() {
        this("");
    }

    public ModernPasswordField(String placeholder) {
        setLayout(new BorderLayout());
        setOpaque(false);

        passwordField = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && placeholder != null && !placeholder.isEmpty() && !isFocused) {
                    Graphics2D gText = (Graphics2D) g.create();
                    Theme.applyQualityRendering(gText);
                    gText.setColor(Theme.TEXT_MUTED);
                    gText.setFont(getFont());
                    FontMetrics fm = gText.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    gText.drawString(placeholder, getInsets().left, y);
                    gText.dispose();
                }
            }
        };

        defaultEchoChar = passwordField.getEchoChar();
        passwordField.setFont(Theme.FONT_REGULAR);
        passwordField.setForeground(Theme.TEXT_PRIMARY);
        passwordField.setCaretColor(Theme.TEXT_PRIMARY);
        passwordField.setBackground(Theme.BG_INPUT);
        passwordField.setOpaque(false);
        passwordField.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 8));

        eyeButton = new JLabel(IconFactory.createEyeIcon(18, Theme.TEXT_MUTED));
        eyeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eyeButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        eyeButton.setToolTipText("Show / Hide password");

        eyeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleVisibility();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                updateEyeIcon(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                updateEyeIcon(false);
            }
        });

        passwordField.addFocusListener(new FocusAdapter() {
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

        add(passwordField, BorderLayout.CENTER);
        add(eyeButton, BorderLayout.EAST);
    }

    private void updateEyeIcon(boolean hover) {
        Color c = hover ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED;
        if (isRevealed) {
            eyeButton.setIcon(IconFactory.createEyeOffIcon(18, c));
        } else {
            eyeButton.setIcon(IconFactory.createEyeIcon(18, c));
        }
    }

    public void toggleVisibility() {
        isRevealed = !isRevealed;
        if (isRevealed) {
            passwordField.setEchoChar((char) 0);
        } else {
            passwordField.setEchoChar(defaultEchoChar);
        }
        updateEyeIcon(false);
    }

    public char[] getPassword() {
        return passwordField.getPassword();
    }

    public void setPassword(String password) {
        passwordField.setText(password);
    }

    public JPasswordField getInnerField() {
        return passwordField;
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
