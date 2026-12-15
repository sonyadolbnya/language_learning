package com.wordlearning.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Мітка на заокругленій кольоровій «пігулці»; без кольору тла малюється як звичайна мітка. */
class PillLabel extends JLabel {
    private Color fill;

    /**
     * Створює мітку-пігулку.
     *
     * @param text текст
     */
    PillLabel(String text) {
        super(text);
        setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        setOpaque(false);
    }

    /**
     * Встановлює колір тла пігулки.
     *
     * @param fill колір або {@code null}, щоб не малювати тло
     */
    void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (fill != null && !getText().isBlank()) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fill);
                double h = getHeight();
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), h, h, h));
            } finally {
                g2.dispose();
            }
        }
        super.paintComponent(g);
    }
}
