package com.wordlearning.model.exercise;

import com.wordlearning.model.Language;
import com.wordlearning.model.Word;

/** Вправа «Введення»: користувач вводить переклад на мові вивчення. */
public class TypingExercise extends Exercise {
    /**
     * Створює вправу введення.
     *
     * @param word           слово
     * @param nativeLanguage рідна мова
     * @param targetLanguage мова вивчення
     */
    public TypingExercise(Word word, Language nativeLanguage, Language targetLanguage) {
        super(word, nativeLanguage, targetLanguage);
    }

    @Override
    public ExerciseType getType() {
        return ExerciseType.TYPING;
    }

    @Override
    public String getPrompt() {
        return getWord().text(getNativeLanguage());
    }

    @Override
    public String getCorrectAnswer() {
        return getWord().text(getTargetLanguage());
    }

    @Override
    public boolean check(String answer) {
        return TextNormalizer.matches(answer, getCorrectAnswer(), getTargetLanguage());
    }
}
