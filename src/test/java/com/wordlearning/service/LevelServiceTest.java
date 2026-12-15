package com.wordlearning.service;

import com.wordlearning.TestSupport;
import com.wordlearning.dao.Database;
import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.ProgressDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;
import com.wordlearning.model.WordProgress;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelServiceTest {
    private static final Language LANG = Language.EN;
    private static final Direction DIR = Direction.FUN;

    private ProgressDao progressDao;
    private DirectionDao directionDao;
    private LevelService service;
    private List<Word> words;

    @BeforeEach
    void setUp() {
        Database db = TestSupport.freshDb();
        TestSupport.seed(db);
        progressDao = new ProgressDao(db);
        directionDao = new DirectionDao(db);
        WordDao wordDao = new WordDao(db);
        words = wordDao.findByDirection(DIR);
        service = new LevelService(wordDao, progressDao, directionDao);
    }

    private void setBox(Level level, int count, int box) {
        words.stream().filter(w -> w.getLevel() == level).limit(count)
                .forEach(w -> progressDao.save(new WordProgress(w.getId(), LANG, box, 0, 0, null)));
    }

    @Test
    void sevenOfTenDoesNotUnlock() {
        setBox(Level.BEGINNER, 7, 3);
        assertTrue(service.checkUnlock(LANG, DIR).isEmpty());
        assertEquals(Level.BEGINNER, service.getUnlockedLevel(LANG, DIR));
    }

    @Test
    void eightOfTenUnlocksAndPersists() {
        setBox(Level.BEGINNER, 8, 3);
        assertEquals(Optional.of(Level.INTERMEDIATE), service.checkUnlock(LANG, DIR));
        assertEquals(Level.INTERMEDIATE, service.getUnlockedLevel(LANG, DIR));
    }

    @Test
    void unlockedLevelStaysAfterForgetting() {
        setBox(Level.BEGINNER, 8, 3);
        service.checkUnlock(LANG, DIR);
        setBox(Level.BEGINNER, 10, 0);
        assertEquals(Level.INTERMEDIATE, service.getUnlockedLevel(LANG, DIR));
        assertTrue(service.checkUnlock(LANG, DIR).isEmpty());
    }

    @Test
    void neverAboveAdvanced() {
        directionDao.saveState(new DirectionState(LANG, DIR, Level.ADVANCED));
        setBox(Level.ADVANCED, 10, 3);
        assertTrue(service.checkUnlock(LANG, DIR).isEmpty());
        assertEquals(Level.ADVANCED, service.getUnlockedLevel(LANG, DIR));
    }
}
