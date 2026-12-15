package com.wordlearning.dao;

import com.wordlearning.model.AnswerRecord;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.TrainingSession;
import com.wordlearning.model.exercise.ExerciseType;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Доступ до таблиць сесій тренувань і відповідей. */
public class SessionDao {
    private final Database db;

    /**
     * Створює DAO.
     *
     * @param db база даних
     */
    public SessionDao(Database db) {
        this.db = db;
    }

    /**
     * Додає нову сесію та проставляє їй ідентифікатор.
     *
     * @param s сесія
     * @return ідентифікатор нової сесії
     */
    public long start(TrainingSession s) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT INTO sessions(language, direction_code, mode, started_at) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getLanguage().name());
            ps.setString(2, s.getDirection().name());
            ps.setString(3, s.getMode().name());
            ps.setString(4, s.getStartedAt().toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                s.setId(keys.getLong(1));
            }
            return s.getId();
        } catch (SQLException e) {
            throw new DaoException("Cannot start session", e);
        }
    }

    /**
     * Завершує сесію.
     *
     * @param sessionId  ідентифікатор сесії
     * @param correct    кількість правильних відповідей
     * @param total      загальна кількість відповідей
     * @param finishedAt час завершення
     */
    public void finish(long sessionId, int correct, int total, LocalDateTime finishedAt) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "UPDATE sessions SET correct = ?, total = ?, finished_at = ? WHERE id = ?")) {
            ps.setInt(1, correct);
            ps.setInt(2, total);
            ps.setString(3, finishedAt.toString());
            ps.setLong(4, sessionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Cannot finish session", e);
        }
    }

    /**
     * Зберігає відповідь.
     *
     * @param a запис відповіді
     */
    public void saveAnswer(AnswerRecord a) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT INTO answers(session_id, word_id, exercise_type, correct, answered_at) "
                        + "VALUES (?, ?, ?, ?, ?)")) {
            ps.setLong(1, a.sessionId());
            ps.setLong(2, a.wordId());
            ps.setString(3, a.exerciseType().name());
            ps.setInt(4, a.correct() ? 1 : 0);
            ps.setString(5, a.answeredAt().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Cannot save answer", e);
        }
    }

    /**
     * Повертає завершені сесії.
     *
     * @return сесії за часом завершення
     */
    public List<TrainingSession> findFinished() {
        List<TrainingSession> result = new ArrayList<>();
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT id, language, direction_code, mode, started_at, finished_at, correct, total "
                        + "FROM sessions WHERE finished_at IS NOT NULL ORDER BY finished_at, id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TrainingSession s = new TrainingSession(Language.valueOf(rs.getString(2)),
                        Direction.valueOf(rs.getString(3)), ExerciseType.valueOf(rs.getString(4)),
                        LocalDateTime.parse(rs.getString(5)));
                s.setId(rs.getLong(1));
                s.setFinishedAt(LocalDateTime.parse(rs.getString(6)));
                s.setCorrect(rs.getInt(7));
                s.setTotal(rs.getInt(8));
                result.add(s);
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read sessions", e);
        }
        return result;
    }

    /**
     * Рахує відповіді за днями для мови.
     *
     * @param language      мова, що вивчається
     * @param fromInclusive перший день періоду
     * @param toInclusive   останній день періоду
     * @return кількість відповідей за датою; дні без відповідей відсутні
     */
    public Map<LocalDate, Integer> answersPerDay(Language language, LocalDate fromInclusive,
                                                 LocalDate toInclusive) {
        Map<LocalDate, Integer> result = new HashMap<>();
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT substr(a.answered_at, 1, 10) AS day, count(*) FROM answers a "
                        + "JOIN sessions s ON s.id = a.session_id "
                        + "WHERE s.language = ? AND substr(a.answered_at, 1, 10) BETWEEN ? AND ? "
                        + "GROUP BY day")) {
            ps.setString(1, language.name());
            ps.setString(2, fromInclusive.toString());
            ps.setString(3, toInclusive.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(LocalDate.parse(rs.getString(1)), rs.getInt(2));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read answers per day", e);
        }
        return result;
    }

    /**
     * Повертає підсумки відповідей для мови.
     *
     * @param language мова, що вивчається
     * @return масив {правильних, усього}
     */
    public int[] answerTotals(Language language) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT coalesce(sum(a.correct), 0), count(*) FROM answers a "
                        + "JOIN sessions s ON s.id = a.session_id WHERE s.language = ?")) {
            ps.setString(1, language.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new int[]{rs.getInt(1), rs.getInt(2)};
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read answer totals", e);
        }
    }

    /**
     * Рахує напрямки, у яких є відповіді (за всіма мовами).
     *
     * @return кількість різних напрямків
     */
    public int countDirectionsWithAnswers() {
        return scalar("SELECT count(DISTINCT s.direction_code) FROM answers a "
                + "JOIN sessions s ON s.id = a.session_id");
    }

    /**
     * Рахує мови, для яких є завершені сесії.
     *
     * @return кількість різних мов
     */
    public int countLanguagesWithFinishedSessions() {
        return scalar("SELECT count(DISTINCT language) FROM sessions WHERE finished_at IS NOT NULL");
    }

    private int scalar(String sql) {
        try (PreparedStatement ps = db.connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DaoException("Cannot read statistics", e);
        }
    }
}
