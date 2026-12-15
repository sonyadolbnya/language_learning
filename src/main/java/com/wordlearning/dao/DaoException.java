package com.wordlearning.dao;

import java.sql.SQLException;

/** Непередбачена помилка доступу до бази даних (обгортка над {@link SQLException}). */
public class DaoException extends RuntimeException {

    /**
     * Створює виняток.
     *
     * @param message опис помилки
     * @param cause   початкова помилка SQL
     */
    public DaoException(String message, SQLException cause) {
        super(message, cause);
    }
}
