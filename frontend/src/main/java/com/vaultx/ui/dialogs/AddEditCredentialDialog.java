package com.vaultx.ui.dialogs;

import com.vaultx.model.Credential;
import com.vaultx.model.CredentialCategory;
import com.vaultx.model.GeneratorOptions;
import com.vaultx.model.PasswordStrength;
import com.vaultx.service.PasswordGeneratorService;
import com.vaultx.ui.components.*;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

/**
 * World-class modal dialog for adding and editing credentials with
 * integrated password generator and real-time entropy telemetry meter.
 */
public class AddEditCredentialDialog extends JDialog {

    private final PasswordGeneratorService generatorService;
    private Credential credential;
    private boolean saved = false;

    // Form inputs
    private ModernTextField titleField;
    private ModernTextField urlField;
    private JComboBox<CredentialCategory> categoryComboBox;
    private ModernTextField usernameField;
    private ModernPasswordField passwordField;
    private ModernTextArea notesArea;
    private JCheckBox favoriteCheckBox;
    private JLabel errorLabel;

    // Password strength meter
    private JPanel strengthMeterBar;
    private JLabel strengthLabel;

    public AddEditCredentialDialog(Frame owner, Credential credentialToEdit, PasswordGeneratorService generatorService) {
        super(owner, true);
        this.generatorService = generatorService;
        this.credential = credentialToEdit != null ? credentialToEdit.copy() : new Credential();

        setTitle(credentialToEdit == null ? "VaultX — Add New Credential" : "VaultX — Edit Credential");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        initComponents(credentialToEdit != null);
        pack();
        setLocationRelativeTo(owner);
    }

    private void initComponents(boolean isEditMode) {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(Theme.BG_DARKEST);
        contentPane.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(12, 0));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel titleHeader = new JLabel(isEditMode ? "Edit Credential Entry" : "New Secure Credential");
        titleHeader.setFont(Theme.FONT_TITLE);
        titleHeader.setForeground(Theme.TEXT_PRIMARY);

        JLabel subHeader = new JLabel("All secrets are encrypted with AES-256 before storage.");
        subHeader.setFont(Theme.FONT_SMALL);
        subHeader.setForeground(Theme.TEXT_SECONDARY);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(titleHeader);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(subHeader);

        headerPanel.add(headerText, BorderLayout.CENTER);
        contentPane.add(headerPanel, BorderLayout.NORTH);

        // Form Fields (GridBagLayout)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0;
        int row = 0;

        // Title Field
        formPanel.add(createFieldLabel("Title / Service Name *"), getGbc(gbc, row++));
        titleField = new ModernTextField("e.g. GitHub, AWS Console, Stripe");
        titleField.setText(credential.getTitle() != null ? credential.getTitle() : "");
        formPanel.add(titleField, getGbc(gbc, row++));

        // Category & Favorite Row
        JPanel catFavPanel = new JPanel(new BorderLayout(16, 0));
        catFavPanel.setOpaque(false);

        JPanel catLeft = new JPanel(new BorderLayout(0, 4));
        catLeft.setOpaque(false);
        catLeft.add(createFieldLabel("Category"), BorderLayout.NORTH);
        categoryComboBox = new JComboBox<>(CredentialCategory.values());
        categoryComboBox.setFont(Theme.FONT_REGULAR);
        categoryComboBox.setBackground(Theme.BG_INPUT);
        categoryComboBox.setForeground(Theme.TEXT_PRIMARY);
        if (credential.getCategory() != null) {
            categoryComboBox.setSelectedItem(credential.getCategory());
        }
        catLeft.add(categoryComboBox, BorderLayout.CENTER);

