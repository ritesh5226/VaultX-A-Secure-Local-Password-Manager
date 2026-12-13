package com.vaultx.ui.views;

import com.vaultx.model.Credential;
import com.vaultx.model.CredentialCategory;
import com.vaultx.model.PasswordStrength;
import com.vaultx.service.PasswordGeneratorService;
import com.vaultx.service.VaultService;
import com.vaultx.ui.components.*;
import com.vaultx.ui.dialogs.AddEditCredentialDialog;
import com.vaultx.ui.dialogs.ConfirmDialog;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * World-class Vault item browser with real-time search, vector icon tab filters,
 * precise alignment, and credential management cards.
 */
public class VaultView extends JPanel {

    private final VaultService vaultService;
    private final PasswordGeneratorService generatorService;

    // Filters & Search
    private SearchField searchField;
    private JComboBox<String> sortComboBox;
    private JPanel categoryTabBar;
    private JPanel credentialsListPanel;
    private JLabel countLabel;

    private String currentCategoryFilter = "ALL";
    private boolean onlyFavorites = false;
    private final Map<String, Boolean> revealedPasswords = new HashMap<>();

    public VaultView(VaultService vaultService, PasswordGeneratorService generatorService) {
        this.vaultService = vaultService;
        this.generatorService = generatorService;

        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARKEST);

        initComponents();
        refreshList();

