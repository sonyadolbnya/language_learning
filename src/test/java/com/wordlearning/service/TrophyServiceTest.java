package com.wordlearning.service;

import com.wordlearning.AppContext;
import com.wordlearning.TestSupport;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.UserProfile;
import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.ExerciseType;
import com.wordlearning.model.exercise.FlashcardExercise;
import com.wordlearning.model.trophy.Trophy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrophyServiceTest {
    private AppContext ctx;
    private UserProfile profile;

    @BeforeEach
    void setUp() {
        var db = TestSupport.freshDb();
        TestSupport.seed(db);
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC);
        ctx = AppContext.create(db, clock, new Random(1));
        profile = ctx.getProfileService().createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN,
                Set.of(Direction.TRAVEL));
    }

    private List<String> play(int correctCount) {
        LearningService ls = ctx.getLearningService();
        ActiveSession s = ls.start(profile, Direction.TRAVEL, ExerciseType.FLASHCARD);
        int i = 0;
        for (Exercise e : s.getExercises()) {
            ls.answer(s, e, i++ < correctCount ? FlashcardExercise.KNOW : FlashcardExercise.DONT_KNOW);
        }
        return ls.finish(s).newTrophies().stream().map(Trophy::getCode).toList();
    }

    @Test
    void firstFinishedSessionGivesFirstStep() {
        assertTrue(play(5).contains("FIRST_STEP"));
        assertTrue(ctx.getTrophyService().earned().containsKey("FIRST_STEP"));
    }

    @Test
    void perfectSessionGivesPerfect() {
        assertTrue(play(10).contains("PERFECT"));
    }

    @Test
    void nonPerfectSessionGivesNoPerfect() {
        assertFalse(play(9).contains("PERFECT"));
    }

    @Test
    void trophyAwardedOnlyOnce() {
        assertTrue(play(5).contains("FIRST_STEP"));
        assertFalse(play(5).contains("FIRST_STEP"));
    }

    @Test
    void unfinishedSessionGivesNothing() {
        LearningService ls = ctx.getLearningService();
        ActiveSession s = ls.start(profile, Direction.TRAVEL, ExerciseType.FLASHCARD);
        for (Exercise e : s.getExercises()) {
            ls.answer(s, e, FlashcardExercise.KNOW);
        }
        assertTrue(ctx.getTrophyService().earned().isEmpty());
    }
}
