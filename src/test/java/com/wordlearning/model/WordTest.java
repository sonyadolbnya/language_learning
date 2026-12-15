package com.wordlearning.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.EnumMap;
import java.util.List;
import org.junit.jupiter.api.Test;

class WordTest {
    @Test void rejectsMissingLanguage() {
        var texts = new EnumMap<Language, String>(Language.class);
        texts.put(Language.EN, "apple");
        assertThrows(IllegalArgumentException.class,
            () -> new Word(1, Direction.DAILY, Level.BEGINNER, texts));
    }

    @Test void sessionResultPerfectOnlyForTenOfTen() {
        assertTrue(new SessionResult(10, 10, List.of()).isPerfect());
        assertFalse(new SessionResult(8, 8, List.of()).isPerfect());
        assertFalse(new SessionResult(9, 10, List.of()).isPerfect());
    }
}
