package com.wordlearning.ui;

import com.wordlearning.model.exercise.MultipleChoiceExercise;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Подання тесту: слово на картці і список великих кнопок з варіантами перекладу. */
public class MultipleChoiceView implements ExerciseView {
    private final JPanel root = new JPanel();
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private final List<ChoiceButton> optionButtons = new ArrayList<>();
    private Consumer<String> listener = a -> { };
    private String chosen;

    /**
     * Створює подання тесту.
     *
     * @param exercise тестова вправа
     */
    public MultipleChoiceView(MultipleChoiceExercise exercise) {
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        JPanel options = new JPanel(new GridLayout(0, 1, 0, 10));
        options.setOpaque(false);
        for (String option : exercise.getOptions()) {
            ChoiceButton b = new ChoiceButton(option, 15f, 46);
            b.addActionListener(e -> choose(option));
            optionButtons.add(b);
            options.add(b);
        }
        options.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        options.setMaximumSize(new Dimension(Integer.MAX_VALUE, options.getPreferredSize().height));

        root.add(ViewStyle.promptCard(110, ViewStyle.promptLabel(exercise.getPrompt())));
        root.add(Box.createVerticalStrut(18));
        root.add(options);
        root.add(Box.createVerticalStrut(16));
        root.add(ViewStyle.feedbackRow(feedback));
        root.add(Box.createVerticalGlue());
    }

    private void choose(String option) {
        if (chosen != null) {
            return;
        }
        chosen = option;
        optionButtons.forEach(b -> b.setEnabled(false));
        listener.accept(option);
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
        for (ChoiceButton b : optionButtons) {
            if (b.getText().equals(correctAnswer)) {
                b.setMark(ChoiceButton.Mark.CORRECT);
            } else if (b.getText().equals(chosen)) {
                b.setMark(ChoiceButton.Mark.WRONG);
            }
        }
        ViewStyle.showResultOnly(feedback, correct);
    }
}
