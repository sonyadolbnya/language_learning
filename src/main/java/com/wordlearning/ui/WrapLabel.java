package com.wordlearning.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Багаторядковий напис, що переносить слова за шириною компонента (по центру або ліворуч).
 * Бажана висота рахується для заданої ширини-підказки, тож напис не обрізається у вузьких плитках.
 */
class WrapLabel extends JComponent {
    private final String text;
    private final boolean centered;
    private final int widthHint;

    /**
     * Створює напис.
     *
     * @param text      текст
     * @param font      шрифт
     * @param color     колір тексту
     * @param centered  вирівнювання по центру ({@code true}) або ліворуч
     * @param widthHint ширина, для якої рахується бажана висота
     */
    WrapLabel(String text, Font font, Color color, boolean centered, int widthHint) {
        this.text = text;
        this.centered = centered;
        this.widthHint = widthHint;
        setFont(font);
        setForeground(color);
        setOpaque(false);
    }

    /**
     * Повертає текст напису.
     *
     * @return текст
     */
    String getText() {
        return text;
    }

    private List<String> lines(FontMetrics fm, int width) {
        List<String> result = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (fm.stringWidth(candidate) <= width || line.isEmpty()) {
                line.setLength(0);
                line.append(candidate);
            } else {
                result.add(line.toString());
                line.setLength(0);
                line.append(word);
            }
        }
        if (!line.isEmpty()) {
            result.add(line.toString());
        }
        return result;
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        FontMetrics fm = getFontMetrics(getFont());
        Insets in = getInsets();
        int textWidth = Math.min(widthHint, fm.stringWidth(text));
        int lineCount = Math.max(1, lines(fm, widthHint).size());
        return new Dimension(textWidth + in.left + in.right, lineCount * fm.getHeight() + in.top + in.bottom);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            Insets in = getInsets();
            int width = getWidth() - in.left - in.right;
            int y = in.top + fm.getAscent();
            for (String line : lines(fm, width)) {
                int x = in.left + (centered ? (width - fm.stringWidth(line)) / 2 : 0);
                g2.drawString(line, x, y);
                y += fm.getHeight();
            }
        } finally {
            g2.dispose();
        }
    }
}
