package com.wordlearning.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Стовпчаста діаграма кількості відповідей за дні, намальована вручну без бібліотек. */
public class BarChartPanel extends JPanel {
    private static final Color BAR = new Color(0x3F7CAC);
    private static final Color AXIS = new Color(0xB0B0B0);
    private static final Color TEXT = new Color(0x444444);
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("dd.MM");

    private Map<LocalDate, Integer> data = new LinkedHashMap<>();

    /**
     * Створює діаграму з початковими даними.
     *
     * @param data кількість відповідей за дні у порядку відображення
     */
    public BarChartPanel(Map<LocalDate, Integer> data) {
        setOpaque(false);
        setPreferredSize(new Dimension(500, 220));
        setData(data);
    }

    /**
     * Замінює дані діаграми й перемальовує її.
     *
     * @param data кількість відповідей за дні у порядку відображення
     */
    public void setData(Map<LocalDate, Integer> data) {
        this.data = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            draw(g);
        } finally {
            g.dispose();
        }
    }

    private void draw(Graphics2D g) {
        FontMetrics fm = g.getFontMetrics();
        int left = 12;
        int right = 12;
        int top = fm.getHeight() + 6;
        int bottom = fm.getHeight() + 10;
        int plotW = getWidth() - left - right;
        int plotH = getHeight() - top - bottom;
        if (plotW <= 0 || plotH <= 0 || data.isEmpty()) {
            return;
        }
        int baseY = top + plotH;
        g.setColor(AXIS);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(left, baseY, left + plotW, baseY);

        List<Map.Entry<LocalDate, Integer>> entries = new ArrayList<>(data.entrySet());
        int max = entries.stream().mapToInt(Map.Entry::getValue).max().orElse(0);
        int slot = plotW / entries.size();
        int barW = Math.max(1, slot * 6 / 10);

        for (int i = 0; i < entries.size(); i++) {
            int value = entries.get(i).getValue();
            int cx = left + slot * i + slot / 2;
            int barH = max == 0 ? 0 : (int) Math.round((double) value / max * (plotH - 4));
            if (value > 0) {
                barH = Math.max(barH, 2);
                g.setColor(BAR);
                g.fillRoundRect(cx - barW / 2, baseY - barH, barW, barH, 6, 6);
                g.setColor(TEXT);
                String v = String.valueOf(value);
                g.drawString(v, cx - fm.stringWidth(v) / 2, baseY - barH - 4);
            }
            g.setColor(TEXT);
            String label = entries.get(i).getKey().format(DAY_FORMAT);
            g.drawString(label, cx - fm.stringWidth(label) / 2, baseY + fm.getAscent() + 4);
        }

        if (max == 0) {
            String hint = I18n.t("stats.chart.empty");
            g.setColor(TEXT);
            g.drawString(hint, left + (plotW - fm.stringWidth(hint)) / 2, top + plotH / 2);
        }
    }
}
