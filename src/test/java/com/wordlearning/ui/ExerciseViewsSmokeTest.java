package com.wordlearning.ui;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;
import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.ExerciseFactory;
import com.wordlearning.model.exercise.ExerciseType;
import com.wordlearning.model.exercise.MultipleChoiceExercise;
import com.wordlearning.model.exercise.TypingExercise;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Димові тести подань вправ (без показу вікон). */
class ExerciseViewsSmokeTest {
    private final ExerciseFactory factory = new ExerciseFactory(new Random(1));
    private final List<Word> words = List.of(
            word(1, "Яблуко", "Apple", "Apfel"), word(2, "Хліб", "Bread", "Brot"),
            word(3, "Молоко", "Milk", "Milch"), word(4, "Вода", "Water", "Wasser"));

    private static Word word(long id, String uk, String en, String de) {
        return new Word(id, Direction.DAILY, Level.BEGINNER,
                Map.of(Language.UK, uk, Language.EN, en, Language.DE, de,
                        Language.FR, en + "-fr", Language.ES, en + "-es"));
    }

    private static <T extends Component> List<T> find(Container c, Class<T> type) {
        List<T> out = new ArrayList<>();
        for (Component child : c.getComponents()) {
            if (type.isInstance(child)) {
                out.add(type.cast(child));
            }
            if (child instanceof Container sub) {
                out.addAll(find(sub, type));
            }
        }
        return out;
    }

    @Test
    void viewsBuildForSupportedTypes() {
        for (var type : List.of(ExerciseType.FLASHCARD, ExerciseType.MULTIPLE_CHOICE, ExerciseType.TYPING)) {
            Exercise ex = factory.create(type, words.get(0), words, Language.UK, Language.EN);
            assertNotNull(ExerciseViewFactory.create(ex).component());
        }
    }

    @Test
    void typingViewEmitsTypedText() {
        var ex = new TypingExercise(words.get(0), Language.UK, Language.DE);
        var view = ExerciseViewFactory.create(ex);
        var got = new AtomicReference<String>();
        view.onAnswer(got::set);
        find(view.component(), JTextField.class).get(0).setText("Apfel");
        AbstractButton check = find(view.component(), AbstractButton.class).get(0);
        check.doClick();
        assertEquals("Apfel", got.get());
        assertFalse(check.isEnabled());
    }

    @Test
    void answerButtonsDisabledAfterFirstClick() {
        var ex = (MultipleChoiceExercise) factory.create(ExerciseType.MULTIPLE_CHOICE, words.get(0), words,
                Language.UK, Language.EN);
        var view = ExerciseViewFactory.create(ex);
        var count = new int[1];
        view.onAnswer(a -> count[0]++);
        var buttons = find(view.component(), AbstractButton.class);
        assertTrue(buttons.size() >= 2);
        buttons.get(0).doClick();
        buttons.forEach(b -> assertFalse(b.isEnabled()));
        buttons.get(1).doClick();
        assertEquals(1, count[0]);
    }
}
