package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.trophy.Trophy;
import com.wordlearning.service.AppListener;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Головне вікно застосунку з вкладками. */
public class MainFrame extends JFrame implements AppListener {
    private static MainFrame current;

    private final AppContext ctx;
    private final HomePanel homePanel;
    private final TrophiesPanel trophiesPanel;
    private final StatsPanel statsPanel;
    private final ProfilePanel profilePanel;

    /**
     * Створює і показує головне вікно.
     *
     * @param ctx контейнер застосунку
     */
    public MainFrame(AppContext ctx) {
        super(I18n.t("app.title"));
        this.ctx = ctx;
        this.homePanel = new HomePanel(ctx, this::startLearning);
        this.trophiesPanel = new TrophiesPanel(ctx);
        this.statsPanel = new StatsPanel(ctx);
        this.profilePanel = new ProfilePanel(ctx, () -> recreate(ctx));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab(I18n.t("nav.home"), homePanel);
        tabs.addTab(I18n.t("nav.trophies"), trophiesPanel);
        tabs.addTab(I18n.t("nav.stats"), statsPanel);
        tabs.addTab(I18n.t("nav.profile"), profilePanel);
        setContentPane(tabs);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppIcons.installAppIcon(this);
        setMinimumSize(new Dimension(760, 540));
        setSize(900, 620);
        setLocationRelativeTo(null);
        ctx.getEvents().addListener(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                ctx.getEvents().removeListener(MainFrame.this);
            }
        });
        current = this;
        setVisible(true);
    }

    /**
     * Запускає тренування напрямку: вибір режиму, потім вікно тренування.
     *
     * @param direction обраний напрямок
     */
    private void startLearning(Direction direction) {
        ModeChooserDialog.choose(this)
                .ifPresent(mode -> new TrainingDialog(this, ctx, direction, mode).setVisible(true));
    }

    @Override
    public void onProgressChanged() {
        refreshAll();
    }

    /** Оновлює всі вкладки за актуальними даними. */
    public void refreshAll() {
        homePanel.refresh();
        trophiesPanel.refresh();
        statsPanel.refresh();
        profilePanel.refresh();
    }

    @Override
    public void onTrophyEarned(Trophy t) {
        trophiesPanel.refresh();
    }

    /**
     * Закриває поточне головне вікно і відкриває нове (наприклад, після зміни мови інтерфейсу).
     *
     * @param ctx контейнер застосунку
     */
    public static void recreate(AppContext ctx) {
        MainFrame old = current;
        new MainFrame(ctx);
        if (old != null) {
            old.dispose();
        }
    }
}
