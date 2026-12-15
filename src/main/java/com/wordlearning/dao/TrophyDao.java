package com.wordlearning.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/** Доступ до таблиці отриманих трофеїв. */
public class TrophyDao {
    private final Database db;

    /**
     * Створює DAO.
     *
     * @param db база даних
     */
    public TrophyDao(Database db) {
        this.db = db;
    }

    /**
     * Повертає отримані трофеї.
     *
     * @return час отримання за кодом трофея
     */
    public Map<String, LocalDateTime> findEarned() {
        Map<String, LocalDateTime> result = new HashMap<>();
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT trophy_code, earned_at FROM user_trophies");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString(1), LocalDateTime.parse(rs.getString(2)));
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read trophies", e);
        }
        return result;
    }

    /**
     * Зберігає отриманий трофей; повторне отримання ігнорується.
     *
     * @param code код трофея
     * @param at   час отримання
     */
    public void saveEarned(String code, LocalDateTime at) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT OR IGNORE INTO user_trophies(trophy_code, earned_at) VALUES (?, ?)")) {
            ps.setString(1, code);
            ps.setString(2, at.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Cannot save trophy", e);
        }
    }
}
