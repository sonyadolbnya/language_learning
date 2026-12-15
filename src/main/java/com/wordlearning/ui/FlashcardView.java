package com.wordlearning.ui;

import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.FlashcardExercise;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

/** Подання картки: слово, кнопка «Показати переклад», потім «Знаю» / «Не знаю». */
public class FlashcardView implements ExerciseView {
    private final JPanel root = new JPanel(new BorderLayout(0, 16));
    private final JLabel translation = new JLabel(" ", SwingConstants.CENTER);
    private final JButton flip = new JButton(I18n.t("train.flip"));
    private final JButton know = new JButton(I18n.t("train.know"));
    private final JButton dontKnow = new JButton(I18n.t("train.dontKnow"));
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
    private final String correctAnswer;
    private boolean flipped;
    private boolean answered;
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
        for (JLabel l : new JLabel[]{prompt, translation}) {
            l.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        }
        center.add(Box.createVerticalGlue());
        center.add(prompt);
        center.add(Box.createVerticalStrut(14));
        center.add(translation);
        center.add(Box.createVerticalGlue());

        this.correctAnswer = exercise.getCorrectAnswer();
        flip.addActionListener(e -> flip());
        know.addActionListener(e -> markKnown());
        dontKnow.addActionListener(e -> markUnknown());
        buttons.add(flip);
        bindKey(KeyEvent.VK_SPACE, 0, this::flip);
        bindKey(KeyEvent.VK_LEFT, 0, this::markUnknown);
        bindKey(KeyEvent.VK_1, 0, this::markUnknown);
        bindKey(KeyEvent.VK_RIGHT, 0, this::markKnown);
        bindKey(KeyEvent.VK_2, 0, this::markKnown);

        root.add(center, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
    }

    private void bindKey(int keyCode, int modifiers, Runnable action) {
        String name = "flash-" + keyCode;
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, modifiers), name);
        root.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    /** Показує переклад і замінює кнопку «Показати переклад» на «Не знаю» / «Знаю»; повторний виклик нічого не робить. */
    void flip() {
        if (flipped) {
            return;
        }
        flipped = true;
        translation.setText(correctAnswer);
        translation.setVisible(true);
        buttons.removeAll();
        buttons.add(dontKnow);
        buttons.add(know);
        buttons.revalidate();
        buttons.repaint();
    }

    /** Відповідь «Знаю»: діє лише після показу перекладу і лише один раз. */
    void markKnown() {
        answer(FlashcardExercise.KNOW);
    }

    /** Відповідь «Не знаю»: діє лише після показу перекладу і лише один раз. */
    void markUnknown() {
        answer(FlashcardExercise.DONT_KNOW);
    }

    private void answer(String value) {
        if (!flipped || answered) {
            return;
        }
        answered = true;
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
        // картка — самооцінка: відгуку немає
    }

    @Override
    public boolean advancesAutomatically() {
        return true;
    }
}
