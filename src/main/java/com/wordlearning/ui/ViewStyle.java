package com.wordlearning.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/** Спільні кольори й допоміжні елементи оформлення подань вправ. */
final class ViewStyle {
    static final Color GOOD = Theme.GOOD;
    static final Color GOOD_BG = Theme.GOOD_BG;
    static final Color BAD = Theme.BAD;
    static final Color BAD_BG = Theme.BAD_BG;

    private ViewStyle() {
    }

    /**
     * Створює великий жирний напис запитання по центру.
     *
     * @param text текст запитання
     * @return мітка
     */
    static JLabel promptLabel(String text) {
        JLabel l = Theme.centered(text, 32f, Font.BOLD, Theme.TEXT);
        l.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        return l;
    }

    /**
     * Створює білу заокруглену картку зі словом-запитанням і додатковими рядками під ним.
     *
     * @param minHeight мінімальна висота картки
     * @param lines     вміст картки згори донизу (кожен рядок по центру)
     * @return картка
     */
    static JPanel promptCard(int minHeight, JComponent... lines) {
        RoundedPanel card = new RoundedPanel(null, 22) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                return new Dimension(d.width, Math.max(d.height, minHeight));
            }

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(Box.createVerticalGlue());
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                card.add(Box.createVerticalStrut(6));
            }
            lines[i].setAlignmentX(JComponent.CENTER_ALIGNMENT);
            card.add(lines[i]);
        }
        card.add(Box.createVerticalGlue());
        card.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        return card;
    }

    /**
     * Створює порожню мітку-пігулку для повідомлення про результат відповіді.
     *
     * @return мітка
     */
    static JLabel feedbackLabel() {
        PillLabel l = new PillLabel(" ");
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setFont(Theme.font(14f, Font.BOLD));
        l.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        return l;
    }

    /**
     * Створює рядок, що тримає мітку результату по центру і не стрибає по висоті, поки результату немає.
     *
     * @param feedback мітка результату
     * @return рядок
     */
    static JPanel feedbackRow(JLabel feedback) {
        JPanel row = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));
        row.setOpaque(false);
        row.add(feedback);
        row.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        int h = feedback.getPreferredSize().height;
        row.setPreferredSize(new Dimension(10, h));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        return row;
    }

    /**
     * Показує в мітці повідомлення про результат відповіді.
     *
     * @param label         мітка
     * @param correct       чи відповідь правильна
     * @param correctAnswer правильна відповідь
     */
    static void showResult(JLabel label, boolean correct, String correctAnswer) {
        showResult(label, correct, "train.wrong", correctAnswer);
    }

    /**
     * Показує повідомлення про результат, де при помилці правильна відповідь підставляється у текст за ключем.
     *
     * @param label         мітка
     * @param correct       чи відповідь правильна
     * @param wrongKey      ключ тексту для неправильної відповіді (з одним параметром — правильною відповіддю)
     * @param correctAnswer правильна відповідь
     */
    static void showResult(JLabel label, boolean correct, String wrongKey, String correctAnswer) {
        paint(label, correct);
        label.setText(correct ? I18n.t("train.correct") : I18n.t(wrongKey, correctAnswer));
        relayout(label);
    }

    /**
     * Показує лише «Правильно!» або «Неправильно» без правильної відповіді (вона вже підсвічена в самій вправі).
     *
     * @param label   мітка
     * @param correct чи відповідь правильна
     */
    static void showResultOnly(JLabel label, boolean correct) {
        paint(label, correct);
        label.setText(I18n.t(correct ? "train.correct" : "train.wrongShort"));
        relayout(label);
    }

    private static void paint(JLabel label, boolean correct) {
        label.setForeground(correct ? GOOD : BAD);
        if (label instanceof PillLabel pill) {
            pill.setFill(correct ? GOOD_BG : BAD_BG);
        }
    }

    private static void relayout(JLabel label) {
        if (label.getParent() != null) {
            label.getParent().revalidate();
            label.getParent().repaint();
        }
    }
}
