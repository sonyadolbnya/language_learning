package com.wordlearning.model;

import com.wordlearning.model.exercise.ExerciseType;
import java.time.LocalDateTime;

/** Сесія тренування. */
public class TrainingSession extends Entity {
    /** Кількість слів в одному тренуванні. */
    public static final int SIZE = 10;

    private final Language language;
    private final Direction direction;
    private final ExerciseType mode;
    private final LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private int correct;
    private int total;

    /**
     * Створює сесію.
     *
     * @param language  мова, що вивчається
     * @param direction напрямок
     * @param mode      режим вправи
     * @param startedAt час початку
     */
    public TrainingSession(Language language, Direction direction, ExerciseType mode, LocalDateTime startedAt) {
        this.language = language;
        this.direction = direction;
        this.mode = mode;
        this.startedAt = startedAt;
    }

    /** @return мова, що вивчається */
    public Language getLanguage() {
        return language;
    }

    /** @return напрямок */
    public Direction getDirection() {
        return direction;
    }

    /** @return режим вправи */
    public ExerciseType getMode() {
        return mode;
    }

    /** @return час початку */
    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    /** @return час завершення або null, якщо сесію не завершено */
    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    /** @param finishedAt час завершення (може бути null) */
    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    /** @return кількість правильних відповідей */
    public int getCorrect() {
        return correct;
    }

    /** @param correct кількість правильних відповідей */
    public void setCorrect(int correct) {
        this.correct = correct;
    }

    /** @return загальна кількість відповідей */
    public int getTotal() {
        return total;
    }

    /** @param total загальна кількість відповідей */
    public void setTotal(int total) {
        this.total = total;
    }
}
