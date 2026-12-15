package com.wordlearning.ui;

import com.wordlearning.model.Word;
import com.wordlearning.model.trophy.Trophy;
import com.wordlearning.service.SessionOutcome;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

/** Діалог підсумку тренування, а далі — повідомлення про новий рівень і трофеї. */
public final class SessionResultDialog {
    private SessionResultDialog() {
    }

    /**
     * Будує вміст підсумку: рахунок і список помилок.
     *
     * @param o підсумок тренування
     * @param nativeLang мова, якою показувати правильну відповідь
     * @param targetLang мова слова
     * @return панель з підсумком
     */
    static JPanel buildContent(SessionOutcome o, com.wordlearning.model.Language nativeLang,
                               com.wordlearning.model.Language targetLang) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        JLabel score = new JLabel(I18n.t("result.score", o.result().correct(), o.result().total()));
        score.setFont(score.getFont().deriveFont(Font.BOLD, 26f));
        score.setForeground(o.result().isPerfect() ? ViewStyle.GOOD : Color.BLACK);
        score.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        box.add(score);
        if (o.result().isPerfect()) {
            JLabel perfect = new JLabel(I18n.t("result.perfect"));
            perfect.setForeground(ViewStyle.GOOD);
            perfect.setAlignmentX(JPanel.LEFT_ALIGNMENT);
            box.add(perfect);
        } else if (o.result().mistakes().isEmpty()) {
            JLabel none = new JLabel(I18n.t("result.perfect"));
            none.setForeground(ViewStyle.GOOD);
            none.setAlignmentX(JPanel.LEFT_ALIGNMENT);
            box.add(none);
        } else {
            JLabel head = new JLabel(I18n.t("result.mistakes"));
            head.setFont(head.getFont().deriveFont(Font.BOLD));
            head.setBorder(BorderFactory.createEmptyBorder(10, 0, 4, 0));
            head.setAlignmentX(JPanel.LEFT_ALIGNMENT);
            box.add(head);
            for (Word w : o.result().mistakes()) {
                JLabel l = new JLabel(w.text(targetLang) + " — " + w.text(nativeLang));
                l.setForeground(ViewStyle.BAD);
                l.setAlignmentX(JPanel.LEFT_ALIGNMENT);
                box.add(l);
            }
        }
        return box;
    }

    /**
     * Показує підсумок тренування, потім повідомлення про відкритий рівень і кожен новий трофей.
     *
     * @param owner вікно-власник
     * @param o     підсумок тренування
     * @param nativeLang рідна мова користувача
     * @param targetLang мова, що вивчається
     */
    public static void show(Window owner, SessionOutcome o, com.wordlearning.model.Language nativeLang,
                            com.wordlearning.model.Language targetLang) {
        JDialog dialog = new JDialog(owner, I18n.t("result.title"), JDialog.DEFAULT_MODALITY_TYPE);
        JButton ok = new JButton(I18n.t("result.close"));
        ok.addActionListener(e -> dialog.dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(ok);
        JScrollPane scroll = new JScrollPane(buildContent(o, nativeLang, targetLang));
        scroll.setBorder(BorderFactory.createEmptyBorder());
        JPanel content = new JPanel(new BorderLayout());
        content.add(scroll, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.setSize(380, Math.min(520, 190 + 22 * o.result().mistakes().size()));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);

        o.unlockedLevel().ifPresent(level -> JOptionPane.showMessageDialog(owner,
                I18n.t("result.level.msg", I18n.t(level.i18nKey())),
                I18n.t("result.level.title"), JOptionPane.INFORMATION_MESSAGE, AppIcons.star(48)));
        for (Trophy t : o.newTrophies()) {
            JOptionPane.showMessageDialog(owner, I18n.t("result.trophy.msg", I18n.t(t.nameKey())),
                    I18n.t("result.trophy.title"), JOptionPane.INFORMATION_MESSAGE, AppIcons.star(48));
        }
    }
}
