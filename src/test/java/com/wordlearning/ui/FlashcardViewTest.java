package com.wordlearning.ui;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;
import com.wordlearning.model.exercise.FlashcardExercise;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Тести подання картки та текстів результату. */
class FlashcardViewTest {
    private static List<JButton> buttons(Container c) {
        List<JButton> out = new ArrayList<>();
        for (Component child : c.getComponents()) {
            if (child instanceof JButton b) {
                out.add(b);
            }
            if (child instanceof Container sub) {
                out.addAll(buttons(sub));
            }
        }
        return out;
    }

    private static FlashcardView view() {
        Word w = new Word(1, Direction.DAILY, Level.BEGINNER,
                Map.of(Language.UK, "Яблуко", Language.EN, "Apple", Language.DE, "Apfel",
                        Language.FR, "pomme", Language.ES, "manzana"));
        return new FlashcardView(new FlashcardExercise(w, Language.UK, Language.EN));
    }

    @Test
    void knowAndDontKnowNotReachableBeforeFlip() {
        var v = view();
        List<String> got = new ArrayList<>();
        v.onAnswer(got::add);
        var texts = buttons(v.component()).stream().map(JButton::getText).toList();
        assertEquals(List.of(I18n.t("train.flip")), texts);
        v.markKnown();
        v.markUnknown();
        assertTrue(got.isEmpty());
    }

    @Test
    void answerFiresOnceAfterFlip() {
        var v = view();
        List<String> got = new ArrayList<>();
        v.onAnswer(got::add);
        v.flip();
        var texts = buttons(v.component()).stream().map(JButton::getText).toList();
        assertEquals(List.of(I18n.t("train.dontKnow"), I18n.t("train.know")), texts);
        v.markKnown();
        v.markKnown();
        v.markUnknown();
        assertEquals(List.of(FlashcardExercise.KNOW), got);
    }

    @Test
    void dontKnowAfterFlipFiresDontKnow() {
        var v = view();
        List<String> got = new ArrayList<>();
        v.onAnswer(got::add);
        v.flip();
        buttons(v.component()).get(0).doClick();
        assertEquals(List.of(FlashcardExercise.DONT_KNOW), got);
    }

    @Test
    void flashcardAdvancesAutomatically() {
        assertTrue(view().advancesAutomatically());
    }

    @Test
    void resultMessagesVariants() {
        JLabel l = new JLabel();
        ViewStyle.showResultOnly(l, false);
        assertEquals(I18n.t("train.wrongShort"), l.getText());
        assertFalse(l.getText().contains(":"));
        ViewStyle.showResult(l, false, "train.wrongTranslation", "Apple");
        assertTrue(l.getText().contains("Apple"));
        assertTrue(l.getText().contains(I18n.t("train.wrongTranslation", "Apple")));
        ViewStyle.showResult(l, false, "Apple");
        assertEquals(I18n.t("train.wrong", "Apple"), l.getText());
        ViewStyle.showResult(l, true, "Apple");
        assertEquals(I18n.t("train.correct"), l.getText());
        ViewStyle.showResultOnly(l, true);
        assertEquals(I18n.t("train.correct"), l.getText());
    }
}
