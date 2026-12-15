package com.wordlearning.model.trophy;

/** Трофей за тренування без помилок. */
public class PerfectSessionTrophy extends Trophy {
    /** Створює трофей. */
    public PerfectSessionTrophy() {
        super("PERFECT");
    }

    /**
     * Перевіряє умову трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    @Override
    public boolean isEarned(TrophyContext ctx) {
        return ctx.lastSessionPerfect();
    }
}
