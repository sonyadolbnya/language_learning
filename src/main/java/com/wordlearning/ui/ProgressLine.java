package com.wordlearning.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Тонка заокруглена смуга прогресу (без тексту), як у застосунках macOS. */
class ProgressLine extends JComponent {
    private final int thickness;
    private int value;
    private int maximum = 100;
    private Color color = Theme.ACCENT;

    /**
     * Створює смугу заданої товщини.
     *
     * @param thickness товщина в пікселях
     */
    ProgressLine(int thickness) {
        this.thickness = thickness;
        setOpaque(false);
    }

    /**
     * Встановлює поточне значення.
     *
     * @param value значення від 0 до максимуму
     */
    void setValue(int value) {
        this.value = value;
        repaint();
    }

    /**
     * Повертає поточне значення.
     *
     * @return значення
     */
    int getValue() {
        return value;
    }

    /**
     * Встановлює максимум (за замовчуванням 100).
     *
     * @param maximum максимальне значення
     */
    void setMaximum(int maximum) {
        this.maximum = Math.max(1, maximum);
        repaint();
    }

    /**
     * Змінює колір заповнення.
     *
     * @param color колір
     */
    void setColor(Color color) {
        this.color = color;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return isPreferredSizeSet() ? super.getPreferredSize() : new Dimension(120, thickness);
    }

    @Override
    public Dimension getMaximumSize() {
        return isMaximumSizeSet() ? super.getMaximumSize() : new Dimension(Integer.MAX_VALUE, thickness);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int y = (getHeight() - thickness) / 2;
            int w = getWidth();
            g2.setColor(Theme.TRACK);
            g2.fill(new RoundRectangle2D.Double(0, y, w, thickness, thickness, thickness));
            double part = Math.max(0, Math.min(1, value / (double) maximum));
            if (part > 0) {
                double fw = Math.max(thickness, w * part);
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Double(0, y, fw, thickness, thickness, thickness));
            }
        } finally {
            g2.dispose();
        }
    }
}
