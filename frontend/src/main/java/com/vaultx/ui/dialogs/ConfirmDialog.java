package com.vaultx.ui.dialogs;

import com.vaultx.ui.components.DangerButton;
import com.vaultx.ui.components.GhostButton;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Confirmation dialog for dangerous/destructive actions like deleting credentials.
 */
public class ConfirmDialog extends JDialog {

    private boolean confirmed = false;

    public ConfirmDialog(Frame owner, String title, String message, String confirmActionLabel) {
        super(owner, true);
        setTitle(title);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(16, 20));
        panel.setBackground(Theme.BG_DARKEST);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 20, 24));

        // Center: Icon + Text
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);

        JLabel iconLabel = new JLabel(IconFactory.createWarningIcon(32, Theme.DANGER));
        body.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_SUBTITLE);
        titleLabel.setForeground(Theme.TEXT_PRIMARY);

        JLabel messageLabel = new JLabel("<html><body style='width: 260px'>" + message + "</body></html>");
        messageLabel.setFont(Theme.FONT_REGULAR);
        messageLabel.setForeground(Theme.TEXT_SECONDARY);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(messageLabel);
        body.add(textPanel, BorderLayout.CENTER);

        panel.add(body, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        GhostButton cancelBtn = new GhostButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        DangerButton confirmBtn = new DangerButton(confirmActionLabel);
        confirmBtn.addActionListener(e -> {
            confirmed = true;
            dispose();
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(confirmBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public static boolean showConfirmation(Frame owner, String title, String message, String confirmActionLabel) {
        ConfirmDialog dialog = new ConfirmDialog(owner, title, message, confirmActionLabel);
        dialog.setVisible(true);
        return dialog.isConfirmed();
    }
}
