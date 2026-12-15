package com.wordlearning.dao;

import com.wordlearning.TestSupport;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseTest {
    @Test
    void schemaCreatesAllTables() throws Exception {
        try (var db = TestSupport.freshDb()) {
            var rs = db.connection().createStatement().executeQuery(
                    "SELECT count(*) FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'");
            assertEquals(9, rs.getInt(1));
        }
    }

    @Test
    void foreignKeysEnforced() {
        try (var db = TestSupport.freshDb()) {
            assertThrows(SQLException.class, () -> db.connection().createStatement().executeUpdate(
                    "INSERT INTO featured_directions(direction_code) VALUES ('NOPE')"));
        }
    }

    @Test
    void nestedTransactionJoinsOuterOne() {
        try (var db = TestSupport.freshDb()) {
            assertThrows(IllegalStateException.class, () -> db.inTransaction(() -> {
                db.inTransaction(() -> insertDirection(db, "A"));
                throw new IllegalStateException("boom");
            }));
            assertEquals(0, countRows(db, "A"));
            db.inTransaction(() -> db.inTransaction(() -> insertDirection(db, "B")));
            assertEquals(1, countRows(db, "B"));
        }
    }

    private static void insertDirection(Database db, String code) {
        try (var st = db.connection().prepareStatement(
                "INSERT INTO directions(code, sort_order) VALUES (?, 99)")) {
            st.setString(1, code);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("x", e);
        }
    }

    private static int countRows(Database db, String code) {
        try (var st = db.connection().prepareStatement("SELECT count(*) FROM directions WHERE code = ?")) {
            st.setString(1, code);
            return st.executeQuery().getInt(1);
        } catch (SQLException e) {
            throw new DaoException("x", e);
        }
    }
}
