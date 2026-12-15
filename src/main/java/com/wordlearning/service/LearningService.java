package com.wordlearning.service;

import com.wordlearning.dao.ProgressDao;
import com.wordlearning.dao.SessionDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.AnswerRecord;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.SessionResult;
import com.wordlearning.model.TrainingSession;
import com.wordlearning.model.UserProfile;
import com.wordlearning.model.Word;
import com.wordlearning.model.WordProgress;
import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.ExerciseFactory;
import com.wordlearning.model.exercise.ExerciseType;
import com.wordlearning.model.trophy.Trophy;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/** Сервіс навчання: підбір слів, проведення тренування та його завершення. */
public class LearningService {
    /** Максимум незасвоєних слів поточного рівня, які беруться на першому кроці підбору. */
    private static final int FIRST_STEP_LIMIT = 8;

    /** Доступ до слів. */
    private final WordDao wordDao;
    /** Доступ до прогресу. */
    private final ProgressDao progressDao;
    /** Доступ до сесій і відповідей. */
    private final SessionDao sessionDao;
    /** Сервіс рівнів. */
    private final LevelService levelService;
    /** Шина подій застосунку. */
    private final AppEvents events;
    /** Фабрика вправ. */
    private final ExerciseFactory factory;
    /** Годинник для часу сесій і відповідей. */
    private final Clock clock;
    /** Обчислення трофеїв після тренування; за замовчуванням трофеї не видаються. */
    private Function<SessionResult, List<Trophy>> trophyEvaluator = r -> List.of();

    /**
     * Створює сервіс навчання.
     *
     * @param wordDao      доступ до слів
     * @param progressDao  доступ до прогресу
     * @param sessionDao   доступ до сесій і відповідей
     * @param levelService сервіс рівнів
     * @param events       шина подій застосунку
     * @param factory      фабрика вправ
     * @param clock        годинник
     */
    public LearningService(WordDao wordDao, ProgressDao progressDao, SessionDao sessionDao,
                           LevelService levelService, AppEvents events, ExerciseFactory factory, Clock clock) {
        this.wordDao = wordDao;
        this.progressDao = progressDao;
        this.sessionDao = sessionDao;
        this.levelService = levelService;
        this.events = events;
        this.factory = factory;
        this.clock = clock;
    }

    /**
     * Підключає обчислення трофеїв після завершеного тренування.
     *
     * @param evaluator функція, що повертає нові трофеї за результатом
     */
    public void setTrophyEvaluator(Function<SessionResult, List<Trophy>> evaluator) {
        this.trophyEvaluator = evaluator;
    }

