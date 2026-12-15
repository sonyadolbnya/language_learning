package com.wordlearning.dao;

import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Доступ до напрямків, обраних напрямків і стану відкритих рівнів. */
public class DirectionDao {
    private final Database db;

    /**
     * Створює DAO.
     *
     * @param db база даних
     */
    public DirectionDao(Database db) {
        this.db = db;
    }

    /** Заносить усі напрямки в таблицю {@code directions}, якщо їх там ще немає. */
    public void ensureDirections() {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT OR IGNORE INTO directions(code, sort_order) VALUES (?, ?)")) {
            for (Direction d : Direction.values()) {
                ps.setString(1, d.name());
                ps.setInt(2, d.sortOrder());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot ensure directions", e);
        }
    }

    /**
     * Повертає обрані напрямки.
     *
     * @return множина обраних напрямків
     */
    public Set<Direction> findFeatured() {
        Set<Direction> result = EnumSet.noneOf(Direction.class);
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT direction_code FROM featured_directions");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(Direction.valueOf(rs.getString(1)));
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read featured directions", e);
        }
        return result;
    }

    /**
     * Повністю замінює набір обраних напрямків.
     *
     * @param featured нові обрані напрямки
     */
    public void setFeatured(Set<Direction> featured) {
        db.inTransaction(() -> {
            Connection c = db.connection();
            try (PreparedStatement del = c.prepareStatement("DELETE FROM featured_directions");
                 PreparedStatement ins = c.prepareStatement(
                         "INSERT INTO featured_directions(direction_code) VALUES (?)")) {
                del.executeUpdate();
                for (Direction d : featured) {
                    ins.setString(1, d.name());
                    ins.executeUpdate();
                }
            } catch (SQLException e) {
                throw new DaoException("Cannot save featured directions", e);
            }
        });
    }

    /**
     * Повертає стан напрямку для мови; якщо запису немає, це {@link Level#BEGINNER} (запис не створюється).
     *
     * @param language  мова
     * @param direction напрямок
     * @return стан напрямку
     */
    public DirectionState findState(Language language, Direction direction) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT unlocked_level FROM direction_state WHERE language = ? AND direction_code = ?")) {
            ps.setString(1, language.name());
            ps.setString(2, direction.name());
            try (ResultSet rs = ps.executeQuery()) {
                Level level = rs.next() ? Level.of(rs.getInt(1)) : Level.BEGINNER;
                return new DirectionState(language, direction, level);
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read direction state", e);
        }
    }

    /**
     * Зберігає стан напрямку (вставка або оновлення).
     *
     * @param state стан для збереження
     */
    public void saveState(DirectionState state) {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT INTO direction_state(language, direction_code, unlocked_level) VALUES (?, ?, ?) "
                        + "ON CONFLICT(language, direction_code) DO UPDATE SET unlocked_level = excluded.unlocked_level")) {
            ps.setString(1, state.language().name());
            ps.setString(2, state.direction().name());
            ps.setInt(3, state.unlockedLevel().number());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Cannot save direction state", e);
        }
    }

    /**
     * Повертає всі збережені стани напрямків.
     *
     * @return список станів
     */
    public List<DirectionState> findAllStates() {
        List<DirectionState> result = new ArrayList<>();
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT language, direction_code, unlocked_level FROM direction_state "
                        + "ORDER BY language, direction_code");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new DirectionState(Language.valueOf(rs.getString(1)),
                        Direction.valueOf(rs.getString(2)), Level.of(rs.getInt(3))));
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot read direction states", e);
        }
        return result;
    }
}
