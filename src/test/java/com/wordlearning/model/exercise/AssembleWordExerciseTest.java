package com.wordlearning.model.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class AssembleWordExerciseTest {
    private static Word wordWithFrench(String fr) {
        return new Word(1, Direction.DAILY, Level.BEGINNER,
                Map.of(Language.UK, "вода", Language.EN, "water", Language.DE, "Wasser",
                        Language.FR, fr, Language.ES, "agua"));
    }

    @Test
    void assembleKeepsSpacesAndApostrophes() {
        var ex = new AssembleWordExercise(wordWithFrench("l'eau"), Language.UK, Language.FR, new Random(3));
        assertEquals(4, ex.getShuffledLetters().size());
        assertTrue(ex.isFixedPosition(1));
        assertFalse(ex.isFixedPosition(0));
        assertTrue(ex.check("l'eau"));
        assertEquals("вода", ex.getPrompt());
    }

    @Test
    void assembleLettersArePermutation() {
        var ex = new AssembleWordExercise(wordWithFrench("pomme de terre-ï"), Language.UK, Language.FR,
                new Random(5));
        List<Character> expected = new ArrayList<>();
        for (char c : ex.getCorrectAnswer().toCharArray()) {
            if (Character.isLetter(c)) {
                expected.add(c);
            }
        }
        List<Character> got = new ArrayList<>(ex.getShuffledLetters());
        Collections.sort(expected);
        Collections.sort(got);
        assertEquals(expected, got);
        assertTrue(ex.isFixedPosition(5));
    }

    @Test
    void checkRejectsWrongAndNull() {
        var ex = new AssembleWordExercise(wordWithFrench("eau"), Language.UK, Language.FR, new Random(1));
        assertFalse(ex.check("eua"));
        assertFalse(ex.check(null));
    }
}
