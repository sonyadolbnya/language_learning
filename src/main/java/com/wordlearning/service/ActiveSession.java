package com.wordlearning.service;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Word;
import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.ExerciseType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** Поточна (незавершена) тренування: вправи, лічильники та помилки. */
public class ActiveSession {
    private final long sessionId;
    private final Language language;
    private final Direction direction;
    private final ExerciseType mode;
    private final List<Exercise> exercises;
    private final Set<Exercise> answered = Collections.newSetFromMap(new IdentityHashMap<>());
    private final List<Word> mistakes = new ArrayList<>();
    private int correctCount;

    /**
     * Створює активну тренування.
     *
     * @param sessionId  ідентифікатор сесії в БД
     * @param language   вивчувана мова
     * @param direction  напрямок слів
     * @param mode       режим тренування
     * @param exercises  вправи сесії
     */
    ActiveSession(long sessionId, Language language, Direction direction, ExerciseType mode,
                  List<Exercise> exercises) {
        this.sessionId = sessionId;
        this.language = language;
        this.direction = direction;
        this.mode = mode;
        this.exercises = List.copyOf(exercises);
    }

    /**
     * Повертає ідентифікатор сесії.
     *
     * @return id сесії в БД
     */
    public long getSessionId() {
        return sessionId;
    }

    /**
     * Повертає вивчувану мову.
     *
     * @return мова
     */
    public Language getLanguage() {
        return language;
    }

    /**
     * Повертає напрямок.
     *
     * @return напрямок слів
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Повертає режим тренування.
     *
     * @return режим
     */
    public ExerciseType getMode() {
        return mode;
    }

    /**
     * Повертає вправи сесії.
     *
     * @return незмінний список вправ
     */
    public List<Exercise> getExercises() {
        return exercises;
    }

    /**
     * Повертає кількість правильних відповідей.
     *
     * @return кількість правильних
     */
    public int getCorrectCount() {
        return correctCount;
    }

    /**
     * Повертає слова, у яких були помилки.
     *
     * @return незмінний список слів з помилками
     */
    public List<Word> getMistakes() {
        return Collections.unmodifiableList(mistakes);
    }

    /**
     * Перевіряє, чи вже відповідали на вправу.
     *
     * @param e вправа
     * @return true, якщо відповідь уже дана
     */
    public boolean isAnswered(Exercise e) {
        return answered.contains(e);
    }

    /**
     * Реєструє відповідь на вправу.
     *
     * @param e       вправа
     * @param correct чи відповідь правильна
     */
    void recordAnswer(Exercise e, boolean correct) {
        answered.add(e);
        if (correct) {
            correctCount++;
        } else {
            mistakes.add(e.getWord());
        }
    }

    /**
     * Перевіряє, чи вправа належить цій сесії.
     *
     * @param e вправа
     * @return true, якщо вправа з цієї сесії
     */
    boolean owns(Exercise e) {
        for (Exercise x : exercises) {
            if (x == e) {
                return true;
            }
        }
        return false;
    }
}
