package com.wordlearning.service;

import com.wordlearning.TestSupport;
import com.wordlearning.dao.Database;
import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.ProgressDao;
import com.wordlearning.dao.SessionDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.AnswerRecord;
import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.SessionResult;
import com.wordlearning.model.TrainingSession;
import com.wordlearning.model.Word;
import com.wordlearning.model.WordProgress;
import com.wordlearning.model.exercise.ExerciseType;
import com.wordlearning.model.trophy.TrophyContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatsServiceTest {
    private static final ZoneId ZONE = ZoneId.of("UTC");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

    private WordDao wordDao;
    private ProgressDao progressDao;
    private SessionDao sessionDao;
    private DirectionDao directionDao;
    private StatsService stats;

    @BeforeEach
    void setUp() {
        Database db = TestSupport.freshDb();
        TestSupport.seed(db);
        wordDao = new WordDao(db);
        progressDao = new ProgressDao(db);
        sessionDao = new SessionDao(db);
        directionDao = new DirectionDao(db);
        Clock clock = Clock.fixed(TODAY.atTime(12, 0).atZone(ZONE).toInstant(), ZONE);
        stats = new StatsService(wordDao, progressDao, sessionDao, directionDao,
                new LevelService(wordDao, progressDao, directionDao), clock);
    }

    private void setBox(Language lang, List<Word> words, int box) {
        words.forEach(w -> progressDao.save(new WordProgress(w.getId(), lang, box, 0, 0, null)));
    }

    private long session(Language lang, Direction dir, LocalDate day, boolean finished) {
        LocalDateTime at = day.atTime(10, 0);
        long id = sessionDao.start(new TrainingSession(lang, dir, ExerciseType.FLASHCARD, at));
        if (finished) {
            sessionDao.finish(id, 5, 10, at.plusMinutes(5));
        }
        return id;
    }

    private void finishedOn(int... days) {
        for (int d : days) {
            session(Language.EN, Direction.FUN, LocalDate.of(2026, 12, d), true);
        }
    }

    @Test
    void directionProgressPercent() {
        List<Word> words = wordDao.findByDirection(Direction.FUN);
        setBox(Language.EN, words.subList(0, 12), 3);
        DirectionProgress p = stats.directionProgress(Language.EN, Direction.FUN);
        assertEquals(12, p.learned());
        assertEquals(30, p.total());
        assertEquals(40, p.percent());
    }

    @Test
    void newLanguageHasZeroProgress() {
        var p = stats.directionProgress(Language.DE, Direction.TRAVEL);
        assertEquals(0, p.percent());
        assertEquals(Level.BEGINNER, p.unlockedLevel());
        assertEquals(Direction.values().length, stats.allDirections(Language.DE).size());
    }

    @Test
    void streakCountsConsecutiveDaysEndingTodayOrYesterday() {
        finishedOn(13, 14, 15);
        assertEquals(3, stats.streakDays());
    }

    @Test
    void streakEndingYesterdayStillCounts() {
        finishedOn(12, 13, 14);
        assertEquals(3, stats.streakDays());
    }

    @Test
    void streakStopsAtGap() {
        finishedOn(11, 13, 14);
        assertEquals(2, stats.streakDays());
    }

    @Test
    void oldSessionGivesZeroStreak() {
        finishedOn(12);
        assertEquals(0, stats.streakDays());
    }

    @Test
    void unfinishedSessionDoesNotCountForStreak() {
        session(Language.EN, Direction.FUN, TODAY, false);
        assertEquals(0, stats.streakDays());
    }

    @Test
    void last7DaysHasSevenKeysWithZeros() {
        long id = session(Language.EN, Direction.FUN, TODAY, true);
        long wordId = wordDao.findAll().get(0).getId();
        sessionDao.saveAnswer(new AnswerRecord(id, wordId, ExerciseType.FLASHCARD, true, TODAY.atTime(10, 1)));
        sessionDao.saveAnswer(new AnswerRecord(id, wordId, ExerciseType.FLASHCARD, false, TODAY.atTime(10, 2)));
        Map<LocalDate, Integer> m = stats.answersLast7Days(Language.EN);
        assertEquals(7, m.size());
        List<LocalDate> keys = List.copyOf(m.keySet());
        assertEquals(TODAY.minusDays(6), keys.get(0));
        assertEquals(TODAY, keys.get(6));
        assertEquals(2, m.get(TODAY));
        assertEquals(0, m.get(TODAY.minusDays(1)));
    }

    @Test
    void overviewCounts() {
        List<Word> w = wordDao.findAll();
        setBox(Language.EN, w.subList(0, 1), 0);
        setBox(Language.EN, w.subList(1, 3), 1);
        setBox(Language.EN, w.subList(3, 4), 2);
        setBox(Language.EN, w.subList(4, 9), 3);
        long id = session(Language.EN, Direction.FUN, TODAY, true);
        sessionDao.saveAnswer(new AnswerRecord(id, w.get(0).getId(), ExerciseType.FLASHCARD, true, TODAY.atTime(10, 1)));
        sessionDao.saveAnswer(new AnswerRecord(id, w.get(0).getId(), ExerciseType.FLASHCARD, true, TODAY.atTime(10, 2)));
        sessionDao.saveAnswer(new AnswerRecord(id, w.get(0).getId(), ExerciseType.FLASHCARD, false, TODAY.atTime(10, 3)));
        LanguageStats o = stats.overview(Language.EN);
        assertEquals(3, o.inProgress());
        assertEquals(5, o.learned());
        assertEquals(180 - 8, o.newWords());
        assertEquals(66, o.accuracyPercent());
        assertEquals(0, stats.overview(Language.FR).accuracyPercent());
    }

    @Test
    void trophyContextAggregates() {
        TrophyContext empty = stats.buildTrophyContext(new SessionResult(5, 10, List.of()));
        assertEquals(1, empty.maxUnlockedLevel());
        assertFalse(empty.lastSessionPerfect());
        assertFalse(empty.anyDirectionMastered());

        finishedOn(14, 15);
        session(Language.FR, Direction.TRAVEL, TODAY, true);
        directionDao.saveState(new DirectionState(Language.EN, Direction.FUN, Level.ADVANCED));
        // DE has no DirectionState rows, but its direction is fully learned
        setBox(Language.DE, wordDao.findByDirection(Direction.TRAVEL), 3);
        long id = session(Language.EN, Direction.FUN, TODAY, true);
        sessionDao.saveAnswer(new AnswerRecord(id, wordDao.findAll().get(0).getId(),
                ExerciseType.FLASHCARD, true, TODAY.atTime(10, 1)));

        TrophyContext c = stats.buildTrophyContext(new SessionResult(10, 10, List.of()));
        assertEquals(4, c.finishedSessions());
        assertEquals(30, c.learnedWordsTotal());
        assertTrue(c.lastSessionPerfect());
        assertEquals(2, c.streakDays());
        assertEquals(3, c.maxUnlockedLevel());
        assertTrue(c.anyDirectionMastered());
        assertEquals(1, c.directionsWithAnswers());
        assertEquals(2, c.languagesWithFinishedSessions());
    }
}
