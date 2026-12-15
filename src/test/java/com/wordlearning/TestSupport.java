package com.wordlearning;

import com.wordlearning.dao.Database;
import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.Word;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Спільні допоміжні засоби для тестів. */
public final class TestSupport {
    private TestSupport() {
    }

    /**
     * Створює свіжу базу в пам'яті зі схемою та напрямками.
     *
     * @return готова база
     */
    public static Database freshDb() {
        Database db = Database.inMemory();
        db.initSchema();
        new DirectionDao(db).ensureDirections();
        return db;
    }

    /**
     * Будує 180 синтетичних слів: по 10 для кожної пари (напрямок, рівень).
     *
     * @return слова з id = 0
     */
    public static List<Word> syntheticWords() {
        List<Word> words = new ArrayList<>();
        for (Direction d : Direction.values()) {
            for (Level l : Level.values()) {
                for (int i = 1; i <= 10; i++) {
                    Map<Language, String> texts = new EnumMap<>(Language.class);
                    for (Language lang : Language.values()) {
                        texts.put(lang, lang.name().toLowerCase() + "-" + d.name() + "-" + l.number() + "-" + i);
                    }
                    words.add(new Word(0, d, l, texts));
                }
            }
        }
        return words;
    }

    /**
     * Вставляє синтетичні слова в базу.
     *
     * @param db база даних
     * @return слова з проставленими id
     */
    public static List<Word> seed(Database db) {
        List<Word> words = syntheticWords();
        new WordDao(db).insertAll(words);
        return words;
    }
}
