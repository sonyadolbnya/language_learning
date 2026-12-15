package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.TestSupport;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.UiLanguage;
import org.junit.jupiter.api.Test;

import java.awt.Component;
import java.awt.Container;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Димові тести панелей, що будуються без показу вікна. */
class PanelsSmokeTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneId.of("UTC"));

    private static int countComponents(Container c, Class<? extends Component> type) {
        int n = 0;
        for (Component child : c.getComponents()) {
            if (type.isInstance(child)) {
                n++;
            }
            if (child instanceof Container sub) {
                n += countComponents(sub, type);
            }
        }
        return n;
    }

    @Test
    void homePanelBuildsWithFeaturedCards() {
        var ctx = AppContext.create(TestSupport.freshDb(), clock, new Random(1));
        TestSupport.seed(ctx.getDatabase());
        ctx.getProfileService().createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN,
                Set.of(Direction.TRAVEL, Direction.FUN));
        var panel = new HomePanel(ctx, d -> {});
        assertEquals(2, countComponents(panel, DirectionCard.class));
    }

    @Test
    void trophiesPanelShowsElevenCards() {
        var ctx = AppContext.create(TestSupport.freshDb(), clock, new Random(1));
        var panel = new TrophiesPanel(ctx);
        assertEquals(11, countComponents(panel, TrophyCard.class));
    }

    @Test
    void profilePanelListsSixDirections() {
        var ctx = AppContext.create(TestSupport.freshDb(), clock, new Random(1));
        TestSupport.seed(ctx.getDatabase());
        ctx.getProfileService().createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN,
                Set.of(Direction.TRAVEL, Direction.FUN));
        var panel = new ProfilePanel(ctx, () -> {});
        java.util.List<javax.swing.JCheckBox> boxes = new java.util.ArrayList<>();
        collect(panel, boxes);
        assertEquals(6, boxes.size());
        assertEquals(2, boxes.stream().filter(javax.swing.JCheckBox::isSelected).count());
    }

    @Test
    void statsPanelBuilds() {
        var ctx = AppContext.create(TestSupport.freshDb(), clock, new Random(1));
        TestSupport.seed(ctx.getDatabase());
        ctx.getProfileService().createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN,
                Set.of(Direction.TRAVEL, Direction.FUN));
        var panel = new StatsPanel(ctx);
        assertEquals(1, countComponents(panel, BarChartPanel.class));
        var tables = new java.util.ArrayList<javax.swing.JTable>();
        collectTables(panel, tables);
        assertEquals(1, tables.size());
        assertEquals(6, tables.get(0).getRowCount());
        panel.refresh();
    }

    @Test
    void barChartPaintsAllZerosWithoutError() {
        var data = new java.util.LinkedHashMap<java.time.LocalDate, Integer>();
        for (int i = 0; i < 7; i++) {
            data.put(java.time.LocalDate.of(2026, 12, 9 + i), 0);
        }
        paintChart(new BarChartPanel(data), 400, 200);
    }

    @Test
    void barChartPaintsDataAndTinySize() {
        var data = new java.util.LinkedHashMap<java.time.LocalDate, Integer>();
        for (int i = 0; i < 7; i++) {
            data.put(java.time.LocalDate.of(2026, 12, 9 + i), i * 3);
        }
        var chart = new BarChartPanel(data);
        paintChart(chart, 400, 200);
        paintChart(chart, 20, 20);
        chart.setData(new java.util.LinkedHashMap<>());
        paintChart(chart, 400, 200);
    }

    private static void paintChart(BarChartPanel chart, int w, int h) {
        chart.setSize(w, h);
        var img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
        var g = img.createGraphics();
        chart.paint(g);
        g.dispose();
    }

    private static void collectTables(Container c, java.util.List<javax.swing.JTable> out) {
        for (Component child : c.getComponents()) {
            if (child instanceof javax.swing.JTable t) {
                out.add(t);
            }
            if (child instanceof Container sub) {
                collectTables(sub, out);
            }
        }
    }

    private static void collect(Container c, java.util.List<javax.swing.JCheckBox> out) {
        for (Component child : c.getComponents()) {
            if (child instanceof javax.swing.JCheckBox b) {
                out.add(b);
            }
            if (child instanceof Container sub) {
                collect(sub, out);
            }
        }
    }
}
