package com.vaultx.ui;

import com.vaultx.model.SecurityReport;
import com.vaultx.model.VaultUser;
import com.vaultx.service.AuthService;
import com.vaultx.service.PasswordGeneratorService;
import com.vaultx.service.VaultService;
import com.vaultx.ui.components.BadgePill;
import com.vaultx.ui.components.GhostButton;
import com.vaultx.ui.components.PrimaryButton;
import com.vaultx.ui.components.ToastNotification;
import com.vaultx.ui.dialogs.AddEditCredentialDialog;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;
import com.vaultx.ui.views.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * World-class application window coordinating CardLayout navigation between Login,
 * Sidebar Navigation, and Main Application Views.
 */
public class MainFrame extends JFrame {

    private static final String CARD_LOGIN = "CARD_LOGIN";
    private static final String CARD_APP = "CARD_APP";

    private final AuthService authService;
    private final VaultService vaultService;
    private final PasswordGeneratorService generatorService;

    // Navigation state
    private CardLayout rootCardLayout;
    private JPanel rootCardPanel;

    private CardLayout viewCardLayout;
    private JPanel viewCardPanel;

    // Header Components
    private JLabel headerPageTitle;
    private JLabel headerBreadcrumb;

    // Sidebar components
    private final Map<String, JPanel> navButtonMap = new HashMap<>();
    private final Map<String, BadgePill> navBadgeMap = new HashMap<>();
    private String currentView = "Dashboard";

    // Views
    private LoginView loginView;
    private DashboardView dashboardView;
    private VaultView vaultView;
    private GeneratorView generatorView;
    private SecurityCenterView securityCenterView;
    private SettingsView settingsView;

