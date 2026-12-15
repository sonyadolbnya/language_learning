package com.wordlearning.model;

import java.util.Locale;

/** Мова інтерфейсу застосунку. */
public enum UiLanguage {
    /** Український інтерфейс. */
    UK(Locale.of("uk")),
    /** Англійський інтерфейс. */
    EN(Locale.ENGLISH);

    private final Locale locale;

    UiLanguage(Locale locale) {
        this.locale = locale;
    }

    /**
     * Повертає локаль, що відповідає мові інтерфейсу.
     *
     * @return локаль мови інтерфейсу
     */
    public Locale locale() {
        return locale;
    }
}
