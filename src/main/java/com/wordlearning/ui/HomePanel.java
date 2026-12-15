package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.UserProfile;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/** Вкладка «Головна»: привітання, серія днів, пара мов і картки обраних напрямків. */
public class HomePanel extends JPanel {
    private final AppContext ctx;
    private final Consumer<Direction> onLearn;

    /**
     * Створює панель і одразу наповнює її даними.
     *
     * @param ctx     контейнер застосунку
     * @param onLearn дія при натисканні «Вчити» на картці напрямку
     */
    public HomePanel(AppContext ctx, Consumer<Direction> onLearn) {
        this.ctx = ctx;
        this.onLearn = onLearn;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        refresh();
    }

    /** Перебудовує вміст панелі за актуальними даними. */
    public void refresh() {
        removeAll();
        UserProfile profile = ctx.getProfileService().getProfile().orElse(null);
        if (profile == null) {
            revalidate();
            repaint();
            return;
        }

        JLabel greeting = new JLabel(I18n.t("home.greeting", profile.getName()));
        greeting.setFont(greeting.getFont().deriveFont(Font.BOLD, 24f));
        JLabel streak = new JLabel(I18n.t("home.streak", ctx.getStatsService().streakDays()));
        JLabel pair = new JLabel(I18n.t("home.pair",
                profile.getNativeLanguage().name(), profile.getTargetLanguage().name()));
        pair.setForeground(Color.GRAY);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        for (JLabel l : new JLabel[]{greeting, streak, pair}) {
            l.setAlignmentX(LEFT_ALIGNMENT);
            header.add(l);
        }

        JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
        List<Direction> featured = ctx.getProfileService().getFeatured().stream()
                .sorted(Comparator.comparingInt(Direction::sortOrder))
                .toList();
        for (Direction d : featured) {
            grid.add(new DirectionCard(
                    ctx.getStatsService().directionProgress(profile.getTargetLanguage(), d),
                    () -> onLearn.accept(d)));
        }
        JPanel top = new JPanel(new BorderLayout());
        top.add(grid, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(top);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
