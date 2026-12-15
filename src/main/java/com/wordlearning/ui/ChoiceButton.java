package com.wordlearning.ui;

import javax.swing.ButtonModel;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Велика заокруглена кнопка відповіді у вправах. Малюється сама, тому однаково виглядає з будь-якою темою
 * і після відповіді може лишатися підсвіченою зеленим або червоним.
 */
class ChoiceButton extends JButton {
    /** Стан підсвітки кнопки. */
    enum Mark {
        /** Без підсвітки. */
        NONE,
        /** Правильна відповідь. */
        CORRECT,
        /** Обрана помилкова відповідь. */
        WRONG
    }

    private final int height;
    private Mark mark = Mark.NONE;

    /**
     * Створює кнопку.
     *
     * @param text     напис
     * @param fontSize розмір шрифту
     * @param height   висота кнопки
     */
    ChoiceButton(String text, float fontSize, int height) {
        super(text);
        this.height = height;
        setFont(Theme.font(fontSize, Font.PLAIN));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
    }

    /**
     * Встановлює підсвітку після відповіді.
     *
     * @param mark стан підсвітки
     */
    void setMark(Mark mark) {
        this.mark = mark;
        repaint();
    }

    /**
     * Повертає поточну підсвітку.
     *
     * @return стан підсвітки
     */
    Mark getMark() {
        return mark;
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(Math.max(height, fm.stringWidth(getText()) + 40), height);
    }

    @Override
    public Dimension getMaximumSize() {
        return isMaximumSizeSet() ? super.getMaximumSize() : new Dimension(Integer.MAX_VALUE, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            ButtonModel m = getModel();
            Color fill = Theme.CARD;
            Color edge = Theme.CARD_BORDER;
            Color text = isEnabled() ? Theme.TEXT : Theme.TEXT_TERTIARY;
            float edgeWidth = 1f;
            if (mark == Mark.CORRECT) {
                fill = Theme.GOOD_BG;
                edge = Theme.GOOD_EDGE;
                text = Theme.GOOD;
                edgeWidth = 1.5f;
            } else if (mark == Mark.WRONG) {
                fill = Theme.BAD_BG;
                edge = Theme.BAD_EDGE;
                text = Theme.BAD;
                edgeWidth = 1.5f;
            } else if (isEnabled() && m.isPressed()) {
                fill = new Color(0xE9E9EE);
            } else if (isEnabled() && m.isRollover()) {
                fill = new Color(0xF5F5F8);
                edge = new Color(0xCFCFD6);
            }
            if (isEnabled() && hasFocus() && mark == Mark.NONE) {
                edge = Theme.ACCENT;
                edgeWidth = 2f;
            }
            double w = getWidth();
            double h = getHeight();
            double arc = Math.min(20, h * 0.5);
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fill(new RoundRectangle2D.Double(0, 1.5, w, h - 1.5, arc, arc));
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h - 1.5, arc, arc));
            g2.setColor(edge);
            g2.setStroke(new java.awt.BasicStroke(edgeWidth));
            double inset = edgeWidth / 2;
            g2.draw(new RoundRectangle2D.Double(inset, inset, w - edgeWidth, h - 1.5 - edgeWidth, arc, arc));

            g2.setFont(getFont());
            g2.setColor(text);
            FontMetrics fm = g2.getFontMetrics();
            String s = getText();
            int tx = (int) Math.round((w - fm.stringWidth(s)) / 2);
            int ty = (int) Math.round((h - 1.5 - fm.getHeight()) / 2 + fm.getAscent());
            g2.drawString(s, tx, ty);
        } finally {
            g2.dispose();
        }
    }
}
