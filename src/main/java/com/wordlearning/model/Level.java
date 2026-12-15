package com.wordlearning.model;

import java.util.Optional;

/** Рівень складності слів у напрямку. */
public enum Level {
    /** Початковий рівень. */
    BEGINNER(1),
    /** Середній рівень. */
    INTERMEDIATE(2),
    /** Просунутий рівень. */
    ADVANCED(3);

    private final int number;

    Level(int number) {
        this.number = number;
    }

    /**
     * Повертає номер рівня.
     *
     * @return номер від 1 до 3
     */
    public int number() {
        return number;
    }

    /**
     * Знаходить рівень за номером.
     *
     * @param n номер рівня (1..3)
     * @return відповідний рівень
     * @throws IllegalArgumentException якщо номер поза діапазоном 1..3
     */
    public static Level of(int n) {
        for (Level level : values()) {
            if (level.number == n) {
                return level;
            }
        }
        throw new IllegalArgumentException("Unknown level number: " + n);
    }

    /**
     * Повертає наступний рівень.
     *
     * @return наступний рівень або порожнє значення для найвищого
     */
    public Optional<Level> next() {
        int nextOrdinal = ordinal() + 1;
        return nextOrdinal < values().length ? Optional.of(values()[nextOrdinal]) : Optional.empty();
    }

    /**
     * Повертає ключ локалізації назви рівня.
     *
     * @return ключ виду {@code level.NAME}
     */
    public String i18nKey() {
        return "level." + name();
    }
}
