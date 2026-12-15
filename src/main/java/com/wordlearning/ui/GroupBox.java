package com.wordlearning.ui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;

/** Згрупований блок рядків у стилі налаштувань macOS: біла заокруглена картка з тонкими розділювачами. */
class GroupBox extends RoundedPanel {
    private static final int ROW_PAD_X = 14;

    /** Створює порожній блок. */
    GroupBox() {
        super(null, 0);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(2, 0, 3, 0));
        setAlignmentX(LEFT_ALIGNMENT);
    }

    /**
     * Додає рядок; між рядками автоматично малюється розділювач.
     *
     * @param row вміст рядка
     * @return доданий рядок
     */
    JComponent addRow(JComponent row) {
        if (getComponentCount() > 0) {
            add(new Separator());
        }
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setOpaque(false);
        if (row.getBorder() == null) {
            row.setBorder(BorderFactory.createEmptyBorder(9, ROW_PAD_X, 9, ROW_PAD_X));
        }
        add(row);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    /**
     * Додає рядок «підпис ліворуч — елемент керування праворуч».
     *
     * @param label   підпис
     * @param control елемент керування
     * @return доданий рядок
     */
    JComponent addRow(String label, JComponent control) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        JLabel l = Theme.label(label, 13f, Font.PLAIN, Theme.TEXT);
        row.add(l, BorderLayout.WEST);
        JPanel right = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(control);
        row.add(right, BorderLayout.CENTER);
        row.setBorder(BorderFactory.createEmptyBorder(7, ROW_PAD_X, 7, ROW_PAD_X));
        return addRow(row);
    }

    /** Тонкий горизонтальний розділювач з відступом ліворуч. */
    private static final class Separator extends JComponent {
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(10, 1);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, 1);
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(Theme.SEPARATOR);
            g.fillRect(ROW_PAD_X, 0, getWidth() - 2 * ROW_PAD_X, 1);
        }
    }
}
