package com.wordlearning.service;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Level;
import com.wordlearning.model.trophy.Trophy;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Проста шина подій застосунку (патерн «спостерігач»). */
public class AppEvents {
    /** Створює порожню шину без підписників. */
    public AppEvents() {
    }

    private final List<AppListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Додає слухача.
     *
     * @param l слухач
     */
    public void addListener(AppListener l) {
        listeners.add(l);
    }

    /**
     * Видаляє слухача.
     *
     * @param l слухач
     */
    public void removeListener(AppListener l) {
        listeners.remove(l);
    }

    /** Сповіщає слухачів про зміну прогресу. */
    public void fireProgressChanged() {
        for (AppListener l : listeners) {
            l.onProgressChanged();
        }
    }

    /**
     * Сповіщає слухачів про відкриття рівня.
     *
     * @param d напрямок
     * @param l відкритий рівень
     */
    public void fireLevelUnlocked(Direction d, Level l) {
        for (AppListener x : listeners) {
            x.onLevelUnlocked(d, l);
        }
    }

    /**
     * Сповіщає слухачів про отриманий трофей.
     *
     * @param t трофей
     */
    public void fireTrophyEarned(Trophy t) {
        for (AppListener l : listeners) {
            l.onTrophyEarned(t);
        }
    }
}
