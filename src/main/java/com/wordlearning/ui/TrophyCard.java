package com.wordlearning.ui;

import com.wordlearning.model.trophy.Trophy;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Картка одного трофея: намальований значок, назва та дата або умова. */
class TrophyCard extends JPanel {
    private static final Color GOLD = new Color(0xF2B705);
    private static final Color GOLD_DARK = new Color(0xB07F00);
    private static final Color EARNED_BG = new Color(0xFFF6D6);
    private static final Color LOCKED_BG = new Color(0xEDEDED);
    private static final Color LOCKED_FG = new Color(0x8A8A8A);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /**
     * Створює картку.
     *
     * @param trophy   трофей
     * @param earnedAt час отримання або {@code null}, якщо трофей ще не отримано
     */
    TrophyCard(Trophy trophy, LocalDateTime earnedAt) {
        boolean earned = earnedAt != null;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(earned ? EARNED_BG : LOCKED_BG);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(earned ? GOLD_DARK : Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(12, 10, 12, 10)));

        JComponent badge = new Badge(earned);
        JLabel name = new JLabel("<html><body style='width:140px;text-align:center'>"
                + escape(I18n.t(trophy.nameKey())) + "</body></html>", JLabel.CENTER);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
        name.setForeground(earned ? Color.BLACK : LOCKED_FG);
        String detailText = earned
                ? I18n.t("trophies.earned", DATE.format(earnedAt))
                : I18n.t(trophy.conditionKey());
        JLabel detail = new JLabel("<html><body style='width:140px;text-align:center'>" + escape(detailText) + "</body></html>",
                JLabel.CENTER);
        detail.setFont(detail.getFont().deriveFont(12f));
        detail.setForeground(earned ? GOLD_DARK : LOCKED_FG);

        for (JComponent c : new JComponent[]{badge, name, detail}) {
            c.setAlignmentX(CENTER_ALIGNMENT);
        }
        add(badge);
        add(javax.swing.Box.createVerticalStrut(8));
        add(name);
        add(javax.swing.Box.createVerticalStrut(4));
        add(detail);
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Значок-медаль із зіркою: золотий для отриманого, сірий для неотриманого. */
    private static final class Badge extends JComponent {
        private final boolean earned;

        Badge(boolean earned) {
            this.earned = earned;
            setPreferredSize(new Dimension(56, 56));
            setMaximumSize(new Dimension(56, 56));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight()) - 4;
            int x = (getWidth() - d) / 2;
            int y = (getHeight() - d) / 2;
            g2.setColor(earned ? GOLD : new Color(0xC4C4C4));
            g2.fillOval(x, y, d, d);
            g2.setColor(earned ? GOLD_DARK : new Color(0x9A9A9A));
            g2.setStroke(new java.awt.BasicStroke(2f));
            g2.drawOval(x, y, d, d);
            g2.setColor(earned ? Color.WHITE : new Color(0xE2E2E2));
            g2.fill(star(getWidth() / 2.0, getHeight() / 2.0, d * 0.34, d * 0.14));
            g2.dispose();
        }

        private static Polygon star(double cx, double cy, double outer, double inner) {
            Polygon p = new Polygon();
            for (int i = 0; i < 10; i++) {
                double r = i % 2 == 0 ? outer : inner;
                double a = -Math.PI / 2 + i * Math.PI / 5;
                p.addPoint((int) Math.round(cx + r * Math.cos(a)), (int) Math.round(cy + r * Math.sin(a)));
            }
            return p;
        }
    }
}