    public MainFrame(AuthService authService, VaultService vaultService, PasswordGeneratorService generatorService) {
        super("VaultX — Enterprise Zero-Knowledge Password Manager");
        this.authService = authService;
        this.vaultService = vaultService;
        this.generatorService = generatorService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 740));
        setPreferredSize(new Dimension(1280, 820));

        setIconImage(createWindowIcon());

        initUi();
        initSessionListeners();

        pack();
        setLocationRelativeTo(null);
    }

    private Image createWindowIcon() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        IconFactory.createVaultLogo(32).paintIcon(null, g2, 0, 0);
        g2.dispose();
        return img;
    }

    private void initUi() {
        rootCardLayout = new CardLayout();
        rootCardPanel = new JPanel(rootCardLayout);
        rootCardPanel.setBackground(Theme.BG_DARKEST);

        // 1. Login Card
        loginView = new LoginView(authService, v -> {
            showMainApp();
            ToastNotification.showToast(viewCardPanel, "Vault unlocked successfully. End-to-end encrypted.", ToastNotification.Type.SUCCESS);
        });
        rootCardPanel.add(loginView, CARD_LOGIN);

        // 2. Main App Card
        JPanel mainAppPanel = createMainAppLayout();
        rootCardPanel.add(mainAppPanel, CARD_APP);

        setContentPane(rootCardPanel);
        rootCardLayout.show(rootCardPanel, CARD_LOGIN);
    }

    private JPanel createMainAppLayout() {
        JPanel appPanel = new JPanel(new BorderLayout());
        appPanel.setBackground(Theme.BG_DARKEST);

        // Sidebar on West
        JPanel sidebar = createSidebar();
        appPanel.add(sidebar, BorderLayout.WEST);

        // Main Content Area
        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(Theme.BG_DARKEST);

        JPanel header = createHeader();
        contentArea.add(header, BorderLayout.NORTH);

        // Inner Views (CardLayout)
        viewCardLayout = new CardLayout();
        viewCardPanel = new JPanel(viewCardLayout);
        viewCardPanel.setBackground(Theme.BG_DARKEST);

        dashboardView = new DashboardView(vaultService, generatorService, this::navigateToView);
        vaultView = new VaultView(vaultService, generatorService);
        generatorView = new GeneratorView(generatorService, vaultService);
        securityCenterView = new SecurityCenterView(vaultService, generatorService);
        settingsView = new SettingsView(authService);

        viewCardPanel.add(dashboardView, "Dashboard");
        viewCardPanel.add(vaultView, "My Vault");
        viewCardPanel.add(generatorView, "Password Generator");
        viewCardPanel.add(securityCenterView, "Security Center");
        viewCardPanel.add(settingsView, "Settings");

        contentArea.add(viewCardPanel, BorderLayout.CENTER);
        appPanel.add(contentArea, BorderLayout.CENTER);

        return appPanel;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER_SUBTLE));

        // Top: Logo & Brand
        JPanel brandPanel = new JPanel(new BorderLayout(12, 0));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(22, 20, 22, 20));

        JLabel logo = new JLabel(IconFactory.createVaultLogo(34));
        brandPanel.add(logo, BorderLayout.WEST);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel brandTitle = new JLabel("VaultX");
        brandTitle.setFont(Theme.FONT_TITLE);
        brandTitle.setForeground(Theme.TEXT_PRIMARY);

        JLabel brandTag = new JLabel("v2.4 Enterprise");
        brandTag.setFont(Theme.FONT_SMALL);
        brandTag.setForeground(Theme.TEXT_MUTED);

        brandText.add(brandTitle);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(brandTag);
        brandPanel.add(brandText, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Center: Navigation Menu Items
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        menuPanel.add(createNavButton("Dashboard", IconFactory.createDashboardIcon(18, Theme.TEXT_SECONDARY)));
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(createNavButton("My Vault", IconFactory.createVaultKeyIcon(18, Theme.TEXT_SECONDARY)));
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(createNavButton("Password Generator", IconFactory.createGeneratorIcon(18, Theme.TEXT_SECONDARY)));
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(createNavButton("Security Center", IconFactory.createSecurityShieldIcon(18, Theme.TEXT_SECONDARY)));
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(createNavButton("Settings", IconFactory.createSettingsIcon(18, Theme.TEXT_SECONDARY)));

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // Bottom: Status Pill, User Profile & Lock Vault Button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 20, 14));

        // Vault status pill
        BadgePill statusPill = new BadgePill("PROTECTED & SYNCED", Theme.SUCCESS, Theme.SUCCESS_BG, Theme.SUCCESS);
        statusPill.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(statusPill);
        bottomPanel.add(Box.createVerticalStrut(14));

        // User profile card
        JPanel userCard = new JPanel(new BorderLayout(10, 0));
        userCard.setOpaque(false);
        userCard.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.applyQualityRendering(g2);
                GradientPaint gp = new GradientPaint(0, 0, Theme.ACCENT_PRIMARY, getWidth(), getHeight(), Theme.ACCENT_PURPLE);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.FONT_SMALL_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                String txt = "AM";
                int x = (getWidth() - fm.stringWidth(txt)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(txt, x, y);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.setOpaque(false);

        JPanel userInfo = new JPanel();
        userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));

        JLabel userName = new JLabel("Alex Morgan");
        userName.setFont(Theme.FONT_MEDIUM);
        userName.setForeground(Theme.TEXT_PRIMARY);

        JLabel userRole = new JLabel("Security Lead");
        userRole.setFont(Theme.FONT_SMALL);
        userRole.setForeground(Theme.TEXT_MUTED);

        userInfo.add(userName);
        userInfo.add(Box.createVerticalStrut(2));
        userInfo.add(userRole);

        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(userInfo, BorderLayout.CENTER);
        bottomPanel.add(userCard);
        bottomPanel.add(Box.createVerticalStrut(12));

        // Lock Vault Button
        GhostButton lockBtn = new GhostButton("Lock Vault", IconFactory.createLockIcon(14, Theme.TEXT_MUTED));
        lockBtn.setMaximumSize(new Dimension(Short.MAX_VALUE, 38));
        lockBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        lockBtn.addActionListener(e -> lockVault());
        bottomPanel.add(lockBtn);

        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createNavButton(String name, Icon icon) {
        JPanel btnPanel = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.applyQualityRendering(g2);
                boolean isActive = currentView.equals(name);
                if (isActive) {
                    g2.setColor(new Color(Theme.ACCENT_PRIMARY.getRed(), Theme.ACCENT_PRIMARY.getGreen(), Theme.ACCENT_PRIMARY.getBlue(), 40));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(Theme.ACCENT_PRIMARY);
                    g2.fillRoundRect(0, 4, 3, getHeight() - 8, 3, 3);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(Short.MAX_VALUE, 42));
        btnPanel.setPreferredSize(new Dimension(216, 42));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        btnPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel(icon);
        JLabel textLabel = new JLabel(name);
        textLabel.setFont(Theme.FONT_MEDIUM);
        textLabel.setForeground(currentView.equals(name) ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY);

        btnPanel.add(iconLabel, BorderLayout.WEST);
        btnPanel.add(textLabel, BorderLayout.CENTER);

        BadgePill badge = new BadgePill("", Theme.TEXT_PRIMARY, Theme.BG_PANEL_HOVER);
        badge.setVisible(false);
        navBadgeMap.put(name, badge);
        btnPanel.add(badge, BorderLayout.EAST);

        btnPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigateToView(name);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!currentView.equals(name)) {
                    textLabel.setForeground(Theme.TEXT_PRIMARY);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!currentView.equals(name)) {
                    textLabel.setForeground(Theme.TEXT_SECONDARY);
                }
            }
        });

        navButtonMap.put(name, btnPanel);
        return btnPanel;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_HEADER);
        header.setPreferredSize(new Dimension(0, 68));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(0, 32, 0, 32)
        ));

        // Breadcrumb & Page Title
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        headerBreadcrumb = new JLabel("VAULTX / DASHBOARD");
        headerBreadcrumb.setFont(Theme.FONT_SMALL_BOLD);
        headerBreadcrumb.setForeground(Theme.TEXT_MUTED);

        headerPageTitle = new JLabel("Dashboard Overview");
        headerPageTitle.setFont(Theme.FONT_TITLE);
        headerPageTitle.setForeground(Theme.TEXT_PRIMARY);

        titleBox.add(Box.createVerticalStrut(14));
        titleBox.add(headerBreadcrumb);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(headerPageTitle);

        header.add(titleBox, BorderLayout.WEST);

        // Header Actions: Quick Add & Lock
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        actions.setOpaque(false);

        PrimaryButton quickAdd = new PrimaryButton("+ Add Item", IconFactory.createPlusIcon(14, Color.WHITE));
        quickAdd.setFont(Theme.FONT_SMALL_BOLD);
        quickAdd.addActionListener(e -> openQuickAdd());

        GhostButton lockHeaderBtn = new GhostButton("Lock", IconFactory.createLockIcon(14, Theme.TEXT_SECONDARY));
        lockHeaderBtn.setFont(Theme.FONT_SMALL_BOLD);
        lockHeaderBtn.addActionListener(e -> lockVault());

        actions.add(quickAdd);
        actions.add(lockHeaderBtn);

        header.add(actions, BorderLayout.EAST);
        return header;
    }

    public void navigateToView(String viewName) {
        this.currentView = viewName;
        viewCardLayout.show(viewCardPanel, viewName);

        headerBreadcrumb.setText("VAULTX / " + viewName.toUpperCase());
        headerPageTitle.setText(viewName);

        for (Map.Entry<String, JPanel> entry : navButtonMap.entrySet()) {
            boolean active = entry.getKey().equals(viewName);
            JPanel p = entry.getValue();
            for (Component c : p.getComponents()) {
                if (c instanceof JLabel && !(c instanceof BadgePill)) {
                    JLabel l = (JLabel) c;
                    if (l.getText() != null && !l.getText().isEmpty()) {
                        l.setForeground(active ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY);
                    }
                }
            }
            p.repaint();
        }

        if ("Dashboard".equals(viewName)) dashboardView.refreshData();
        else if ("My Vault".equals(viewName)) vaultView.refreshList();
        else if ("Security Center".equals(viewName)) securityCenterView.refreshAudit();

        updateBadges();
    }

    private void updateBadges() {
        int count = vaultService.getAllCredentials().size();
        BadgePill vaultBadge = navBadgeMap.get("My Vault");
        if (vaultBadge != null) {
            vaultBadge.setText(String.valueOf(count));
            vaultBadge.setVisible(true);
        }

        SecurityReport report = vaultService.generateSecurityReport();
        BadgePill secBadge = navBadgeMap.get("Security Center");
        if (secBadge != null) {
            int vulns = report.getWeakCount() + report.getReusedCount();
            if (vulns > 0) {
                secBadge.setText(String.valueOf(vulns));
                secBadge.setColors(Theme.DANGER, Theme.DANGER_BG, null);
                secBadge.setVisible(true);
            } else {
                secBadge.setVisible(false);
            }
        }
    }

    private void openQuickAdd() {
        AddEditCredentialDialog dialog = new AddEditCredentialDialog(this, null, generatorService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            vaultService.saveCredential(dialog.getCredential());
            ToastNotification.showToast(viewCardPanel, "Credential saved into your vault!", ToastNotification.Type.SUCCESS);
            updateBadges();
        }
    }

    public void showMainApp() {
        rootCardLayout.show(rootCardPanel, CARD_APP);
        navigateToView("Dashboard");
    }

    public void lockVault() {
        authService.lockVault();
        loginView.resetView();
        rootCardLayout.show(rootCardPanel, CARD_LOGIN);
    }

    private void initSessionListeners() {
        authService.addSessionListener(new AuthService.SessionListener() {
            @Override
            public void onVaultUnlocked(VaultUser user) {
                showMainApp();
            }

            @Override
            public void onVaultLocked() {
                loginView.resetView();
                rootCardLayout.show(rootCardPanel, CARD_LOGIN);
            }
        });

        vaultService.addVaultChangeListener(this::updateBadges);
        updateBadges();
    }
}
