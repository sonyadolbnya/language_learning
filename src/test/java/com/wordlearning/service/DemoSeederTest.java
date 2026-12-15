package com.wordlearning.service;

import com.wordlearning.AppContext;
import com.wordlearning.TestSupport;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.UserProfile;
import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.ExerciseType;
import com.wordlearning.model.exercise.FlashcardExercise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemoSeederTest {
    private AppContext ctx;
    private DemoSeeder seeder;

    @BeforeEach
    void setUp() {
        var db = TestSupport.freshDb();
        TestSupport.seed(db);
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC);
        ctx = AppContext.create(db, clock, new Random(1));
        seeder = new DemoSeeder(ctx);
    }

    @Test
    void demoProducesVisibleState() {
        assertTrue(seeder.seedIfNoProfile());
        assertEquals(Level.INTERMEDIATE,
                ctx.getLevelService().getUnlockedLevel(Language.EN, Direction.TRAVEL));
        assertEquals(3, ctx.getStatsService().streakDays());
        assertTrue(ctx.getTrophyService().earned().keySet()
                .containsAll(Set.of("FIRST_STEP", "NEW_LEVEL", "STREAK_3")));
        assertFalse(seeder.seedIfNoProfile());
    }

    @Test
    void demoCreatesProfileAndFeaturedDirections() {
        seeder.seedIfNoProfile();
        UserProfile p = ctx.getProfileService().getProfile().orElseThrow();
        assertEquals("Demo", p.getName());
        assertEquals(20, p.getAge());
        assertEquals(Language.EN, p.getTargetLanguage());
        assertEquals(Set.of(Direction.TRAVEL, Direction.FUN), ctx.getProfileService().getFeatured());
    }

    @Test
    void demoSpreadsAnswersOverFiveDaysWithMistakes() {
        seeder.seedIfNoProfile();
        Map<LocalDate, Integer> chart = ctx.getStatsService().answersLast7Days(Language.EN);
        LocalDate today = LocalDate.of(2026, 12, 15);
        for (int i = 0; i <= 4; i++) {
            assertTrue(chart.get(today.minusDays(i)) > 0, "day -" + i);
        }
        assertEquals(0, chart.get(today.minusDays(5)));
        int accuracy = ctx.getStatsService().overview(Language.EN).accuracyPercent();
        assertTrue(accuracy > 0 && accuracy < 100, "accuracy " + accuracy);
    }

    @Test
    void demoDirectionProgressMatchesLayout() {
        seeder.seedIfNoProfile();
        var travel = ctx.getStatsService().directionProgress(Language.EN, Direction.TRAVEL);
        var fun = ctx.getStatsService().directionProgress(Language.EN, Direction.FUN);
        assertTrue(travel.learned() >= 9);
        assertTrue(fun.learned() < fun.total());
        assertEquals(Level.INTERMEDIATE, travel.unlockedLevel());
    }

    @Test
    void failedSeedLeavesNoProfile() {
        var db = TestSupport.freshDb();   // без слів: сідінг впаде
        var emptyCtx = AppContext.create(db, ctx.getClock(), new Random(1));
        try {
            new DemoSeeder(emptyCtx).seedIfNoProfile();
        } catch (RuntimeException expected) {
            // очікувано
        }
        assertTrue(emptyCtx.getProfileService().getProfile().isEmpty());
    }

    @Test
    void perfectTravelTrainingAfterSeedUnlocksAdvancedAndEarnsPerfect() {
        seeder.seedIfNoProfile();
        UserProfile profile = ctx.getProfileService().getProfile().orElseThrow();
        ActiveSession session = ctx.getLearningService().start(profile, Direction.TRAVEL, ExerciseType.FLASHCARD);
        for (Exercise e : session.getExercises()) {
            assertTrue(ctx.getLearningService().answer(session, e, FlashcardExercise.KNOW));
        }
        SessionOutcome outcome = ctx.getLearningService().finish(session);
        assertEquals(Optional.of(Level.ADVANCED), outcome.unlockedLevel());
        assertTrue(outcome.newTrophies().stream().anyMatch(t -> t.getCode().equals("PERFECT")));
    }
}
