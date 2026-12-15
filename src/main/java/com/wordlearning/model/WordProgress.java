package com.wordlearning.model;

import java.time.LocalDateTime;

/** Прогрес вивчення слова за системою Лейтнера (коробки 0..3). */
public class WordProgress {
    /** Максимальний номер коробки; слово в ній вважається вивченим. */
    public static final int MAX_BOX = 3;

    /** Ідентифікатор слова. */
    private final long wordId;
    /** Мова, що вивчається. */
    private final Language language;
    /** Поточний номер коробки (0..{@link #MAX_BOX}). */
    private int box;
    /** Кількість правильних відповідей. */
    private int correctCount;
    /** Кількість помилок. */
    private int wrongCount;
    /** Час останнього повторення або null. */
    private LocalDateTime lastReviewedAt;

    /**
     * Створює запис прогресу.
     *
     * @param wordId         ідентифікатор слова
     * @param language       мова, що вивчається
     * @param box            номер коробки
     * @param correctCount   кількість правильних відповідей
     * @param wrongCount     кількість помилок
     * @param lastReviewedAt час останнього повторення (може бути null)
     */
    public WordProgress(long wordId, Language language, int box, int correctCount,
                        int wrongCount, LocalDateTime lastReviewedAt) {
        this.wordId = wordId;
        this.language = language;
        this.box = box;
        this.correctCount = correctCount;
        this.wrongCount = wrongCount;
        this.lastReviewedAt = lastReviewedAt;
    }

    /**
     * Створює порожній прогрес для слова.
     *
     * @param wordId   ідентифікатор слова
     * @param language мова, що вивчається
     * @return прогрес у коробці 0 без відповідей
     */
    public static WordProgress fresh(long wordId, Language language) {
        return new WordProgress(wordId, language, 0, 0, 0, null);
    }

    /**
     * Застосовує відповідь: правильна піднімає коробку (до {@link #MAX_BOX}), помилка скидає в 0.
     *
     * @param correct чи правильна відповідь
     * @param at      час відповіді
     */
    public void applyAnswer(boolean correct, LocalDateTime at) {
        if (correct) {
            box = Math.min(MAX_BOX, box + 1);
            correctCount++;
        } else {
            box = 0;
            wrongCount++;
        }
        lastReviewedAt = at;
    }

    /**
     * Перевіряє, чи слово вивчене.
     *
     * @return {@code true}, якщо слово в останній коробці
     */
    public boolean isLearned() {
        return box >= MAX_BOX;
    }

    /** @return ідентифікатор слова */
    public long getWordId() {
        return wordId;
    }

    /** @return мова, що вивчається */
    public Language getLanguage() {
        return language;
    }

    /** @return номер коробки */
    public int getBox() {
        return box;
    }

    /** @return кількість правильних відповідей */
    public int getCorrectCount() {
        return correctCount;
    }

    /** @return кількість помилок */
    public int getWrongCount() {
        return wrongCount;
    }

    /** @return час останнього повторення або null */
    public LocalDateTime getLastReviewedAt() {
        return lastReviewedAt;
    }
}
