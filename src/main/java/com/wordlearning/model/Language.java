package com.wordlearning.model;

/** Мова, яку можна вивчати або з якої перекладаємо. */
public enum Language {
    /** Англійська. */
    EN("English"),
    /** Українська. */
    UK("Українська"),
    /** Французька. */
    FR("Français"),
    /** Іспанська. */
    ES("Español"),
    /** Німецька. */
    DE("Deutsch");

    private final String nativeName;

    Language(String nativeName) {
        this.nativeName = nativeName;
    }

    /**
     * Повертає назву мови її власною мовою.
     *
     * @return власна назва мови (наприклад, "Français")
     */
    public String nativeName() {
        return nativeName;
    }
}
