package com.wordlearning.ui;

import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.MultipleChoiceExercise;

/** Фабрика подань вправ за типом вправи. */
public final class ExerciseViewFactory {
    private ExerciseViewFactory() {
    }

    /**
     * Створює подання для вправи.
     *
     * @param e вправа
     * @return подання відповідного типу
     * @throws IllegalArgumentException якщо тип вправи ще не підтримується
     */
    public static ExerciseView create(Exercise e) {
        return switch (e.getType()) {
            case FLASHCARD -> new FlashcardView(e);
            case MULTIPLE_CHOICE -> new MultipleChoiceView((MultipleChoiceExercise) e);
            case TYPING -> new TypingView(e);
            default -> throw new IllegalArgumentException("Unsupported exercise type: " + e.getType());
        };
    }
}
