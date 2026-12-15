package com.wordlearning.dao;

import com.wordlearning.TestSupport;
import com.wordlearning.model.Language;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvWordImporterTest {
    static final String ONE = "direction;level;en;uk;fr;es;de\nDAILY;1;apple;яблуко;la pomme;la manzana;der Apfel\n";

    @Test
    void parsesValidCsv() {
        var words = CsvWordImporter.parse(new ByteArrayInputStream(ONE.getBytes(UTF_8)));
        assertEquals(1, words.size());
        assertEquals("der Apfel", words.get(0).text(Language.DE));
        assertEquals("яблуко", words.get(0).text(Language.UK));
    }

    @Test
    void reportsLineOfBadRow() {
        var csv = "direction;level;en;uk;fr;es;de\nDAILY;9;a;b;c;d;e\n";
        var ex = assertThrows(IllegalArgumentException.class,
                () -> CsvWordImporter.parse(new ByteArrayInputStream(csv.getBytes(UTF_8))));
        assertTrue(ex.getMessage().startsWith("line 2"));
    }

    @Test
    void rejectsWrongFieldCount() {
        var csv = "direction;level;en;uk;fr;es;de\nDAILY;1;a;b\n";
        var ex = assertThrows(IllegalArgumentException.class,
                () -> CsvWordImporter.parse(new ByteArrayInputStream(csv.getBytes(UTF_8))));
        assertTrue(ex.getMessage().startsWith("line 2"));
    }

    @Test
    void importOnlyWhenEmpty() {
        try (var db = TestSupport.freshDb()) {
            var importer = new CsvWordImporter(new WordDao(db));
            assertEquals(1, importer.importIfEmpty(new ByteArrayInputStream(ONE.getBytes(UTF_8))));
            assertEquals(0, importer.importIfEmpty(new ByteArrayInputStream(ONE.getBytes(UTF_8))));
        }
    }

    @Test
    void insertedWordsGetIds() {
        try (var db = TestSupport.freshDb()) {
            var words = TestSupport.seed(db);
            assertEquals(180, words.size());
            assertTrue(words.stream().allMatch(w -> w.getId() > 0));
            assertEquals(180, new WordDao(db).findAll().size());
        }
    }
}
