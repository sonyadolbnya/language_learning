package com.wordlearning.dao;

import com.wordlearning.model.Language;
import com.wordlearning.model.WordProgress;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Доступ до таблиці прогресу слів. */
public class ProgressDao {
    private static final String SELECT =
            "SELECT word_id, language, box, correct_count, wrong_count, last_reviewed_at FROM word_progress";

    private final Database db;

    /**
     * Створює DAO.
     *
     * @param db база даних
     */
    public ProgressDao(Database db) {
        this.db = db;
    }

    /**
     * Шукає прогрес слова для мови.
     *
     * @param wordId   ідентифікатор слова
     * @param language мова, що вивчається
     * @return прогрес або порожній результат
     */
    public Optional<WordProgress> find(long wordId, Language language) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                SELECT + " WHERE word_id = ? AND language = ?")) {
            ps.setLong(1, wordId);
            ps.setString(2, language.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read progress", e);
        }
    }

    /**
     * Повертає увесь прогрес для мови.
     *
     * @param language мова, що вивчається
     * @return прогрес за ідентифікатором слова
     */
    public Map<Long, WordProgress> findByLanguage(Language language) {
        Map<Long, WordProgress> result = new HashMap<>();
        try (PreparedStatement ps = db.connection().prepareStatement(SELECT + " WHERE language = ?")) {
            ps.setString(1, language.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WordProgress p = map(rs);
                    result.put(p.getWordId(), p);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read progress", e);
        }
        return result;
    }

    /**
     * Зберігає прогрес (вставка або оновлення).
     *
     * @param p прогрес слова
     */
    public void save(WordProgress p) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT INTO word_progress(word_id, language, box, correct_count, wrong_count, last_reviewed_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?) "
                        + "ON CONFLICT(word_id, language) DO UPDATE SET box = excluded.box, "
                        + "correct_count = excluded.correct_count, wrong_count = excluded.wrong_count, "
                        + "last_reviewed_at = excluded.last_reviewed_at")) {
            ps.setLong(1, p.getWordId());
            ps.setString(2, p.getLanguage().name());
            ps.setInt(3, p.getBox());
            ps.setInt(4, p.getCorrectCount());
            ps.setInt(5, p.getWrongCount());
            ps.setString(6, p.getLastReviewedAt() == null ? null : p.getLastReviewedAt().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Cannot save progress", e);
        }
    }

    /**
     * Рахує вивчені слова (коробка 3) за всіма мовами.
     *
     * @return кількість вивчених записів прогресу
     */
    public int countLearnedAllLanguages() {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT count(*) FROM word_progress WHERE box = ?")) {
            ps.setInt(1, WordProgress.MAX_BOX);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot count learned words", e);
        }
    }

    private WordProgress map(ResultSet rs) throws SQLException {
        String reviewed = rs.getString(6);
        return new WordProgress(rs.getLong(1), Language.valueOf(rs.getString(2)), rs.getInt(3),
                rs.getInt(4), rs.getInt(5), reviewed == null ? null : LocalDateTime.parse(reviewed));
    }
}
