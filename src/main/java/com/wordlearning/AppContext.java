package com.wordlearning;

import com.wordlearning.dao.Database;
import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.ProfileDao;
import com.wordlearning.dao.ProgressDao;
import com.wordlearning.dao.SessionDao;
import com.wordlearning.dao.TrophyDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.exercise.ExerciseFactory;
import com.wordlearning.service.AppEvents;
import com.wordlearning.service.LearningService;
import com.wordlearning.service.LevelService;
import com.wordlearning.service.ProfileService;
import com.wordlearning.service.StatsService;
import com.wordlearning.service.TrophyService;

import java.time.Clock;
import java.util.Random;

/** Контейнер застосунку: створює та зберігає DAO і сервіси. */
public final class AppContext {
    private final Database database;
    private final Clock clock;
    private final WordDao wordDao;
    private final ProgressDao progressDao;
    private final SessionDao sessionDao;
    private final DirectionDao directionDao;
    private final ProfileDao profileDao;
    private final TrophyDao trophyDao;
    private final AppEvents events;
    private final ProfileService profileService;
    private final LevelService levelService;
    private final StatsService statsService;
    private final LearningService learningService;
    private final TrophyService trophyService;

    private AppContext(Database db, Clock clock, Random random) {
        this.database = db;
        this.clock = clock;
        this.wordDao = new WordDao(db);
        this.progressDao = new ProgressDao(db);
        this.sessionDao = new SessionDao(db);
        this.directionDao = new DirectionDao(db);
        this.profileDao = new ProfileDao(db);
        this.trophyDao = new TrophyDao(db);
        this.events = new AppEvents();
        this.profileService = new ProfileService(profileDao, directionDao, clock);
        this.levelService = new LevelService(wordDao, progressDao, directionDao);
        this.statsService = new StatsService(wordDao, progressDao, sessionDao, directionDao, levelService, clock);
        this.learningService = new LearningService(wordDao, progressDao, sessionDao, levelService, events,
                new ExerciseFactory(random), clock);
        this.trophyService = new TrophyService(trophyDao, statsService, clock);
        this.learningService.setTrophyEvaluator(trophyService::evaluate);
    }

    /**
     * Створює контейнер і з'єднує всі DAO та сервіси.
     *
     * @param db     база даних
     * @param clock  годинник
     * @param random генератор випадкових чисел для вправ
     * @return готовий контейнер
     */
    public static AppContext create(Database db, Clock clock, Random random) {
        return new AppContext(db, clock, random);
    }

    /** @return база даних */
    public Database getDatabase() {
        return database;
    }

    /** @return годинник */
    public Clock getClock() {
        return clock;
    }

    /** @return DAO слів */
    public WordDao getWordDao() {
        return wordDao;
    }

    /** @return DAO прогресу слів */
    public ProgressDao getProgressDao() {
        return progressDao;
    }

    /** @return DAO сесій */
    public SessionDao getSessionDao() {
        return sessionDao;
    }

    /** @return DAO напрямків */
    public DirectionDao getDirectionDao() {
        return directionDao;
    }

    /** @return DAO профілю */
    public ProfileDao getProfileDao() {
        return profileDao;
    }

    /** @return DAO трофеїв */
    public TrophyDao getTrophyDao() {
        return trophyDao;
    }

    /** @return шина подій */
    public AppEvents getEvents() {
        return events;
    }

    /** @return сервіс профілю */
    public ProfileService getProfileService() {
        return profileService;
    }

    /** @return сервіс рівнів */
    public LevelService getLevelService() {
        return levelService;
    }

    /** @return сервіс статистики */
    public StatsService getStatsService() {
        return statsService;
    }

    /** @return сервіс навчання */
    public LearningService getLearningService() {
        return learningService;
    }

    /** @return сервіс трофеїв */
    public TrophyService getTrophyService() {
        return trophyService;
    }
}
