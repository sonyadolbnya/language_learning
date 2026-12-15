package com.wordlearning.model.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ExercisesTest {
    private final Word apple = apple();

    private static Word apple() {
        Map<Language, String> t = new EnumMap<>(Language.class);
        t.put(Language.EN, "apple");
        t.put(Language.UK, "яблуко");
        t.put(Language.FR, "la pomme");
        t.put(Language.ES, "la manzana");
        t.put(Language.DE, "der Apfel");
        return new Word(1, Direction.values()[0], Level.BEGINNER, t);
    }

    @Test
    void flashcardKnowIsCorrect() {
        var ex = new FlashcardExercise(apple, Language.UK, Language.DE);
        assertTrue(ex.check(FlashcardExercise.KNOW));
        assertFalse(ex.check(FlashcardExercise.DONT_KNOW));
        assertFalse(ex.check(null));
        assertEquals(apple.text(Language.DE), ex.getPrompt());
        assertEquals("яблуко", ex.getCorrectAnswer());
        assertEquals(ExerciseType.FLASHCARD, ex.getType());
    }

    @Test
    void typingUsesNormalizer() {
        var ex = new TypingExercise(apple, Language.UK, Language.DE);
        assertEquals("яблуко", ex.getPrompt());
        assertEquals("der Apfel", ex.getCorrectAnswer());
        assertTrue(ex.check(" apfel "));
        assertFalse(ex.check(""));
        assertFalse(ex.check(null));
    }

    @Test
    void multipleChoiceChecksExactEqualityAndOptionsImmutable() {
        var ex = new MultipleChoiceExercise(apple, Language.UK, Language.DE,
                List.of("яблуко", "груша", "слива", "вишня"));
        assertTrue(ex.check("яблуко"));
        assertFalse(ex.check("Яблуко"));
        assertFalse(ex.check(null));
        assertThrows(UnsupportedOperationException.class, () -> ex.getOptions().add("x"));
    }
}
