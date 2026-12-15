package com.wordlearning.ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Стовпчаста діаграма кількості відповідей за дні, намальована вручну без бібліотек. */
public class BarChartPanel extends JPanel {
    private static final Color BAR = Theme.ACCENT;
    private static final Color BAR_LIGHT = new Color(0x8DBFFF);
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("dd.MM");
    private static final int MAX_BAR = 34;

    private Map<LocalDate, Integer> data = new LinkedHashMap<>();

    /**
     * Створює діаграму з початковими даними.
     *
     * @param data кількість відповідей за дні у порядку відображення
     */
    public BarChartPanel(Map<LocalDate, Integer> data) {
        setOpaque(false);
        setPreferredSize(new Dimension(500, 190));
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
        Font small = Theme.font(11f, Font.PLAIN);
        Font smallBold = Theme.font(11f, Font.BOLD);
        g.setFont(small);
        FontMetrics fm = g.getFontMetrics();
        int left = 4;
        int right = 4;
        int top = fm.getHeight() + 6;
        int bottom = fm.getHeight() + 10;
        int plotW = getWidth() - left - right;
        int plotH = getHeight() - top - bottom;
        if (plotW <= 0 || plotH <= 0 || data.isEmpty()) {
            return;
        }
        int baseY = top + plotH;

        List<Map.Entry<LocalDate, Integer>> entries = new ArrayList<>(data.entrySet());
        int max = entries.stream().mapToInt(Map.Entry::getValue).max().orElse(0);
        double slot = plotW / (double) entries.size();
        double barW = Math.max(2, Math.min(MAX_BAR, slot * 0.5));

        for (int i = 0; i < entries.size(); i++) {
            int value = entries.get(i).getValue();
            boolean last = i == entries.size() - 1;
            double cx = left + slot * i + slot / 2;
            double barH = max == 0 ? 0 : (double) value / max * (plotH - 4);
            if (value > 0) {
                barH = Math.max(barH, 4);
                g.setColor(last ? BAR : BAR_LIGHT);
                g.fill(topRounded(cx - barW / 2, baseY - barH, barW, barH, Math.min(8, barW / 2)));
                g.setFont(smallBold);
                FontMetrics bfm = g.getFontMetrics();
                g.setColor(Theme.TEXT);
                String v = String.valueOf(value);
                g.drawString(v, (float) (cx - bfm.stringWidth(v) / 2.0), (float) (baseY - barH - 5));
            }
            g.setFont(last ? smallBold : small);
            FontMetrics lfm = g.getFontMetrics();
            g.setColor(last ? Theme.TEXT : Theme.TEXT_SECONDARY);
            String label = entries.get(i).getKey().format(DAY_FORMAT);
            g.drawString(label, (float) (cx - lfm.stringWidth(label) / 2.0), baseY + lfm.getAscent() + 7);
        }
        g.setColor(Theme.TRACK);
        g.fillRect(left, baseY, plotW, 1);

        if (max == 0) {
            g.setFont(Theme.font(12.5f, Font.PLAIN));
            FontMetrics hfm = g.getFontMetrics();
            String hint = I18n.t("stats.chart.empty");
            g.setColor(Theme.TEXT_SECONDARY);
            g.drawString(hint, left + (plotW - hfm.stringWidth(hint)) / 2, top + plotH / 2);
        }
    }

    /** Стовпчик із заокругленим верхом і прямим низом. */
    private static Area topRounded(double x, double y, double w, double h, double r) {
        Area a = new Area(new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2));
        if (h > r) {
            a.add(new Area(new Rectangle2D.Double(x, y + h - r, w, r)));
        }
        return a;
    }
}
