package com.wordlearning.service;

import com.wordlearning.model.Direction;
import com.wordlearning.model.Level;
import com.wordlearning.model.trophy.Trophy;
import com.wordlearning.model.trophy.TrophyCatalog;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppEventsTest {
    @Test
    void listenersNotified() {
        AppEvents events = new AppEvents();
        List<String> log = new ArrayList<>();
        Trophy trophy = TrophyCatalog.all().get(0);
        AppListener l = new AppListener() {
            @Override public void onProgressChanged() { log.add("progress"); }
            @Override public void onLevelUnlocked(Direction d, Level lv) { log.add("level " + d + " " + lv); }
            @Override public void onTrophyEarned(Trophy t) { log.add("trophy " + t.getCode()); }
        };
        events.addListener(l);
        events.fireProgressChanged();
        events.fireLevelUnlocked(Direction.FUN, Level.INTERMEDIATE);
        events.fireTrophyEarned(trophy);
        assertEquals(List.of("progress", "level FUN INTERMEDIATE", "trophy " + trophy.getCode()), log);

        events.removeListener(l);
        events.fireProgressChanged();
        assertEquals(3, log.size());
    }
}
