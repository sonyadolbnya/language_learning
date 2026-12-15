package com.wordlearning.model.trophy;

/** Трофей за тренування щонайменше двома мовами. */
public class PolyglotTrophy extends Trophy {
    /** Створює трофей. */
    public PolyglotTrophy() {
        super("POLYGLOT");
    }

    /**
     * Перевіряє умову трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    @Override
    public boolean isEarned(TrophyContext ctx) {
        return ctx.languagesWithFinishedSessions() >= 2;
    }
}
