package com.wordlearning.ui;

import com.wordlearning.model.exercise.ExerciseType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/** Модальний діалог вибору режиму тренування. */
public final class ModeChooserDialog {
    private static final Set<ExerciseType> AVAILABLE =
            EnumSet.of(ExerciseType.FLASHCARD, ExerciseType.MULTIPLE_CHOICE, ExerciseType.TYPING);

    private ModeChooserDialog() {
    }

    /**
     * Показує діалог і повертає обраний режим.
     *
     * @param parent компонент-власник діалогу
     * @return обраний режим або порожнє значення, якщо діалог закрито без вибору
     */
    public static Optional<ExerciseType> choose(Component parent) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, I18n.t("mode.title"), JDialog.DEFAULT_MODALITY_TYPE);
        ExerciseType[] picked = new ExerciseType[1];

        JLabel title = new JLabel(I18n.t("mode.title"));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JPanel list = new JPanel(new GridLayout(0, 1, 0, 8));
        for (ExerciseType type : ExerciseType.values()) {
            JButton b = new JButton(I18n.t(type.i18nKey()));
            b.setEnabled(AVAILABLE.contains(type));
            b.addActionListener(e -> {
                picked[0] = type;
                dialog.dispose();
            });
            list.add(b);
        }

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        content.add(title, BorderLayout.NORTH);
        content.add(list, BorderLayout.CENTER);
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setMinimumSize(new java.awt.Dimension(300, 0));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return Optional.ofNullable(picked[0]);
    }
}
