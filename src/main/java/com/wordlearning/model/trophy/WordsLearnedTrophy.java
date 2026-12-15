package com.wordlearning.model.trophy;

/** Трофей за кількість засвоєних слів. */
public class WordsLearnedTrophy extends Trophy {
    private final int n;

    /**
     * Створює трофей.
     *
     * @param n порогове значення
     */
    public WordsLearnedTrophy(int n) {
        super("WORDS_" + n);
        this.n = n;
    }

    /**
     * Перевіряє умову трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    @Override
    public boolean isEarned(TrophyContext ctx) {
        return ctx.learnedWordsTotal() >= n;
    }
}
