package com.wordlearning.model;

/**
 * Стан напрямку для мови: найвищий відкритий рівень.
 *
 * @param language      мова, що вивчається
 * @param direction     напрямок
 * @param unlockedLevel найвищий відкритий рівень
 */
public record DirectionState(Language language, Direction direction, Level unlockedLevel) {
}
