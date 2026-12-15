package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.UserProfile;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Розділ «Головна»: привітання, серія днів, пара мов, картки обраних напрямків і список інших напрямків. */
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
        setBackground(Theme.CONTENT);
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
        Language target = profile.getTargetLanguage();

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));

        column.add(left(header(profile)));
        column.add(Box.createVerticalStrut(26));

        Set<Direction> featuredSet = ctx.getProfileService().getFeatured();
        List<Direction> featured = featuredSet.stream()
                .sorted(Comparator.comparingInt(Direction::sortOrder))
                .toList();
        column.add(left(Theme.sectionTitle(I18n.t("home.featured"))));
        column.add(Box.createVerticalStrut(12));
        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);
        for (Direction d : featured) {
            grid.add(new DirectionCard(ctx.getStatsService().directionProgress(target, d), () -> onLearn.accept(d)));
        }
        if (featured.size() == 1) {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            grid.add(empty);
        }
        column.add(left(grid));

        List<Direction> others = Arrays.stream(Direction.values())
                .filter(d -> !featuredSet.contains(d))
                .sorted(Comparator.comparingInt(Direction::sortOrder))
                .toList();
        if (!others.isEmpty()) {
            column.add(Box.createVerticalStrut(28));
            column.add(left(Theme.sectionTitle(I18n.t("home.other"))));
            column.add(Box.createVerticalStrut(12));
            GroupBox box = new GroupBox();
            for (Direction d : others) {
                JButton learn = Theme.secondaryButton(I18n.t("home.learn"));
                learn.addActionListener(e -> onLearn.accept(d));
                box.addRow(new DirectionRow(ctx.getStatsService().directionProgress(target, d), learn));
            }
            column.add(box);
        }

        add(Theme.scroll(column), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JPanel header(UserProfile profile) {
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(left(Theme.title(I18n.t("home.greeting", profile.getName()))));
        texts.add(Box.createVerticalStrut(4));
        texts.add(left(Theme.secondary(I18n.t("home.pair",
                profile.getNativeLanguage().nativeName(), profile.getTargetLanguage().nativeName()))));

        PillLabel streak = new PillLabel(I18n.t("home.streak", ctx.getStatsService().streakDays()));
        streak.setIcon(AppIcons.glyph(AppIcons.Glyph.FLAME, 15, new Color(0xFF9500)));
        streak.setIconTextGap(6);
        streak.setFont(Theme.font(12.5f, Font.BOLD));
        streak.setForeground(new Color(0x9A4A00));
        streak.setFill(new Color(0xFFF0DC));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.setOpaque(false);
        right.add(streak);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(texts, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, header.getPreferredSize().height));
        return header;
    }

    private static <T extends JComponent> T left(T c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (!(c instanceof JLabel)) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getMaximumSize().height));
        }
        return c;
    }
}