    /**
     * Підбирає рівно 10 слів для тренування і перемішує їх.
     *
     * @param target мова вивчення
     * @param d      напрям
     * @return 10 слів у випадковому порядку
     */
    public List<Word> selectWords(Language target, Direction d) {
        Level unlocked = levelService.getUnlockedLevel(target, d);
        Map<Long, WordProgress> progress = progressDao.findByLanguage(target);
        Comparator<Word> order = Comparator
                .comparingInt((Word w) -> boxOf(progress, w))
                .thenComparing(w -> reviewedOf(progress, w), Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparingLong(Word::getId);

        List<Word> open = wordDao.findByDirection(d).stream()
                .filter(w -> w.getLevel().compareTo(unlocked) <= 0)
                .sorted(order)
                .toList();
        List<Word> current = new ArrayList<>();
        List<Word> lower = new ArrayList<>();
        List<Word> learned = new ArrayList<>();
        for (Word w : open) {
            if (boxOf(progress, w) >= WordProgress.MAX_BOX) {
                learned.add(w);
            } else if (w.getLevel() == unlocked) {
                current.add(w);
            } else {
                lower.add(w);
            }
        }

        List<Word> picked = new ArrayList<>();
        int size = TrainingSession.SIZE;
        // крок 1: незасвоєні поточного рівня, не більше 8
        addUpTo(picked, current, Math.min(FIRST_STEP_LIMIT, size));
        // крок 2: незасвоєні нижніх рівнів
        addUpTo(picked, lower, size);
        // крок 3: решта незасвоєних поточного рівня
        addUpTo(picked, current, size);
        // крок 4: повторення засвоєних
        addUpTo(picked, learned, size);

        Collections.shuffle(picked, factory.random());
        return picked;
    }

    /**
     * Починає тренування: створює сесію в БД і вправи.
     *
     * @param profile профіль користувача
     * @param d       напрям
     * @param mode    режим тренування
     * @return активне тренування
     */
    public ActiveSession start(UserProfile profile, Direction d, ExerciseType mode) {
        Language nativeLang = profile.getNativeLanguage();
        Language target = profile.getTargetLanguage();
        TrainingSession session = new TrainingSession(target, d, mode, LocalDateTime.now(clock));
        sessionDao.start(session);
        List<Word> directionWords = wordDao.findByDirection(d);
        List<Exercise> exercises = new ArrayList<>();
        for (Word w : selectWords(target, d)) {
            exercises.add(factory.create(mode, w, directionWords, nativeLang, target));
        }
        return new ActiveSession(session.getId(), target, d, mode, exercises);
    }

    /**
     * Приймає відповідь на вправу й одразу зберігає її в БД.
     *
     * @param s      активне тренування
     * @param e      вправа
     * @param answer відповідь користувача
     * @return true, якщо відповідь правильна
     * @throws IllegalStateException    якщо на вправу вже відповідали
     * @throws IllegalArgumentException якщо вправа не з цього тренування
     */
    public boolean answer(ActiveSession s, Exercise e, String answer) {
        if (!s.owns(e)) {
            throw new IllegalArgumentException("Exercise does not belong to this session");
        }
        if (s.isAnswered(e)) {
            throw new IllegalStateException("Exercise already answered");
        }
        boolean correct = e.check(answer);
        LocalDateTime now = LocalDateTime.now(clock);
        Word word = e.getWord();
        WordProgress progress = progressDao.find(word.getId(), s.getLanguage())
                .orElseGet(() -> WordProgress.fresh(word.getId(), s.getLanguage()));
        progress.applyAnswer(correct, now);
        progressDao.save(progress);
        sessionDao.saveAnswer(new AnswerRecord(s.getSessionId(), word.getId(), e.getType(), correct, now));
        s.recordAnswer(e, correct);
        events.fireProgressChanged();
        return correct;
    }

    /**
     * Завершує тренування: закриває сесію, перевіряє рівень і трофеї.
     *
     * @param s активне тренування
     * @return підсумок тренування
     */
    public SessionOutcome finish(ActiveSession s) {
        int total = s.getExercises().size();
        int correct = s.getCorrectCount();
        sessionDao.finish(s.getSessionId(), correct, total, LocalDateTime.now(clock));
        SessionResult result = new SessionResult(correct, total, s.getMistakes());
        Optional<Level> unlocked = levelService.checkUnlock(s.getLanguage(), s.getDirection());
        unlocked.ifPresent(l -> events.fireLevelUnlocked(s.getDirection(), l));
        List<Trophy> trophies = trophyEvaluator.apply(result);
        trophies.forEach(events::fireTrophyEarned);
        events.fireProgressChanged();
        return new SessionOutcome(result, unlocked, trophies);
    }

    private static void addUpTo(List<Word> picked, List<Word> source, int limit) {
        for (Word w : source) {
            if (picked.size() >= limit) {
                return;
            }
            if (!picked.contains(w)) {
                picked.add(w);
            }
        }
    }

    private static int boxOf(Map<Long, WordProgress> progress, Word w) {
        WordProgress p = progress.get(w.getId());
        return p == null ? 0 : p.getBox();
    }

    private static LocalDateTime reviewedOf(Map<Long, WordProgress> progress, Word w) {
        WordProgress p = progress.get(w.getId());
        return p == null ? null : p.getLastReviewedAt();
    }
}
