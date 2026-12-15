package com.wordlearning.ui;

import com.wordlearning.model.exercise.Exercise;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.Consumer;

/** Подання введення: слово рідною мовою, поле для перекладу і кнопка «Перевірити». */
public class TypingView implements ExerciseView {
    private final JPanel root = new JPanel();
    private final JTextField field = new JTextField(20);
    private final JButton check = new JButton(I18n.t("train.check"));
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private Consumer<String> listener = a -> { };
    private boolean answered;

    /**
     * Створює подання введення.
     *
     * @param exercise вправа введення
     */
    public TypingView(Exercise exercise) {
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel prompt = ViewStyle.promptLabel(exercise.getPrompt());
        JLabel hint = new JLabel(I18n.t("train.typeHint"), SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        field.setFont(field.getFont().deriveFont(Font.PLAIN, 20f));
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setMaximumSize(new Dimension(360, field.getPreferredSize().height));
        for (JComponent c : new JComponent[]{prompt, hint, field, check, feedback}) {
            c.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        }
        root.add(Box.createVerticalGlue());
        root.add(prompt);
        root.add(Box.createVerticalStrut(6));
        root.add(hint);
        root.add(Box.createVerticalStrut(18));
        root.add(field);
        root.add(Box.createVerticalStrut(12));
        root.add(check);
        root.add(Box.createVerticalStrut(14));
        root.add(feedback);
        root.add(Box.createVerticalGlue());

        check.addActionListener(e -> submit());
        field.addActionListener(e -> submit());
    }

    private void submit() {
        if (answered) {
            return;
        }
        answered = true;
        field.setEditable(false);
        check.setEnabled(false);
        listener.accept(field.getText());
    }

    /**
     * Ставить фокус у поле введення (викликається після показу вікна).
     */
    public void focusInput() {
        field.requestFocusInWindow();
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
        field.setBackground(correct ? ViewStyle.GOOD_BG : ViewStyle.BAD_BG);
        ViewStyle.showResult(feedback, correct, correctAnswer);
    }
}