        vaultService.addVaultChangeListener(this::refreshList);
    }

    private void initComponents() {
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setBackground(Theme.BG_DARKEST);
        topContainer.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));

        // 1. Top Bar: Header Title + Primary Action
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel pageTitle = new JLabel("My Vault");
        pageTitle.setFont(Theme.FONT_DISPLAY);
        pageTitle.setForeground(Theme.TEXT_PRIMARY);

        countLabel = new JLabel("Synchronizing vault credentials...");
        countLabel.setFont(Theme.FONT_REGULAR);
        countLabel.setForeground(Theme.TEXT_SECONDARY);

        titlePanel.add(pageTitle);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(countLabel);

        PrimaryButton newBtn = new PrimaryButton("New Item", IconFactory.createPlusIcon(16, Color.WHITE));
        newBtn.addActionListener(e -> openAddDialog());

        headerRow.add(titlePanel, BorderLayout.WEST);
        headerRow.add(newBtn, BorderLayout.EAST);
        topContainer.add(headerRow);
        topContainer.add(Box.createVerticalStrut(18));

        // 2. Search & Sort Row
        JPanel searchSortRow = new JPanel(new BorderLayout(14, 0));
        searchSortRow.setOpaque(false);

        searchField = new SearchField("Search vault by service, username, URL, or notes...");
        searchField.setOnSearchCallback(q -> refreshList());

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        sortPanel.setOpaque(false);
        JLabel sortLabel = new JLabel("Sort:");
        sortLabel.setFont(Theme.FONT_SMALL_BOLD);
        sortLabel.setForeground(Theme.TEXT_MUTED);

        sortComboBox = new JComboBox<>(new String[]{
                "Name A-Z",
                "Name Z-A",
                "Strength (High)",
                "Strength (Low)",
                "Recently Modified"
        });
        sortComboBox.setFont(Theme.FONT_REGULAR);
        sortComboBox.setBackground(Theme.BG_INPUT);
        sortComboBox.setForeground(Theme.TEXT_PRIMARY);
        sortComboBox.addActionListener(e -> refreshList());

        sortPanel.add(sortLabel);
        sortPanel.add(sortComboBox);

        searchSortRow.add(searchField, BorderLayout.CENTER);
        searchSortRow.add(sortPanel, BorderLayout.EAST);
        topContainer.add(searchSortRow);
        topContainer.add(Box.createVerticalStrut(14));

        // 3. Category Filter Tabs (with clean vector icons, NO broken emojis)
        categoryTabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        categoryTabBar.setOpaque(false);
        buildCategoryTabs();
        topContainer.add(categoryTabBar);

        add(topContainer, BorderLayout.NORTH);

        // 4. Scrollable Credentials List
        credentialsListPanel = new JPanel();
        credentialsListPanel.setLayout(new BoxLayout(credentialsListPanel, BoxLayout.Y_AXIS));
        credentialsListPanel.setBackground(Theme.BG_DARKEST);
        credentialsListPanel.setBorder(BorderFactory.createEmptyBorder(8, 32, 28, 32));

        JScrollPane scrollPane = new JScrollPane(credentialsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG_DARKEST);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void buildCategoryTabs() {
        categoryTabBar.removeAll();

        addTabButton("All Items", IconFactory.createDashboardIcon(14, Theme.TEXT_SECONDARY), "ALL", false);
        addTabButton("Favorites", IconFactory.createStarIcon(14, new Color(0xFB, 0xBF, 0x24), true), "FAV", true);
        addTabButton("Logins", IconFactory.createVaultKeyIcon(14, Theme.TEXT_SECONDARY), "LOGINS", false);
        addTabButton("Credit Cards", IconFactory.createCreditCardIcon(14, Theme.TEXT_SECONDARY), "CREDIT_CARDS", false);
        addTabButton("Secure Notes", IconFactory.createSecureNoteIcon(14, Theme.TEXT_SECONDARY), "SECURE_NOTES", false);
        addTabButton("Servers & API", IconFactory.createServerIcon(14, Theme.TEXT_SECONDARY), "SERVERS", false);

        categoryTabBar.revalidate();
        categoryTabBar.repaint();
    }

    private void addTabButton(String label, Icon icon, String filterKey, boolean favOnly) {
        boolean isSelected = favOnly ? onlyFavorites : (!onlyFavorites && currentCategoryFilter.equals(filterKey));

        JButton btn = new JButton(label, icon);
        btn.setFont(Theme.FONT_SMALL_BOLD);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btn.setForeground(isSelected ? Color.WHITE : Theme.TEXT_SECONDARY);

        btn.addActionListener(e -> {
            if (favOnly) {
                onlyFavorites = !onlyFavorites;
            } else {
                onlyFavorites = false;
                currentCategoryFilter = filterKey;
            }
            buildCategoryTabs();
            refreshList();
        });

        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.applyQualityRendering(g2);
                if (isSelected) {
                    GradientPaint gp = new GradientPaint(0, 0, Theme.ACCENT_PRIMARY, getWidth(), getHeight(), Theme.ACCENT_PURPLE);
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                } else {
                    g2.setColor(Theme.BG_PANEL);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(Theme.BORDER_SUBTLE);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        wrapper.setOpaque(false);
        wrapper.add(btn, BorderLayout.CENTER);
        categoryTabBar.add(wrapper);
    }

    public void refreshList() {
        String query = searchField != null ? searchField.getText() : "";
        String sort = sortComboBox != null ? (String) sortComboBox.getSelectedItem() : "Name A-Z";

        CredentialCategory cat = null;
        if (!onlyFavorites && !"ALL".equalsIgnoreCase(currentCategoryFilter)) {
            try {
                cat = CredentialCategory.valueOf(currentCategoryFilter);
            } catch (Exception ignored) {}
        }

        List<Credential> filtered = vaultService.searchCredentials(query, cat, onlyFavorites, sort);

        if (countLabel != null) {
            countLabel.setText(filtered.size() + " credential" + (filtered.size() == 1 ? "" : "s") + " stored with zero-knowledge encryption");
        }

        credentialsListPanel.removeAll();

        if (filtered.isEmpty()) {
            credentialsListPanel.add(Box.createVerticalStrut(40));
            credentialsListPanel.add(createEmptyState());
        } else {
            for (Credential cred : filtered) {
                credentialsListPanel.add(createCredentialCard(cred));
                credentialsListPanel.add(Box.createVerticalStrut(8));
            }
        }

        credentialsListPanel.revalidate();
        credentialsListPanel.repaint();
    }

    private JPanel createCredentialCard(Credential cred) {
        RoundedPanel card = new RoundedPanel(12, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setMaximumSize(new Dimension(Short.MAX_VALUE, 68));

        // 1. Left: Monogram Avatar
        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.applyQualityRendering(g2);
                Color start = cred.isFavorite() ? new Color(0x02, 0x84, 0xC7) : new Color(0x43, 0x38, 0xCA);
                Color end = cred.isFavorite() ? new Color(0x06, 0xB6, 0xD4) : new Color(0x63, 0x66, 0xF1);
                GradientPaint gp = new GradientPaint(0, 0, start, getWidth(), getHeight(), end);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                g2.setColor(Color.WHITE);
                g2.setFont(Theme.FONT_SMALL_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                String m = cred.getMonogram();
                int x = (getWidth() - fm.stringWidth(m)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(m, x, y);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(40, 40));
        avatar.setOpaque(false);

        // 2. Center Info: Responsive Grid without truncation
        JPanel centerInfo = new JPanel(new GridLayout(1, 3, 14, 0));
        centerInfo.setOpaque(false);

        // Col A: Title & Domain
        JPanel colTitle = new JPanel();
        colTitle.setOpaque(false);
        colTitle.setLayout(new BoxLayout(colTitle, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(cred.getTitle());
        titleLbl.setFont(Theme.FONT_SUBTITLE);
        titleLbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel domainLbl = new JLabel(cred.getDomain().isEmpty() ? cred.getCategory().getDisplayName() : cred.getDomain());
        domainLbl.setFont(Theme.FONT_SMALL);
        domainLbl.setForeground(Theme.TEXT_MUTED);

        colTitle.add(titleLbl);
        colTitle.add(Box.createVerticalStrut(2));
        colTitle.add(domainLbl);

        // Col B: Username with Copy
        JPanel colUser = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 10));
        colUser.setOpaque(false);

        JLabel userLbl = new JLabel(cred.getUsername() != null && !cred.getUsername().isEmpty() ? cred.getUsername() : "—");
        userLbl.setFont(Theme.FONT_REGULAR);
        userLbl.setForeground(Theme.TEXT_SECONDARY);

        JLabel copyUserBtn = new JLabel(IconFactory.createCopyIcon(14, Theme.TEXT_MUTED));
        copyUserBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        copyUserBtn.setToolTipText("Copy username");
        copyUserBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                copyToClipboard(cred.getUsername(), "Username copied to clipboard!");
            }
        });

        colUser.add(userLbl);
        if (cred.getUsername() != null && !cred.getUsername().isEmpty()) {
            colUser.add(copyUserBtn);
        }

        // Col C: Password with Reveal & Copy
        JPanel colPwd = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 10));
        colPwd.setOpaque(false);

        boolean isRevealed = revealedPasswords.getOrDefault(cred.getId(), false);
        String displayPwd = isRevealed ? cred.getPassword() : "••••••••••••";

        JLabel pwdLbl = new JLabel(displayPwd);
        pwdLbl.setFont(Theme.FONT_MONO);
        pwdLbl.setForeground(isRevealed ? Theme.TEXT_ACCENT : Theme.TEXT_MUTED);

        JLabel eyeBtn = new JLabel(isRevealed ? IconFactory.createEyeOffIcon(14, Theme.ACCENT_CYAN) : IconFactory.createEyeIcon(14, Theme.TEXT_MUTED));
        eyeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eyeBtn.setToolTipText(isRevealed ? "Hide password" : "Show password");
        eyeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                revealedPasswords.put(cred.getId(), !isRevealed);
                refreshList();
            }
        });

        JLabel copyPwdBtn = new JLabel(IconFactory.createCopyIcon(14, Theme.TEXT_MUTED));
        copyPwdBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        copyPwdBtn.setToolTipText("Copy password");
        copyPwdBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                copyToClipboard(cred.getPassword(), "Password for " + cred.getTitle() + " copied to clipboard!");
            }
        });

        colPwd.add(pwdLbl);
        colPwd.add(eyeBtn);
        colPwd.add(copyPwdBtn);

        centerInfo.add(colTitle);
        centerInfo.add(colUser);
        centerInfo.add(colPwd);

        // 3. Right: Strength Badge + Favorite Star + Edit + Delete
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        rightActions.setOpaque(false);

        PasswordStrength strength = generatorService.calculateStrength(cred.getPassword());
        BadgePill strengthPill = new BadgePill(strength.getLabel().toUpperCase(), strength.getColor(),
                new Color(strength.getColor().getRed(), strength.getColor().getGreen(), strength.getColor().getBlue(), 35));
        rightActions.add(strengthPill);

        // Favorite Star
        JLabel starBtn = new JLabel(IconFactory.createStarIcon(18, cred.isFavorite() ? new Color(0xFB, 0xBF, 0x24) : Theme.TEXT_MUTED, cred.isFavorite()));
        starBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        starBtn.setToolTipText(cred.isFavorite() ? "Remove from favorites" : "Add to favorites");
        starBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                vaultService.toggleFavorite(cred.getId());
            }
        });
        rightActions.add(starBtn);

        // Edit Button
        JLabel editBtn = new JLabel(IconFactory.createEditIcon(16, Theme.TEXT_SECONDARY));
        editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editBtn.setToolTipText("Edit credential");
        editBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                openEditDialog(cred);
            }
        });
        rightActions.add(editBtn);

        // Delete Button
        JLabel deleteBtn = new JLabel(IconFactory.createTrashIcon(16, Theme.DANGER));
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.setToolTipText("Delete credential");
        deleteBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                confirmDelete(cred);
            }
        });
        rightActions.add(deleteBtn);

        card.add(avatar, BorderLayout.WEST);
        card.add(centerInfo, BorderLayout.CENTER);
        card.add(rightActions, BorderLayout.EAST);
        return card;
    }

    private JPanel createEmptyState() {
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel(IconFactory.createSearchIcon(48, Theme.TEXT_MUTED));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("No credentials found");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Try searching with different terms, clearing category filters, or add a new credential.");
        sub.setFont(Theme.FONT_REGULAR);
        sub.setForeground(Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        PrimaryButton addBtn = new PrimaryButton("+ Add Credential");
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.addActionListener(e -> openAddDialog());

        emptyPanel.add(icon);
        emptyPanel.add(Box.createVerticalStrut(14));
        emptyPanel.add(title);
        emptyPanel.add(Box.createVerticalStrut(6));
        emptyPanel.add(sub);
        emptyPanel.add(Box.createVerticalStrut(18));
        emptyPanel.add(addBtn);

        return emptyPanel;
    }

    private void openAddDialog() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        AddEditCredentialDialog dialog = new AddEditCredentialDialog(owner, null, generatorService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            vaultService.saveCredential(dialog.getCredential());
            ToastNotification.showToast(this, "Credential created successfully!", ToastNotification.Type.SUCCESS);
        }
    }

    private void openEditDialog(Credential cred) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        AddEditCredentialDialog dialog = new AddEditCredentialDialog(owner, cred, generatorService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            vaultService.saveCredential(dialog.getCredential());
            ToastNotification.showToast(this, "Credential updated successfully!", ToastNotification.Type.SUCCESS);
        }
    }

    private void confirmDelete(Credential cred) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        boolean confirmed = ConfirmDialog.showConfirmation(
                owner,
                "Delete Credential",
                "Are you sure you want to permanently delete <b>" + cred.getTitle() + "</b>? This action cannot be undone.",
                "Delete Credential"
        );
        if (confirmed) {
            vaultService.deleteCredential(cred.getId());
            ToastNotification.showToast(this, "Credential removed from vault.", ToastNotification.Type.WARNING);
        }
    }

    private void copyToClipboard(String text, String message) {
        if (text == null || text.isEmpty()) return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        ToastNotification.showToast(this, message, ToastNotification.Type.SUCCESS);
    }
}
