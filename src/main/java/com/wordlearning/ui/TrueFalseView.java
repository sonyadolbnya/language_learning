package com.wordlearning.ui;

import com.wordlearning.model.exercise.TrueFalseExercise;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

/** Подання «Правда чи ні»: картка зі словом і запропонованим перекладом та дві великі кнопки. */
public class TrueFalseView implements ExerciseView {
    private final JPanel root = new JPanel();
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private final ChoiceButton trueButton = new ChoiceButton(I18n.t("train.true"), 16f, 54);
    private final ChoiceButton falseButton = new ChoiceButton(I18n.t("train.false"), 16f, 54);
    private final boolean shownCorrect;
    private Consumer<String> listener = a -> { };
    private String chosen;

    /**
     * Створює подання.
     *
     * @param exercise вправа «Правда чи ні»
     */
    public TrueFalseView(TrueFalseExercise exercise) {
        this.shownCorrect = exercise.isShownCorrect();
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        JLabel equals = Theme.centered("=", 18f, Font.PLAIN, Theme.TEXT_TERTIARY);
        JLabel shown = Theme.centered(exercise.getShownTranslation(), 24f, Font.PLAIN, Theme.TEXT);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(trueButton);
        buttons.add(falseButton);
        buttons.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        trueButton.addActionListener(e -> choose(TrueFalseExercise.TRUE));
        falseButton.addActionListener(e -> choose(TrueFalseExercise.FALSE));

        root.add(ViewStyle.promptCard(190, ViewStyle.promptLabel(exercise.getPrompt()), equals, shown));
        root.add(Box.createVerticalStrut(20));
        root.add(buttons);
        root.add(Box.createVerticalStrut(18));
        root.add(ViewStyle.feedbackRow(feedback));
        root.add(Box.createVerticalGlue());
    }

    private void choose(String answer) {
        if (chosen != null) {
            return;
        }
        chosen = answer;
        trueButton.setEnabled(false);
        falseButton.setEnabled(false);
        listener.accept(answer);
    }

    @Override
    public JComponent component() {
        return root;
    }

    @Override
    public void onAnswer(Consumer<String> listener) {
        this.listener = listener;
    }

    @Override
    public void showFeedback(boolean correct, String correctAnswer) {
        (shownCorrect ? trueButton : falseButton).setMark(ChoiceButton.Mark.CORRECT);
        if (!correct && chosen != null) {
            (chosen.equals(TrueFalseExercise.TRUE) ? trueButton : falseButton).setMark(ChoiceButton.Mark.WRONG);
        }
        ViewStyle.showResult(feedback, correct, "train.wrongTranslation", correctAnswer);
    }
}
