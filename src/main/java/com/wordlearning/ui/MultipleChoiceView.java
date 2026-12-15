package com.wordlearning.ui;

import com.wordlearning.model.exercise.MultipleChoiceExercise;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Подання тесту: слово і кнопки з варіантами перекладу. */
public class MultipleChoiceView implements ExerciseView {
    private final JPanel root = new JPanel(new BorderLayout(0, 16));
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private final List<JButton> optionButtons = new ArrayList<>();
    private final Map<JButton, JPanel> frames = new HashMap<>();
    private Consumer<String> listener = a -> { };
    private String chosen;

    /**
     * Створює подання тесту.
     *
     * @param exercise тестова вправа
     */
    public MultipleChoiceView(MultipleChoiceExercise exercise) {
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JPanel options = new JPanel(new GridLayout(0, 1, 0, 4));
        for (String option : exercise.getOptions()) {
            JButton b = new JButton(option);
            b.addActionListener(e -> choose(option));
            // кнопку обгортає панель: її фон показує підсвітку, бо системний вигляд кнопки колір ігнорує
            JPanel frame = new JPanel(new BorderLayout());
            frame.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            frame.setOpaque(false);
            frame.add(b, BorderLayout.CENTER);
            frames.put(b, frame);
            optionButtons.add(b);
            options.add(frame);
        }
        root.add(ViewStyle.promptLabel(exercise.getPrompt()), BorderLayout.NORTH);
        root.add(options, BorderLayout.CENTER);
        root.add(feedback, BorderLayout.SOUTH);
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
        for (JButton b : optionButtons) {
            if (b.getText().equals(correctAnswer)) {
                highlight(b, ViewStyle.GOOD_BG);
            } else if (b.getText().equals(chosen)) {
                highlight(b, ViewStyle.BAD_BG);
            }
        }
        ViewStyle.showResult(feedback, correct, correctAnswer);
    }

    private void highlight(JButton b, java.awt.Color color) {
        JPanel frame = frames.get(b);
        frame.setOpaque(true);
        frame.setBackground(color);
        frame.repaint();
    }
}
