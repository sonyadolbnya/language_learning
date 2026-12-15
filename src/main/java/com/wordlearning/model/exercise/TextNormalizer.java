package com.wordlearning.model.exercise;

import com.wordlearning.model.Language;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/** Нормалізація тексту відповіді для порівняння з еталоном. */
public final class TextNormalizer {
    private TextNormalizer() {
    }

    /**
     * Нормалізує рядок: замінює апострофи, переводить у нижній регістр, прибирає зайві
     * пробіли та (для всіх мов, окрім української) діакритику.
     *
     * @param s    вхідний рядок (може бути null)
     * @param lang мова рядка
     * @return нормалізований рядок; порожній, якщо вхід null
     */
    public static String normalize(String s, Language lang) {
        if (s == null) {
            return "";
        }
        String r = s.replace('’', '\'').replace('ʼ', '\'').toLowerCase(Locale.ROOT)
                .replace("œ", "oe").replace("æ", "ae").replace("ß", "ss");
        r = r.trim().replaceAll("\\s+", " ");
        if (lang != Language.UK) {
            r = Normalizer.normalize(r, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        }
        return r;
    }

    /**
     * Прибирає початковий артикль із нормалізованого рядка.
     *
     * @param normalized нормалізований рядок
     * @param lang       мова рядка
     * @return рядок без артикля, або без змін, якщо артикля немає
     */
    public static String stripArticle(String normalized, Language lang) {
        for (String article : articles(lang)) {
            if (normalized.startsWith(article) && normalized.length() > article.length()) {
                return normalized.substring(article.length());
            }
        }
        return normalized;
    }

    /**
     * Перевіряє, чи відповідь збігається з еталоном (артикль у відповіді необов'язковий).
     *
     * @param input    відповідь користувача
     * @param expected еталонний текст
     * @param lang     мова еталона
     * @return {@code true}, якщо відповідь правильна; порожня відповідь завжди хибна
     */
    public static boolean matches(String input, String expected, Language lang) {
        String in = normalize(input, lang);
        if (in.isEmpty()) {
            return false;
        }
        String exp = normalize(expected, lang);
        return in.equals(exp) || in.equals(stripArticle(exp, lang));
    }

    private static List<String> articles(Language lang) {
        return switch (lang) {
            case DE -> List.of("der ", "die ", "das ");
            case FR -> List.of("le ", "la ", "les ", "l'");
            case ES -> List.of("el ", "la ", "los ", "las ");
            case EN -> List.of("the ", "to ");
            case UK -> List.of();
        };
    }
}
