package com.wordlearning.model;

/** Мова, яку можна вивчати або з якої перекладаємо. */
public enum Language {
    EN("English"),
    UK("Українська"),
    FR("Français"),
    ES("Español"),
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
