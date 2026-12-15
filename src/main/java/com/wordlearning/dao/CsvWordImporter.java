package com.wordlearning.dao;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Імпорт словника зі CSV-файлу (UTF-8, розділювач «;»). */
public class CsvWordImporter {
    private static final String HEADER = "direction;level;en;uk;fr;es;de";

    private final WordDao wordDao;

    /**
     * Створює імпортер.
     *
     * @param wordDao DAO слів, куди вставляються дані
     */
    public CsvWordImporter(WordDao wordDao) {
        this.wordDao = wordDao;
    }

    /**
     * Розбирає CSV у список слів з {@code id = 0}.
     *
     * @param csv потік CSV (UTF-8) із заголовком {@code direction;level;en;uk;fr;es;de}
     * @return список слів
     * @throws IllegalArgumentException з повідомленням {@code "line N: ..."} при помилці у рядку
     */
    public static List<Word> parse(InputStream csv) {
        List<Word> words = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(csv, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header != null && header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }
            if (header == null || !header.trim().equals(HEADER)) {
                throw new IllegalArgumentException("line 1: expected header " + HEADER);
            }
            String line;
            int lineNo = 1;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) {
                    continue;
                }
                words.add(parseLine(line, lineNo));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return words;
    }

    private static Word parseLine(String line, int lineNo) {
        String[] parts = line.split(";", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("line " + lineNo + ": expected 7 fields but found " + parts.length);
        }
        try {
            Direction direction = Direction.valueOf(parts[0].trim());
            Level level = Level.of(Integer.parseInt(parts[1].trim()));
            Map<Language, String> texts = new EnumMap<>(Language.class);
            Language[] langs = {Language.EN, Language.UK, Language.FR, Language.ES, Language.DE};
            for (int i = 0; i < langs.length; i++) {
                texts.put(langs[i], parts[i + 2].trim());
            }
            return new Word(0, direction, level, texts);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("line " + lineNo + ": " + e.getMessage(), e);
        }
    }

    /**
     * Імпортує слова, лише якщо таблиця слів порожня.
     *
     * @param csv потік CSV
     * @return кількість доданих слів (0, якщо слова вже є)
     */
    public int importIfEmpty(InputStream csv) {
        if (wordDao.count() > 0) {
            return 0;
        }
        List<Word> words = parse(csv);
        wordDao.insertAll(words);
        return words.size();
    }
}
