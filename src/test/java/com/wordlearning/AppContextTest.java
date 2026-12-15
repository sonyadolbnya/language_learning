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
        assertNotNull(ctx.database());
        assertNotNull(ctx.clock());
        assertNotNull(ctx.wordDao());
        assertNotNull(ctx.progressDao());
        assertNotNull(ctx.sessionDao());
        assertNotNull(ctx.directionDao());
        assertNotNull(ctx.profileDao());
        assertNotNull(ctx.trophyDao());
        assertNotNull(ctx.events());
        assertNotNull(ctx.profileService());
        assertNotNull(ctx.levelService());
        assertNotNull(ctx.statsService());
        assertNotNull(ctx.learningService());
    }
}
