package com.wordlearning.ui;

import com.wordlearning.model.exercise.AssembleWordExercise;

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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/** Подання «Збери слово»: слоти за довжиною еталона, кнопки-літери і кнопка «Стерти». */
public class AssembleWordView implements ExerciseView {
    private final JPanel root = new JPanel();
    private final JLabel feedback = ViewStyle.feedbackLabel();
    private final JButton erase = Theme.secondaryButton(I18n.t("train.erase"));
    private final List<Slot> slots = new ArrayList<>();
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
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        // сітка переносить довгі фрази на кілька рядків; пробіли й апострофи лишаються нерухомими клітинками
        JPanel slotGrid = new JPanel(new GridLayout(0, Math.max(1, Math.min(reference.length(), 12)), 5, 8));
        slotGrid.setOpaque(false);
        JPanel slotPanel = new JPanel(new GridBagLayout());
        slotPanel.setOpaque(false);
        slotPanel.add(slotGrid);
        for (int i = 0; i < reference.length(); i++) {
            Slot slot = new Slot();
            if (exercise.isFixedPosition(i)) {
                char c = reference.charAt(i);
                slot.setText(String.valueOf(c));
                slot.fixed = true;
                current.append(c);
            } else {
                current.append(' ');
            }
            slots.add(slot);
            slotGrid.add(slot);
        }

        // сітка замість потокового розташування: потокове не переносить рядки всередині BoxLayout
        int count = exercise.getShuffledLetters().size();
        int columns = Math.max(1, Math.min(count, 8));
        JPanel tileGrid = new JPanel(new GridLayout(0, columns, 8, 8));
        tileGrid.setOpaque(false);
        JPanel tilePanel = new JPanel(new GridBagLayout());
        tilePanel.setOpaque(false);
        tilePanel.add(tileGrid);
        for (char letter : exercise.getShuffledLetters()) {
            ChoiceButton tile = new ChoiceButton(String.valueOf(letter), 19f, 46);
            tile.setFont(Theme.font(19f, Font.BOLD));
            tile.setPreferredSize(new Dimension(46, 46));
            tile.addActionListener(e -> place(tile));
            tiles.add(tile);
            tileGrid.add(tile);
        }
        erase.addActionListener(e -> eraseLast());
        JPanel eraseRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        eraseRow.setOpaque(false);
        eraseRow.add(erase);

        for (JComponent c : new JComponent[]{slotPanel, tilePanel, eraseRow}) {
            c.setAlignmentX(JComponent.CENTER_ALIGNMENT);
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        }
        root.add(ViewStyle.promptCard(110, ViewStyle.promptLabel(exercise.getPrompt())));
        root.add(Box.createVerticalStrut(22));
        root.add(slotPanel);
        root.add(Box.createVerticalStrut(22));
        root.add(tilePanel);
        root.add(Box.createVerticalStrut(12));
        root.add(eraseRow);
        root.add(Box.createVerticalStrut(14));
        root.add(ViewStyle.feedbackRow(feedback));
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
        for (int i = 0; i < slots.size(); i++) {
            if (Character.isLetter(reference.charAt(i))) {
                slots.get(i).mark = correct ? ChoiceButton.Mark.CORRECT : ChoiceButton.Mark.WRONG;
                slots.get(i).setForeground(correct ? Theme.GOOD : Theme.BAD);
                slots.get(i).repaint();
            }
        }
        ViewStyle.showResult(feedback, correct, correctAnswer);
    }

    /** Клітинка для літери: заокруглений квадрат, порожній — сірий, заповнений — білий, після відповіді — зелений чи червоний. */
    private static final class Slot extends JLabel {
        private boolean fixed;
        private ChoiceButton.Mark mark = ChoiceButton.Mark.NONE;

        Slot() {
            super(" ", SwingConstants.CENTER);
            setFont(Theme.font(21f, Font.BOLD));
            setForeground(Theme.TEXT);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(34, 42);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!fixed) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    boolean empty = getText().isBlank();
                    Color fill = empty ? Theme.FILL : Theme.CARD;
                    Color edge = empty ? new Color(0xD8D8DE) : new Color(0xC7C7CF);
                    if (mark == ChoiceButton.Mark.CORRECT) {
                        fill = Theme.GOOD_BG;
                        edge = Theme.GOOD_EDGE;
                    } else if (mark == ChoiceButton.Mark.WRONG) {
                        fill = Theme.BAD_BG;
                        edge = Theme.BAD_EDGE;
                    }
                    g2.setColor(fill);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                    g2.setColor(edge);
                    g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10, 10));
                } finally {
                    g2.dispose();
                }
            }
            super.paintComponent(g);
        }
    }
}
