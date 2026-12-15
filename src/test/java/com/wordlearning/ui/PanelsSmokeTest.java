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
}
