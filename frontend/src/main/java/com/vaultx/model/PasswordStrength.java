package com.vaultx.model;

import java.awt.Color;

/**
 * Representation of calculated password strength, including display metadata.
 */
public enum PasswordStrength {
    VERY_WEAK(1, "Very Weak", new Color(0xEF, 0x44, 0x44), "Vulnerable to basic dictionary attacks"),
    WEAK(2, "Weak", new Color(0xF9, 0x73, 0x16), "Short or lacks character variety"),
    MODERATE(3, "Moderate", new Color(0xFB, 0xBF, 0x24), "Decent, but vulnerable to advanced brute-force"),
    STRONG(4, "Strong", new Color(0x10, 0xB9, 0x81), "Good length, complexity, and entropy"),
    VERY_STRONG(5, "Very Strong", new Color(0x06, 0xB6, 0xD4), "Optimal cryptographic entropy");

    private final int level;
    private final String label;
    private final Color color;
    private final String recommendation;

    PasswordStrength(int level, String label, Color color, String recommendation) {
        this.level = level;
        this.label = label;
        this.color = color;
        this.recommendation = recommendation;
    }

    public int getLevel() {
        return level;
    }

    public String getLabel() {
        return label;
    }

    public Color getColor() {
        return color;
    }

    public String getRecommendation() {
        return recommendation;
    }
}
