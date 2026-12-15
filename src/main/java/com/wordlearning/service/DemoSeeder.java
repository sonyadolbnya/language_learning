package com.wordlearning.service;

import com.wordlearning.AppContext;
import com.wordlearning.dao.ProgressDao;
import com.wordlearning.dao.SessionDao;
import com.wordlearning.model.AnswerRecord;
import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.SessionResult;
import com.wordlearning.model.TrainingSession;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.Word;
import com.wordlearning.model.WordProgress;
import com.wordlearning.model.exercise.ExerciseType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Наповнює порожню базу демонстраційним профілем і історією навчання для режиму {@code --demo}.
 * Увесь час береться з {@link java.time.Clock} контексту, усе виконується однією транзакцією.
 */
public class DemoSeeder {
    private static final Language TARGET = Language.EN;
    private static final int WORDS_PER_LEVEL = 10;

    private final AppContext ctx;

    /**
     * Створює наповнювач.
     *
     * @param ctx контекст застосунку з базою, DAO та сервісами
     */
    public DemoSeeder(AppContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Створює демонстраційні дані, якщо профілю ще немає.
     * Якщо щось пішло не так, база лишається без напівстворених даних.
     *
     * @return {@code true}, якщо дані створено; {@code false}, якщо профіль уже існує
     */
    public boolean seedIfNoProfile() {
        if (ctx.getProfileService().getProfile().isPresent()) {
            return false;
        }
        AtomicBoolean seeded = new AtomicBoolean();
        ctx.getDatabase().inTransaction(() -> {
            seed();
            seeded.set(true);
        });
        return seeded.get();
    }

    private void seed() {
        LocalDateTime now = LocalDateTime.now(ctx.getClock());
        ctx.getProfileService().createProfile("Demo", 20, UiLanguage.UK, Language.UK, TARGET,
                EnumSet.of(Direction.TRAVEL, Direction.FUN));

        List<Word> travel1 = words(Direction.TRAVEL, Level.BEGINNER);
        List<Word> travel2 = words(Direction.TRAVEL, Level.INTERMEDIATE);
        List<Word> fun1 = words(Direction.FUN, Level.BEGINNER);

        ProgressDao progress = ctx.getProgressDao();
        // TRAVEL, рівень 1: 9 слів засвоєно, одне майже
        for (int i = 0; i < travel1.size(); i++) {
            progress.save(progressOf(travel1.get(i), i < 9 ? 3 : 2, now.minusDays(i % 3)));
        }
        ctx.getDirectionDao().saveState(new DirectionState(TARGET, Direction.TRAVEL, Level.INTERMEDIATE));
        // TRAVEL, рівень 2: 7 слів засвоєно, 3 майже, тож одне ідеальне тренування відкриє рівень 3
        int[] boxes2 = {3, 3, 3, 3, 3, 3, 3, 2, 2, 2};
        for (int i = 0; i < boxes2.length; i++) {
            progress.save(progressOf(travel2.get(i), boxes2[i], now.minusDays(i)));
        }
        // FUN, рівень 1: 4 слова в різних коробках
        int[] boxesFun = {1, 2, 3, 1};
        for (int i = 0; i < boxesFun.length; i++) {
            progress.save(progressOf(fun1.get(i), boxesFun[i], now.minusDays(i % 2)));
        }

        LocalDate today = now.toLocalDate();
        // перервані тренування за 4 і 3 дні тому (серії не рвуть і не подовжують), далі завершені
        session(today.minusDays(4).atTime(18, 0), false, ExerciseType.FLASHCARD, Direction.TRAVEL, travel1, 5, 3);
        session(today.minusDays(3).atTime(18, 0), false, ExerciseType.MULTIPLE_CHOICE, Direction.FUN, fun1, 8, 6);
        session(today.minusDays(2).atTime(18, 0), true, ExerciseType.FLASHCARD, Direction.TRAVEL, travel1, 10, 7);
        session(today.minusDays(1).atTime(18, 0), true, ExerciseType.MULTIPLE_CHOICE, Direction.TRAVEL,
                travel1, 10, 8);
        LocalDateTime lastStart = now.minusMinutes(20);
        session(lastStart, true, ExerciseType.TYPING, Direction.TRAVEL, travel2, 10, 9);

        ctx.getTrophyService().evaluate(new SessionResult(9, TrainingSession.SIZE, List.of()));
    }

    private List<Word> words(Direction direction, Level level) {
        List<Word> result = ctx.getWordDao().findByDirection(direction).stream()
                .filter(w -> w.getLevel() == level)
                .limit(WORDS_PER_LEVEL)
                .toList();
        if (result.size() < WORDS_PER_LEVEL) {
            throw new IllegalStateException("Not enough words for demo: " + direction + " " + level);
        }
        return result;
    }

    private static WordProgress progressOf(Word word, int box, LocalDateTime reviewedAt) {
        return new WordProgress(word.getId(), TARGET, box, box + 1, 1, reviewedAt);
    }

    /** Записує сесію з {@code total} відповідями, з яких {@code correct} правильні. */
    private void session(LocalDateTime start, boolean finished, ExerciseType mode, Direction direction,
                         List<Word> pool, int total, int correct) {
        SessionDao sessions = ctx.getSessionDao();
        TrainingSession s = new TrainingSession(TARGET, direction, mode, start);
        sessions.start(s);
        LocalDateTime at = start;
        for (int i = 0; i < total; i++) {
            at = start.plusMinutes(i / 2 + 1);
            sessions.saveAnswer(new AnswerRecord(s.getId(), pool.get(i % pool.size()).getId(), mode,
                    i < correct, at));
        }
        if (finished) {
            sessions.finish(s.getId(), correct, total, at.plusMinutes(1));
        }
    }
}
