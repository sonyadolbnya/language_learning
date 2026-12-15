package com.wordlearning.model;

/** Тематичний напрямок словника. */
public enum Direction {
    DAILY,
    TRAVEL,
    FUN,
    SCIENCE,
    WORK,
    HEALTH;

    /**
     * Повертає порядковий номер напрямку для сортування (починаючи з 1).
     *
     * @return порядок сортування, {@code ordinal() + 1}
     */
    public int sortOrder() {
        return ordinal() + 1;
    }

    /**
     * Повертає ключ локалізації назви напрямку.
     *
     * @return ключ виду {@code direction.NAME}
     */
    public String i18nKey() {
        return "direction." + name();
    }
}
