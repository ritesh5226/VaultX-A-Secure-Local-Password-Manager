package com.vaultx.ui.components;

import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * High-performance search input with embedded icon and real-time query listener.
 */
public class SearchField extends JPanel {

    private final JTextField textField;
    private final JLabel searchIconLabel;
    private final JLabel clearLabel;
    private boolean isFocused = false;
    private final int cornerRadius = 8;
    private Consumer<String> onSearchCallback;

    public SearchField(String placeholder) {
        setLayout(new BorderLayout(8, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        searchIconLabel = new JLabel(IconFactory.createSearchIcon(16, Theme.TEXT_MUTED));
        searchIconLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));

        textField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty() && !isFocused) {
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

        textField.setFont(Theme.FONT_REGULAR);
        textField.setForeground(Theme.TEXT_PRIMARY);
        textField.setCaretColor(Theme.TEXT_PRIMARY);
        textField.setBackground(Theme.BG_INPUT);
        textField.setOpaque(false);
        textField.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 4));

        clearLabel = new JLabel("✕");
        clearLabel.setFont(Theme.FONT_SMALL_BOLD);
        clearLabel.setForeground(Theme.TEXT_MUTED);
        clearLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearLabel.setVisible(false);
        clearLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 8));

        clearLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                textField.setText("");
                textField.requestFocusInWindow();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                clearLabel.setForeground(Theme.TEXT_PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                clearLabel.setForeground(Theme.TEXT_MUTED);
            }
        });

        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                searchIconLabel.setIcon(IconFactory.createSearchIcon(16, Theme.ACCENT_PRIMARY));
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                searchIconLabel.setIcon(IconFactory.createSearchIcon(16, Theme.TEXT_MUTED));
                repaint();
            }
        });

        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { fireUpdate(); }
            @Override
            public void removeUpdate(DocumentEvent e) { fireUpdate(); }
            @Override
            public void changedUpdate(DocumentEvent e) { fireUpdate(); }

            private void fireUpdate() {
                String text = textField.getText();
                clearLabel.setVisible(!text.isEmpty());
                if (onSearchCallback != null) {
                    onSearchCallback.accept(text);
                }
            }
        });

        add(searchIconLabel, BorderLayout.WEST);
        add(textField, BorderLayout.CENTER);
        add(clearLabel, BorderLayout.EAST);
    }

    public void setOnSearchCallback(Consumer<String> callback) {
        this.onSearchCallback = callback;
    }

    public String getText() {
        return textField.getText();
    }

    public void setText(String text) {
        textField.setText(text);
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
