package com.wordlearning.model.trophy;

/** Трофей за перше завершене тренування. */
public class FirstStepTrophy extends Trophy {
    /** Створює трофей. */
    public FirstStepTrophy() {
        super("FIRST_STEP");
    }

    /**
     * Перевіряє умову трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    @Override
    public boolean isEarned(TrophyContext ctx) {
        return ctx.finishedSessions() >= 1;
    }
}
