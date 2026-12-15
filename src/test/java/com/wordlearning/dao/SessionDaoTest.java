package com.wordlearning.dao;

import com.wordlearning.TestSupport;
import com.wordlearning.model.AnswerRecord;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.TrainingSession;
import com.wordlearning.model.Word;
import com.wordlearning.model.exercise.ExerciseType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SessionDaoTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 15, 10, 0);

    private static TrainingSession session(Language l, Direction d) {
        return new TrainingSession(l, d, ExerciseType.FLASHCARD, T0);
    }

    @Test
    void unfinishedSessionsExcluded() {
        try (var db = TestSupport.freshDb()) {
            var dao = new SessionDao(db);
            long s1 = dao.start(session(Language.EN, Direction.DAILY));
            dao.start(session(Language.EN, Direction.DAILY));
            dao.finish(s1, 7, 10, T0.plusMinutes(5));
            List<TrainingSession> finished = dao.findFinished();
            assertEquals(1, finished.size());
            TrainingSession s = finished.get(0);
            assertEquals(s1, s.getId());
            assertEquals(7, s.getCorrect());
            assertEquals(10, s.getTotal());
            assertEquals(T0.plusMinutes(5), s.getFinishedAt());
            assertEquals(Direction.DAILY, s.getDirection());
            assertEquals(ExerciseType.FLASHCARD, s.getMode());
        }
    }

    @Test
    void answersPerDayGroupsByDateAndLanguage() {
        try (var db = TestSupport.freshDb()) {
            List<Word> words = TestSupport.seed(db);
            long w = words.get(0).getId();
            var dao = new SessionDao(db);
            long en = dao.start(session(Language.EN, Direction.DAILY));
            long fr = dao.start(session(Language.FR, Direction.DAILY));
            dao.saveAnswer(answer(en, w, true, LocalDateTime.of(2026, 12, 14, 8, 0)));
            dao.saveAnswer(answer(en, w, false, LocalDateTime.of(2026, 12, 14, 23, 59)));
            dao.saveAnswer(answer(en, w, true, LocalDateTime.of(2026, 12, 15, 0, 1)));
            dao.saveAnswer(answer(fr, w, true, LocalDateTime.of(2026, 12, 15, 9, 0)));
            assertEquals(Map.of(LocalDate.of(2026, 12, 14), 2, LocalDate.of(2026, 12, 15), 1),
                    dao.answersPerDay(Language.EN, LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 15)));
            assertEquals(Map.of(LocalDate.of(2026, 12, 15), 1),
                    dao.answersPerDay(Language.EN, LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 15)));
            assertArrayEquals(new int[]{2, 3}, dao.answerTotals(Language.EN));
            assertArrayEquals(new int[]{0, 0}, dao.answerTotals(Language.DE));
        }
    }

    @Test
    void distinctCounts() {
        try (var db = TestSupport.freshDb()) {
            List<Word> words = TestSupport.seed(db);
            long w = words.get(0).getId();
            var dao = new SessionDao(db);
            long daily = dao.start(session(Language.EN, Direction.DAILY));
            long fun = dao.start(session(Language.FR, Direction.FUN));
            dao.saveAnswer(answer(daily, w, true, T0));
            dao.saveAnswer(answer(daily, w, true, T0));
            dao.saveAnswer(answer(fun, w, true, T0));
            assertEquals(2, dao.countDirectionsWithAnswers());
            assertEquals(0, dao.countLanguagesWithFinishedSessions());
            dao.finish(daily, 2, 2, T0.plusMinutes(1));
            dao.finish(fun, 1, 1, T0.plusMinutes(2));
            assertEquals(2, dao.countLanguagesWithFinishedSessions());
        }
    }

    private static AnswerRecord answer(long sessionId, long wordId, boolean correct, LocalDateTime at) {
        return new AnswerRecord(sessionId, wordId, ExerciseType.TYPING, correct, at);
    }
}
