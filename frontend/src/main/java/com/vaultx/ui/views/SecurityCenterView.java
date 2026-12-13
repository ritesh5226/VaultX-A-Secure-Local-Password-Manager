package com.vaultx.ui.views;

import com.vaultx.model.Credential;
import com.vaultx.model.GeneratorOptions;
import com.vaultx.model.SecurityReport;
import com.vaultx.service.PasswordGeneratorService;
import com.vaultx.service.VaultService;
import com.vaultx.ui.components.*;
import com.vaultx.ui.dialogs.AddEditCredentialDialog;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * World-class cybersecurity audit center detecting weak passwords, reused credentials,
 * stale entries, and instant 1-click upgrades.
 */
public class SecurityCenterView extends JPanel {

    private final VaultService vaultService;
    private final PasswordGeneratorService generatorService;

    // Visual Score Ring
    private CircularScoreIndicator scoreIndicator;
    private JLabel scoreStatusTitle;
    private JLabel scoreStatusDesc;

    // Stat metric cards
    private StatCard weakCard;
    private StatCard reusedCard;
    private StatCard oldCard;

    // Vulnerable Items Container
    private JPanel vulnerabilitiesContainer;

    public SecurityCenterView(VaultService vaultService, PasswordGeneratorService generatorService) {
        this.vaultService = vaultService;
        this.generatorService = generatorService;

        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARKEST);

        initComponents();
        refreshAudit();

