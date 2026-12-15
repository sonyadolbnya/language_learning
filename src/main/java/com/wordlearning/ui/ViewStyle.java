package com.wordlearning.ui;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;

/** Спільні кольори й допоміжні елементи оформлення подань вправ. */
final class ViewStyle {
    static final Color GOOD = new Color(0x2E7D32);
    static final Color GOOD_BG = new Color(0xC8E6C9);
    static final Color BAD = new Color(0xC62828);
    static final Color BAD_BG = new Color(0xFFCDD2);

    private ViewStyle() {
    }

    /**
     * Створює великий жирний напис запитання по центру.
     *
     * @param text текст запитання
     * @return мітка
     */
    static JLabel promptLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 30f));
        return l;
    }

    /**
     * Створює порожню мітку для повідомлення про результат відповіді.
     *
     * @return мітка
     */
    static JLabel feedbackLabel() {
        JLabel l = new JLabel(" ", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 16f));
        return l;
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
        if (correct) {
            label.setForeground(GOOD);
            label.setText(I18n.t("train.correct"));
        } else {
            label.setForeground(BAD);
            label.setText(I18n.t(wrongKey, correctAnswer));
        }
    }

    /**
     * Показує лише «Правильно!» або «Неправильно» без правильної відповіді (вона вже підсвічена в самій вправі).
     *
     * @param label   мітка
     * @param correct чи відповідь правильна
     */
    static void showResultOnly(JLabel label, boolean correct) {
        label.setForeground(correct ? GOOD : BAD);
        label.setText(I18n.t(correct ? "train.correct" : "train.wrongShort"));
    }
}
