package com.wordlearning.model.exercise;

import com.wordlearning.model.Language;
import com.wordlearning.model.Word;

/** Базова вправа: слово, пара мов та правила перевірки відповіді. */
public abstract class Exercise {
    private final Word word;
    private final Language nativeLanguage;
    private final Language targetLanguage;

    /**
     * Створює вправу.
     *
     * @param word           слово вправи
     * @param nativeLanguage рідна мова користувача
     * @param targetLanguage мова, що вивчається
     */
    protected Exercise(Word word, Language nativeLanguage, Language targetLanguage) {
        this.word = word;
        this.nativeLanguage = nativeLanguage;
        this.targetLanguage = targetLanguage;
    }

    /**
     * Повертає слово вправи.
     *
     * @return слово
     */
    public Word getWord() {
        return word;
    }

    /**
     * Повертає рідну мову користувача.
     *
     * @return рідна мова
     */
    public Language getNativeLanguage() {
        return nativeLanguage;
    }

    /**
     * Повертає мову, що вивчається.
     *
     * @return мова вивчення
     */
    public Language getTargetLanguage() {
        return targetLanguage;
    }

    /**
     * Повертає тип вправи.
     *
     * @return тип вправи
     */
    public abstract ExerciseType getType();

    /**
     * Повертає текст запитання.
     *
     * @return текст запитання
     */
    public abstract String getPrompt();

    /**
     * Повертає правильну відповідь.
     *
     * @return текст правильної відповіді
     */
    public abstract String getCorrectAnswer();

    /**
     * Перевіряє відповідь користувача.
     *
     * @param answer відповідь (може бути null)
     * @return {@code true}, якщо відповідь правильна
     */
    public abstract boolean check(String answer);
}
