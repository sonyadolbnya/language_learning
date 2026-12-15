package com.wordlearning.service;

import com.wordlearning.TestSupport;
import com.wordlearning.dao.Database;
import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.ProfileDao;
import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.UserProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfileServiceTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC);
    private DirectionDao directionDao;
    private ProfileService service;

    @BeforeEach
    void setUp() {
        Database db = TestSupport.freshDb();
        directionDao = new DirectionDao(db);
        service = new ProfileService(new ProfileDao(db), directionDao, clock);
    }

    private static void assertKey(String key, Runnable r) {
        ValidationException e = assertThrows(ValidationException.class, r::run);
        assertEquals(key, e.getMessageKey());
    }

    @Test
    void createPersistsProfileFeaturedAndStates() {
        Set<Direction> featured = EnumSet.of(Direction.FUN, Direction.TRAVEL);
        service.createProfile("  Ann ", 20, UiLanguage.UK, Language.UK, Language.EN, featured);

        UserProfile p = service.getProfile().orElseThrow();
        assertEquals("Ann", p.getName());
        assertEquals(LocalDateTime.of(2026, 12, 15, 10, 0), p.getCreatedAt());
        assertEquals(featured, service.getFeatured());
        List<DirectionState> states = directionDao.findAllStates();
        assertEquals(6, states.size());
        assertTrue(states.stream().allMatch(s -> s.unlockedLevel() == Level.BEGINNER
                && s.language() == Language.EN));
    }

    @Test
    void validationErrors() {
        assertKey("error.name.empty", () -> ProfileService.validate("   ", 20, Language.UK, Language.EN));
        assertKey("error.name.tooLong", () -> ProfileService.validate("x".repeat(41), 20, Language.UK, Language.EN));
        assertKey("error.age.range", () -> ProfileService.validate("Ann", 5, Language.UK, Language.EN));
        assertKey("error.age.range", () -> ProfileService.validate("Ann", 100, Language.UK, Language.EN));
        assertKey("error.languages.same", () -> ProfileService.validate("Ann", 20, Language.EN, Language.EN));
    }

    @Test
    void emptyFeaturedRejectedOnCreate() {
        assertKey("error.featured.min", () -> service.createProfile("Ann", 20, UiLanguage.UK,
                Language.UK, Language.EN, EnumSet.noneOf(Direction.class)));
        assertTrue(service.getProfile().isEmpty());
    }

    @Test
    void updateWithSameLanguagesRejectedBeforeDb() {
        service.createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN, EnumSet.of(Direction.FUN));
        assertKey("error.languages.same", () -> service.updateProfile("Bob", 30, UiLanguage.EN,
                Language.EN, Language.EN));
        UserProfile p = service.getProfile().orElseThrow();
        assertEquals("Ann", p.getName());
        assertEquals(20, p.getAge());
        assertEquals(Language.UK, p.getNativeLanguage());
        assertEquals(Language.EN, p.getTargetLanguage());
    }

    @Test
    void updateChangesProfile() {
        service.createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN, EnumSet.of(Direction.FUN));
        service.updateProfile("Bob", 30, UiLanguage.EN, Language.EN, Language.DE);
        UserProfile p = service.getProfile().orElseThrow();
        assertEquals("Bob", p.getName());
        assertEquals(Language.DE, p.getTargetLanguage());
        assertEquals(UiLanguage.EN, p.getUiLanguage());
    }

    @Test
    void cannotUnfeatureLast() {
        service.createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN, EnumSet.of(Direction.FUN));
        assertKey("error.featured.min", () -> service.setFeatured(Direction.FUN, false));
        service.setFeatured(Direction.WORK, true);
        service.setFeatured(Direction.FUN, false);
        assertEquals(EnumSet.of(Direction.WORK), service.getFeatured());
    }
}
