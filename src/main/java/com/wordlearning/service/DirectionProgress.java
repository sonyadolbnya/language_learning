package com.wordlearning.service;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Level;

/**
 * Прогрес вивчення одного напрямку для обраної мови.
 *
 * @param direction     напрямок
 * @param unlockedLevel найвищий відкритий рівень
 * @param learned       кількість засвоєних слів (коробка 3)
 * @param total         кількість слів у напрямку
 * @param percent       відсоток засвоєних слів (0, якщо слів немає)
 */
public record DirectionProgress(Direction direction, Level unlockedLevel, int learned, int total, int percent) {
}
