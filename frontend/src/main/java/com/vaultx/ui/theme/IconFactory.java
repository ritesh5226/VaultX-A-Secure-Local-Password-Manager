package com.vaultx.ui.theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * World-Class Java 2D Vector Icon Factory.
 * Renders razor-sharp, resolution-independent vector icons without external assets.
 * Inspired by Linear, Raycast, and Lucide icons.
 */
public class IconFactory {

    public interface IconPainter {
        void paint(Graphics2D g2, int width, int height, Color color);
    }

    public static Icon createCustomIcon(int width, int height, Color color, IconPainter painter) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.applyQualityRendering(g2);
                g2.translate(x, y);
                painter.paint(g2, width, height, color);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return width;
            }

            @Override
            public int getIconHeight() {
                return height;
            }
        };
    }

    /**
     * Enterprise Glowing VaultX Emblem
     */
    public static Icon createVaultLogo(int size) {
        return createCustomIcon(size, size, Theme.ACCENT_PRIMARY, (g2, w, h, col) -> {
            // Outer glow / gradient shield
            GeneralPath shield = new GeneralPath();
            shield.moveTo(w * 0.50, h * 0.06);
            shield.curveTo(w * 0.88, h * 0.10, w * 0.94, h * 0.28, w * 0.92, h * 0.56);
            shield.curveTo(w * 0.90, h * 0.82, w * 0.56, h * 0.96, w * 0.50, h * 0.98);
            shield.curveTo(w * 0.44, h * 0.96, w * 0.10, h * 0.82, w * 0.08, h * 0.56);
            shield.curveTo(w * 0.06, h * 0.28, w * 0.12, h * 0.10, w * 0.50, h * 0.06);
            shield.closePath();

            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(0x63, 0x66, 0xF1),
                    w, h, new Color(0x06, 0xB6, 0xD4)
            );
            g2.setPaint(gp);
            g2.fill(shield);

            // Inner subtle border
            g2.setColor(new Color(255, 255, 255, 60));
            g2.setStroke(new BasicStroke(Math.max(1.0f, size * 0.03f)));
            g2.draw(shield);

            // Shackle
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(Math.max(2.0f, size * 0.08f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int shackleW = (int) (w * 0.30);
            int shackleH = (int) (h * 0.28);
            int shackleX = (int) (w * 0.35);
            int shackleY = (int) (h * 0.28);
            g2.drawArc(shackleX, shackleY, shackleW, shackleH, 0, 180);

            // Body
            int bodyX = (int) (w * 0.28);
            int bodyY = (int) (h * 0.42);
            int bodyW = (int) (w * 0.44);
            int bodyH = (int) (h * 0.38);
            g2.fillRoundRect(bodyX, bodyY, bodyW, bodyH, 6, 6);

            // Keyhole
            g2.setColor(new Color(0x09, 0x0C, 0x14));
            double kr = size * 0.08;
            g2.fill(new Ellipse2D.Double(w * 0.50 - kr, h * 0.52 - kr, kr * 2, kr * 2));
            GeneralPath kh = new GeneralPath();
            kh.moveTo(w * 0.45, h * 0.54);
            kh.lineTo(w * 0.55, h * 0.54);
            kh.lineTo(w * 0.57, h * 0.69);
            kh.lineTo(w * 0.43, h * 0.69);
            kh.closePath();
            g2.fill(kh);
        });
    }

    public static Icon createDashboardIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            int pad = (int) (size * 0.14);
            int sz = (int) (size * 0.32);
            int arc = Math.max(3, (int)(size * 0.16));
            g2.fillRoundRect(pad, pad, sz, sz, arc, arc);
            g2.fillRoundRect(w - pad - sz, pad, sz, sz, arc, arc);
            g2.fillRoundRect(pad, h - pad - sz, sz, sz, arc, arc);
            g2.fillRoundRect(w - pad - sz, h - pad - sz, sz, sz, arc, arc);
        });
    }

    public static Icon createVaultKeyIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int r = (int) (size * 0.34);
            g2.drawOval((int) (size * 0.16), (int) (size * 0.16), r, r);
            int x1 = (int) (size * 0.44);
            int y1 = (int) (size * 0.44);
            int x2 = (int) (size * 0.86);
            int y2 = (int) (size * 0.86);
            g2.drawLine(x1, y1, x2, y2);
            g2.drawLine((int)(size * 0.72), (int)(size * 0.72), (int)(size * 0.84), (int)(size * 0.60));
            g2.drawLine((int)(size * 0.86), (int)(size * 0.86), (int)(size * 0.96), (int)(size * 0.76));
        });
    }

    public static Icon createGeneratorIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Magic Wand
            g2.drawLine((int)(w * 0.18), (int)(h * 0.82), (int)(w * 0.64), (int)(h * 0.36));
            // Sparkles
            int cx = (int)(w * 0.78);
            int cy = (int)(h * 0.24);
            int r = (int)(size * 0.16);
            g2.drawLine(cx - r, cy, cx + r, cy);
            g2.drawLine(cx, cy - r, cx, cy + r);

            int cx2 = (int)(w * 0.32);
            int cy2 = (int)(h * 0.22);
            int r2 = (int)(size * 0.10);
            g2.drawLine(cx2 - r2, cy2, cx2 + r2, cy2);
            g2.drawLine(cx2, cy2 - r2, cx2, cy2 + r2);
        });
    }

    public static Icon createSecurityShieldIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            GeneralPath p = new GeneralPath();
            p.moveTo(w * 0.50, h * 0.14);
            p.lineTo(w * 0.84, h * 0.26);
            p.curveTo(w * 0.84, h * 0.66, w * 0.50, h * 0.88, w * 0.50, h * 0.88);
            p.curveTo(w * 0.50, h * 0.88, w * 0.16, h * 0.66, w * 0.16, h * 0.26);
            p.closePath();
            g2.draw(p);

            // Crisp checkmark inside shield
            g2.drawLine((int)(w * 0.35), (int)(h * 0.50), (int)(w * 0.46), (int)(h * 0.62));
            g2.drawLine((int)(w * 0.46), (int)(h * 0.62), (int)(w * 0.68), (int)(h * 0.38));
        });
    }

    public static Icon createSettingsIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int r = (int)(size * 0.25);
            g2.drawOval(w/2 - r, h/2 - r, r*2, r*2);
            for (int i = 0; i < 6; i++) {
                double angle = i * Math.PI / 3.0;
                int x1 = (int)(w/2 + Math.cos(angle) * (r + 1));
                int y1 = (int)(h/2 + Math.sin(angle) * (r + 1));
                int x2 = (int)(w/2 + Math.cos(angle) * (r + size * 0.13));
                int y2 = (int)(h/2 + Math.sin(angle) * (r + size * 0.13));
                g2.drawLine(x1, y1, x2, y2);
            }
        });
    }

    public static Icon createLockIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Shackle
            g2.drawArc((int)(w * 0.26), (int)(h * 0.10), (int)(w * 0.48), (int)(h * 0.48), 0, 180);
            // Body
            g2.fillRoundRect((int)(w * 0.18), (int)(h * 0.40), (int)(w * 0.64), (int)(h * 0.50), 6, 6);
            // Keyhole
            g2.setColor(Theme.BG_DARKEST);
            g2.fillOval((int)(w * 0.44), (int)(h * 0.54), (int)(w * 0.12), (int)(h * 0.12));
            g2.drawLine((int)(w * 0.50), (int)(h * 0.60), (int)(w * 0.50), (int)(h * 0.74));
        });
    }

    public static Icon createUnlockIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Unlocked Shackle
            g2.drawArc((int)(w * 0.36), (int)(h * 0.04), (int)(w * 0.48), (int)(h * 0.48), 0, 180);
            // Body
            g2.fillRoundRect((int)(w * 0.18), (int)(h * 0.40), (int)(w * 0.64), (int)(h * 0.50), 6, 6);
            // Keyhole
            g2.setColor(Theme.BG_DARKEST);
            g2.fillOval((int)(w * 0.44), (int)(h * 0.54), (int)(w * 0.12), (int)(h * 0.12));
        });
    }

    public static Icon createEyeIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            GeneralPath p = new GeneralPath();
            p.moveTo(w * 0.10, h * 0.50);
            p.curveTo(w * 0.30, h * 0.20, w * 0.70, h * 0.20, w * 0.90, h * 0.50);
            p.curveTo(w * 0.70, h * 0.80, w * 0.30, h * 0.80, w * 0.10, h * 0.50);
            g2.draw(p);
            g2.fillOval((int)(w * 0.40), (int)(h * 0.40), (int)(w * 0.20), (int)(h * 0.20));
        });
    }

    public static Icon createEyeOffIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            GeneralPath p = new GeneralPath();
            p.moveTo(w * 0.10, h * 0.50);
            p.curveTo(w * 0.30, h * 0.20, w * 0.70, h * 0.20, w * 0.90, h * 0.50);
            p.curveTo(w * 0.70, h * 0.80, w * 0.30, h * 0.80, w * 0.10, h * 0.50);
            g2.draw(p);
            g2.drawLine((int)(w * 0.18), (int)(h * 0.18), (int)(w * 0.82), (int)(h * 0.82));
        });
    }

    public static Icon createCopyIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Back sheet
            g2.drawRoundRect((int)(w * 0.34), (int)(h * 0.12), (int)(w * 0.54), (int)(h * 0.60), 4, 4);
            // Front sheet
            g2.setColor(Theme.BG_PANEL);
            g2.fillRoundRect((int)(w * 0.12), (int)(h * 0.28), (int)(w * 0.54), (int)(h * 0.60), 4, 4);
            g2.setColor(col);
            g2.drawRoundRect((int)(w * 0.12), (int)(h * 0.28), (int)(w * 0.54), (int)(h * 0.60), 4, 4);
        });
    }

    public static Icon createCheckIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int)(w * 0.20), (int)(h * 0.52), (int)(w * 0.42), (int)(h * 0.74));
            g2.drawLine((int)(w * 0.42), (int)(h * 0.74), (int)(w * 0.82), (int)(h * 0.26));
        });
    }

    public static Icon createPlusIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.13f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int)(w * 0.50), (int)(h * 0.20), (int)(w * 0.50), (int)(h * 0.80));
            g2.drawLine((int)(w * 0.20), (int)(h * 0.50), (int)(w * 0.80), (int)(h * 0.50));
        });
    }

    public static Icon createSearchIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int r = (int)(size * 0.27);
            g2.drawOval((int)(w * 0.18), (int)(h * 0.18), r * 2, r * 2);
            g2.drawLine((int)(w * 0.62), (int)(h * 0.62), (int)(w * 0.86), (int)(h * 0.86));
        });
    }

    public static Icon createTrashIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int)(w * 0.20), (int)(h * 0.28), (int)(w * 0.80), (int)(h * 0.28));
            g2.drawLine((int)(w * 0.38), (int)(h * 0.18), (int)(w * 0.62), (int)(h * 0.18));
            g2.drawRoundRect((int)(w * 0.28), (int)(h * 0.32), (int)(w * 0.44), (int)(h * 0.56), 4, 4);
            g2.drawLine((int)(w * 0.42), (int)(h * 0.42), (int)(w * 0.42), (int)(h * 0.74));
            g2.drawLine((int)(w * 0.58), (int)(h * 0.42), (int)(w * 0.58), (int)(h * 0.74));
        });
    }

    public static Icon createEditIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int)(w * 0.24), (int)(h * 0.76), (int)(w * 0.74), (int)(h * 0.26));
            g2.drawLine((int)(w * 0.18), (int)(h * 0.82), (int)(w * 0.24), (int)(h * 0.76));
            g2.drawLine((int)(w * 0.18), (int)(h * 0.82), (int)(w * 0.30), (int)(h * 0.82));
        });
    }

    public static Icon createStarIcon(int size, Color color, boolean filled) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            int points = 5;
            double outerR = size * 0.42;
            double innerR = size * 0.19;
            double cx = w / 2.0;
            double cy = h / 2.0;

            GeneralPath star = new GeneralPath();
            for (int i = 0; i < points * 2; i++) {
                double r = (i % 2 == 0) ? outerR : innerR;
                double angle = i * Math.PI / points - Math.PI / 2.0;
                double px = cx + Math.cos(angle) * r;
                double py = cy + Math.sin(angle) * r;
                if (i == 0) star.moveTo(px, py);
                else star.lineTo(px, py);
            }
            star.closePath();

            if (filled) {
                g2.fill(star);
            } else {
                g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(star);
            }
        });
    }

    public static Icon createRefreshIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc((int)(w * 0.18), (int)(h * 0.18), (int)(w * 0.64), (int)(h * 0.64), 45, 275);
            g2.drawLine((int)(w * 0.68), (int)(h * 0.16), (int)(w * 0.82), (int)(h * 0.26));
            g2.drawLine((int)(w * 0.82), (int)(h * 0.26), (int)(w * 0.70), (int)(h * 0.40));
        });
    }

    public static Icon createWarningIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            GeneralPath p = new GeneralPath();
            p.moveTo(w * 0.50, h * 0.15);
            p.lineTo(w * 0.88, h * 0.84);
            p.lineTo(w * 0.12, h * 0.84);
            p.closePath();
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(p);

            g2.fillOval((int)(w * 0.46), (int)(h * 0.70), (int)(w * 0.08), (int)(h * 0.08));
            g2.drawLine((int)(w * 0.50), (int)(h * 0.38), (int)(w * 0.50), (int)(h * 0.60));
        });
    }

    public static Icon createCreditCardIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect((int)(w * 0.12), (int)(h * 0.22), (int)(w * 0.76), (int)(h * 0.56), 4, 4);
            g2.drawLine((int)(w * 0.12), (int)(h * 0.38), (int)(w * 0.88), (int)(h * 0.38));
            g2.fillRect((int)(w * 0.24), (int)(h * 0.54), (int)(w * 0.20), (int)(h * 0.10));
        });
    }

    public static Icon createSecureNoteIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect((int)(w * 0.20), (int)(h * 0.14), (int)(w * 0.60), (int)(h * 0.72), 4, 4);
            g2.drawLine((int)(w * 0.34), (int)(h * 0.32), (int)(w * 0.66), (int)(h * 0.32));
            g2.drawLine((int)(w * 0.34), (int)(h * 0.48), (int)(w * 0.66), (int)(h * 0.48));
            g2.drawLine((int)(w * 0.34), (int)(h * 0.64), (int)(w * 0.54), (int)(h * 0.64));
        });
    }

    public static Icon createServerIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect((int)(w * 0.15), (int)(h * 0.18), (int)(w * 0.70), (int)(h * 0.26), 4, 4);
            g2.drawRoundRect((int)(w * 0.15), (int)(h * 0.54), (int)(w * 0.70), (int)(h * 0.26), 4, 4);
            g2.fillOval((int)(w * 0.26), (int)(h * 0.28), (int)(size * 0.08), (int)(size * 0.08));
            g2.fillOval((int)(w * 0.26), (int)(h * 0.64), (int)(size * 0.08), (int)(size * 0.08));
        });
    }

    public static Icon createShieldPulseIcon(int size, Color color) {
        return createCustomIcon(size, size, color, (g2, w, h, col) -> {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(size * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Heartbeat / EKG pulse line inside shield
            GeneralPath p = new GeneralPath();
            p.moveTo(w * 0.18, h * 0.50);
            p.lineTo(w * 0.38, h * 0.50);
            p.lineTo(w * 0.46, h * 0.30);
            p.lineTo(w * 0.54, h * 0.70);
            p.lineTo(w * 0.62, h * 0.45);
            p.lineTo(w * 0.68, h * 0.50);
            p.lineTo(w * 0.82, h * 0.50);
            g2.draw(p);
        });
    }
}
