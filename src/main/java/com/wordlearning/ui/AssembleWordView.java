package com.wordlearning.ui;

import com.wordlearning.model.exercise.AssembleWordExercise;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/** Подання «Збери слово»: слоти за довжиною еталона, кнопки-літери і кнопка «Стерти». */
public class AssembleWordView implements ExerciseView {
    private final JPanel root = new JPanel();
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private final JButton erase = new JButton(I18n.t("train.erase"));
    private final List<JLabel> slots = new ArrayList<>();
    private final List<JButton> tiles = new ArrayList<>();
    /** Плитки, поставлені у слоти, у порядку розміщення (для «Стерти»; дублі літер різняться плитками). */
    private final Deque<JButton> placed = new ArrayDeque<>();
    private final String reference;
    private final StringBuilder current;
    private Consumer<String> listener = a -> { };
    private boolean answered;

    /**
     * Створює подання.
     *
     * @param exercise вправа «Збери слово»
     */
    public AssembleWordView(AssembleWordExercise exercise) {
        this.reference = exercise.getCorrectAnswer();
        this.current = new StringBuilder(reference.length());
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // сітка переносить довгі фрази на кілька рядків; пробіли й апострофи лишаються нерухомими клітинками
        JPanel slotGrid = new JPanel(new GridLayout(0, Math.max(1, Math.min(reference.length(), 12)), 3, 6));
        JPanel slotPanel = new JPanel(new java.awt.GridBagLayout());
        slotPanel.add(slotGrid);
        for (int i = 0; i < reference.length(); i++) {
            JLabel slot = new JLabel(" ", SwingConstants.CENTER);
            slot.setFont(slot.getFont().deriveFont(Font.BOLD, 22f));
            slot.setOpaque(true);
            slot.setPreferredSize(new Dimension(28, 36));
            if (exercise.isFixedPosition(i)) {
                char c = reference.charAt(i);
                slot.setText(String.valueOf(c));
                current.append(c);
            } else {
                current.append(' ');
                slot.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.GRAY));
            }
            slots.add(slot);
            slotGrid.add(slot);
        }

        // сітка замість потокового розташування: потокове не переносить рядки всередині BoxLayout
        int count = exercise.getShuffledLetters().size();
        int columns = Math.max(1, Math.min(count, 6));
        JPanel tileGrid = new JPanel(new GridLayout(0, columns, 6, 6));
        JPanel tilePanel = new JPanel(new java.awt.GridBagLayout());
        tilePanel.add(tileGrid);
        for (char letter : exercise.getShuffledLetters()) {
            JButton tile = new JButton(String.valueOf(letter));
            tile.addActionListener(e -> place(tile));
            tiles.add(tile);
            tileGrid.add(tile);
        }
        erase.addActionListener(e -> eraseLast());
        JPanel eraseRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        eraseRow.add(erase);

        JLabel prompt = ViewStyle.promptLabel(exercise.getPrompt());
        for (JComponent c : new JComponent[]{prompt, slotPanel, tilePanel, eraseRow, feedback}) {
            c.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        }
        root.add(Box.createVerticalGlue());
        root.add(prompt);
        root.add(Box.createVerticalStrut(16));
        root.add(slotPanel);
        root.add(Box.createVerticalStrut(12));
        root.add(tilePanel);
        root.add(Box.createVerticalStrut(4));
        root.add(eraseRow);
        root.add(Box.createVerticalStrut(8));
        root.add(feedback);
        root.add(Box.createVerticalGlue());
        updateText();
    }

    /** Номер першого порожнього слота-літери або -1, якщо всі заповнені. */
    private int nextEmpty() {
        int filled = placed.size();
        int seen = 0;
        for (int i = 0; i < reference.length(); i++) {
            if (!Character.isLetter(reference.charAt(i))) {
                continue;
            }
            if (seen == filled) {
                return i;
            }
            seen++;
        }
        return -1;
    }

    private void place(JButton tile) {
        if (answered) {
            return;
        }
        int index = nextEmpty();
        if (index < 0) {
            return;
        }
        tile.setEnabled(false);
        placed.push(tile);
        current.setCharAt(index, tile.getText().charAt(0));
        updateText();
        if (nextEmpty() < 0) {
            answered = true;
            erase.setEnabled(false);
            listener.accept(current.toString());
        }
    }

    private void eraseLast() {
        if (answered || placed.isEmpty()) {
            return;
        }
        placed.pop().setEnabled(true);
        // після зняття позиція останньої поставленої літери — це nextEmpty()
        int index = nextEmpty();
        current.setCharAt(index, ' ');
        updateText();
    }

    private void updateText() {
        for (int i = 0; i < reference.length(); i++) {
            if (Character.isLetter(reference.charAt(i))) {
                slots.get(i).setText(String.valueOf(current.charAt(i)));
            }
        }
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
        Color bg = correct ? ViewStyle.GOOD_BG : ViewStyle.BAD_BG;
        for (int i = 0; i < slots.size(); i++) {
            if (Character.isLetter(reference.charAt(i))) {
                slots.get(i).setBackground(bg);
            }
        }
        ViewStyle.showResult(feedback, correct, correctAnswer);
    }
}