        JPanel favRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 18));
        favRight.setOpaque(false);
        favoriteCheckBox = new JCheckBox("Mark as Favorite");
        favoriteCheckBox.setFont(Theme.FONT_REGULAR);
        favoriteCheckBox.setForeground(Theme.TEXT_PRIMARY);
        favoriteCheckBox.setOpaque(false);
        favoriteCheckBox.setSelected(credential.isFavorite());
        favRight.add(favoriteCheckBox);

        catFavPanel.add(catLeft, BorderLayout.CENTER);
        catFavPanel.add(favRight, BorderLayout.EAST);
        formPanel.add(catFavPanel, getGbc(gbc, row++));

        // Website URL Field
        formPanel.add(createFieldLabel("Website URL"), getGbc(gbc, row++));
        urlField = new ModernTextField("https://example.com");
        urlField.setText(credential.getUrl() != null ? credential.getUrl() : "");
        formPanel.add(urlField, getGbc(gbc, row++));

        // Username Field
        formPanel.add(createFieldLabel("Username / Email"), getGbc(gbc, row++));
        usernameField = new ModernTextField("alex.morgan@company.com");
        usernameField.setText(credential.getUsername() != null ? credential.getUsername() : "");
        formPanel.add(usernameField, getGbc(gbc, row++));

        // Password Field with Generate Button
        JPanel pwdLabelPanel = new JPanel(new BorderLayout());
        pwdLabelPanel.setOpaque(false);
        pwdLabelPanel.add(createFieldLabel("Password *"), BorderLayout.WEST);

        JLabel genBtn = new JLabel("Generate Strong Key", IconFactory.createGeneratorIcon(14, Theme.ACCENT_CYAN), SwingConstants.RIGHT);
        genBtn.setFont(Theme.FONT_SMALL_BOLD);
        genBtn.setForeground(Theme.ACCENT_CYAN);
        genBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        genBtn.setToolTipText("Auto-generate a secure 20-character password");
        genBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                String gen = generatorService.generate(new GeneratorOptions(20, true, true, true, true, true));
                passwordField.setPassword(gen);
                updateStrengthMeter();
            }
        });
        pwdLabelPanel.add(genBtn, BorderLayout.EAST);
        formPanel.add(pwdLabelPanel, getGbc(gbc, row++));

        passwordField = new ModernPasswordField("Enter master or service password");
        if (credential.getPassword() != null) {
            passwordField.setPassword(credential.getPassword());
        }
        formPanel.add(passwordField, getGbc(gbc, row++));

        // Password Strength Meter Bar
        JPanel strengthContainer = new JPanel(new BorderLayout(10, 0));
        strengthContainer.setOpaque(false);
        strengthContainer.setBorder(BorderFactory.createEmptyBorder(2, 2, 4, 2));

        strengthMeterBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.applyQualityRendering(g2);
                int w = getWidth();
                int h = getHeight();

                String pwd = new String(passwordField.getPassword());
                PasswordStrength strength = generatorService.calculateStrength(pwd);

                int segments = 4;
                int gap = 6;
                int segWidth = (w - (gap * (segments - 1))) / segments;
                int activeSegments = pwd.isEmpty() ? 0 : strength.getLevel();

                for (int i = 0; i < segments; i++) {
                    int x = i * (segWidth + gap);
                    if (i < activeSegments) {
                        g2.setColor(strength.getColor());
                    } else {
                        g2.setColor(Theme.BORDER_SUBTLE);
                    }
                    g2.fillRoundRect(x, 2, segWidth, h - 4, 4, 4);
                }
                g2.dispose();
            }
        };
        strengthMeterBar.setPreferredSize(new Dimension(240, 8));
        strengthMeterBar.setOpaque(false);

        strengthLabel = new JLabel("Password strength analysis");
        strengthLabel.setFont(Theme.FONT_SMALL);
        strengthLabel.setForeground(Theme.TEXT_MUTED);

        strengthContainer.add(strengthMeterBar, BorderLayout.CENTER);
        strengthContainer.add(strengthLabel, BorderLayout.EAST);
        formPanel.add(strengthContainer, getGbc(gbc, row++));

        // Notes Field
        formPanel.add(createFieldLabel("Notes (Optional)"), getGbc(gbc, row++));
        notesArea = new ModernTextArea(3, 30, "Add recovery codes, PIN, or extra account context...");
        notesArea.setText(credential.getNotes() != null ? credential.getNotes() : "");
        formPanel.add(notesArea, getGbc(gbc, row++));

        // Error message banner
        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        formPanel.add(errorLabel, getGbc(gbc, row++));

        contentPane.add(formPanel, BorderLayout.CENTER);

        // Footer Actions: Cancel & Save
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        footerPanel.setOpaque(false);

        GhostButton cancelBtn = new GhostButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        PrimaryButton saveBtn = new PrimaryButton(isEditMode ? "Save Changes" : "Save Credential", IconFactory.createCheckIcon(16, Color.WHITE));
        saveBtn.addActionListener(e -> attemptSave());

        footerPanel.add(cancelBtn);
        footerPanel.add(saveBtn);
        contentPane.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(contentPane);

        passwordField.getInnerField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateStrengthMeter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateStrengthMeter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateStrengthMeter(); }
        });

        updateStrengthMeter();
    }

    private GridBagConstraints getGbc(GridBagConstraints base, int row) {
        GridBagConstraints g = (GridBagConstraints) base.clone();
        g.gridy = row;
        return g;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SMALL_BOLD);
        label.setForeground(Theme.TEXT_SECONDARY);
        return label;
    }

    private void updateStrengthMeter() {
        String pwd = new String(passwordField.getPassword());
        if (pwd.isEmpty()) {
            strengthLabel.setText("No password entered");
            strengthLabel.setForeground(Theme.TEXT_MUTED);
        } else {
            PasswordStrength strength = generatorService.calculateStrength(pwd);
            int entropy = generatorService.calculateEntropyBits(pwd);
            strengthLabel.setText(strength.getLabel() + " (" + entropy + "-bit entropy)");
            strengthLabel.setForeground(strength.getColor());
        }
        strengthMeterBar.repaint();
    }

    private void attemptSave() {
        String title = titleField.getText().trim();
        String pwd = new String(passwordField.getPassword());

        if (title.isEmpty()) {
            errorLabel.setText("Please enter a title / service name.");
            titleField.requestFocusInWindow();
            return;
        }

        if (pwd.isEmpty()) {
            errorLabel.setText("Password cannot be empty.");
            passwordField.getInnerField().requestFocusInWindow();
            return;
        }

        credential.setTitle(title);
        credential.setUrl(urlField.getText().trim());
        credential.setUsername(usernameField.getText().trim());
        credential.setPassword(pwd);
        credential.setCategory((CredentialCategory) categoryComboBox.getSelectedItem());
        credential.setNotes(notesArea.getText().trim());
        credential.setFavorite(favoriteCheckBox.isSelected());

        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public Credential getCredential() {
        return credential;
    }
}
