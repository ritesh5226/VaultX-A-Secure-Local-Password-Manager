package com.vaultx.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Encapsulates the results of a comprehensive vault security audit.
 */
public class SecurityReport {

    public static class Vulnerability {
        private final Credential credential;
        private final String issueTitle;
        private final String issueDescription;
        private final Severity severity;

        public enum Severity {
            CRITICAL, HIGH, MEDIUM, LOW
        }

        public Vulnerability(Credential credential, String issueTitle, String issueDescription, Severity severity) {
            this.credential = credential;
            this.issueTitle = issueTitle;
            this.issueDescription = issueDescription;
            this.severity = severity;
        }

        public Credential getCredential() {
            return credential;
        }

        public String getIssueTitle() {
            return issueTitle;
        }

        public String getIssueDescription() {
            return issueDescription;
        }

        public Severity getSeverity() {
            return severity;
        }
    }

    public static class Recommendation {
        private final String title;
        private final String description;
        private final String actionLabel;
        private final String tag;

        public Recommendation(String title, String description, String actionLabel, String tag) {
            this.title = title;
            this.description = description;
            this.actionLabel = actionLabel;
            this.tag = tag;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public String getActionLabel() {
            return actionLabel;
        }

        public String getTag() {
            return tag;
        }
    }

    private int overallScore; // 0 - 100
    private int totalCredentials;
    private int strongCount;
    private int weakCount;
    private int reusedCount;
    private int oldPasswordCount;
    private List<Vulnerability> vulnerabilities = new ArrayList<>();
    private List<Recommendation> recommendations = new ArrayList<>();

    public SecurityReport() {}

    public int getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(int overallScore) {
        this.overallScore = overallScore;
    }

    public int getTotalCredentials() {
        return totalCredentials;
    }

    public void setTotalCredentials(int totalCredentials) {
        this.totalCredentials = totalCredentials;
    }

    public int getStrongCount() {
        return strongCount;
    }

    public void setStrongCount(int strongCount) {
        this.strongCount = strongCount;
    }

    public int getWeakCount() {
        return weakCount;
    }

    public void setWeakCount(int weakCount) {
        this.weakCount = weakCount;
    }

    public int getReusedCount() {
        return reusedCount;
    }

    public void setReusedCount(int reusedCount) {
        this.reusedCount = reusedCount;
    }

    public int getOldPasswordCount() {
        return oldPasswordCount;
    }

    public void setOldPasswordCount(int oldPasswordCount) {
        this.oldPasswordCount = oldPasswordCount;
    }

    public List<Vulnerability> getVulnerabilities() {
        return vulnerabilities;
    }

    public void setVulnerabilities(List<Vulnerability> vulnerabilities) {
        this.vulnerabilities = vulnerabilities;
    }

    public List<Recommendation> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<Recommendation> recommendations) {
        this.recommendations = recommendations;
    }

    public String getScoreLabel() {
        if (overallScore >= 90) return "EXCELLENT";
        if (overallScore >= 75) return "GOOD";
        if (overallScore >= 60) return "FAIR";
        return "AT RISK";
    }
}
