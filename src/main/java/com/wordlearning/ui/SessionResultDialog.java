package com.wordlearning.ui;

import com.wordlearning.model.Language;
import com.wordlearning.model.Word;
import com.wordlearning.model.trophy.Trophy;
import com.wordlearning.service.SessionOutcome;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.Arc2D;

/** Діалог підсумку тренування, а далі — повідомлення про новий рівень і трофеї. */
public final class SessionResultDialog {
    private static final int MAX_HEIGHT = 620;

    private SessionResultDialog() {
    }

    /**
     * Будує вміст підсумку: кільце з рахунком і список слів для повторення.
     *
     * @param o          підсумок тренування
     * @param nativeLang мова, якою показувати правильну відповідь
     * @param targetLang мова слова
     * @return панель з підсумком
     */
    static JPanel buildContent(SessionOutcome o, Language nativeLang, Language targetLang) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        boolean perfect = o.result().isPerfect() || o.result().mistakes().isEmpty();

        ScoreRing ring = new ScoreRing(o.result().correct(), o.result().total(),
                I18n.t("result.score", o.result().correct(), o.result().total()), perfect);
        ring.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        box.add(ring);

        if (perfect) {
            box.add(Box.createVerticalStrut(16));
            JLabel message = Theme.centered(I18n.t("result.perfect"), 15f, Font.BOLD, Theme.GOOD);
            message.setAlignmentX(JComponent.CENTER_ALIGNMENT);
            box.add(message);
        } else {
            box.add(Box.createVerticalStrut(22));
            JLabel head = Theme.sectionTitle(I18n.t("result.mistakes"));
            JPanel headRow = new JPanel(new BorderLayout());
            headRow.setOpaque(false);
            headRow.add(head, BorderLayout.WEST);
            headRow.setAlignmentX(JComponent.CENTER_ALIGNMENT);
            headRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, head.getPreferredSize().height));
            box.add(headRow);
            box.add(Box.createVerticalStrut(10));
            GroupBox words = new GroupBox();
            for (Word w : o.result().mistakes()) {
                JPanel row = new JPanel(new BorderLayout(16, 0));
                row.add(Theme.label(w.text(targetLang), 13.5f, Font.BOLD, Theme.TEXT), BorderLayout.WEST);
                JLabel translation = Theme.label(w.text(nativeLang), 13.5f, Font.PLAIN, Theme.TEXT_SECONDARY);
                translation.setHorizontalAlignment(JLabel.RIGHT);
                row.add(translation, BorderLayout.CENTER);
                words.addRow(row);
            }
            words.setAlignmentX(JComponent.CENTER_ALIGNMENT);
            box.add(words);
        }
        return box;
    }

    /**
     * Будує вікно підсумку, не показуючи його.
     *
     * @param owner      вікно-власник
     * @param o          підсумок тренування
     * @param nativeLang рідна мова користувача
     * @param targetLang мова, що вивчається
     * @return готовий діалог
     */
    static JDialog buildDialog(Window owner, SessionOutcome o, Language nativeLang, Language targetLang) {
        JDialog dialog = new JDialog(owner, I18n.t("result.title"), JDialog.DEFAULT_MODALITY_TYPE);
        JButton ok = Theme.primaryButton(I18n.t("result.close"));
        ok.addActionListener(e -> dialog.dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        south.setOpaque(false);
        south.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        south.add(ok);
        JScrollPane scroll = Theme.scroll(buildContent(o, nativeLang, targetLang));
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.CONTENT);
        content.setBorder(BorderFactory.createEmptyBorder(26, 28, 20, 28));
        content.add(scroll, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.pack();
        dialog.setSize(440, Math.min(MAX_HEIGHT, dialog.getHeight() + 4));
        dialog.setLocationRelativeTo(owner);
        return dialog;
    }

    /**
     * Показує підсумок тренування, потім повідомлення про відкритий рівень і кожен новий трофей.
     *
     * @param owner      вікно-власник
     * @param o          підсумок тренування
     * @param nativeLang рідна мова користувача
     * @param targetLang мова, що вивчається
     */
    public static void show(Window owner, SessionOutcome o, Language nativeLang, Language targetLang) {
        buildDialog(owner, o, nativeLang, targetLang).setVisible(true);

        o.unlockedLevel().ifPresent(level -> JOptionPane.showMessageDialog(owner,
                I18n.t("result.level.msg", I18n.t(level.i18nKey())),
                I18n.t("result.level.title"), JOptionPane.INFORMATION_MESSAGE, AppIcons.star(48)));
        for (Trophy t : o.newTrophies()) {
            JOptionPane.showMessageDialog(owner, I18n.t("result.trophy.msg", I18n.t(t.nameKey())),
                    I18n.t("result.trophy.title"), JOptionPane.INFORMATION_MESSAGE, AppIcons.star(48));
        }
    }

    /** Кільце прогресу з рахунком усередині. */
    private static final class ScoreRing extends JComponent {
        private static final int SIZE = 140;
        private final double part;
        private final String text;
        private final Color color;

        ScoreRing(int correct, int total, String text, boolean perfect) {
            this.part = total == 0 ? 0 : correct / (double) total;
            this.text = text;
            this.color = perfect ? Theme.GOOD_EDGE : Theme.ACCENT;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(SIZE, SIZE);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                float stroke = 11f;
                double d = SIZE - stroke - 2;
                double x = (getWidth() - d) / 2;
                double y = (getHeight() - d) / 2;
                g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Theme.TRACK);
                g2.draw(new Arc2D.Double(x, y, d, d, 0, 360, Arc2D.OPEN));
                if (part > 0) {
                    g2.setColor(color);
                    g2.draw(new Arc2D.Double(x, y, d, d, 90, -360 * part, Arc2D.OPEN));
                }
                g2.setFont(Theme.font(25f, Font.BOLD));
                g2.setColor(Theme.TEXT);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (float) ((getWidth() - fm.stringWidth(text)) / 2.0),
                        (float) ((getHeight() - fm.getHeight()) / 2.0 + fm.getAscent()));
            } finally {
                g2.dispose();
            }
        }
    }
}
