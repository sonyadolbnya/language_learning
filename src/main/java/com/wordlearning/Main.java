package com.wordlearning;

import com.wordlearning.dao.CsvWordImporter;
import com.wordlearning.dao.Database;
import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.WordDao;
import com.wordlearning.model.UserProfile;
import com.wordlearning.service.DemoSeeder;
import com.wordlearning.ui.AppIcons;
import com.wordlearning.ui.I18n;
import com.wordlearning.ui.MainFrame;
import com.wordlearning.ui.QuickStartDialog;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;
import java.util.Optional;
import java.util.Random;

/** Точка входу: готує базу даних і показує майстер першого запуску або головне вікно. */
public final class Main {
    private Main() {
    }

    /**
     * Запускає застосунок.
     *
     * @param args аргументи командного рядка; {@code --demo} наповнює порожню базу демонстраційними даними
     */
    public static void main(String[] args) {
        AppContext ctx;
        try {
            ctx = openContext(args);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null, e.getMessage() == null ? e.toString() : e.getMessage(),
                    I18n.t("error.title"), JOptionPane.ERROR_MESSAGE, AppIcons.error(48));
            System.exit(1);
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // залишаємо стандартний вигляд, якщо системна тема недоступна
        }
        SwingUtilities.invokeLater(() -> start(ctx));
    }

    private static AppContext openContext(String[] args) {
        Database db = Database.openFile(Path.of("data", "words.db"));
        db.initSchema();
        new DirectionDao(db).ensureDirections();
        try (InputStream csv = Main.class.getResourceAsStream("/data/words.csv")) {
            new CsvWordImporter(new WordDao(db)).importIfEmpty(csv);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        AppContext ctx = AppContext.create(db, Clock.systemDefaultZone(), new Random());
        if (Arrays.asList(args).contains("--demo")) {
            new DemoSeeder(ctx).seedIfNoProfile();
        }
        return ctx;
    }

    private static void start(AppContext ctx) {
        Optional<UserProfile> profile = ctx.getProfileService().getProfile();
        if (profile.isPresent()) {
            I18n.setLanguage(profile.get().getUiLanguage());
            new MainFrame(ctx);
        } else {
            new QuickStartDialog(ctx, () -> {
                I18n.setLanguage(ctx.getProfileService().getProfile().orElseThrow().getUiLanguage());
                new MainFrame(ctx);
            });
        }
    }
}
