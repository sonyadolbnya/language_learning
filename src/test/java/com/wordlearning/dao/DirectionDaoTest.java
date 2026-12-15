package com.wordlearning.dao;

import com.wordlearning.TestSupport;
import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionDaoTest {
    @Test
    void stateDefaultsToBeginnerAndUpserts() {
        try (var db = TestSupport.freshDb()) {
            var dao = new DirectionDao(db);
            assertEquals(Level.BEGINNER, dao.findState(Language.FR, Direction.FUN).unlockedLevel());
            assertEquals(0, dao.findAllStates().size());
            dao.saveState(new DirectionState(Language.FR, Direction.FUN, Level.INTERMEDIATE));
            assertEquals(Level.INTERMEDIATE, dao.findState(Language.FR, Direction.FUN).unlockedLevel());
            dao.saveState(new DirectionState(Language.FR, Direction.FUN, Level.ADVANCED));
            assertEquals(1, dao.findAllStates().size());
            assertEquals(Level.ADVANCED, dao.findState(Language.FR, Direction.FUN).unlockedLevel());
        }
    }

    @Test
    void featuredReplacedWhole() {
        try (var db = TestSupport.freshDb()) {
            var dao = new DirectionDao(db);
            dao.setFeatured(Set.of(Direction.FUN, Direction.WORK));
            dao.setFeatured(Set.of(Direction.TRAVEL));
            assertEquals(Set.of(Direction.TRAVEL), dao.findFeatured());
        }
    }
}
