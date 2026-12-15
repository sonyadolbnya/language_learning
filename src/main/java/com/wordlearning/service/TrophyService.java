package com.wordlearning.service;

import com.wordlearning.dao.TrophyDao;
import com.wordlearning.model.SessionResult;
import com.wordlearning.model.trophy.Trophy;
import com.wordlearning.model.trophy.TrophyCatalog;
import com.wordlearning.model.trophy.TrophyContext;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Сервіс трофеїв: видає нові трофеї після тренування та повертає отримані. */
public class TrophyService {
    private final TrophyDao trophyDao;
    private final StatsService statsService;
    private final Clock clock;

    /**
     * Створює сервіс трофеїв.
     *
     * @param trophyDao    доступ до отриманих трофеїв
     * @param statsService сервіс статистики (будує контекст для умов)
     * @param clock        годинник
     */
    public TrophyService(TrophyDao trophyDao, StatsService statsService, Clock clock) {
        this.trophyDao = trophyDao;
        this.statsService = statsService;
        this.clock = clock;
    }

    /**
     * Перевіряє каталог і зберігає трофеї, які щойно заслужено і ще не отримані.
     *
     * @param last результат щойно завершеного тренування
     * @return новоотримані трофеї (порожній список, якщо нових немає)
     */
    public List<Trophy> evaluate(SessionResult last) {
        Map<String, LocalDateTime> already = trophyDao.findEarned();
        TrophyContext ctx = statsService.buildTrophyContext(last);
        LocalDateTime now = LocalDateTime.now(clock);
        List<Trophy> fresh = new ArrayList<>();
        for (Trophy t : TrophyCatalog.all()) {
            if (!already.containsKey(t.getCode()) && t.isEarned(ctx)) {
                trophyDao.saveEarned(t.getCode(), now);
                fresh.add(t);
            }
        }
        return fresh;
    }

    /**
     * Повертає всі отримані трофеї.
     *
     * @return час отримання за кодом трофея
     */
    public Map<String, LocalDateTime> earned() {
        return trophyDao.findEarned();
    }
}
