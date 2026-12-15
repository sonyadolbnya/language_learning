package com.wordlearning.service;

import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.ProgressDao;
import com.wordlearning.dao.SessionDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.SessionResult;
import com.wordlearning.model.TrainingSession;
import com.wordlearning.model.Word;
import com.wordlearning.model.WordProgress;
import com.wordlearning.model.trophy.TrophyContext;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Сервіс статистики: прогрес напрямків, серія днів, огляд мови та контекст для трофеїв. */
public class StatsService {
    private static final int DAYS_IN_CHART = 7;

    private final WordDao wordDao;
    private final ProgressDao progressDao;
    private final SessionDao sessionDao;
    private final DirectionDao directionDao;
    private final LevelService levelService;
    private final Clock clock;

    /**
     * Створює сервіс статистики.
     *
     * @param wordDao      доступ до слів
     * @param progressDao  доступ до прогресу слів
     * @param sessionDao   доступ до сесій і відповідей
     * @param directionDao доступ до станів напрямків
     * @param levelService сервіс рівнів
     * @param clock        годинник для визначення поточної дати
     */
    public StatsService(WordDao wordDao, ProgressDao progressDao, SessionDao sessionDao,
                        DirectionDao directionDao, LevelService levelService, Clock clock) {
        this.wordDao = wordDao;
        this.progressDao = progressDao;
        this.sessionDao = sessionDao;
        this.directionDao = directionDao;
        this.levelService = levelService;
        this.clock = clock;
    }

    /**
     * Обчислює прогрес напрямку для мови.
     *
     * @param language  мова, що вивчається
     * @param direction напрямок
     * @return прогрес напрямку
     */
    public DirectionProgress directionProgress(Language language, Direction direction) {
        return directionProgress(language, direction, progressDao.findByLanguage(language));
    }

    /**
     * Обчислює прогрес усіх напрямків для мови.
     *
     * @param language мова, що вивчається
     * @return прогрес за кожним напрямком у порядку оголошення
     */
    public List<DirectionProgress> allDirections(Language language) {
        Map<Long, WordProgress> progress = progressDao.findByLanguage(language);
        List<DirectionProgress> result = new ArrayList<>();
        for (Direction d : Direction.values()) {
            result.add(directionProgress(language, d, progress));
        }
        return result;
    }

    private DirectionProgress directionProgress(Language language, Direction direction,
                                                Map<Long, WordProgress> progress) {
        List<Word> words = wordDao.findByDirection(direction);
        int total = words.size();
        int learned = (int) words.stream()
                .map(w -> progress.get(w.getId()))
                .filter(p -> p != null && p.getBox() == WordProgress.MAX_BOX)
                .count();
        int percent = total == 0 ? 0 : learned * 100 / total;
        return new DirectionProgress(direction, levelService.getUnlockedLevel(language, direction),
                learned, total, percent);
    }

    /**
     * Рахує серію днів поспіль із завершеними сесіями.
     * Серія жива, якщо остання сесія була сьогодні або вчора.
     *
     * @return довжина серії у днях (0, якщо серію перервано)
     */
    public int streakDays() {
        Set<LocalDate> days = sessionDao.findFinished().stream()
                .map(TrainingSession::getFinishedAt)
                .filter(t -> t != null)
                .map(t -> t.toLocalDate())
                .collect(Collectors.toSet());
        if (days.isEmpty()) {
            return 0;
        }
        LocalDate latest = days.stream().max(Comparator.naturalOrder()).orElseThrow();
        if (latest.isBefore(LocalDate.now(clock).minusDays(1))) {
            return 0;
        }
        int streak = 0;
        LocalDate day = latest;
        while (days.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }

    /**
     * Будує огляд статистики мови.
     *
     * @param language мова, що вивчається
     * @return кількість нових, у процесі та засвоєних слів і точність відповідей
     */
    public LanguageStats overview(Language language) {
        int inProgress = 0;
        int learned = 0;
        for (WordProgress p : progressDao.findByLanguage(language).values()) {
            if (p.getBox() == WordProgress.MAX_BOX) {
                learned++;
            } else if (p.getBox() >= 1) {
                inProgress++;
            }
        }
        int newWords = wordDao.count() - inProgress - learned;
        int[] totals = sessionDao.answerTotals(language);
        int accuracy = totals[1] == 0 ? 0 : totals[0] * 100 / totals[1];
        return new LanguageStats(newWords, inProgress, learned, accuracy);
    }

    /**
     * Повертає кількість відповідей за кожен із останніх 7 днів.
     *
     * @param language мова, що вивчається
     * @return рівно 7 записів за зростанням дати, сьогодні включно; порожні дні мають 0
     */
    public Map<LocalDate, Integer> answersLast7Days(Language language) {
        LocalDate today = LocalDate.now(clock);
        LocalDate from = today.minusDays(DAYS_IN_CHART - 1);
        Map<LocalDate, Integer> counts = sessionDao.answersPerDay(language, from, today);
        Map<LocalDate, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < DAYS_IN_CHART; i++) {
            LocalDate day = from.plusDays(i);
            result.put(day, counts.getOrDefault(day, 0));
        }
        return result;
    }

    /**
     * Збирає дані для перевірки умов трофеїв після сесії.
     *
     * @param last результат щойно завершеної сесії
     * @return контекст трофеїв
     */
    public TrophyContext buildTrophyContext(SessionResult last) {
        int maxLevel = directionDao.findAllStates().stream()
                .mapToInt(s -> s.unlockedLevel().number())
                .max().orElse(1);
        return new TrophyContext(
                sessionDao.findFinished().size(),
                progressDao.countLearnedAllLanguages(),
                last.isPerfect(),
                streakDays(),
                maxLevel,
                anyDirectionMastered(),
                sessionDao.countDirectionsWithAnswers(),
                sessionDao.countLanguagesWithFinishedSessions());
    }

    private boolean anyDirectionMastered() {
        for (Language language : Language.values()) {
            for (DirectionProgress p : allDirections(language)) {
                if (p.total() > 0 && p.learned() == p.total()) {
                    return true;
                }
            }
        }
        return false;
    }
}
