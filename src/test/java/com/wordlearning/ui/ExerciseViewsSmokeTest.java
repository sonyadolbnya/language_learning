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
    void viewsBuildForAllTypes() {
        for (var type : ExerciseType.concreteTypes()) {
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

    @Test
    void trueFalseViewEmitsConstants() {
        var ex = factory.create(ExerciseType.TRUE_FALSE, words.get(0), words, Language.UK, Language.EN);
        var view = ExerciseViewFactory.create(ex);
        var got = new AtomicReference<String>();
        view.onAnswer(got::set);
        var buttons = find(view.component(), AbstractButton.class);
        assertEquals(2, buttons.size());
        buttons.get(0).doClick();
        assertEquals("TRUE", got.get());
        buttons.forEach(b -> assertFalse(b.isEnabled()));
    }

    @Test
    void assembleViewSubmitsWhenAllSlotsFilledAndEraseWorks() {
        var ex = new com.wordlearning.model.exercise.AssembleWordExercise(
                new Word(9, Direction.DAILY, Level.BEGINNER, Map.of(Language.UK, "вода", Language.EN, "l'eau a",
                        Language.DE, "x", Language.FR, "y", Language.ES, "z")),
                Language.UK, Language.EN, new Random(2));
        var view = ExerciseViewFactory.create(ex);
        var got = new AtomicReference<String>();
        view.onAnswer(got::set);
        List<javax.swing.JButton> tiles = find(view.component(), javax.swing.JButton.class).stream()
                .filter(b -> b.getText().length() == 1 && Character.isLetter(b.getText().charAt(0))).toList();
        assertEquals(5, tiles.size());
        tiles.get(0).doClick();
        assertFalse(tiles.get(0).isEnabled());
        assertEquals(null, got.get());
        // стерти повертає останню літеру
        var erase = find(view.component(), javax.swing.JButton.class).stream()
                .filter(b -> !tiles.contains(b)).findFirst().get();
        erase.doClick();
        assertTrue(tiles.get(0).isEnabled());
        // збираємо в порядку еталона, шукаючи плитку за символом (дублікати - по плитках)
        for (char c : "leaua".toCharArray()) {
            tiles.stream().filter(b -> b.isEnabled() && b.getText().charAt(0) == c).findFirst().get().doClick();
        }
        assertEquals("l'eau a", got.get());
    }
}
