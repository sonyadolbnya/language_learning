package com.wordlearning.service;

import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.ProgressDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;
import com.wordlearning.model.WordProgress;

import java.util.Map;
import java.util.Optional;

/** Сервіс відкриття рівнів: наступний рівень відкривається, коли засвоєно 80% слів поточного. */
public class LevelService {
    /** Скільки слів має бути засвоєно для відкриття наступного рівня (8 з 10). */
    public static final int UNLOCK_THRESHOLD = 8;

    private final WordDao wordDao;
    private final ProgressDao progressDao;
    private final DirectionDao directionDao;

    /**
     * Створює сервіс.
     *
     * @param wordDao      DAO слів
     * @param progressDao  DAO прогресу
     * @param directionDao DAO напрямків
     */
    public LevelService(WordDao wordDao, ProgressDao progressDao, DirectionDao directionDao) {
        this.wordDao = wordDao;
        this.progressDao = progressDao;
        this.directionDao = directionDao;
    }

    /**
     * Повертає найвищий відкритий рівень напрямку.
     *
     * @param language  мова, що вивчається
     * @param direction напрямок
     * @return відкритий рівень
     */
    public Level getUnlockedLevel(Language language, Direction direction) {
        return directionDao.findState(language, direction).unlockedLevel();
    }

    /**
     * Перевіряє умову відкриття наступного рівня й за потреби зберігає його.
     *
     * @param language  мова, що вивчається
     * @param direction напрямок
     * @return щойно відкритий рівень або порожній результат
     */
    public Optional<Level> checkUnlock(Language language, Direction direction) {
        Level current = getUnlockedLevel(language, direction);
        Optional<Level> next = current.next();
        if (next.isEmpty()) {
            return Optional.empty();
        }
        Map<Long, WordProgress> progress = progressDao.findByLanguage(language);
        long learned = wordDao.findByDirection(direction).stream()
                .filter(w -> w.getLevel() == current)
                .map(Word::getId)
                .map(progress::get)
                .filter(p -> p != null && p.getBox() == WordProgress.MAX_BOX)
                .count();
        if (learned < UNLOCK_THRESHOLD) {
            return Optional.empty();
        }
        directionDao.saveState(new DirectionState(language, direction, next.get()));
        return next;
    }
}
