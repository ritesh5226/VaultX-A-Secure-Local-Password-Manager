package com.vaultx.ui.components;

import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Floating toast notification with auto-dismiss timer and status icon.
 */
public class ToastNotification extends RoundedPanel {

    public enum Type {
        SUCCESS, INFO, WARNING, ERROR
    }

    private final JLabel iconLabel;
    private final JLabel messageLabel;
    private Timer dismissTimer;

    public ToastNotification(String message, Type type) {
        super(10, Theme.BG_PANEL_HOVER, Theme.BORDER_LIGHT, 1);
        setLayout(new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 18));

        Icon icon;
        Color accentColor;
        switch (type) {
            case SUCCESS:
                icon = IconFactory.createCheckIcon(18, Theme.SUCCESS);
                accentColor = Theme.SUCCESS;
                break;
            case WARNING:
                icon = IconFactory.createWarningIcon(18, Theme.WARNING);
                accentColor = Theme.WARNING;
                break;
            case ERROR:
                icon = IconFactory.createWarningIcon(18, Theme.DANGER);
                accentColor = Theme.DANGER;
                break;
            default:
                icon = IconFactory.createVaultLogo(18);
                accentColor = Theme.ACCENT_PRIMARY;
                break;
        }

        iconLabel = new JLabel(icon);
        messageLabel = new JLabel(message);
        messageLabel.setFont(Theme.FONT_MEDIUM);
        messageLabel.setForeground(Theme.TEXT_PRIMARY);

        add(iconLabel, BorderLayout.WEST);
        add(messageLabel, BorderLayout.CENTER);

        setBorderColor(accentColor);
    }

    /**
     * Shows this toast inside a parent container or layered pane, auto-dismissing after displayDurationMs.
     */
    public static void showToast(JComponent parent, String message, Type type) {
        if (parent == null) return;

        JRootPane rootPane = SwingUtilities.getRootPane(parent);
        if (rootPane == null) return;

        JLayeredPane layeredPane = rootPane.getLayeredPane();
        if (layeredPane == null) return;

        ToastNotification toast = new ToastNotification(message, type);
        Dimension pref = toast.getPreferredSize();
        int width = Math.min(pref.width + 40, 420);
        int height = 48;

        int x = (rootPane.getWidth() - width) / 2;
        int y = rootPane.getHeight() - height - 36;
        toast.setBounds(x, y, width, height);

        layeredPane.add(toast, JLayeredPane.POPUP_LAYER);
        layeredPane.repaint();

        Timer timer = new Timer(3200, e -> {
            layeredPane.remove(toast);
            layeredPane.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }
}
