package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.trophy.Trophy;
import com.wordlearning.model.trophy.TrophyCatalog;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.time.LocalDateTime;
import java.util.Map;

/** Вкладка «Трофеї»: сітка карток усіх трофеїв (отримані кольорові, решта сірі). */
public class TrophiesPanel extends JPanel {
    private static final int COLUMNS = 4;

    private final AppContext ctx;

    /**
     * Створює панель і одразу наповнює її даними.
     *
     * @param ctx контейнер застосунку
     */
    public TrophiesPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        refresh();
    }

    /** Перебудовує сітку за актуальним списком отриманих трофеїв. */
    public void refresh() {
        removeAll();
        Map<String, LocalDateTime> earned = ctx.getTrophyService().earned();

        JLabel title = new JLabel(I18n.t("trophies.title", earned.size(), TrophyCatalog.all().size()));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JPanel grid = new JPanel(new GridLayout(0, COLUMNS, 12, 12));
        for (Trophy t : TrophyCatalog.all()) {
            grid.add(new TrophyCard(t, earned.get(t.getCode())));
        }
        JPanel holder = new WidthTrackingPanel();
        holder.add(grid, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(title, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    /** Панель для прокрутки, яка завжди має ширину видимої області (горизонтальної прокрутки немає). */
    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
