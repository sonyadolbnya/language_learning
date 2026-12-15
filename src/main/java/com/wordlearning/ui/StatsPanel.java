package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Language;
import com.wordlearning.model.UserProfile;
import com.wordlearning.service.DirectionProgress;
import com.wordlearning.service.LanguageStats;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;

/** Вкладка «Статистика»: основні числа, діаграма відповідей за 7 днів і таблиця за напрямами. */
public class StatsPanel extends JPanel {
    private final AppContext ctx;

    private final JLabel title = new JLabel();
    private final JLabel newValue = new JLabel("0", SwingConstants.CENTER);
    private final JLabel progressValue = new JLabel("0", SwingConstants.CENTER);
    private final JLabel learnedValue = new JLabel("0", SwingConstants.CENTER);
    private final JLabel accuracyValue = new JLabel("0%", SwingConstants.CENTER);
    private final BarChartPanel chart = new BarChartPanel(new LinkedHashMap<>());
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[] {
            I18n.t("stats.table.direction"), I18n.t("stats.table.level"),
            I18n.t("stats.table.learned")}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    /**
     * Створює панель і одразу наповнює її даними.
     *
     * @param ctx контейнер застосунку
     */
    public StatsPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JPanel numbers = new JPanel(new GridLayout(1, 4, 12, 0));
        numbers.add(numberCard("stats.new", newValue));
        numbers.add(numberCard("stats.inprogress", progressValue));
        numbers.add(numberCard("stats.learned", learnedValue));
        numbers.add(numberCard("stats.accuracy", accuracyValue));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        title.setAlignmentX(LEFT_ALIGNMENT);
        numbers.setAlignmentX(LEFT_ALIGNMENT);
        top.add(title);
        top.add(Box.createVerticalStrut(10));
        top.add(numbers);

        JPanel chartBox = new JPanel(new BorderLayout());
        chartBox.setBorder(BorderFactory.createTitledBorder(I18n.t("stats.chart.title")));
        chartBox.add(chart, BorderLayout.CENTER);

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setEnabled(false);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(center);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(100, table.getRowHeight() * 6 + 28));
        JPanel tableBox = new JPanel(new BorderLayout());
        tableBox.setBorder(BorderFactory.createTitledBorder(I18n.t("stats.table.title")));
        tableBox.add(tableScroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.add(chartBox, BorderLayout.CENTER);
        bottom.add(tableBox, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);
        refresh();
    }

    private static JPanel numberCard(String labelKey, JLabel value) {
        value.setFont(value.getFont().deriveFont(Font.BOLD, 28f));
        JLabel caption = new JLabel(I18n.t(labelKey), SwingConstants.CENTER);
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(0xD0D0D0)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        card.add(value, BorderLayout.CENTER);
        card.add(caption, BorderLayout.SOUTH);
        return card;
    }

    /** Оновлює числа, діаграму і таблицю за актуальними даними мови, що вивчається. */
    public void refresh() {
        UserProfile profile = ctx.getProfileService().getProfile().orElse(null);
        if (profile == null) {
            return;
        }
        Language language = profile.getTargetLanguage();
        title.setText(I18n.t("stats.title", language.nativeName()));
        LanguageStats stats = ctx.getStatsService().overview(language);
        newValue.setText(String.valueOf(stats.newWords()));
        progressValue.setText(String.valueOf(stats.inProgress()));
        learnedValue.setText(String.valueOf(stats.learned()));
        accuracyValue.setText(stats.accuracyPercent() + "%");
        chart.setData(ctx.getStatsService().answersLast7Days(language));

        tableModel.setRowCount(0);
        List<DirectionProgress> all = ctx.getStatsService().allDirections(language);
        for (DirectionProgress dp : all) {
            tableModel.addRow(new Object[] {I18n.t(dp.direction().i18nKey()),
                    I18n.t(dp.unlockedLevel().i18nKey()), dp.learned() + "/" + dp.total()});
        }
    }
}
