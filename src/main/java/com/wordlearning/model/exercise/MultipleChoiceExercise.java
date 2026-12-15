package com.wordlearning.model.exercise;

import com.wordlearning.model.Language;
import com.wordlearning.model.Word;
import java.util.List;

/** Вправа «Тест»: вибір правильного перекладу з варіантів. */
public class MultipleChoiceExercise extends Exercise {
    private final List<String> options;

    /**
     * Створює тестову вправу.
     *
     * @param word           слово
     * @param nativeLanguage рідна мова
     * @param targetLanguage мова вивчення
     * @param options        варіанти відповіді (копіюються)
     */
    public MultipleChoiceExercise(Word word, Language nativeLanguage, Language targetLanguage,
                                  List<String> options) {
        super(word, nativeLanguage, targetLanguage);
        this.options = List.copyOf(options);
    }

    /**
     * Повертає варіанти відповіді.
     *
     * @return незмінний список варіантів
     */
    public List<String> getOptions() {
        return options;
    }

    @Override
    public ExerciseType getType() {
        return ExerciseType.MULTIPLE_CHOICE;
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
        return getCorrectAnswer().equals(answer);
    }
}
