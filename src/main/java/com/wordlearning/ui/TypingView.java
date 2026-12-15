package com.wordlearning.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.wordlearning.model.exercise.Exercise;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Consumer;

/** Подання введення: слово на картці, велике поле для перекладу і кнопка «Перевірити». */
public class TypingView implements ExerciseView {
    private final JPanel root = new JPanel();
    private final JTextField field = new JTextField(20);
    private final JButton check = Theme.primaryButton(I18n.t("train.check"));
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private Consumer<String> listener = a -> { };
    private boolean answered;

    /**
     * Створює подання введення.
     *
     * @param exercise вправа введення
     */
    public TypingView(Exercise exercise) {
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        JLabel hint = Theme.centered(I18n.t("train.typeHint"), 13f, Font.PLAIN, Theme.TEXT_SECONDARY);

        field.setFont(Theme.font(19f, Font.PLAIN));
        field.setHorizontalAlignment(JTextField.CENTER);
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 14; margin: 8,14,8,14");
        Dimension fieldSize = new Dimension(380, Math.max(46, field.getPreferredSize().height));
        field.setPreferredSize(fieldSize);
        field.setMaximumSize(fieldSize);
        field.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        JPanel checkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        checkRow.setOpaque(false);
        checkRow.add(check);
        checkRow.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        checkRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, check.getPreferredSize().height));

        root.add(ViewStyle.promptCard(130, ViewStyle.promptLabel(exercise.getPrompt()), hint));
        root.add(Box.createVerticalStrut(24));
        root.add(field);
        root.add(Box.createVerticalStrut(14));
        root.add(checkRow);
        root.add(Box.createVerticalStrut(18));
        root.add(ViewStyle.feedbackRow(feedback));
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
        field.setForeground(correct ? ViewStyle.GOOD : ViewStyle.BAD);
        field.putClientProperty(FlatClientProperties.OUTLINE,
                correct ? FlatClientProperties.OUTLINE_SUCCESS : FlatClientProperties.OUTLINE_ERROR);
        ViewStyle.showResult(feedback, correct, correctAnswer);
    }
}
