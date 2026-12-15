package com.wordlearning.model;

import com.wordlearning.model.exercise.ExerciseType;
import java.time.LocalDateTime;

/**
 * Запис про одну відповідь у сесії.
 *
 * @param sessionId    ідентифікатор сесії
 * @param wordId       ідентифікатор слова
 * @param exerciseType тип вправи
 * @param correct      чи правильна відповідь
 * @param answeredAt   час відповіді
 */
public record AnswerRecord(long sessionId, long wordId, ExerciseType exerciseType,
                           boolean correct, LocalDateTime answeredAt) {
}
