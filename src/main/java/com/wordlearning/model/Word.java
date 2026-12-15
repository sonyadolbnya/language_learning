package com.wordlearning.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Слово словника з перекладами на всі підтримувані мови. */
public final class Word extends Entity {
    private final Direction direction;
    private final Level level;
    private final Map<Language, String> texts;

    /**
     * Створює слово.
     *
     * @param id        ідентифікатор
     * @param direction напрямок
     * @param level     рівень
     * @param texts     тексти для кожної з мов (усі мови обов'язкові, непорожні)
     * @throws IllegalArgumentException якщо для будь-якої мови немає непорожнього тексту
     */
    public Word(long id, Direction direction, Level level, Map<Language, String> texts) {
        this.id = id;
        this.direction = direction;
        this.level = level;
        EnumMap<Language, String> copy = new EnumMap<>(Language.class);
        for (Language l : Language.values()) {
            String t = texts == null ? null : texts.get(l);
            if (t == null || t.isBlank()) {
                throw new IllegalArgumentException("Missing text for language " + l);
            }
            copy.put(l, t);
        }
        this.texts = Collections.unmodifiableMap(copy);
    }

    /**
     * Повертає текст слова вказаною мовою.
     *
     * @param l мова
     * @return текст слова
     */
    public String text(Language l) {
        return texts.get(l);
    }

    /**
     * Повертає напрямок слова.
     *
     * @return напрямок
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Повертає рівень слова.
     *
     * @return рівень
     */
    public Level getLevel() {
        return level;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Word w && w.id == id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
