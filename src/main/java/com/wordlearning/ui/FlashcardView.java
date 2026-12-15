package com.wordlearning.ui;

import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.FlashcardExercise;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

/** Подання картки: слово на великій картці, кнопка «Показати переклад», потім «Не знаю» / «Знаю». */
public class FlashcardView implements ExerciseView {
    private static final int BUTTON_HEIGHT = 54;

    private final JPanel root = new JPanel();
    private final JLabel translation = Theme.centered(" ", 24f, Font.PLAIN, Theme.ACCENT_TEXT);
    private final ChoiceButton flip = new ChoiceButton(I18n.t("train.flip"), 16f, BUTTON_HEIGHT);
    private final ChoiceButton know = new ChoiceButton(I18n.t("train.know"), 16f, BUTTON_HEIGHT);
    private final ChoiceButton dontKnow = new ChoiceButton(I18n.t("train.dontKnow"), 16f, BUTTON_HEIGHT);
    private final JPanel buttons = new JPanel(new GridLayout(1, 1, 12, 0));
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
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        this.correctAnswer = exercise.getCorrectAnswer();

        buttons.setOpaque(false);
        buttons.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, BUTTON_HEIGHT));
        flip.addActionListener(e -> flip());
        know.addActionListener(e -> markKnown());
        dontKnow.addActionListener(e -> markUnknown());
        buttons.add(flip);
        bindKey(KeyEvent.VK_SPACE, 0, this::flip);
        bindKey(KeyEvent.VK_LEFT, 0, this::markUnknown);
        bindKey(KeyEvent.VK_1, 0, this::markUnknown);
        bindKey(KeyEvent.VK_RIGHT, 0, this::markKnown);
        bindKey(KeyEvent.VK_2, 0, this::markKnown);

        translation.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        root.add(ViewStyle.promptCard(250, ViewStyle.promptLabel(exercise.getPrompt()), translation));
        root.add(Box.createVerticalStrut(22));
        root.add(buttons);
        root.add(Box.createVerticalGlue());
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
        buttons.removeAll();
        ((GridLayout) buttons.getLayout()).setColumns(2);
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
