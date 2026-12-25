package gui;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import model.Case;
import model.Evidence;
import model.EvidenceType;

/**
 * Pure Java2D procedural artwork generator producing atmospheric noir case thumbnails,
 * evidence photographs, suspect/witness portraits, and the custom application window icon.
 * Guarantees crisp high-DPI visual cards with zero external asset dependency.
 */
public final class CaseAssets {
    private CaseAssets() { }

    public static Image createAppIcon(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.setupQuality(g);
        g.setPaint(new GradientPaint(0, 0, new Color(24, 22, 28), size, size, new Color(110, 18, 28)));
        g.fillRoundRect(0, 0, size, size, size / 4, size / 4);
        g.setColor(new Color(214, 174, 92));
        g.setStroke(new BasicStroke(Math.max(2f, size * 0.06f)));
        g.drawRoundRect(size / 14, size / 14, size - size / 7, size - size / 7, size / 5, size / 5);

        int r = (int) (size * 0.38);
        int cx = (int) (size * 0.44);
        int cy = (int) (size * 0.44);
        g.setColor(new Color(240, 228, 198));
        g.setStroke(new BasicStroke(Math.max(2.5f, size * 0.075f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(cx - r / 2, cy - r / 2, r, r);
        g.drawLine(cx + r / 3, cy + r / 3, (int) (size * 0.80), (int) (size * 0.80));
        g.setColor(new Color(224, 64, 72));
        g.fillOval(cx - r / 6, cy - r / 6, r / 3, r / 3);
        g.dispose();
        return img;
    }

    public static ImageIcon caseThumbnail(Case c, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.setupQuality(g);
        g.setClip(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

        int id = c.getId();
        Color top, bot, accent;
        switch (id % 5) {
            case 1: top = new Color(36, 20, 28); bot = new Color(14, 12, 18); accent = new Color(214, 174, 92); break;
            case 2: top = new Color(14, 28, 40); bot = new Color(10, 14, 22); accent = new Color(76, 178, 224); break;
            case 3: top = new Color(32, 24, 18); bot = new Color(16, 12, 12); accent = new Color(214, 92, 72); break;
            case 4: top = new Color(22, 24, 34); bot = new Color(10, 12, 18); accent = new Color(228, 168, 56); break;
            default: top = new Color(28, 18, 30); bot = new Color(12, 10, 16); accent = new Color(196, 124, 212); break;
        }

        g.setPaint(new GradientPaint(0, 0, top, w, h, bot));
        g.fillRect(0, 0, w, h);

        // Dramatic radial vignette spotlight
        g.setPaint(new RadialGradientPaint(w * 0.65f, h * 0.35f, w * 0.65f,
            new float[]{0f, 1f}, new Color[]{Theme.alpha(accent, 75), Theme.alpha(Color.BLACK, 0)}));
        g.fillRect(0, 0, w, h);

        // Subtle grid
        g.setColor(Theme.alpha(accent, 22));
        for (int x = 0; x < w; x += 18) g.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 18) g.drawLine(0, y, w, y);

        // Unique scene illustration per case
        int cx = w / 2, cy = h / 2;
        g.setColor(Theme.alpha(accent, 210));
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (id % 5 == 1) {
            // Missing Necklace silhouette
            g.draw(new Arc2D.Float(cx - 26, cy - 28, 52, 42, 180, 180, Arc2D.OPEN));
            g.setColor(new Color(235, 210, 140));
            for (int a = 195; a <= 345; a += 25) {
                double rad = Math.toRadians(a);
                int bx = cx + (int) Math.round(Math.cos(rad) * 26);
                int by = cy - 7 + (int) Math.round(Math.sin(rad) * 21);
                g.fillOval(bx - 3, by - 3, 6, 6);
            }
            g.fillPolygon(new int[]{cx, cx + 6, cx, cx - 6}, new int[]{cy + 14, cy + 24, cy + 32, cy + 24}, 4);
        } else if (id % 5 == 2) {
            // Silent Server racks + blinking LEDs
            for (int i = -1; i <= 1; i++) {
                int rx = cx + i * 26 - 10;
                g.setColor(Theme.alpha(accent, 140));
                g.drawRoundRect(rx, cy - 26, 20, 52, 3, 3);
                g.setColor(i == 0 ? new Color(224, 68, 72) : accent);
                g.fillOval(rx + 5, cy - 18, 4, 4);
                g.fillOval(rx + 12, cy - 18, 4, 4);
                g.drawLine(rx + 4, cy - 6, rx + 16, cy - 6);
                g.drawLine(rx + 4, cy + 2, rx + 16, cy + 2);
                g.drawLine(rx + 4, cy + 10, rx + 16, cy + 10);
            }
        } else if (id % 5 == 3) {
            // Empty gallery frame with crime ribbon
            g.drawRect(cx - 28, cy - 22, 56, 44);
            g.drawRect(cx - 21, cy - 15, 42, 30);
            g.setColor(Theme.alpha(Theme.ACCENT_BRIGHT, 210));
            g.drawLine(cx - 20, cy - 14, cx + 20, cy + 14);
            g.drawLine(cx + 20, cy - 14, cx - 20, cy + 14);
        } else if (id % 5 == 4) {
            // Platform 6 clock & rail lines
            g.drawOval(cx - 22, cy - 28, 44, 44);
            g.drawLine(cx, cy - 6, cx, cy - 19);
            g.drawLine(cx, cy - 6, cx + 11, cy - 10);
            g.setColor(Theme.alpha(accent, 150));
            g.drawLine(0, h - 18, w, h - 18);
            g.drawLine(cx - 40, h - 6, cx + 40, h - 6);
        } else {
            // Missing Manuscript scroll / pages
            g.drawRoundRect(cx - 20, cy - 26, 36, 48, 3, 3);
            g.drawRoundRect(cx - 12, cy - 20, 36, 48, 3, 3);
            for (int y = cy - 10; y <= cy + 16; y += 7) g.drawLine(cx - 6, y, cx + 16, y);
        }

        // Case file number stamp
        g.setColor(Theme.alpha(Color.BLACK, 145));
        g.fillRoundRect(8, 8, 66, 20, 6, 6);
        g.setColor(accent);
        g.setFont(Theme.fontMonoBold(10));
        g.drawString(String.format("FILE #%03d", id), 15, 22);

        g.setColor(Theme.alpha(accent, 90));
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(1, 1, w - 2, h - 2, 14, 14);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon evidencePhoto(Evidence ev, int w, int h, boolean analysed) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.setupQuality(g);
        g.setClip(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));

        boolean digital = ev.getType() == EvidenceType.DIGITAL;
        Color c1 = digital ? new Color(16, 28, 42) : new Color(36, 28, 22);
        Color c2 = digital ? new Color(10, 16, 26) : new Color(18, 14, 12);
        Color accent = analysed ? Theme.SUCCESS : (digital ? new Color(76, 178, 224) : Theme.GOLD);

        g.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
        g.fillRect(0, 0, w, h);

        // Forensic grid overlay
        g.setColor(Theme.alpha(accent, 28));
        for (int x = 0; x < w; x += 14) g.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 14) g.drawLine(0, y, w, y);

        int cx = w / 2, cy = h / 2;
        g.setColor(Theme.alpha(accent, 210));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (digital) {
            g.drawRoundRect(cx - 22, cy - 16, 44, 30, 4, 4);
            g.setFont(Theme.fontMonoBold(9));
            g.drawString("010110", cx - 17, cy - 2);
            g.drawString("LOG.DB", cx - 16, cy + 9);
            g.drawLine(cx - 8, cy + 14, cx + 8, cy + 14);
            g.drawLine(cx - 12, cy + 18, cx + 12, cy + 18);
        } else {
            // Fingerprint / physical tag graphic
            for (int i = 1; i <= 4; i++) {
                int rx = i * 5;
                int ry = i * 6;
                g.draw(new Arc2D.Float(cx - rx, cy - ry, rx * 2, ry * 2, 20 * i, 240, Arc2D.OPEN));
            }
        }

        // Photo corner brackets
        g.setColor(Theme.alpha(Color.WHITE, 140));
        g.setStroke(new BasicStroke(1.3f));
        g.drawLine(5, 5, 13, 5); g.drawLine(5, 5, 5, 13);
        g.drawLine(w - 6, 5, w - 14, 5); g.drawLine(w - 6, 5, w - 6, 13);
        g.drawLine(5, h - 6, 13, h - 6); g.drawLine(5, h - 6, 5, h - 14);
        g.drawLine(w - 6, h - 6, w - 14, h - 6); g.drawLine(w - 6, h - 6, w - 6, h - 14);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon portrait(String name, int size, boolean isSuspect) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Theme.setupQuality(g);
        g.setClip(new RoundRectangle2D.Float(0, 0, size, size, size / 5f, size / 5f));

        int hash = Math.abs((name == null ? "X" : name).hashCode());
        Color hue = isSuspect
            ? new Color(75 + (hash % 55), 34 + ((hash >> 3) % 28), 38 + ((hash >> 6) % 30))
            : new Color(34 + (hash % 24), 56 + ((hash >> 3) % 32), 72 + ((hash >> 6) % 36));
        g.setPaint(new GradientPaint(0, 0, hue, size, size, new Color(16, 18, 24)));
        g.fillRect(0, 0, size, size);

        // Noir silhouette head & shoulders
        Color sil = Theme.alpha(Color.BLACK, 185);
        g.setColor(sil);
        g.fillOval(size / 2 - size / 6, size / 5, size / 3, size / 3);
        g.fillOval(size / 2 - size / 3, (int) (size * 0.56), (int) (size * 0.66), (int) (size * 0.62));

        // Rim light highlight
        Color rim = isSuspect ? Theme.ACCENT_BRIGHT : Theme.INFO;
        g.setColor(Theme.alpha(rim, 165));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new Arc2D.Float(size / 2f - size / 6f, size / 5f, size / 3f, size / 3f, 110, 140, Arc2D.OPEN));

        // Initials badge bottom-right
        String initials = initialsOf(name);
        g.setFont(Theme.fontMonoBold(Math.max(11, size / 4)));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Theme.alpha(Color.WHITE, 215));
        g.drawString(initials, size - fm.stringWidth(initials) - 6, size - 7);

        g.setColor(Theme.alpha(rim, 120));
        g.drawRoundRect(1, 1, size - 2, size - 2, size / 5, size / 5);
        g.dispose();
        return new ImageIcon(img);
    }

    private static String initialsOf(String name) {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        String a = parts[0].substring(0, 1).toUpperCase();
        String b = parts.length > 1 && Character.isLetter(parts[1].charAt(0)) ? parts[1].substring(0, 1).toUpperCase() : "";
        return a + b;
    }

    public static String extractOccupation(String fullName) {
        if (fullName == null) return "Person of Interest";
        int open = fullName.indexOf('(');
        int close = fullName.indexOf(')');
        if (open >= 0 && close > open) {
            String role = fullName.substring(open + 1, close).trim();
            return role.substring(0, 1).toUpperCase() + role.substring(1);
        }
        return "Person of Interest";
    }

    public static String cleanName(String fullName) {
        if (fullName == null) return "";
        int open = fullName.indexOf('(');
        return (open > 0 ? fullName.substring(0, open) : fullName).trim();
    }
}
