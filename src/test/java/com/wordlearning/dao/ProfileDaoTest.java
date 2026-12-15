package com.wordlearning.dao;

import com.wordlearning.TestSupport;
import com.wordlearning.model.Language;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.UserProfile;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfileDaoTest {
    @Test
    void profileRoundTrip() throws Exception {
        try (var db = TestSupport.freshDb()) {
            var dao = new ProfileDao(db);
            assertTrue(dao.find().isEmpty());
            LocalDateTime created = LocalDateTime.of(2026, 12, 15, 10, 30);
            dao.save(new UserProfile(0, "Оля", 15, UiLanguage.UK, Language.UK, Language.EN, created));
            UserProfile p = dao.find().orElseThrow();
            assertEquals(1, p.getId());
            assertEquals("Оля", p.getName());
            assertEquals(15, p.getAge());
            assertEquals(UiLanguage.UK, p.getUiLanguage());
            assertEquals(Language.UK, p.getNativeLanguage());
            assertEquals(Language.EN, p.getTargetLanguage());
            assertEquals(created, p.getCreatedAt());

            dao.save(new UserProfile(0, "Іван", 20, UiLanguage.EN, Language.EN, Language.FR, created));
            assertEquals("Іван", dao.find().orElseThrow().getName());
            assertEquals(Language.FR, dao.find().orElseThrow().getTargetLanguage());
            try (var st = db.connection().createStatement();
                 ResultSet rs = st.executeQuery("SELECT count(*) FROM profile")) {
                assertEquals(1, rs.getInt(1));
            }
        }
    }
}
