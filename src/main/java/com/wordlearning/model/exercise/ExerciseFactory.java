package com.wordlearning.model.exercise;

import com.wordlearning.model.Language;
import com.wordlearning.model.Word;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Фабрика, що створює вправи за типом. */
public class ExerciseFactory {
    private static final int DISTRACTORS = 3;

    private final Random random;

    /**
     * Створює фабрику.
     *
     * @param random генератор випадкових чисел (для перемішування варіантів)
     */
    public ExerciseFactory(Random random) {
        this.random = random;
    }

    /**
     * Повертає генератор випадкових чисел фабрики.
     *
     * @return генератор
     */
    public Random random() {
        return random;
    }

    /**
     * Створює вправу вказаного типу.
     *
     * @param type           тип вправи
     * @param word           слово
     * @param directionWords усі слова напрямку (джерело дистракторів)
     * @param nativeLang     рідна мова
     * @param targetLang     мова вивчення
     * @return створена вправа
     * @throws UnsupportedOperationException якщо тип ще не підтримується
     */
    public Exercise create(ExerciseType type, Word word, List<Word> directionWords,
                           Language nativeLang, Language targetLang) {
        return switch (type) {
            case FLASHCARD -> new FlashcardExercise(word, nativeLang, targetLang);
            case MULTIPLE_CHOICE -> new MultipleChoiceExercise(word, nativeLang, targetLang,
                    buildOptions(word, directionWords, nativeLang));
            case TYPING -> new TypingExercise(word, nativeLang, targetLang);
            default -> throw new UnsupportedOperationException("Unsupported exercise type: " + type);
        };
    }

    private List<String> buildOptions(Word word, List<Word> directionWords, Language nativeLang) {
        String correct = word.text(nativeLang);
        Set<String> distractors = new LinkedHashSet<>();
        List<Word> sameLevel = new ArrayList<>();
        List<Word> otherLevel = new ArrayList<>();
        for (Word w : directionWords) {
            if (w == word) {
                continue;
            }
            (w.getLevel() == word.getLevel() ? sameLevel : otherLevel).add(w);
        }
        Collections.shuffle(sameLevel, random);
        Collections.shuffle(otherLevel, random);
        for (List<Word> pool : List.of(sameLevel, otherLevel)) {
            for (Word w : pool) {
                if (distractors.size() == DISTRACTORS) {
                    break;
                }
                String t = w.text(nativeLang);
                if (!t.equals(correct)) {
                    distractors.add(t);
                }
            }
        }
        if (distractors.size() < DISTRACTORS) {
            throw new IllegalArgumentException("Not enough distinct distractors for word: " + correct);
        }
        List<String> options = new ArrayList<>(distractors);
        options.add(correct);
        Collections.shuffle(options, random);
        return options;
    }
}
