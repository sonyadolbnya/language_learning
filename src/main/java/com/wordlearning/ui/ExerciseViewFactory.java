package com.wordlearning.ui;

import com.wordlearning.model.exercise.AssembleWordExercise;
import com.wordlearning.model.exercise.Exercise;
import com.wordlearning.model.exercise.MultipleChoiceExercise;
import com.wordlearning.model.exercise.TrueFalseExercise;

/** Фабрика подань вправ за типом вправи. */
public final class ExerciseViewFactory {
    private ExerciseViewFactory() {
    }

    /**
     * Створює подання для вправи.
     *
     * @param e вправа
     * @return подання відповідного типу
     * @throws IllegalArgumentException якщо тип вправи не конкретний (MIXED)
     */
    public static ExerciseView create(Exercise e) {
        return switch (e.getType()) {
            case FLASHCARD -> new FlashcardView(e);
            case MULTIPLE_CHOICE -> new MultipleChoiceView((MultipleChoiceExercise) e);
            case TYPING -> new TypingView(e);
            case TRUE_FALSE -> new TrueFalseView((TrueFalseExercise) e);
            case ASSEMBLE -> new AssembleWordView((AssembleWordExercise) e);
            case MIXED -> throw new IllegalArgumentException("MIXED is not a concrete exercise type");
        };
    }
}
