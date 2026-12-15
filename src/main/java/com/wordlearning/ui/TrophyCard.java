package com.wordlearning.ui;

import com.wordlearning.model.trophy.Trophy;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Картка одного трофея: намальований значок, назва та дата або умова. */
class TrophyCard extends JPanel {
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
                BorderFactory.createLineBorder(earned ? AppIcons.GOLD_DARK : Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(12, 10, 12, 10)));

        JLabel badge = new JLabel(earned ? AppIcons.star(56) : AppIcons.lockedStar(56));
        JLabel name = new JLabel("<html><body style='width:100px;text-align:center'>"
                + escape(I18n.t(trophy.nameKey())) + "</body></html>", JLabel.CENTER);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
        name.setForeground(earned ? Color.BLACK : LOCKED_FG);
        String detailText = earned
                ? I18n.t("trophies.earned", DATE.format(earnedAt))
                : I18n.t(trophy.conditionKey());
        JLabel detail = new JLabel("<html><body style='width:100px;text-align:center'>" + escape(detailText) + "</body></html>",
                JLabel.CENTER);
        detail.setFont(detail.getFont().deriveFont(12f));
        detail.setForeground(earned ? AppIcons.GOLD_DARK : LOCKED_FG);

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
        String e = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        // нерозривні пробіли навколо короткого слова між числами: «10 з 10» не переноситься
        return e.replaceAll("(\\d) ([^\\s\\d]{1,3}) (\\d)", "$1&nbsp;$2&nbsp;$3");
    }
}
