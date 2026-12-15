package com.wordlearning.ui;

import com.wordlearning.model.UiLanguage;

import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/** Локалізація інтерфейсу: пошук підписів у ресурсних файлах за поточною мовою. */
public final class I18n {
    private static final String BUNDLE_NAME = "i18n.messages";
    private static final ResourceBundle.Control CONTROL =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private static UiLanguage language = UiLanguage.UK;
    private static ResourceBundle bundle = load(language);

    private I18n() {
    }

    private static ResourceBundle load(UiLanguage lang) {
        return ResourceBundle.getBundle(BUNDLE_NAME, lang.locale(), CONTROL);
    }

    /**
     * Встановлює мову інтерфейсу.
     *
     * @param lang нова мова інтерфейсу
     */
    public static void setLanguage(UiLanguage lang) {
        language = lang;
        bundle = load(lang);
    }

    /**
     * Повертає поточну мову інтерфейсу.
     *
     * @return поточна мова
     */
    public static UiLanguage getLanguage() {
        return language;
    }

    /**
     * Повертає локалізований текст за ключем.
     * Якщо передано аргументи, текст форматується через {@link MessageFormat}
     * (апострофи в таких текстах подвоюються). Без аргументів текст повертається як є.
     *
     * @param key  ключ підпису
     * @param args аргументи підстановки {0}, {1}, ...
     * @return текст або {@code "!ключ!"}, якщо ключа немає
     */
    public static String t(String key, Object... args) {
        String pattern;
        try {
            pattern = bundle.getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
        if (args == null || args.length == 0) {
            return pattern;
        }
        return new MessageFormat(pattern, language.locale()).format(args);
    }
}
