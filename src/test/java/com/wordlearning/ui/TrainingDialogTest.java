package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.TestSupport;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.exercise.ExerciseType;
import org.junit.jupiter.api.Test;

import java.awt.GraphicsEnvironment;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** Перевірка, що «Далі» не пропускає вправу без відповіді. */
class TrainingDialogTest {
    @Test
    void nextBeforeAnswerDoesNothing() {
        assumeFalse(GraphicsEnvironment.isHeadless());
        var clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneId.of("UTC"));
        var ctx = AppContext.create(TestSupport.freshDb(), clock, new Random(1));
        TestSupport.seed(ctx.getDatabase());
        ctx.getProfileService().createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN,
                Set.of(Direction.TRAVEL));
        var dialog = new TrainingDialog(null, ctx, Direction.TRAVEL, ExerciseType.FLASHCARD);
        try {
            dialog.advance();
            dialog.advance();
            assertEquals(0, dialog.currentIndex());
        } finally {
            dialog.dispose();
        }
    }

    @Test
    void flashcardAnswerAdvancesAutomaticallyOnce() {
        assumeFalse(GraphicsEnvironment.isHeadless());
        var clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneId.of("UTC"));
        var ctx = AppContext.create(TestSupport.freshDb(), clock, new Random(1));
        TestSupport.seed(ctx.getDatabase());
        ctx.getProfileService().createProfile("Ann", 20, UiLanguage.UK, Language.UK, Language.EN,
                Set.of(Direction.TRAVEL));
        var dialog = new TrainingDialog(null, ctx, Direction.TRAVEL, ExerciseType.FLASHCARD);
        try {
            var view = (FlashcardView) dialog.currentView();
            view.flip();
            view.markKnown();
            view.markKnown();
            view.markUnknown();
            assertEquals(1, dialog.currentIndex());
        } finally {
            dialog.dispose();
        }
    }
}
