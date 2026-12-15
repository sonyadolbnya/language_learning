package com.wordlearning.ui;

import com.wordlearning.service.DirectionProgress;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Рядок напрямку: значок, назва і рівень, тонка смуга прогресу, кількість слів і необов'язковий елемент праворуч. */
class DirectionRow extends JPanel {
    private final JLabel level = Theme.label("", 12f, Font.PLAIN, Theme.TEXT_SECONDARY);
    private final JLabel count = Theme.label("", 12f, Font.PLAIN, Theme.TEXT_SECONDARY);
    private final ProgressLine bar = new ProgressLine(6);

    /**
     * Створює рядок.
     *
     * @param p        прогрес напрямку
     * @param trailing елемент праворуч (кнопка чи перемикач) або {@code null}
     */
    DirectionRow(DirectionProgress p, JComponent trailing) {
        super(new GridBagLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));

        JLabel icon = new JLabel(AppIcons.direction(p.direction(), 28));
        JLabel name = Theme.label(I18n.t(p.direction().i18nKey()), 13.5f, Font.BOLD, Theme.TEXT);
        JPanel text = new JPanel(new GridBagLayout());
        text.setOpaque(false);
        GridBagConstraints t = new GridBagConstraints();
        t.gridx = 0;
        t.anchor = GridBagConstraints.WEST;
        t.weightx = 1;
        t.fill = GridBagConstraints.HORIZONTAL;
        text.add(name, t);
        t.gridy = 1;
        t.insets = new Insets(1, 0, 0, 0);
        text.add(level, t);

        bar.setPreferredSize(new Dimension(130, 6));
        bar.setMinimumSize(new Dimension(60, 6));
        count.setHorizontalAlignment(JLabel.RIGHT);
        count.setPreferredSize(new Dimension(52, count.getFontMetrics(count.getFont()).getHeight()));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 0, 12);
        add(icon, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 12);
        add(text, c);
        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        add(bar, c);
        c.gridx = 3;
        c.insets = new Insets(0, 0, 0, trailing == null ? 0 : 14);
        add(count, c);
        if (trailing != null) {
            c.gridx = 4;
            c.insets = new Insets(0, 0, 0, 0);
            add(trailing, c);
        }
        update(p);
    }

    /**
     * Оновлює рівень і прогрес.
     *
     * @param p актуальний прогрес напрямку
     */
    void update(DirectionProgress p) {
        level.setText(I18n.t("home.level", I18n.t(p.unlockedLevel().i18nKey())));
        bar.setValue(p.percent());
        count.setText(p.learned() + " / " + p.total());
    }
}
