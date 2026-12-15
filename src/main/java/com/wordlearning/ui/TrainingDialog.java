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
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;

/** Модальне вікно тренування: вправи по черзі, лічильник і прогрес. */
public class TrainingDialog extends JDialog {
    private final AppContext ctx;
    private final ActiveSession session;
    private final UserProfile profile;
    private final JLabel counter = new JLabel();
    private final JProgressBar progress = new JProgressBar();
    private final JPanel body = new JPanel(new BorderLayout());
    private final JButton next = new JButton(I18n.t("common.next"));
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
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setBorder(BorderFactory.createEmptyBorder(12, 16, 0, 16));
        top.add(counter, BorderLayout.NORTH);
        top.add(progress, BorderLayout.SOUTH);

        next.setVisible(false);
        next.addActionListener(e -> advance());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(next);

        add(top, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setSize(560, 440);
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
        body.add(current.component(), BorderLayout.CENTER);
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
}
