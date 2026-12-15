package com.wordlearning.dao;

import com.wordlearning.model.Language;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.UserProfile;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

/** Доступ до таблиці профілю (єдиний запис з id = 1). */
public class ProfileDao {
    private final Database db;

    /**
     * Створює DAO.
     *
     * @param db база даних
     */
    public ProfileDao(Database db) {
        this.db = db;
    }

    /**
     * Читає профіль користувача.
     *
     * @return профіль або порожній результат, якщо його ще не створено
     */
    public Optional<UserProfile> find() {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT id, name, age, ui_language, native_language, target_language, created_at "
                        + "FROM profile WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return Optional.empty();
            }
            return Optional.of(new UserProfile(rs.getLong(1), rs.getString(2), rs.getInt(3),
                    UiLanguage.valueOf(rs.getString(4)), Language.valueOf(rs.getString(5)),
                    Language.valueOf(rs.getString(6)), LocalDateTime.parse(rs.getString(7))));
        } catch (SQLException e) {
            throw new DaoException("Cannot read profile", e);
        }
    }

    /**
     * Зберігає профіль, перезаписуючи наявний (id завжди 1).
     *
     * @param p профіль
     */
    public void save(UserProfile p) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT OR REPLACE INTO profile(id, name, age, ui_language, native_language, "
                        + "target_language, created_at) VALUES (1, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getUiLanguage().name());
            ps.setString(4, p.getNativeLanguage().name());
            ps.setString(5, p.getTargetLanguage().name());
            ps.setString(6, p.getCreatedAt().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Cannot save profile", e);
        }
    }
}
