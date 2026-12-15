package com.wordlearning;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Тести контейнера застосунку. */
class AppContextTest {
    @Test
    void contextWiresServices() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneId.of("UTC"));
        AppContext ctx = AppContext.create(TestSupport.freshDb(), clock, new Random(1));
        assertNotNull(ctx.getDatabase());
        assertNotNull(ctx.getClock());
        assertNotNull(ctx.getWordDao());
        assertNotNull(ctx.getProgressDao());
        assertNotNull(ctx.getSessionDao());
        assertNotNull(ctx.getDirectionDao());
        assertNotNull(ctx.getProfileDao());
        assertNotNull(ctx.getTrophyDao());
        assertNotNull(ctx.getEvents());
        assertNotNull(ctx.getProfileService());
        assertNotNull(ctx.getLevelService());
        assertNotNull(ctx.getStatsService());
        assertNotNull(ctx.getLearningService());
    }
}
