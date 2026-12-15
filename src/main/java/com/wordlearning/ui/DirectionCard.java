package com.wordlearning.ui;

import com.wordlearning.service.DirectionProgress;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

/** Картка обраного напрямку: значок, назва, рівень, смуга прогресу і кнопка «Вчити». */
public class DirectionCard extends RoundedPanel {
    /**
     * Створює картку напрямку.
     *
     * @param p       прогрес напрямку
     * @param onLearn дія при натисканні кнопки «Вчити»
     */
    public DirectionCard(DirectionProgress p, Runnable onLearn) {
        super(null, 18);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel title = Theme.label(I18n.t(p.direction().i18nKey()), 16f, Font.BOLD, Theme.TEXT);
        JLabel level = Theme.label(I18n.t("home.level", I18n.t(p.unlockedLevel().i18nKey())),
                12.5f, Font.PLAIN, Theme.TEXT_SECONDARY);
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        names.add(title);
        names.add(Box.createVerticalStrut(2));
        names.add(level);
        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        head.add(new JLabel(AppIcons.direction(p.direction(), 38)), BorderLayout.WEST);
        head.add(names, BorderLayout.CENTER);

        ProgressLine bar = new ProgressLine(6);
        bar.setValue(p.percent());

        JPanel numbers = new JPanel(new BorderLayout());
        numbers.setOpaque(false);
        numbers.add(Theme.label(I18n.t("home.learned", p.learned(), p.total()), 12.5f, Font.PLAIN,
                Theme.TEXT_SECONDARY), BorderLayout.WEST);
        numbers.add(Theme.label(p.percent() + "%", 12.5f, Font.BOLD, Theme.TEXT_SECONDARY), BorderLayout.EAST);

        JButton learn = Theme.primaryButton(I18n.t("home.learn"));
        learn.addActionListener(e -> onLearn.run());
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(learn, BorderLayout.EAST);

        for (JPanel row : new JPanel[]{head, numbers, actions}) {
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        }
        bar.setAlignmentX(LEFT_ALIGNMENT);

        add(head);
        add(Box.createVerticalStrut(18));
        add(bar);
        add(Box.createVerticalStrut(8));
        add(numbers);
        add(Box.createVerticalStrut(14));
        add(actions);
    }
}
