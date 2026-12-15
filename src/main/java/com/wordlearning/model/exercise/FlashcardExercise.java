package com.wordlearning.model.exercise;

import com.wordlearning.model.Language;
import com.wordlearning.model.Word;

/** Вправа «Картки»: користувач сам оцінює, чи знає слово. */
public class FlashcardExercise extends Exercise {
    /** Відповідь «знаю». */
    public static final String KNOW = "KNOW";
    /** Відповідь «не знаю». */
    public static final String DONT_KNOW = "DONT_KNOW";

    /**
     * Створює картку.
     *
     * @param word           слово
     * @param nativeLanguage рідна мова
     * @param targetLanguage мова вивчення
     */
    public FlashcardExercise(Word word, Language nativeLanguage, Language targetLanguage) {
        super(word, nativeLanguage, targetLanguage);
    }

    @Override
    public ExerciseType getType() {
        return ExerciseType.FLASHCARD;
    }

    @Override
    public String getPrompt() {
        return getWord().text(getTargetLanguage());
    }

    @Override
    public String getCorrectAnswer() {
        return getWord().text(getNativeLanguage());
    }

    @Override
    public boolean check(String answer) {
        return KNOW.equals(answer);
    }
}
