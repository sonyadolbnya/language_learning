package com.wordlearning.ui;

import com.wordlearning.service.DirectionProgress;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.Color;
import java.awt.Font;

/** Картка напрямку: назва, рівень, прогрес і кнопка «Вчити». */
public class DirectionCard extends JPanel {
    /**
     * Створює картку напрямку.
     *
     * @param p       прогрес напрямку
     * @param onLearn дія при натисканні кнопки «Вчити»
     */
    public DirectionCard(DirectionProgress p, Runnable onLearn) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC8C8C8)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel title = new JLabel(I18n.t(p.direction().i18nKey()));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 17f));
        JLabel level = new JLabel(I18n.t("home.level", I18n.t(p.unlockedLevel().i18nKey())));
        JLabel learned = new JLabel(I18n.t("home.learned", p.learned(), p.total()));

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(p.percent());
        bar.setStringPainted(true);
        bar.setString(p.percent() + "%");

        JButton learn = new JButton(I18n.t("home.learn"));
        learn.addActionListener(e -> onLearn.run());

        for (JLabel l : new JLabel[]{title, level, learned}) {
            l.setAlignmentX(LEFT_ALIGNMENT);
        }
        bar.setAlignmentX(LEFT_ALIGNMENT);
        learn.setAlignmentX(LEFT_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(4));
        add(level);
        add(Box.createVerticalStrut(10));
        add(bar);
        add(Box.createVerticalStrut(4));
        add(learned);
        add(Box.createVerticalStrut(12));
        add(learn);
    }
}