        vaultService.addVaultChangeListener(this::refreshAudit);
    }

    private void initComponents() {
        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(Theme.BG_DARKEST);
        scrollContent.setBorder(BorderFactory.createEmptyBorder(28, 36, 32, 36));

        // 1. Header (Responsive without clipping)
        JPanel headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setOpaque(false);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Security Center & Telemetry");
        title.setFont(Theme.FONT_DISPLAY);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Continuous vulnerability detection, cross-account password reuse analysis, and zero-knowledge telemetry.");
        subtitle.setFont(Theme.FONT_REGULAR);
        subtitle.setForeground(Theme.TEXT_SECONDARY);

        headerText.add(title);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(subtitle);

        headerPanel.add(headerText, BorderLayout.WEST);
        scrollContent.add(headerPanel);
        scrollContent.add(Box.createVerticalStrut(24));

        // 2. Score Banner Card
        RoundedPanel scoreBanner = new RoundedPanel(14, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        scoreBanner.setLayout(new BorderLayout(24, 0));
        scoreBanner.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel leftGauge = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        leftGauge.setOpaque(false);
        scoreIndicator = new CircularScoreIndicator(84);
        leftGauge.add(scoreIndicator);

        JPanel centerInfo = new JPanel();
        centerInfo.setOpaque(false);
        centerInfo.setLayout(new BoxLayout(centerInfo, BoxLayout.Y_AXIS));

        scoreStatusTitle = new JLabel("HEALTHY SECURITY POSTURE");
        scoreStatusTitle.setFont(Theme.FONT_TITLE);
        scoreStatusTitle.setForeground(Theme.SUCCESS);

        scoreStatusDesc = new JLabel("<html><body style='width: 520px'>Your encrypted vault is analyzed against brute-force attacks and rainbow table dictionaries. Resolve detected vulnerabilities below to maximize your defense score.</body></html>");
        scoreStatusDesc.setFont(Theme.FONT_REGULAR);
        scoreStatusDesc.setForeground(Theme.TEXT_SECONDARY);

        centerInfo.add(Box.createVerticalStrut(8));
        centerInfo.add(scoreStatusTitle);
        centerInfo.add(Box.createVerticalStrut(6));
        centerInfo.add(scoreStatusDesc);

        scoreBanner.add(leftGauge, BorderLayout.WEST);
        scoreBanner.add(centerInfo, BorderLayout.CENTER);
        scrollContent.add(scoreBanner);
        scrollContent.add(Box.createVerticalStrut(24));

        // 3. Vulnerability Metric Cards (3 columns)
        JPanel metricCardsGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        metricCardsGrid.setOpaque(false);

        weakCard = new StatCard("WEAK PASSWORDS", "0", "Immediate fix needed",
                IconFactory.createWarningIcon(22, Theme.WARNING), Theme.WARNING_BG);

        reusedCard = new StatCard("REUSED PASSWORDS", "0", "Cross-account risk",
                IconFactory.createWarningIcon(22, Theme.DANGER), Theme.DANGER_BG);

        oldCard = new StatCard("STALE PASSWORDS", "0", "Rotation advised",
                IconFactory.createRefreshIcon(22, Theme.INFO), new Color(0x0C, 0x4A, 0x6E));

        metricCardsGrid.add(weakCard);
        metricCardsGrid.add(reusedCard);
        metricCardsGrid.add(oldCard);

        scrollContent.add(metricCardsGrid);
        scrollContent.add(Box.createVerticalStrut(26));

        // 4. Flagged Vulnerable Accounts Card
        RoundedPanel listCard = new RoundedPanel(14, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        listCard.setLayout(new BorderLayout(0, 16));
        listCard.setBorder(BorderFactory.createEmptyBorder(22, 28, 24, 28));

        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setOpaque(false);

        JLabel listTitle = new JLabel("ACTIONABLE VULNERABILITIES & AT-RISK ACCOUNTS");
        listTitle.setFont(Theme.FONT_SMALL_BOLD);
        listTitle.setForeground(Theme.TEXT_MUTED);
        listHeader.add(listTitle, BorderLayout.WEST);

        listCard.add(listHeader, BorderLayout.NORTH);

        vulnerabilitiesContainer = new JPanel();
        vulnerabilitiesContainer.setOpaque(false);
        vulnerabilitiesContainer.setLayout(new BoxLayout(vulnerabilitiesContainer, BoxLayout.Y_AXIS));
        listCard.add(vulnerabilitiesContainer, BorderLayout.CENTER);

        scrollContent.add(listCard);

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG_DARKEST);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshAudit() {
        SecurityReport report = vaultService.generateSecurityReport();

        scoreIndicator.setScore(report.getOverallScore());
        scoreStatusTitle.setText(report.getScoreLabel() + " (" + report.getOverallScore() + "%)");

        if (report.getOverallScore() >= 85) {
            scoreStatusTitle.setForeground(Theme.SUCCESS);
            scoreStatusDesc.setText("<html><body style='width: 520px'>Your encrypted vault is in an optimal security posture. All credentials meet entropy thresholds and zero password reuse was detected.</body></html>");
        } else if (report.getOverallScore() >= 65) {
            scoreStatusTitle.setForeground(Theme.WARNING);
            scoreStatusDesc.setText("<html><body style='width: 520px'>Your vault is in a fair posture. Upgrade stale credentials to boost resistance against automated credential stuffing.</body></html>");
        } else {
            scoreStatusTitle.setForeground(Theme.DANGER);
            scoreStatusDesc.setText("<html><body style='width: 520px'>Immediate action required! Vulnerable passwords and cross-service password reuse expose your accounts to cascading credential breaches.</body></html>");
        }

        weakCard.updateValues(String.valueOf(report.getWeakCount()),
                report.getWeakCount() > 0 ? report.getWeakCount() + " accounts need attention" : "All meeting criteria");

        reusedCard.updateValues(String.valueOf(report.getReusedCount()),
                report.getReusedCount() > 0 ? "Shared across multiple sites" : "All passwords unique");

        oldCard.updateValues(String.valueOf(report.getOldPasswordCount()),
                report.getOldPasswordCount() > 0 ? "Rotation recommended" : "All passwords fresh");

        // Update list of vulnerabilities
        vulnerabilitiesContainer.removeAll();
        List<SecurityReport.Vulnerability> vulns = report.getVulnerabilities();

        if (vulns.isEmpty()) {
            JPanel cleanState = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 30));
            cleanState.setOpaque(false);
            JLabel cleanLabel = new JLabel("🛡️ Excellent! Zero vulnerable or reused credentials detected in your vault.");
            cleanLabel.setFont(Theme.FONT_MEDIUM);
            cleanLabel.setForeground(Theme.SUCCESS);
            cleanState.add(cleanLabel);
            vulnerabilitiesContainer.add(cleanState);
        } else {
            for (int i = 0; i < vulns.size(); i++) {
                vulnerabilitiesContainer.add(createVulnerabilityRow(vulns.get(i)));
                if (i < vulns.size() - 1) {
                    JSeparator sep = new JSeparator();
                    sep.setForeground(Theme.BORDER_SUBTLE);
                    vulnerabilitiesContainer.add(sep);
                }
            }
        }

        vulnerabilitiesContainer.revalidate();
        vulnerabilitiesContainer.repaint();
    }

    private JPanel createVulnerabilityRow(SecurityReport.Vulnerability vuln) {
        Credential cred = vuln.getCredential();
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(12, 6, 12, 6));

        // Severity Icon
        Color sevColor = vuln.getSeverity() == SecurityReport.Vulnerability.Severity.CRITICAL ? Theme.DANGER : Theme.WARNING;
        JLabel icon = new JLabel(IconFactory.createWarningIcon(22, sevColor));
        row.add(icon, BorderLayout.WEST);

        // Center Details
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JPanel titleLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleLine.setOpaque(false);

        JLabel credTitle = new JLabel(cred.getTitle());
        credTitle.setFont(Theme.FONT_SUBTITLE);
        credTitle.setForeground(Theme.TEXT_PRIMARY);

        BadgePill sevPill = vuln.getSeverity() == SecurityReport.Vulnerability.Severity.CRITICAL
                ? new BadgePill("CRITICAL", Theme.DANGER, Theme.DANGER_BG)
                : new BadgePill("WARNING", Theme.WARNING, Theme.WARNING_BG);

        titleLine.add(credTitle);
        titleLine.add(sevPill);

        JLabel issueTitle = new JLabel("<html><body style='width: 480px'>" + vuln.getIssueTitle() + " — " + vuln.getIssueDescription() + "</body></html>");
        issueTitle.setFont(Theme.FONT_SMALL);
        issueTitle.setForeground(Theme.TEXT_SECONDARY);

        textPanel.add(titleLine);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(issueTitle);

        row.add(textPanel, BorderLayout.CENTER);

        // Action: "Upgrade Password" button
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        actionPanel.setOpaque(false);

        PrimaryButton fixBtn = new PrimaryButton("Upgrade Password", IconFactory.createGeneratorIcon(14, Color.WHITE));
        fixBtn.setFont(Theme.FONT_SMALL_BOLD);
        fixBtn.addActionListener(e -> upgradeVulnerableCredential(cred));
        actionPanel.add(fixBtn);

        row.add(actionPanel, BorderLayout.EAST);
        return row;
    }

    private void upgradeVulnerableCredential(Credential cred) {
        String strongPassword = generatorService.generate(new GeneratorOptions(20, true, true, true, true, true));
        Credential copy = cred.copy();
        copy.setPassword(strongPassword);

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        AddEditCredentialDialog dialog = new AddEditCredentialDialog(owner, copy, generatorService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            vaultService.saveCredential(dialog.getCredential());
            ToastNotification.showToast(this, "Password upgraded successfully for " + cred.getTitle() + "!", ToastNotification.Type.SUCCESS);
        }
    }
}
