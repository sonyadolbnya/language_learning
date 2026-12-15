package com.wordlearning.service;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Level;
import com.wordlearning.model.trophy.Trophy;

/** Слухач подій застосунку; усі методи за замовчуванням порожні. */
public interface AppListener {
    /** Викликається, коли змінився прогрес навчання. */
    default void onProgressChanged() {
    }

    /**
     * Викликається, коли відкрито новий рівень.
     *
     * @param d напрямок
     * @param l відкритий рівень
     */
    default void onLevelUnlocked(Direction d, Level l) {
    }

    /**
     * Викликається, коли отримано трофей.
     *
     * @param t отриманий трофей
     */
    default void onTrophyEarned(Trophy t) {
    }
}
