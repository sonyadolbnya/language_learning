package com.wordlearning.model.exercise;

import static org.junit.jupiter.api.Assertions.*;

import com.wordlearning.model.Language;
import org.junit.jupiter.api.Test;

class TextNormalizerTest {
    @Test void ignoresCaseSpacesAndDiacritics() {
        assertTrue(TextNormalizer.matches("  CAFE ", "le café", Language.FR));
        assertTrue(TextNormalizer.matches("nino", "el niño", Language.ES));
    }

    @Test void articleOptionalButWrongArticleRejected() {
        assertTrue(TextNormalizer.matches("Apfel", "der Apfel", Language.DE));
        assertTrue(TextNormalizer.matches("der apfel", "der Apfel", Language.DE));
        assertFalse(TextNormalizer.matches("die Apfel", "der Apfel", Language.DE));
        assertTrue(TextNormalizer.matches("eau", "l'eau", Language.FR));
    }

    @Test void cyrillicKeepsLetters() {
        assertTrue(TextNormalizer.matches("Їжа", "їжа", Language.UK));
        assertFalse(TextNormalizer.matches("іжа", "їжа", Language.UK));
        assertFalse(TextNormalizer.matches("краи", "край", Language.UK));
    }

    @Test void apostropheVariantsAreEqual() {
        assertTrue(TextNormalizer.matches("м’ясо", "м'ясо", Language.UK));
        assertTrue(TextNormalizer.matches("lʼeau", "l'eau", Language.FR));
    }

    @Test void emptyInputNeverMatches() {
        assertFalse(TextNormalizer.matches("   ", "apple", Language.EN));
        assertFalse(TextNormalizer.matches(null, "apple", Language.EN));
    }

    @Test void ligaturesAndEszettAreExpanded() {
        assertTrue(TextNormalizer.matches("l'oeuf", "l'œuf", Language.FR));
        assertTrue(TextNormalizer.matches("l'œuf", "l'oeuf", Language.FR));
        assertTrue(TextNormalizer.matches("strasse", "Straße", Language.DE));
        assertTrue(TextNormalizer.matches("Straße", "strasse", Language.DE));
    }
}
