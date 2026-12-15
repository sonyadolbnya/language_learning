package com.wordlearning.ui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Панель-картка із заокругленими кутами, тонкою межею і ледь помітною тінню. */
class RoundedPanel extends JPanel {
    private Color fill;
    private Color edge;
    private final int arc;
    private boolean shadow = true;

    /**
     * Створює білу картку з внутрішніми відступами.
     *
     * @param layout  менеджер розташування
     * @param padding внутрішній відступ з усіх боків
     */
    RoundedPanel(LayoutManager layout, int padding) {
        this(layout, padding, Theme.CARD, Theme.CARD_BORDER, Theme.ARC);
    }

    /**
     * Створює картку із заданими кольорами.
     *
     * @param layout  менеджер розташування
     * @param padding внутрішній відступ з усіх боків
     * @param fill    колір тла
     * @param edge    колір межі або {@code null}, якщо межа не потрібна
     * @param arc     діаметр заокруглення кутів
     */
    RoundedPanel(LayoutManager layout, int padding, Color fill, Color edge, int arc) {
        super(layout);
        this.fill = fill;
        this.edge = edge;
        this.arc = arc;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(padding, padding, padding + 1, padding));
    }

    /**
     * Змінює кольори картки.
     *
     * @param fill колір тла
     * @param edge колір межі або {@code null}
     */
    void setColors(Color fill, Color edge) {
        this.fill = fill;
        this.edge = edge;
        repaint();
    }

    /**
     * Вмикає або вимикає тінь під карткою.
     *
     * @param shadow чи малювати тінь
     */
    void setShadow(boolean shadow) {
        this.shadow = shadow;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            double w = getWidth() - 1;
            double h = getHeight() - 2;
            if (shadow) {
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fill(new RoundRectangle2D.Double(0, 1.5, w + 1, h + 0.5, arc, arc));
            }
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, w + 1, h + 1, arc, arc));
            if (edge != null) {
                g2.setColor(edge);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w, h, arc, arc));
            }
        } finally {
            g2.dispose();
        }
    }
}
