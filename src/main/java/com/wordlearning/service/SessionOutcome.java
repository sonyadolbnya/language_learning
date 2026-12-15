package com.wordlearning.service;

import com.wordlearning.model.Level;
import com.wordlearning.model.SessionResult;
import com.wordlearning.model.trophy.Trophy;

import java.util.List;
import java.util.Optional;

/**
 * Підсумок завершеного тренування: результат, відкритий рівень і нові трофеї.
 *
 * @param result        результат тренування
 * @param unlockedLevel рівень, відкритий після тренування (якщо є)
 * @param newTrophies   трофеї, отримані після тренування
 */
public record SessionOutcome(SessionResult result, Optional<Level> unlockedLevel, List<Trophy> newTrophies) {
}
