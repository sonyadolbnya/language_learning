package com.wordlearning.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.wordlearning.model.exercise.ExerciseType;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Тести доменних перелічень. */
class EnumsTest {

    @Test
    void languageNativeNames() {
        assertEquals("Українська", Language.UK.nativeName());
        assertEquals(5, Language.values().length);
    }

    @Test
    void levelOfAndNext() {
        assertEquals(Level.ADVANCED, Level.of(3));
        assertEquals(Optional.of(Level.INTERMEDIATE), Level.BEGINNER.next());
        assertTrue(Level.ADVANCED.next().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> Level.of(4));
    }

    @Test
    void directionsOrderAndKeys() {
        assertEquals(6, Direction.values().length);
        assertEquals(1, Direction.DAILY.sortOrder());
        assertEquals("direction.TRAVEL", Direction.TRAVEL.i18nKey());
    }

    @Test
    void concreteTypesExcludeMixed() {
        assertEquals(5, ExerciseType.concreteTypes().size());
        assertFalse(ExerciseType.concreteTypes().contains(ExerciseType.MIXED));
    }
}
