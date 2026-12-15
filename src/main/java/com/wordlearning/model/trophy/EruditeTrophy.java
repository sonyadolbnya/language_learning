package com.wordlearning.model.trophy;

/** Трофей за відповіді в усіх 6 напрямах. */
public class EruditeTrophy extends Trophy {
    /** Створює трофей. */
    public EruditeTrophy() {
        super("ERUDITE");
    }

    /**
     * Перевіряє умову трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    @Override
    public boolean isEarned(TrophyContext ctx) {
        return ctx.directionsWithAnswers() >= 6;
    }
}
