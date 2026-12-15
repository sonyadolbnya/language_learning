package com.wordlearning.model.exercise;

import com.wordlearning.model.Language;
import com.wordlearning.model.Word;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Вправа «Збери слово»: з перемішаних літер потрібно скласти слово мовою вивчення. */
public class AssembleWordExercise extends Exercise {
    private final List<Character> shuffledLetters;

    /**
     * Створює вправу.
     *
     * @param word           слово
     * @param nativeLanguage рідна мова
     * @param targetLanguage мова вивчення
     * @param random         генератор для перемішування літер
     */
    public AssembleWordExercise(Word word, Language nativeLanguage, Language targetLanguage, Random random) {
        super(word, nativeLanguage, targetLanguage);
        List<Character> letters = new ArrayList<>();
        for (char c : getCorrectAnswer().toCharArray()) {
            if (Character.isLetter(c)) {
                letters.add(c);
            }
        }
        Collections.shuffle(letters, random);
        this.shuffledLetters = List.copyOf(letters);
    }

    /**
     * Повертає перемішані літери еталона (пробіли, апострофи й дефіси не входять).
     *
     * @return незмінний список літер
     */
    public List<Character> getShuffledLetters() {
        return shuffledLetters;
    }

    /**
     * Перевіряє, чи символ еталона на цій позиції не є літерою і стоїть на місці.
     *
     * @param index позиція в еталоні
     * @return {@code true} для пробілу, апострофа, дефіса тощо
     */
    public boolean isFixedPosition(int index) {
        return !Character.isLetter(getCorrectAnswer().charAt(index));
    }

    @Override
    public ExerciseType getType() {
        return ExerciseType.ASSEMBLE;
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
