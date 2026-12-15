package com.wordlearning.model.trophy;

/** Трофей за відкриття другого рівня. */
public class NewLevelTrophy extends Trophy {
    /** Створює трофей. */
    public NewLevelTrophy() {
        super("NEW_LEVEL");
    }

    /**
     * Перевіряє умову трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    @Override
    public boolean isEarned(TrophyContext ctx) {
        return ctx.maxUnlockedLevel() >= 2;
    }
}
