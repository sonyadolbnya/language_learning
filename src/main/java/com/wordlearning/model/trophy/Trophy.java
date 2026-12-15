package com.wordlearning.model.trophy;

/** Базовий трофей: код, ключі локалізації та умова отримання. */
public abstract class Trophy {
    private final String code;

    /**
     * Створює трофей.
     *
     * @param code унікальний код трофея
     */
    protected Trophy(String code) {
        this.code = code;
    }

    /**
     * Повертає код трофея.
     *
     * @return унікальний код
     */
    public String getCode() {
        return code;
    }

    /**
     * Повертає ключ локалізованої назви.
     *
     * @return ключ вигляду {@code trophy.<code>.name}
     */
    public String nameKey() {
        return "trophy." + code + ".name";
    }

    /**
     * Повертає ключ локалізованої умови.
     *
     * @return ключ вигляду {@code trophy.<code>.condition}
     */
    public String conditionKey() {
        return "trophy." + code + ".condition";
    }

    /**
     * Перевіряє, чи виконана умова трофея.
     *
     * @param ctx знімок статистики користувача
     * @return {@code true}, якщо трофей заслужено
     */
    public abstract boolean isEarned(TrophyContext ctx);
}
