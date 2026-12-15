package com.wordlearning.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class WordProgressTest {
    @Test void correctAnswersRaiseBoxUpToThree() {
        var p = WordProgress.fresh(1, Language.EN);
        var t = LocalDateTime.of(2026, 12, 15, 10, 0);
        p.applyAnswer(true, t); p.applyAnswer(true, t);
        assertEquals(2, p.getBox()); assertFalse(p.isLearned());
        p.applyAnswer(true, t); p.applyAnswer(true, t);
        assertEquals(3, p.getBox()); assertTrue(p.isLearned());
        assertEquals(4, p.getCorrectCount()); assertEquals(t, p.getLastReviewedAt());
    }

    @Test void wrongAnswerResetsToZero() {
        var p = new WordProgress(1, Language.EN, 3, 3, 0, null);
        p.applyAnswer(false, LocalDateTime.of(2026, 12, 15, 10, 0));
        assertEquals(0, p.getBox()); assertEquals(1, p.getWrongCount());
    }
}
