package com.vaultx.ui.views;

import com.vaultx.model.Credential;
import com.vaultx.model.PasswordStrength;
import com.vaultx.model.SecurityReport;
import com.vaultx.service.PasswordGeneratorService;
import com.vaultx.service.VaultService;
import com.vaultx.ui.components.*;
import com.vaultx.ui.dialogs.AddEditCredentialDialog;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.List;
import java.util.function.Consumer;

/**
 * World-class cybersecurity overview dashboard with telemetry stat cards,
 * radial health gauge, actionable recommendations, and recent items.
 */
public class DashboardView extends JPanel {

    private final VaultService vaultService;
    private final PasswordGeneratorService generatorService;
    private final Consumer<String> navigationCallback;

    // Stat Cards
    private StatCard totalCard;
    private StatCard strongCard;
    private StatCard weakCard;
    private StatCard reusedCard;

    // Score Ring & Breakdown
    private CircularScoreIndicator scoreIndicator;
    private JLabel scoreRatingLabel;
    private JLabel scoreSubLabel;
    private JPanel recommendationsPanel;
    private JPanel recentCredentialsContainer;

    public DashboardView(VaultService vaultService, PasswordGeneratorService generatorService, Consumer<String> navigationCallback) {
        this.vaultService = vaultService;
        this.generatorService = generatorService;
        this.navigationCallback = navigationCallback;

        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARKEST);

        initComponents();
        refreshData();

