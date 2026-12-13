package com.vaultx.ui.components;

import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;

/**
 * World-class radial cybersecurity gauge with gradient progress arc and glow effects.
 */
public class CircularScoreIndicator extends JComponent {

    private int score = 84;
    private final int maxScore = 100;
    private final int strokeWidth = 9;

    public CircularScoreIndicator(int initialScore) {
        this.score = initialScore;
        setPreferredSize(new Dimension(130, 130));
        setMinimumSize(new Dimension(130, 130));
    }

    public void setScore(int score) {
        this.score = Math.max(0, Math.min(maxScore, score));
        repaint();
    }

    public int getScore() {
        return score;
    }

    private Color getPrimaryColor() {
        if (score >= 85) return Theme.SUCCESS;
        if (score >= 65) return Theme.WARNING;
        return Theme.DANGER;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.applyQualityRendering(g2);

        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h) - strokeWidth * 2 - 4;
        int x = (w - size) / 2;
        int y = (h - size) / 2;

        // Background Track Ring
        g2.setColor(new Color(Theme.BORDER_SUBTLE.getRed(), Theme.BORDER_SUBTLE.getGreen(), Theme.BORDER_SUBTLE.getBlue(), 120));
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(x, y, size, size);

        // Progress Arc
        double progressAngle = (double) score / maxScore * 360.0;
        Color col = getPrimaryColor();
        g2.setColor(col);
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(x, y, size, size, 90, -progressAngle, Arc2D.OPEN));

        // Center Score Text
        g2.setColor(Theme.TEXT_PRIMARY);
        g2.setFont(new Font(Theme.FONT_DISPLAY.getFamily(), Font.BOLD, 26));
        FontMetrics fmNum = g2.getFontMetrics();
        String scoreStr = String.valueOf(score);
        int numX = (w - fmNum.stringWidth(scoreStr)) / 2;
        int numY = (h / 2) + 2;
        g2.drawString(scoreStr, numX, numY);

        // Sublabel "/ 100"
        g2.setColor(Theme.TEXT_MUTED);
        g2.setFont(Theme.FONT_SMALL_BOLD);
        FontMetrics fmMuted = g2.getFontMetrics();
        String subStr = "/ 100";
        int subX = (w - fmMuted.stringWidth(subStr)) / 2;
        int subY = numY + 16;
        g2.drawString(subStr, subX, subY);

        g2.dispose();
    }
}
