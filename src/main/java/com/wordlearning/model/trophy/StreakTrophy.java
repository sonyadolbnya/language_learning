package com.wordlearning.model.trophy;

/** Трофей за серію днів поспіль. */
public class StreakTrophy extends Trophy {
    private final int days;

    /**
     * Створює трофей.
     *
     * @param days порогове значення
     */
    public StreakTrophy(int days) {
        super("STREAK_" + days);
        this.days = days;
    }

    /**
     * Перевіряє умову трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    @Override
    public boolean isEarned(TrophyContext ctx) {
        return ctx.streakDays() >= days;
    }
}
