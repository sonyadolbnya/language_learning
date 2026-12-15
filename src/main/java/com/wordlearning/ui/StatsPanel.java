package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.UserProfile;
import com.wordlearning.service.DirectionProgress;
import com.wordlearning.service.LanguageStats;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Розділ «Статистика»: основні числа, діаграма відповідей за 7 днів і прогрес за напрямами. */
public class StatsPanel extends JPanel {
    private final AppContext ctx;

    private final JLabel subtitle = Theme.secondary(" ");
    private final JLabel newValue = new JLabel("0");
    private final JLabel progressValue = new JLabel("0");
    private final JLabel learnedValue = new JLabel("0");
    private final JLabel accuracyValue = new JLabel("0%");
    private final BarChartPanel chart = new BarChartPanel(new LinkedHashMap<>());
    private final Map<Direction, DirectionRow> rows = new EnumMap<>(Direction.class);
    private final GroupBox directions = new GroupBox();

    /**
     * Створює панель і одразу наповнює її даними.
     *
     * @param ctx контейнер застосунку
     */
    public StatsPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(Theme.CONTENT);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));

        column.add(left(Theme.title(I18n.t("stats.heading"))));
        column.add(Box.createVerticalStrut(4));
        column.add(left(subtitle));
        column.add(Box.createVerticalStrut(22));

        JPanel numbers = new JPanel(new GridLayout(1, 4, 12, 0));
        numbers.setOpaque(false);
        numbers.add(numberCard("stats.new", newValue, new Color(0x8E8E93)));
        numbers.add(numberCard("stats.inprogress", progressValue, new Color(0xFF9500)));
        numbers.add(numberCard("stats.learned", learnedValue, new Color(0x34C759)));
        numbers.add(numberCard("stats.accuracy", accuracyValue, Theme.ACCENT));
        column.add(left(numbers));
        column.add(Box.createVerticalStrut(28));

        column.add(left(Theme.sectionTitle(I18n.t("stats.chart.title"))));
        column.add(Box.createVerticalStrut(12));
        RoundedPanel chartCard = new RoundedPanel(new BorderLayout(), 18);
        chartCard.add(chart, BorderLayout.CENTER);
        column.add(left(chartCard));
        column.add(Box.createVerticalStrut(28));

        column.add(left(Theme.sectionTitle(I18n.t("stats.table.title"))));
        column.add(Box.createVerticalStrut(12));
        column.add(directions);

        add(Theme.scroll(column), BorderLayout.CENTER);
        refresh();
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (!(c instanceof JLabel)) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        }
        return c;
    }

    private static JPanel numberCard(String labelKey, JLabel value, Color dot) {
        value.setFont(Theme.font(28f, Font.BOLD));
        value.setForeground(Theme.TEXT);
        JLabel caption = Theme.label(I18n.t(labelKey), 12.5f, Font.PLAIN, Theme.TEXT_SECONDARY);
        caption.setIcon(new DotIcon(dot));
        caption.setIconTextGap(7);
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 6), 16);
        card.add(caption, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    /** Оновлює числа, діаграму і прогрес напрямів за актуальними даними мови, що вивчається. */
    public void refresh() {
        UserProfile profile = ctx.getProfileService().getProfile().orElse(null);
        if (profile == null) {
            return;
        }
        Language language = profile.getTargetLanguage();
        subtitle.setText(I18n.t("stats.subtitle", language.nativeName()));
        LanguageStats stats = ctx.getStatsService().overview(language);
        newValue.setText(String.valueOf(stats.newWords()));
        progressValue.setText(String.valueOf(stats.inProgress()));
        learnedValue.setText(String.valueOf(stats.learned()));
        accuracyValue.setText(stats.accuracyPercent() + "%");
        chart.setData(ctx.getStatsService().answersLast7Days(language));

        for (DirectionProgress dp : ctx.getStatsService().allDirections(language)) {
            DirectionRow row = rows.get(dp.direction());
            if (row == null) {
                row = new DirectionRow(dp, null);
                rows.put(dp.direction(), row);
                directions.addRow(row);
            } else {
                row.update(dp);
            }
        }
        directions.revalidate();
        directions.repaint();
    }

    /**
     * Повертає кількість рядків прогресу за напрямами (для тестів).
     *
     * @return кількість рядків
     */
    int directionRowCount() {
        return rows.size();
    }

    /** Маленька кольорова крапка перед підписом числа. */
    private record DotIcon(Color color) implements javax.swing.Icon {
        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 1, 8, 8);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 8;
        }

        @Override
        public int getIconHeight() {
            return 10;
        }
    }
}
