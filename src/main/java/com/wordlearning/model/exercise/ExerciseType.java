package com.wordlearning.model.exercise;

import java.util.Arrays;
import java.util.List;

/** Тип вправи (режим тренування). */
public enum ExerciseType {
    FLASHCARD,
    MULTIPLE_CHOICE,
    TYPING,
    TRUE_FALSE,
    ASSEMBLE,
    MIXED;

    /**
     * Повертає ключ локалізації назви режиму.
     *
     * @return ключ виду {@code mode.NAME}
     */
    public String i18nKey() {
        return "mode." + name();
    }

    /**
     * Повертає всі конкретні типи вправ, тобто усі, крім {@link #MIXED}.
     *
     * @return список конкретних типів вправ
     */
    public static List<ExerciseType> concreteTypes() {
        return Arrays.stream(values()).filter(t -> t != MIXED).toList();
    }
}
