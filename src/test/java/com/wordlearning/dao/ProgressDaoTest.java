package com.wordlearning.dao;

import com.wordlearning.TestSupport;
import com.wordlearning.model.Language;
import com.wordlearning.model.Word;
import com.wordlearning.model.WordProgress;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressDaoTest {
    @Test
    void progressUpsertAndLearnedCount() {
        try (var db = TestSupport.freshDb()) {
            List<Word> words = TestSupport.seed(db);
            var dao = new ProgressDao(db);
            long w1 = words.get(0).getId();
            long w2 = words.get(1).getId();
            long w3 = words.get(2).getId();
            LocalDateTime at = LocalDateTime.of(2026, 12, 15, 9, 0);
            dao.save(new WordProgress(w1, Language.EN, 3, 5, 1, at));
            dao.save(new WordProgress(w2, Language.FR, 3, 4, 0, at));
            dao.save(new WordProgress(w3, Language.EN, 2, 2, 0, null));
            assertEquals(2, dao.countLearnedAllLanguages());
            assertEquals(2, dao.findByLanguage(Language.EN).size());

            WordProgress p = dao.find(w1, Language.EN).orElseThrow();
            assertEquals(3, p.getBox());
            assertEquals(5, p.getCorrectCount());
            assertEquals(1, p.getWrongCount());
            assertEquals(at, p.getLastReviewedAt());
            assertNull(dao.find(w3, Language.EN).orElseThrow().getLastReviewedAt());
            assertTrue(dao.find(w1, Language.FR).isEmpty());

            dao.save(new WordProgress(w1, Language.EN, 0, 5, 2, at));
            assertEquals(0, dao.find(w1, Language.EN).orElseThrow().getBox());
            assertEquals(1, dao.countLearnedAllLanguages());
            assertEquals(2, dao.findByLanguage(Language.EN).size());
        }
    }
}