        vaultService.addVaultChangeListener(this::refreshData);
    }

    private void initComponents() {
        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(Theme.BG_DARKEST);
        scrollContent.setBorder(BorderFactory.createEmptyBorder(28, 32, 32, 32));

        // 1. Welcome Header (Proper responsive layout without clipping)
        JPanel headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setOpaque(false);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));

        JLabel welcomeTitle = new JLabel("Welcome back, Alex Morgan");
        welcomeTitle.setFont(Theme.FONT_DISPLAY);
        welcomeTitle.setForeground(Theme.TEXT_PRIMARY);

        JLabel welcomeSubtitle = new JLabel("Your personal encrypted vault is unlocked, synchronized, and actively monitored.");
        welcomeSubtitle.setFont(Theme.FONT_REGULAR);
        welcomeSubtitle.setForeground(Theme.TEXT_SECONDARY);

        headerText.add(welcomeTitle);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(welcomeSubtitle);

        BadgePill vaultStatus = new BadgePill("PROTECTED & SYNCED", Theme.SUCCESS, Theme.SUCCESS_BG, Theme.SUCCESS);
        vaultStatus.setPreferredSize(new Dimension(170, 30));

        headerPanel.add(headerText, BorderLayout.CENTER);
        headerPanel.add(vaultStatus, BorderLayout.EAST);
        scrollContent.add(headerPanel);
        scrollContent.add(Box.createVerticalStrut(24));

        // 2. Metrics / Stat Cards (4 columns with concise labels)
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        statsGrid.setOpaque(false);

        totalCard = new StatCard("TOTAL VAULT", "0", "100% AES Encrypted",
                IconFactory.createVaultKeyIcon(22, Theme.ACCENT_PRIMARY), new Color(0x31, 0x2E, 0x81));

        strongCard = new StatCard("HIGH ENTROPY", "0", "High brute-force defense",
                IconFactory.createCheckIcon(22, Theme.SUCCESS), Theme.SUCCESS_BG);

        weakCard = new StatCard("WEAK PASSWORDS", "0", "Low complexity",
                IconFactory.createWarningIcon(22, Theme.WARNING), Theme.WARNING_BG);

        reusedCard = new StatCard("REUSED PASSWORDS", "0", "Cross-account risk",
                IconFactory.createWarningIcon(22, Theme.DANGER), Theme.DANGER_BG);

        statsGrid.add(totalCard);
        statsGrid.add(strongCard);
        statsGrid.add(weakCard);
        statsGrid.add(reusedCard);

        scrollContent.add(statsGrid);
        scrollContent.add(Box.createVerticalStrut(24));

        // 3. Middle Section: Security Gauge (Left) + AI Recommendations (Right)
        JPanel middleSection = new JPanel(new GridLayout(1, 2, 18, 0));
        middleSection.setOpaque(false);

        // 3A. Security Gauge Card
        RoundedPanel gaugeCard = new RoundedPanel(14, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        gaugeCard.setLayout(new BorderLayout(16, 14));
        gaugeCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel gaugeTitle = new JLabel("CYBERSECURITY HEALTH SCORE");
        gaugeTitle.setFont(Theme.FONT_SMALL_BOLD);
        gaugeTitle.setForeground(Theme.TEXT_MUTED);
        gaugeCard.add(gaugeTitle, BorderLayout.NORTH);

        JPanel gaugeCenter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 4));
        gaugeCenter.setOpaque(false);

        scoreIndicator = new CircularScoreIndicator(84);
        gaugeCenter.add(scoreIndicator);

        JPanel scoreDetails = new JPanel();
        scoreDetails.setOpaque(false);
        scoreDetails.setLayout(new BoxLayout(scoreDetails, BoxLayout.Y_AXIS));

        scoreRatingLabel = new JLabel("HEALTHY POSTURE");
        scoreRatingLabel.setFont(Theme.FONT_TITLE);
        scoreRatingLabel.setForeground(Theme.SUCCESS);

        scoreSubLabel = new JLabel("<html><body style='width: 170px'>Entropy analysis indicates strong defense against automated credential stuffing.</body></html>");
        scoreSubLabel.setFont(Theme.FONT_SMALL);
        scoreSubLabel.setForeground(Theme.TEXT_SECONDARY);

        GhostButton auditBtn = new GhostButton("Run Deep Audit", IconFactory.createShieldPulseIcon(14, Theme.TEXT_PRIMARY));
        auditBtn.setFont(Theme.FONT_SMALL_BOLD);
        auditBtn.addActionListener(e -> {
            if (navigationCallback != null) navigationCallback.accept("Security Center");
        });

        scoreDetails.add(Box.createVerticalStrut(6));
        scoreDetails.add(scoreRatingLabel);
        scoreDetails.add(Box.createVerticalStrut(4));
        scoreDetails.add(scoreSubLabel);
        scoreDetails.add(Box.createVerticalStrut(12));
        scoreDetails.add(auditBtn);

        gaugeCenter.add(scoreDetails);
        gaugeCard.add(gaugeCenter, BorderLayout.CENTER);
        middleSection.add(gaugeCard);

        // 3B. Quick Actions & Recommendations Card
        RoundedPanel recCard = new RoundedPanel(14, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        recCard.setLayout(new BorderLayout(0, 14));
        recCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel recHeader = new JPanel(new BorderLayout());
        recHeader.setOpaque(false);
        JLabel recTitle = new JLabel("AI SECURITY RECOMMENDATIONS");
        recTitle.setFont(Theme.FONT_SMALL_BOLD);
        recTitle.setForeground(Theme.TEXT_MUTED);

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickActions.setOpaque(false);

        GhostButton genBtn = new GhostButton("Generator", IconFactory.createGeneratorIcon(13, Theme.TEXT_PRIMARY));
        genBtn.setFont(Theme.FONT_SMALL_BOLD);
        genBtn.addActionListener(e -> {
            if (navigationCallback != null) navigationCallback.accept("Password Generator");
        });

        PrimaryButton newBtn = new PrimaryButton("+ New Item");
        newBtn.setFont(Theme.FONT_SMALL_BOLD);
        newBtn.addActionListener(e -> openAddDialog());

        quickActions.add(genBtn);
        quickActions.add(newBtn);

        recHeader.add(recTitle, BorderLayout.WEST);
        recHeader.add(quickActions, BorderLayout.EAST);
        recCard.add(recHeader, BorderLayout.NORTH);

        recommendationsPanel = new JPanel();
        recommendationsPanel.setOpaque(false);
        recommendationsPanel.setLayout(new BoxLayout(recommendationsPanel, BoxLayout.Y_AXIS));
        recCard.add(recommendationsPanel, BorderLayout.CENTER);

        middleSection.add(recCard);
        scrollContent.add(middleSection);
        scrollContent.add(Box.createVerticalStrut(24));

        // 4. Bottom Section: Recent Credentials
        RoundedPanel recentCard = new RoundedPanel(14, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        recentCard.setLayout(new BorderLayout(0, 14));
        recentCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);

        JLabel recentTitle = new JLabel("RECENTLY ACCESSED CREDENTIALS");
        recentTitle.setFont(Theme.FONT_SMALL_BOLD);
        recentTitle.setForeground(Theme.TEXT_MUTED);

        GhostButton viewAllBtn = new GhostButton("View Full Vault →");
        viewAllBtn.setFont(Theme.FONT_SMALL_BOLD);
        viewAllBtn.addActionListener(e -> {
            if (navigationCallback != null) navigationCallback.accept("My Vault");
        });

        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(viewAllBtn, BorderLayout.EAST);
        recentCard.add(recentHeader, BorderLayout.NORTH);

        recentCredentialsContainer = new JPanel();
        recentCredentialsContainer.setOpaque(false);
        recentCredentialsContainer.setLayout(new BoxLayout(recentCredentialsContainer, BoxLayout.Y_AXIS));
        recentCard.add(recentCredentialsContainer, BorderLayout.CENTER);

        scrollContent.add(recentCard);

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG_DARKEST);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        List<Credential> all = vaultService.getAllCredentials();
        SecurityReport report = vaultService.generateSecurityReport();

        // Update Stat Cards
        totalCard.updateValues(String.valueOf(report.getTotalCredentials()), "100% AES-256 GCM");
        int strongPct = report.getTotalCredentials() > 0 ? (report.getStrongCount() * 100 / report.getTotalCredentials()) : 0;
        strongCard.updateValues(String.valueOf(report.getStrongCount()), strongPct + "% meeting criteria");
        weakCard.updateValues(String.valueOf(report.getWeakCount()), report.getWeakCount() > 0 ? "Upgrade recommended" : "None detected");
        reusedCard.updateValues(String.valueOf(report.getReusedCount()), report.getReusedCount() > 0 ? "High breach risk" : "All passwords unique");

        // Update Score Indicator
        scoreIndicator.setScore(report.getOverallScore());
        scoreRatingLabel.setText(report.getScoreLabel() + " (" + report.getOverallScore() + "%)");
        if (report.getOverallScore() >= 85) {
            scoreRatingLabel.setForeground(Theme.SUCCESS);
            scoreSubLabel.setText("<html><body style='width: 170px'>Vault health is optimal. Zero vulnerabilities or duplicate passwords detected.</body></html>");
        } else if (report.getOverallScore() >= 65) {
            scoreRatingLabel.setForeground(Theme.WARNING);
            scoreSubLabel.setText("<html><body style='width: 170px'>Moderate security posture. Review stale credentials to boost score.</body></html>");
        } else {
            scoreRatingLabel.setForeground(Theme.DANGER);
            scoreSubLabel.setText("<html><body style='width: 170px'>Immediate action required! Reused or weak credentials detected in vault.</body></html>");
        }

        // Update Recommendations
        recommendationsPanel.removeAll();
        List<SecurityReport.Recommendation> recs = report.getRecommendations();
        int maxRecs = Math.min(3, recs.size());
        for (int i = 0; i < maxRecs; i++) {
            SecurityReport.Recommendation r = recs.get(i);
            JPanel item = new JPanel(new BorderLayout(14, 0));
            item.setOpaque(false);
            item.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

            JPanel textCol = new JPanel();
            textCol.setOpaque(false);
            textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

            JLabel title = new JLabel(r.getTitle());
            title.setFont(Theme.FONT_MEDIUM);
            title.setForeground(Theme.TEXT_PRIMARY);

            JLabel desc = new JLabel("<html><body style='width: 320px'>" + r.getDescription() + "</body></html>");
            desc.setFont(Theme.FONT_SMALL);
            desc.setForeground(Theme.TEXT_SECONDARY);

            textCol.add(title);
            textCol.add(Box.createVerticalStrut(2));
            textCol.add(desc);

            BadgePill tag = "CRITICAL".equalsIgnoreCase(r.getTag())
                    ? new BadgePill("CRITICAL", Theme.DANGER, Theme.DANGER_BG)
                    : ("HIGH".equalsIgnoreCase(r.getTag())
                    ? new BadgePill("HIGH RISK", Theme.WARNING, Theme.WARNING_BG)
                    : new BadgePill("TIP", Theme.INFO, new Color(0x0C, 0x4A, 0x6E)));

            item.add(tag, BorderLayout.WEST);
            item.add(textCol, BorderLayout.CENTER);
            recommendationsPanel.add(item);
            if (i < maxRecs - 1) {
                JSeparator sep = new JSeparator();
                sep.setForeground(Theme.BORDER_SUBTLE);
                recommendationsPanel.add(sep);
            }
        }
        recommendationsPanel.revalidate();
        recommendationsPanel.repaint();

        // Update Recent Credentials (last 5)
        recentCredentialsContainer.removeAll();
        int maxRecent = Math.min(5, all.size());
        for (int i = 0; i < maxRecent; i++) {
            Credential cred = all.get(i);
            recentCredentialsContainer.add(createRecentRow(cred));
            if (i < maxRecent - 1) {
                JSeparator sep = new JSeparator();
                sep.setForeground(Theme.BORDER_SUBTLE);
                recentCredentialsContainer.add(sep);
            }
        }
        recentCredentialsContainer.revalidate();
        recentCredentialsContainer.repaint();
    }

    private JPanel createRecentRow(Credential cred) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(7, 4, 7, 4));

        // Monogram Avatar with custom gradient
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
        avatar.setPreferredSize(new Dimension(38, 38));
        avatar.setOpaque(false);

        // Titles
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(cred.getTitle());
        title.setFont(Theme.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel user = new JLabel(cred.getUsername() != null && !cred.getUsername().isEmpty() ? cred.getUsername() : cred.getCategory().getDisplayName());
        user.setFont(Theme.FONT_SMALL);
        user.setForeground(Theme.TEXT_SECONDARY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(user);

        // Right Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        actions.setOpaque(false);

        BadgePill catPill = new BadgePill(cred.getCategory().getDisplayName(), Theme.TEXT_MUTED, Theme.BG_INPUT);
        actions.add(catPill);

        GhostButton copyBtn = new GhostButton("Copy Password", IconFactory.createCopyIcon(14, Theme.TEXT_SECONDARY));
        copyBtn.setFont(Theme.FONT_SMALL_BOLD);
        copyBtn.addActionListener(e -> {
            copyToClipboard(cred.getPassword(), "Password for " + cred.getTitle() + " copied to clipboard!");
        });
        actions.add(copyBtn);

        row.add(avatar, BorderLayout.WEST);
        row.add(titlePanel, BorderLayout.CENTER);
        row.add(actions, BorderLayout.EAST);
        return row;
    }

    private void copyToClipboard(String text, String successMsg) {
        if (text == null) return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        ToastNotification.showToast(this, successMsg, ToastNotification.Type.SUCCESS);
    }

    private void openAddDialog() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        AddEditCredentialDialog dialog = new AddEditCredentialDialog(parent, null, generatorService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            vaultService.saveCredential(dialog.getCredential());
            ToastNotification.showToast(this, "Credential created successfully!", ToastNotification.Type.SUCCESS);
        }
    }
}
