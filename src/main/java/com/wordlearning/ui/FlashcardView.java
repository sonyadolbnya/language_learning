package com.wordlearning.ui;

import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.FlashcardExercise;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Consumer;

/** Подання картки: слово, кнопка «Показати переклад», потім «Знаю» / «Не знаю». */
public class FlashcardView implements ExerciseView {
    private final JPanel root = new JPanel(new BorderLayout(0, 16));
    private final JLabel translation = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private final JButton flip = new JButton(I18n.t("train.flip"));
    private final JButton know = new JButton(I18n.t("train.know"));
    private final JButton dontKnow = new JButton(I18n.t("train.dontKnow"));
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
    private Consumer<String> listener = a -> { };

    /**
     * Створює подання картки.
     *
     * @param exercise вправа-картка
     */
    public FlashcardView(Exercise exercise) {
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        translation.setFont(translation.getFont().deriveFont(Font.PLAIN, 24f));
        translation.setVisible(false);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        JLabel prompt = ViewStyle.promptLabel(exercise.getPrompt());
        for (JLabel l : new JLabel[]{prompt, translation, feedback}) {
            l.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        }
        center.add(Box.createVerticalGlue());
        center.add(prompt);
        center.add(Box.createVerticalStrut(14));
        center.add(translation);
        center.add(Box.createVerticalStrut(14));
        center.add(feedback);
        center.add(Box.createVerticalGlue());

        flip.addActionListener(e -> {
            translation.setText(exercise.getCorrectAnswer());
            translation.setVisible(true);
            buttons.removeAll();
            buttons.add(dontKnow);
            buttons.add(know);
            buttons.revalidate();
            buttons.repaint();
        });
        know.addActionListener(e -> answer(FlashcardExercise.KNOW));
        dontKnow.addActionListener(e -> answer(FlashcardExercise.DONT_KNOW));
        buttons.add(flip);

        root.add(center, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
    }

    private void answer(String value) {
        know.setEnabled(false);
        dontKnow.setEnabled(false);
        listener.accept(value);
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
        translation.setText(correctAnswer);
        translation.setVisible(true);
        translation.setForeground(correct ? ViewStyle.GOOD : ViewStyle.BAD);
        ViewStyle.showResult(feedback, correct, correctAnswer);
    }
}
