package com.wordlearning.service;

import com.wordlearning.TestSupport;
import com.wordlearning.dao.Database;
import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.ProgressDao;
import com.wordlearning.dao.SessionDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.UserProfile;
import com.wordlearning.model.Word;
import com.wordlearning.model.WordProgress;
import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.ExerciseFactory;
import com.wordlearning.model.exercise.ExerciseType;
import com.wordlearning.model.exercise.FlashcardExercise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearningServiceTest {
    private static final Direction DIR = Direction.TRAVEL;

    private Database db;
    private ProgressDao progressDao;
    private DirectionDao directionDao;
    private AppEvents events;
    private LearningService service;
    private List<Word> words;
    private UserProfile profile;

    @BeforeEach
    void setUp() {
        db = TestSupport.freshDb();
        TestSupport.seed(db);
        progressDao = new ProgressDao(db);
        directionDao = new DirectionDao(db);
        events = new AppEvents();
        WordDao wordDao = new WordDao(db);
        words = wordDao.findByDirection(DIR);
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC);
        service = new LearningService(wordDao, progressDao, new SessionDao(db),
                new LevelService(wordDao, progressDao, directionDao), events,
                new ExerciseFactory(new Random(42)), clock);
        profile = new UserProfile(1, "Test", 20, UiLanguage.UK, Language.UK, Language.EN,
                LocalDateTime.of(2026, 12, 1, 0, 0));
    }

    private List<Word> level(Level l) {
        return words.stream().filter(w -> w.getLevel() == l).toList();
    }

    private void learn(List<Word> ws) {
        ws.forEach(w -> progressDao.save(new WordProgress(w.getId(), Language.EN, 3, 1, 0, null)));
    }

    private void unlock(Level l) {
        directionDao.saveState(new DirectionState(Language.EN, DIR, l));
    }

    private int count(String sql, Object... params) {
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void beginnerSessionTakesAllTenLevelOneWords() {
        List<Word> selected = service.selectWords(Language.EN, DIR);
        assertEquals(10, selected.size());
        assertTrue(selected.stream().allMatch(w -> w.getLevel() == Level.BEGINNER));
        assertEquals(10, selected.stream().distinct().count());
    }

    @Test
    void intermediateMixesUnlearnedLowerLevel() {
        unlock(Level.INTERMEDIATE);
        List<Word> l1 = level(Level.BEGINNER);
        learn(l1.subList(0, 7));
        List<Word> selected = service.selectWords(Language.EN, DIR);
        assertEquals(10, selected.size());
        assertEquals(8, selected.stream().filter(w -> w.getLevel() == Level.INTERMEDIATE).count());
        List<Word> lowerPicked = selected.stream().filter(w -> w.getLevel() == Level.BEGINNER).toList();
        assertEquals(2, lowerPicked.size());
        assertTrue(l1.subList(7, 10).containsAll(lowerPicked));
    }

    @Test
    void fillsWithLearnedWhenAllLearned() {
        unlock(Level.ADVANCED);
        learn(words);
        List<Word> selected = service.selectWords(Language.EN, DIR);
        assertEquals(10, selected.size());
        assertEquals(10, selected.stream().distinct().count());
    }

    @Test
    void currentLevelFillsRemainingSlotsWhenLowerLevelLearned() {
        unlock(Level.INTERMEDIATE);
        learn(level(Level.BEGINNER));
        List<Word> l2 = level(Level.INTERMEDIATE);
        progressDao.save(new WordProgress(l2.get(0).getId(), Language.EN, 2, 1, 0, null));
        List<Word> selected = service.selectWords(Language.EN, DIR);
        // крок 3 добирає решту слів поточного рівня, тож береться весь рівень 2
        assertEquals(10, selected.size());
        assertTrue(selected.containsAll(l2));
    }

    @Test
    void answerUpdatesProgressAndLogs() {
        AtomicInteger fired = new AtomicInteger();
        events.addListener(new AppListener() {
            @Override
            public void onProgressChanged() {
                fired.incrementAndGet();
            }
        });
        ActiveSession s = service.start(profile, DIR, ExerciseType.FLASHCARD);
        Exercise e = s.getExercises().get(0);
        assertTrue(service.answer(s, e, FlashcardExercise.KNOW));
        WordProgress p = progressDao.find(e.getWord().getId(), Language.EN).orElseThrow();
        assertEquals(1, p.getBox());
        assertEquals(1, s.getCorrectCount());
        assertTrue(s.isAnswered(e));
        assertEquals(1, fired.get());
        assertEquals(1, count("SELECT count(*) FROM answers WHERE session_id = ?", s.getSessionId()));
    }

    @Test
    void wrongAnswerRecordsMistake() {
        ActiveSession s = service.start(profile, DIR, ExerciseType.TYPING);
        Exercise e = s.getExercises().get(0);
        assertEquals(false, service.answer(s, e, "zzz"));
        assertEquals(List.of(e.getWord()), s.getMistakes());
        assertEquals(0, progressDao.find(e.getWord().getId(), Language.EN).orElseThrow().getBox());
    }

    @Test
    void secondAnswerOnSameExerciseRejected() {
        ActiveSession s = service.start(profile, DIR, ExerciseType.FLASHCARD);
        Exercise e = s.getExercises().get(0);
        service.answer(s, e, FlashcardExercise.KNOW);
        assertThrows(IllegalStateException.class, () -> service.answer(s, e, FlashcardExercise.KNOW));
        assertEquals(1, progressDao.find(e.getWord().getId(), Language.EN).orElseThrow().getBox());
        assertEquals(1, s.getCorrectCount());
        assertEquals(1, count("SELECT count(*) FROM answers WHERE session_id = ?", s.getSessionId()));
    }

    @Test
    void finishReportsUnlockAndFiresEvents() {
        learn(level(Level.BEGINNER).subList(0, 8));
        List<Level> unlockedEvents = new ArrayList<>();
        events.addListener(new AppListener() {
            @Override
            public void onLevelUnlocked(Direction d, Level l) {
                unlockedEvents.add(l);
            }
        });
        ActiveSession s = service.start(profile, DIR, ExerciseType.FLASHCARD);
        for (Exercise e : s.getExercises()) {
            service.answer(s, e, FlashcardExercise.KNOW);
        }
        SessionOutcome outcome = service.finish(s);
        assertEquals(Optional.of(Level.INTERMEDIATE), outcome.unlockedLevel());
        assertEquals(List.of(Level.INTERMEDIATE), unlockedEvents);
        assertEquals(10, outcome.result().correct());
        assertEquals(10, outcome.result().total());
        assertTrue(outcome.newTrophies().isEmpty());
        assertEquals(1, count("SELECT count(*) FROM sessions WHERE finished_at IS NOT NULL"));
    }

    @Test
    void unfinishedSessionLeavesFinishedAtNull() {
        ActiveSession s = service.start(profile, DIR, ExerciseType.MULTIPLE_CHOICE);
        service.answer(s, s.getExercises().get(0), "x");
        assertEquals(1, count("SELECT count(*) FROM sessions WHERE id = ? AND finished_at IS NULL",
                s.getSessionId()));
    }

    @Test
    void finishFiresProgressChanged() {
        ActiveSession s = service.start(profile, DIR, ExerciseType.FLASHCARD);
        AtomicInteger fired = new AtomicInteger();
        events.addListener(new AppListener() {
            @Override
            public void onProgressChanged() {
                fired.incrementAndGet();
            }
        });
        service.finish(s);
        assertEquals(1, fired.get());
    }
}
