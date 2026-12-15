package com.wordlearning.dao;

import com.wordlearning.TestSupport;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrophyDaoTest {
    @Test
    void trophyEarnedOnce() {
        try (var db = TestSupport.freshDb()) {
            var dao = new TrophyDao(db);
            assertTrue(dao.findEarned().isEmpty());
            LocalDateTime first = LocalDateTime.of(2026, 12, 14, 12, 0);
            dao.saveEarned("FIRST_SESSION", first);
            dao.saveEarned("FIRST_SESSION", first.plusDays(1));
            assertEquals(1, dao.findEarned().size());
            assertEquals(first, dao.findEarned().get("FIRST_SESSION"));
        }
    }
}
