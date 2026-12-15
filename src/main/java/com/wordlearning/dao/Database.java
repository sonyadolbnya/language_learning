package com.wordlearning.dao;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** З'єднання з базою SQLite: відкриття, створення схеми та транзакції. */
public class Database implements AutoCloseable {
    private final Connection connection;

    /**
     * Відкриває з'єднання та вмикає перевірку зовнішніх ключів.
     *
     * @param jdbcUrl JDBC-адреса бази
     * @throws DaoException якщо з'єднання не вдалося
     */
    public Database(String jdbcUrl) {
        try {
            connection = DriverManager.getConnection(jdbcUrl);
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot open database " + jdbcUrl, e);
        }
    }

    /**
     * Відкриває базу у файлі, створюючи батьківські теки.
     *
     * @param file шлях до файлу бази
     * @return відкрита база
     * @throws DaoException якщо теку чи з'єднання створити не вдалося
     */
    public static Database openFile(Path file) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new Database("jdbc:sqlite:" + file.toAbsolutePath());
    }

    /**
     * Відкриває базу в пам'яті (для тестів).
     *
     * @return відкрита база
     */
    public static Database inMemory() {
        return new Database("jdbc:sqlite::memory:");
    }

    /**
     * Повертає з'єднання.
     *
     * @return активне з'єднання
     */
    public Connection connection() {
        return connection;
    }

    /**
     * Створює таблиці зі скрипту {@code /schema.sql}, якщо їх ще немає.
     *
     * @throws DaoException якщо скрипт не виконано
     */
    public void initSchema() {
        String script;
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new IllegalStateException("schema.sql not found on classpath");
            }
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        try (Statement st = connection.createStatement()) {
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    st.execute(sql);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Cannot initialise schema", e);
        }
    }

    /**
     * Виконує дію в одній транзакції: commit при успіху, rollback при будь-якій помилці.
     * Якщо транзакція вже відкрита, дія просто виконується в її межах (вкладені виклики приєднуються).
     *
     * @param work дія, що працює з базою
     * @throws DaoException якщо керування транзакцією не вдалося
     */
    public void inTransaction(Runnable work) {
        try {
            if (!connection.getAutoCommit()) {
                work.run();
                return;
            }
            connection.setAutoCommit(false);
            try {
                work.run();
                connection.commit();
            } catch (RuntimeException | Error e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DaoException("Transaction failed", e);
        }
    }

    /** Закриває з'єднання. */
    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DaoException("Cannot close database", e);
        }
    }
}
