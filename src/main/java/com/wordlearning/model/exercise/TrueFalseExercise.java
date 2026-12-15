package com.wordlearning.model.exercise;

import com.wordlearning.model.Language;
import com.wordlearning.model.Word;

/** Вправа «Правда чи ні»: показано слово і запропонований переклад, потрібно оцінити його правильність. */
public class TrueFalseExercise extends Exercise {
    /** Відповідь «Правда». */
    public static final String TRUE = "TRUE";
    /** Відповідь «Неправда». */
    public static final String FALSE = "FALSE";

    private final String shownTranslation;

    /**
     * Створює вправу.
     *
     * @param word             слово
     * @param nativeLanguage   рідна мова
     * @param targetLanguage   мова вивчення
     * @param shownTranslation переклад рідною мовою, що показується користувачу (вірний або ні)
     */
    public TrueFalseExercise(Word word, Language nativeLanguage, Language targetLanguage,
                             String shownTranslation) {
        super(word, nativeLanguage, targetLanguage);
        this.shownTranslation = shownTranslation;
    }

    /**
     * Повертає переклад, що показується користувачу.
     *
     * @return показаний переклад
     */
    public String getShownTranslation() {
        return shownTranslation;
    }

    /**
     * Перевіряє, чи показаний переклад є правильним.
     *
     * @return {@code true}, якщо показано правильний переклад
     */
    public boolean isShownCorrect() {
        return shownTranslation.equals(getCorrectAnswer());
    }

    @Override
    public ExerciseType getType() {
        return ExerciseType.TRUE_FALSE;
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
        if (TRUE.equals(answer)) {
            return isShownCorrect();
        }
        if (FALSE.equals(answer)) {
            return !isShownCorrect();
        }
        return false;
    }
}
