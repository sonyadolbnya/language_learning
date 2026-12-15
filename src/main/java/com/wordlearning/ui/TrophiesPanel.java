package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.trophy.Trophy;
import com.wordlearning.model.trophy.TrophyCatalog;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDateTime;
import java.util.Map;

/** Розділ «Трофеї»: сітка плиток усіх трофеїв (отримані — золоті, решта — приглушені). */
public class TrophiesPanel extends JPanel {
    private static final int GAP = 14;
    private static final int MIN_TILE = TrophyCard.TEXT_WIDTH + 36;

    private final AppContext ctx;
    private final GridLayout gridLayout = new GridLayout(0, 4, GAP, GAP);

    /**
     * Створює панель і одразу наповнює її даними.
     *
     * @param ctx контейнер застосунку
     */
    public TrophiesPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(Theme.CONTENT);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateColumns();
            }
        });
        refresh();
    }

    /** Перебудовує сітку за актуальним списком отриманих трофеїв. */
    public void refresh() {
        removeAll();
        Map<String, LocalDateTime> earned = ctx.getTrophyService().earned();
        int total = TrophyCatalog.all().size();

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));

        var title = Theme.title(I18n.t("trophies.heading"));
        var count = Theme.secondary(I18n.t("trophies.count", earned.size(), total));
        ProgressLine bar = new ProgressLine(6);
        bar.setMaximum(total);
        bar.setValue(earned.size());
        bar.setColor(AppIcons.GOLD);
        bar.setPreferredSize(new Dimension(220, 6));
        bar.setMaximumSize(new Dimension(220, 6));
        title.setAlignmentX(LEFT_ALIGNMENT);
        count.setAlignmentX(LEFT_ALIGNMENT);
        bar.setAlignmentX(LEFT_ALIGNMENT);
        column.add(title);
        column.add(Box.createVerticalStrut(4));
        column.add(count);
        column.add(Box.createVerticalStrut(10));
        column.add(bar);
        column.add(Box.createVerticalStrut(24));

        JPanel grid = new JPanel(gridLayout);
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        for (Trophy t : TrophyCatalog.all()) {
            grid.add(new TrophyCard(t, earned.get(t.getCode())));
        }
        column.add(grid);

        add(Theme.scroll(column), BorderLayout.CENTER);
        updateColumns();
        revalidate();
        repaint();
    }

    /** Підбирає кількість стовпців під ширину розділу, щоб плитки не стискалися і текст не обрізався. */
    private void updateColumns() {
        int width = getWidth();
        if (width <= 0) {
            return;
        }
        int available = width - 2 * Theme.PAD - 16;
        int columns = Math.max(2, Math.min(4, (available + GAP) / (MIN_TILE + GAP)));
        if (columns != gridLayout.getColumns()) {
            gridLayout.setColumns(columns);
            revalidate();
        }
    }
}
