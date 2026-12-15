package com.wordlearning.model.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.wordlearning.TestSupport;
import com.wordlearning.model.Language;
import com.wordlearning.model.Word;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ExerciseFactoryTest {
    private final List<Word> words = TestSupport.syntheticWords();
    private final Word w = words.get(0);
    private final List<Word> dirWords = words.stream().filter(x -> x.getDirection() == w.getDirection()).toList();
    private final ExerciseFactory factory = new ExerciseFactory(new Random(1));

    private MultipleChoiceExercise choice() {
        return (MultipleChoiceExercise) factory.create(ExerciseType.MULTIPLE_CHOICE, w, dirWords,
                Language.UK, Language.EN);
    }

    @Test
    void multipleChoiceHasFourDistinctOptionsIncludingCorrect() {
        var ex = choice();
        assertEquals(4, ex.getOptions().size());
        assertEquals(4, new HashSet<>(ex.getOptions()).size());
        assertTrue(ex.getOptions().contains(w.text(Language.UK)));
    }

    @Test
    void distractorsPreferSameLevel() {
        var sameLevel = dirWords.stream().filter(x -> x.getLevel() == w.getLevel() && x != w)
                .map(x -> x.text(Language.UK)).toList();
        for (int i = 0; i < 20; i++) {
            for (String o : choice().getOptions()) {
                assertTrue(o.equals(w.text(Language.UK)) || sameLevel.contains(o));
            }
        }
    }

    @Test
    void createsFlashcardAndTyping() {
        assertInstanceOf(FlashcardExercise.class,
                factory.create(ExerciseType.FLASHCARD, w, dirWords, Language.UK, Language.EN));
        assertInstanceOf(TypingExercise.class,
                factory.create(ExerciseType.TYPING, w, dirWords, Language.UK, Language.EN));
    }

    @Test
    void trueFalseCheck() {
        var shownRight = new TrueFalseExercise(w, Language.UK, Language.EN, w.text(Language.UK));
        assertTrue(shownRight.isShownCorrect());
        assertTrue(shownRight.check(TrueFalseExercise.TRUE));
        assertFalse(shownRight.check(TrueFalseExercise.FALSE));
        var shownWrong = new TrueFalseExercise(w, Language.UK, Language.EN, "інше");
        assertFalse(shownWrong.isShownCorrect());
        assertTrue(shownWrong.check(TrueFalseExercise.FALSE));
        assertFalse(shownWrong.check(TrueFalseExercise.TRUE));
        assertFalse(shownWrong.check(null));
    }

    @Test
    void factoryTrueFalseRoughlyHalf() {
        var f = new ExerciseFactory(new Random(7));
        int right = 0;
        for (int i = 0; i < 1000; i++) {
            var ex = (TrueFalseExercise) f.create(ExerciseType.TRUE_FALSE, w, dirWords, Language.UK, Language.EN);
            if (ex.isShownCorrect()) {
                right++;
            } else {
                assertNotEquals(w.text(Language.UK), ex.getShownTranslation());
            }
        }
        assertTrue(right >= 400 && right <= 600, "right=" + right);
    }

    @Test
    void factoryCreatesAssemble() {
        assertInstanceOf(AssembleWordExercise.class,
                factory.create(ExerciseType.ASSEMBLE, w, dirWords, Language.UK, Language.EN));
    }

    @Test
    void mixedProducesOnlyConcreteTypes() {
        var seen = new HashSet<ExerciseType>();
        for (int i = 0; i < 100; i++) {
            var ex = factory.create(ExerciseType.MIXED, w, dirWords, Language.UK, Language.EN);
            assertTrue(ExerciseType.concreteTypes().contains(ex.getType()));
            seen.add(ex.getType());
        }
        assertTrue(seen.size() >= 3);
    }
}
