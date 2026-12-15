package com.wordlearning.ui;

import com.wordlearning.model.exercise.TrueFalseExercise;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Consumer;

/** Подання «Правда чи ні»: слово, запропонований переклад і дві кнопки. */
public class TrueFalseView implements ExerciseView {
    private final JPanel root = new JPanel();
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private final JButton trueButton = new JButton(I18n.t("train.true"));
    private final JButton falseButton = new JButton(I18n.t("train.false"));
    private final JPanel trueFrame = frame(trueButton);
    private final JPanel falseFrame = frame(falseButton);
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
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel prompt = ViewStyle.promptLabel(exercise.getPrompt());
        JLabel equals = new JLabel("=", SwingConstants.CENTER);
        equals.setForeground(Color.GRAY);
        JLabel shown = new JLabel(exercise.getShownTranslation(), SwingConstants.CENTER);
        shown.setFont(shown.getFont().deriveFont(Font.PLAIN, 26f));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.add(trueFrame);
        buttons.add(falseFrame);
        trueButton.addActionListener(e -> choose(TrueFalseExercise.TRUE));
        falseButton.addActionListener(e -> choose(TrueFalseExercise.FALSE));
        for (JComponent c : new JComponent[]{prompt, equals, shown, buttons, feedback}) {
            c.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        }
        root.add(Box.createVerticalGlue());
        root.add(prompt);
        root.add(Box.createVerticalStrut(4));
        root.add(equals);
        root.add(Box.createVerticalStrut(4));
        root.add(shown);
        root.add(Box.createVerticalStrut(20));
        root.add(buttons);
        root.add(Box.createVerticalStrut(10));
        root.add(feedback);
        root.add(Box.createVerticalGlue());
    }

    // кнопку обгортає панель: її фон показує підсвітку, бо системний вигляд кнопки колір ігнорує
    private static JPanel frame(JButton b) {
        JPanel frame = new JPanel(new java.awt.BorderLayout());
        frame.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        frame.setOpaque(false);
        frame.add(b, java.awt.BorderLayout.CENTER);
        return frame;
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
        String truth = shownCorrect ? TrueFalseExercise.TRUE : TrueFalseExercise.FALSE;
        highlight(truth.equals(TrueFalseExercise.TRUE) ? trueFrame : falseFrame, ViewStyle.GOOD_BG);
        if (!correct && chosen != null) {
            highlight(chosen.equals(TrueFalseExercise.TRUE) ? trueFrame : falseFrame, ViewStyle.BAD_BG);
        }
        ViewStyle.showResult(feedback, correct, "train.wrongTranslation", correctAnswer);
    }

    private void highlight(JPanel frame, Color color) {
        frame.setOpaque(true);
        frame.setBackground(color);
        frame.repaint();
    }
}
