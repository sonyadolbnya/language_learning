package com.wordlearning.ui;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Level;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.exercise.ExerciseType;
import com.wordlearning.model.trophy.TrophyCatalog;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Тести локалізації. */
class I18nTest {
    @AfterEach
    void reset() {
        I18n.setLanguage(UiLanguage.UK);
    }

    private static Properties load(String lang) throws IOException {
        Properties p = new Properties();
        try (InputStream in = I18nTest.class.getResourceAsStream("/i18n/messages_" + lang + ".properties");
             InputStreamReader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            p.load(r);
        }
        return p;
    }

    @Test
    void bundlesHaveSameKeys() throws IOException {
        assertEquals(load("uk").stringPropertyNames(), load("en").stringPropertyNames());
    }

    @Test
    void allEnumAndTrophyKeysPresent() {
        for (UiLanguage lang : UiLanguage.values()) {
            I18n.setLanguage(lang);
            for (var d : Direction.values()) {
                assertFalse(I18n.t(d.i18nKey()).startsWith("!"));
            }
            for (var l : Level.values()) {
                assertFalse(I18n.t(l.i18nKey()).startsWith("!"));
            }
            for (var m : ExerciseType.values()) {
                assertFalse(I18n.t(m.i18nKey()).startsWith("!"));
            }
            for (var t : TrophyCatalog.all()) {
                assertFalse(I18n.t(t.nameKey()).startsWith("!"));
                assertFalse(I18n.t(t.conditionKey()).startsWith("!"));
            }
            for (String key : new String[] {"error.name.empty", "error.name.tooLong", "error.age.range",
                "error.languages.same", "error.featured.min", "app.title"}) {
                assertFalse(I18n.t(key).startsWith("!"));
            }
        }
    }

    @Test
    void ukrainianIsUtf8() {
        I18n.setLanguage(UiLanguage.UK);
        assertEquals("Подорожі", I18n.t("direction.TRAVEL"));
        assertEquals("Спорт і здоров'я", I18n.t("direction.HEALTH"));
    }

    @Test
    void missingKeyAndLanguageSwitch() {
        assertEquals("!no.such!", I18n.t("no.such"));
        I18n.setLanguage(UiLanguage.EN);
        assertEquals(UiLanguage.EN, I18n.getLanguage());
        assertEquals("Travel", I18n.t("direction.TRAVEL"));
    }

    @Test
    void doubledApostropheOnlyInValuesWithArguments() throws IOException {
        for (String lang : new String[] {"uk", "en"}) {
            Properties p = load(lang);
            for (String key : p.stringPropertyNames()) {
                String v = p.getProperty(key);
                if (!v.contains("{")) {
                    assertFalse(v.contains("''"), lang + ": " + key);
                }
            }
        }
    }
}
