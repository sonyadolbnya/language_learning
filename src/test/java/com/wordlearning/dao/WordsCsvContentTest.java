package com.wordlearning.dao;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Word;
import com.wordlearning.model.exercise.TextNormalizer;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Перевіряє вміст вбудованого файлу словника {@code /data/words.csv}. */
class WordsCsvContentTest {

    private static List<Word> load() {
        return CsvWordImporter.parse(WordsCsvContentTest.class.getResourceAsStream("/data/words.csv"));
    }

    @Test
    void exactly180Words() {
        assertEquals(180, load().size());
    }

    @Test
    void tenWordsPerDirectionAndLevel() {
        var counts = load().stream().collect(Collectors.groupingBy(
            w -> w.getDirection() + "/" + w.getLevel(), Collectors.counting()));
        assertEquals(18, counts.size());
        counts.values().forEach(c -> assertEquals(10L, c));
    }

    @Test
    void noDuplicateTranslationsWithinDirection() {
        var words = load();
        for (var d : Direction.values()) {
            for (var l : Language.values()) {
                var texts = words.stream().filter(w -> w.getDirection() == d)
                    .map(w -> TextNormalizer.normalize(w.text(l), l)).toList();
                assertEquals(texts.size(), new HashSet<>(texts).size(), d + "/" + l);
            }
        }
    }

    @Test
    void onlyAsciiApostrophe() {
        load().forEach(w -> Arrays.stream(Language.values()).forEach(l ->
            assertFalse(w.text(l).matches(".*[’ʼ].*"), w.text(l))));
    }
}
