package com.wordlearning.model.trophy;

/** Трофей за повне засвоєння одного напряму. */
public class MasterTrophy extends Trophy {
    /** Створює трофей. */
    public MasterTrophy() {
        super("MASTER");
    }

    /**
     * Перевіряє умову трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    @Override
    public boolean isEarned(TrophyContext ctx) {
        return ctx.anyDirectionMastered();
    }
}
