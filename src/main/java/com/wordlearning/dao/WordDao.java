package com.wordlearning.dao;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Доступ до таблиці слів. */
public class WordDao {
    private static final String SELECT =
            "SELECT id, direction_code, level, en, uk, fr, es, de FROM words";

    private final Database db;

    /**
     * Створює DAO.
     *
     * @param db база даних
     */
    public WordDao(Database db) {
        this.db = db;
    }

    /**
     * Повертає кількість слів у базі.
     *
     * @return кількість слів
     */
    public int count() {
        try (PreparedStatement ps = db.connection().prepareStatement("SELECT count(*) FROM words");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DaoException("Cannot count words", e);
        }
    }

    /**
     * Додає слова однією транзакцією й проставляє їм ідентифікатори з бази.
     *
     * @param words слова для додавання
     */
    public void insertAll(List<Word> words) {
        db.inTransaction(() -> {
            try (PreparedStatement ps = db.connection().prepareStatement(
                    "INSERT INTO words(direction_code, level, en, uk, fr, es, de) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                for (Word w : words) {
                    ps.setString(1, w.getDirection().name());
                    ps.setInt(2, w.getLevel().number());
                    ps.setString(3, w.text(Language.EN));
                    ps.setString(4, w.text(Language.UK));
                    ps.setString(5, w.text(Language.FR));
                    ps.setString(6, w.text(Language.ES));
                    ps.setString(7, w.text(Language.DE));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            w.setId(keys.getLong(1));
                        }
                    }
                }
            } catch (SQLException e) {
                throw new DaoException("Cannot insert words", e);
            }
        });
    }

    /**
     * Повертає всі слова.
     *
     * @return список слів за зростанням id
     */
    public List<Word> findAll() {
        return query(SELECT + " ORDER BY id", null);
    }

    /**
     * Повертає слова напрямку.
     *
     * @param direction напрямок
     * @return слова за рівнем, потім за id
     */
    public List<Word> findByDirection(Direction direction) {
        return query(SELECT + " WHERE direction_code = ? ORDER BY level, id", direction.name());
    }

    private List<Word> query(String sql, String param) {
        List<Word> result = new ArrayList<>();
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<Language, String> texts = new EnumMap<>(Language.class);
                    texts.put(Language.EN, rs.getString(4));
                    texts.put(Language.UK, rs.getString(5));
                    texts.put(Language.FR, rs.getString(6));
                    texts.put(Language.ES, rs.getString(7));
                    texts.put(Language.DE, rs.getString(8));
                    result.add(new Word(rs.getLong(1), Direction.valueOf(rs.getString(2)),
                            Level.of(rs.getInt(3)), texts));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read words", e);
        }
        return result;
    }
}
