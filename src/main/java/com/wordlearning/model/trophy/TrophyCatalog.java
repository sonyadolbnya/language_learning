package com.wordlearning.model.trophy;

import java.util.List;
import java.util.Optional;

/** Каталог усіх трофеїв застосунку. */
public final class TrophyCatalog {
    private static final List<Trophy> ALL = List.of(
            new FirstStepTrophy(),
            new WordsLearnedTrophy(10),
            new WordsLearnedTrophy(50),
            new WordsLearnedTrophy(100),
            new PerfectSessionTrophy(),
            new StreakTrophy(3),
            new StreakTrophy(7),
            new NewLevelTrophy(),
            new MasterTrophy(),
            new EruditeTrophy(),
            new PolyglotTrophy());

    private TrophyCatalog() {
    }

    /**
     * Повертає всі трофеї у фіксованому порядку.
     *
     * @return незмінний список із 11 трофеїв
     */
    public static List<Trophy> all() {
        return ALL;
    }

    /**
     * Шукає трофей за кодом.
     *
     * @param code код трофея
     * @return трофей або порожній {@code Optional}
     */
    public static Optional<Trophy> byCode(String code) {
        return ALL.stream().filter(t -> t.getCode().equals(code)).findFirst();
    }
}
