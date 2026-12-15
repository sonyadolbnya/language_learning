package com.wordlearning.model;

import java.util.List;

/**
 * Підсумок сесії тренування.
 *
 * @param correct  кількість правильних відповідей
 * @param total    загальна кількість відповідей
 * @param mistakes слова, у яких припущено помилки
 */
public record SessionResult(int correct, int total, List<Word> mistakes) {
    /**
     * Перевіряє, чи сесія пройдена без помилок.
     *
     * @return {@code true}, якщо {@code total == TrainingSession.SIZE} і всі відповіді правильні
     */
    public boolean isPerfect() {
        return total == TrainingSession.SIZE && correct == total;
    }
}
