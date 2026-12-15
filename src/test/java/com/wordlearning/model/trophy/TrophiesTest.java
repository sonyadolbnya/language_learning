package com.wordlearning.model.trophy;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class TrophiesTest {
    // (sessions, words, perfect, streak, maxLevel, mastered, dirs, langs)
    private static TrophyContext ctx(int sessions, int words, boolean perfect, int streak,
                                     int level, boolean master, int dirs, int langs) {
        return new TrophyContext(sessions, words, perfect, streak, level, master, dirs, langs);
    }

    private static final TrophyContext BASE = ctx(1, 0, false, 0, 1, false, 1, 1);

    @Test void catalogHasElevenInOrder() {
        assertEquals(List.of("FIRST_STEP", "WORDS_10", "WORDS_50", "WORDS_100", "PERFECT", "STREAK_3",
                "STREAK_7", "NEW_LEVEL", "MASTER", "ERUDITE", "POLYGLOT"),
                TrophyCatalog.all().stream().map(Trophy::getCode).toList());
    }

    @Test void byCode() {
        assertEquals("MASTER", TrophyCatalog.byCode("MASTER").orElseThrow().getCode());
        assertTrue(TrophyCatalog.byCode("NOPE").isEmpty());
    }

    @Test void keys() {
        Trophy t = new PerfectSessionTrophy();
        assertEquals("trophy.PERFECT.name", t.nameKey());
        assertEquals("trophy.PERFECT.condition", t.conditionKey());
    }

    @Test void firstStepBoundary() {
        var t = new FirstStepTrophy();
        assertFalse(t.isEarned(ctx(0, 0, false, 0, 1, false, 0, 0)));
        assertTrue(t.isEarned(ctx(1, 0, false, 0, 1, false, 0, 0)));
    }

    @Test void wordsLearnedBoundaryAll() {
        for (int n : new int[] {10, 50, 100}) {
            var t = new WordsLearnedTrophy(n);
            assertEquals("WORDS_" + n, t.getCode());
            assertFalse(t.isEarned(ctx(1, n - 1, false, 0, 1, false, 1, 1)));
            assertTrue(t.isEarned(ctx(1, n, false, 0, 1, false, 1, 1)));
        }
    }

    @Test void perfectBoundary() {
        var t = new PerfectSessionTrophy();
        assertFalse(t.isEarned(BASE));
        assertTrue(t.isEarned(ctx(1, 0, true, 0, 1, false, 1, 1)));
    }

    @Test void streakBoundary() {
        var t3 = new StreakTrophy(3);
        assertEquals("STREAK_3", t3.getCode());
        assertFalse(t3.isEarned(ctx(1, 0, false, 2, 1, false, 1, 1)));
        assertTrue(t3.isEarned(ctx(1, 0, false, 3, 1, false, 1, 1)));
        var t7 = new StreakTrophy(7);
        assertFalse(t7.isEarned(ctx(1, 0, false, 6, 1, false, 1, 1)));
        assertTrue(t7.isEarned(ctx(1, 0, false, 7, 1, false, 1, 1)));
    }

    @Test void newLevelBoundary() {
        var t = new NewLevelTrophy();
        assertFalse(t.isEarned(ctx(1, 0, false, 0, 1, false, 1, 1)));
        assertTrue(t.isEarned(ctx(1, 0, false, 0, 2, false, 1, 1)));
    }

    @Test void masterBoundary() {
        var t = new MasterTrophy();
        assertFalse(t.isEarned(BASE));
        assertTrue(t.isEarned(ctx(1, 0, false, 0, 1, true, 1, 1)));
    }

    @Test void eruditeBoundary() {
        var t = new EruditeTrophy();
        assertFalse(t.isEarned(ctx(1, 0, false, 0, 1, false, 5, 1)));
        assertTrue(t.isEarned(ctx(1, 0, false, 0, 1, false, 6, 1)));
    }

    @Test void polyglotBoundary() {
        var t = new PolyglotTrophy();
        assertFalse(t.isEarned(ctx(1, 0, false, 0, 1, false, 1, 1)));
        assertTrue(t.isEarned(ctx(1, 0, false, 0, 1, false, 1, 2)));
    }
}
