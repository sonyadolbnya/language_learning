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
    /** Кількість неправильних варіантів у тесті з вибором відповіді. */
    private static final int DISTRACTORS = 3;

    /** Генератор випадкових чисел для перемішування та вибору варіантів. */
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
     * @param directionWords усі слова напряму (джерело дистракторів)
     * @param nativeLang     рідна мова
     * @param targetLang     мова вивчення
     * @return створена вправа
     *         (для {@link ExerciseType#MIXED} тип обирається випадково серед конкретних)
     */
    public Exercise create(ExerciseType type, Word word, List<Word> directionWords,
                           Language nativeLang, Language targetLang) {
        return switch (type) {
            case FLASHCARD -> new FlashcardExercise(word, nativeLang, targetLang);
            case MULTIPLE_CHOICE -> new MultipleChoiceExercise(word, nativeLang, targetLang,
                    buildOptions(word, directionWords, nativeLang));
            case TYPING -> new TypingExercise(word, nativeLang, targetLang);
            case TRUE_FALSE -> new TrueFalseExercise(word, nativeLang, targetLang,
                    buildShownTranslation(word, directionWords, nativeLang));
            case ASSEMBLE -> new AssembleWordExercise(word, nativeLang, targetLang, random);
            case MIXED -> {
                List<ExerciseType> types = ExerciseType.concreteTypes();
                yield create(types.get(random.nextInt(types.size())), word, directionWords, nativeLang, targetLang);
            }
        };
    }

    private String buildShownTranslation(Word word, List<Word> directionWords, Language nativeLang) {
        String correct = word.text(nativeLang);
        if (random.nextBoolean()) {
            return correct;
        }
        List<String> others = new ArrayList<>();
        for (Word w : directionWords) {
            String t = w.text(nativeLang);
            if (w != word && !t.equals(correct)) {
                others.add(t);
            }
        }
        if (others.isEmpty()) {
            return correct;
        }
        return others.get(random.nextInt(others.size()));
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
