package com.wordlearning.ui;

import com.wordlearning.model.trophy.Trophy;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Плитка одного трофея: намальована медаль, назва та дата отримання або умова. */
class TrophyCard extends RoundedPanel {
    /** Ширина тексту в плитці (плитка ніколи не вужча за цю ширину з відступами). */
    static final int TEXT_WIDTH = 124;
    private static final Color LOCKED_BG = new Color(0xF1F1F4);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /**
     * Створює плитку.
     *
     * @param trophy   трофей
     * @param earnedAt час отримання або {@code null}, якщо трофей ще не отримано
     */
    TrophyCard(Trophy trophy, LocalDateTime earnedAt) {
        super(null, 16);
        boolean earned = earnedAt != null;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        if (!earned) {
            setColors(LOCKED_BG, null);
            setShadow(false);
        }

        JLabel badge = new JLabel(earned ? AppIcons.star(54) : AppIcons.lockedStar(54));
        WrapLabel name = wrap(I18n.t(trophy.nameKey()), 13.5f, Font.BOLD, earned ? Theme.TEXT : Theme.TEXT_SECONDARY);
        String detailText = earned
                ? I18n.t("trophies.earned", DATE.format(earnedAt))
                : I18n.t(trophy.conditionKey());
        WrapLabel detail = wrap(detailText, 11.5f, Font.PLAIN, earned ? AppIcons.GOLD_DARK : Theme.TEXT_SECONDARY);

        for (JComponent c : new JComponent[]{badge, name, detail}) {
            c.setAlignmentX(CENTER_ALIGNMENT);
        }
        add(badge);
        add(Box.createVerticalStrut(10));
        add(name);
        add(Box.createVerticalStrut(4));
        add(detail);
    }

    private static WrapLabel wrap(String text, float size, int style, Color color) {
        // нерозривні пробіли навколо короткого слова між числами: «10 з 10» не переноситься
        String glued = text.replaceAll("(\\d) ([^\\s\\d]{1,3}) (\\d)", "$1\u00A0$2\u00A0$3");
        return new WrapLabel(glued, Theme.font(size, style), color, true, TEXT_WIDTH);
    }
}
