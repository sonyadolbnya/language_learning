package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.UserProfile;
import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.ExerciseType;
import com.wordlearning.service.ActiveSession;
import com.wordlearning.service.SessionOutcome;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Window;

/** Модальне вікно тренування: вправи по черзі, тонка смуга прогресу, лічильник і кнопка «Далі». */
public class TrainingDialog extends JDialog {
    private final AppContext ctx;
    private final ActiveSession session;
    private final UserProfile profile;
    private final JLabel counter = Theme.label(" ", 12.5f, Font.PLAIN, Theme.TEXT_SECONDARY);
    private final ProgressLine progress = new ProgressLine(6);
    private final JPanel body = new JPanel(new GridBagLayout());
    private final JButton next = Theme.primaryButton(I18n.t("common.next"));
    private int index;
    private boolean answered;
    private ExerciseView current;

    /**
     * Створює вікно і починає тренування.
     *
     * @param owner вікно-власник
     * @param ctx   контейнер застосунку
     * @param d     напрямок
     * @param mode  режим тренування
     */
    public TrainingDialog(Window owner, AppContext ctx, Direction d, ExerciseType mode) {
        super(owner, I18n.t(mode.i18nKey()) + " — " + I18n.t(d.i18nKey()), DEFAULT_MODALITY_TYPE);
        this.ctx = ctx;
        this.profile = ctx.getProfileService().getProfile().orElseThrow();
        this.session = ctx.getLearningService().start(profile, d, mode);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        progress.setMaximum(session.getExercises().size());
        JLabel heading = Theme.label(I18n.t(d.i18nKey()) + "  ·  " + I18n.t(mode.i18nKey()),
                12.5f, Font.BOLD, Theme.TEXT_SECONDARY);
        JPanel labels = new JPanel(new BorderLayout());
        labels.setOpaque(false);
        labels.add(heading, BorderLayout.WEST);
        labels.add(counter, BorderLayout.EAST);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(labels, BorderLayout.NORTH);
        top.add(progress, BorderLayout.SOUTH);

        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 0, 12, 0));

        next.setVisible(false);
        next.addActionListener(e -> advance());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)) {
            @Override
            public Dimension getPreferredSize() {
                // місце під «Далі» є завжди, тож вправа не зсувається, коли кнопка з'являється
                return new Dimension(super.getPreferredSize().width, next.getPreferredSize().height);
            }
        };
        south.setOpaque(false);
        south.add(next);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CONTENT);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        root.add(top, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(620, 580);
        setMinimumSize(new Dimension(540, 540));
        setLocationRelativeTo(owner);
        showExercise(0);
    }

    private void showExercise(int i) {
        index = i;
        answered = false;
        Exercise ex = session.getExercises().get(i);
        int total = session.getExercises().size();
        counter.setText(I18n.t("train.counter", i + 1, total));
        progress.setValue(i);
        next.setVisible(false);
        next.setEnabled(false);
        getRootPane().setDefaultButton(null);
        next.setText(i == total - 1 ? I18n.t("train.finish") : I18n.t("common.next"));

        ExerciseView view = ExerciseViewFactory.create(ex);
        current = view;
        view.onAnswer(answer -> {
            if (answered) {
                return;
            }
            answered = true;
            boolean correct = ctx.getLearningService().answer(session, ex, answer);
            progress.setValue(index + 1);
            if (view.advancesAutomatically()) {
                advance();
                return;
            }
            current.showFeedback(correct, ex.getCorrectAnswer());
            next.setVisible(true);
            next.setEnabled(true);
            getRootPane().setDefaultButton(next);
            next.requestFocusInWindow();
        });
        body.removeAll();
        // вправа стоїть посередині вікна по висоті й займає всю ширину
        GridBagConstraints c = new GridBagConstraints();
        c.weightx = 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        body.add(current.component(), c);
        body.revalidate();
        body.repaint();
        if (current instanceof TypingView typing) {
            SwingUtilities.invokeLater(typing::focusInput);
        }
    }

    /** Переходить до наступної вправи або завершує тренування; нічого не робить, доки на вправу не відповіли. */
    void advance() {
        if (!answered) {
            return;
        }
        if (index + 1 < session.getExercises().size()) {
            showExercise(index + 1);
            return;
        }
        progress.setValue(session.getExercises().size());
        SessionOutcome outcome = ctx.getLearningService().finish(session);
        Window owner = getOwner();
        dispose();
        SessionResultDialog.show(owner, outcome, profile.getNativeLanguage(), profile.getTargetLanguage());
    }

    /**
     * Повертає номер поточної вправи (з нуля).
     *
     * @return індекс поточної вправи
     */
    int currentIndex() {
        return index;
    }

    /**
     * Повертає подання поточної вправи.
     *
     * @return поточне подання
     */
    ExerciseView currentView() {
        return current;
    }

    /**
     * Повертає поточну вправу (для тестів і знімків екрана).
     *
     * @return поточна вправа
     */
    Exercise currentExercise() {
        return session.getExercises().get(index);
    }
}
