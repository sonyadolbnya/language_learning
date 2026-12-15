package com.wordlearning.ui;

import com.formdev.flatlaf.util.SystemInfo;
import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.trophy.Trophy;
import com.wordlearning.service.AppListener;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Головне вікно застосунку: бічна панель розділів ліворуч і вміст обраного розділу праворуч. */
public class MainFrame extends JFrame implements AppListener {
    /** Ключ розділу «Головна». */
    static final String HOME = "home";
    /** Ключ розділу «Трофеї». */
    static final String TROPHIES = "trophies";
    /** Ключ розділу «Статистика». */
    static final String STATS = "stats";
    /** Ключ розділу «Профіль». */
    static final String PROFILE = "profile";

    private static MainFrame current;

    private final AppContext ctx;
    private final HomePanel homePanel;
    private final TrophiesPanel trophiesPanel;
    private final StatsPanel statsPanel;
    private final ProfilePanel profilePanel;
    private final Sidebar sidebar;
    private final JPanel content = new JPanel(new CardLayout());
    private String section = HOME;

    /**
     * Створює і показує головне вікно.
     *
     * @param ctx контейнер застосунку
     */
    public MainFrame(AppContext ctx) {
        this(ctx, true);
    }

    /**
     * Створює головне вікно.
     *
     * @param ctx  контейнер застосунку
     * @param show чи показати вікно одразу (без показу — для тестів і знімків екрана)
     */
    MainFrame(AppContext ctx, boolean show) {
        super(I18n.t("app.title"));
        this.ctx = ctx;
        this.homePanel = new HomePanel(ctx, this::startLearning);
        this.trophiesPanel = new TrophiesPanel(ctx);
        this.statsPanel = new StatsPanel(ctx);
        this.profilePanel = new ProfilePanel(ctx, () -> recreate(ctx));

        content.add(homePanel, HOME);
        content.add(trophiesPanel, TROPHIES);
        content.add(statsPanel, STATS);
        content.add(profilePanel, PROFILE);

        sidebar = new Sidebar(this::showSection);
        sidebar.addItem(HOME, I18n.t("nav.home"), AppIcons.Glyph.HOME);
        sidebar.addItem(TROPHIES, I18n.t("nav.trophies"), AppIcons.Glyph.TROPHY);
        sidebar.addItem(STATS, I18n.t("nav.stats"), AppIcons.Glyph.CHART);
        sidebar.addItem(PROFILE, I18n.t("nav.profile"), AppIcons.Glyph.PERSON);
        sidebar.select(HOME);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        if (SystemInfo.isMacFullWindowContentSupported) {
            // єдиний прозорий заголовок: кнопки вікна лежать поверх бічної панелі, як у застосунках macOS
            getRootPane().putClientProperty("apple.awt.fullWindowContent", true);
            getRootPane().putClientProperty("apple.awt.transparentTitleBar", true);
            getRootPane().putClientProperty("apple.awt.windowTitleVisible", false);
        }

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppIcons.installAppIcon(this);
        setMinimumSize(new Dimension(820, 560));
        setSize(980, 660);
        setLocationRelativeTo(null);
        ctx.getEvents().addListener(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                ctx.getEvents().removeListener(MainFrame.this);
            }
        });
        current = this;
        if (show) {
            setVisible(true);
        }
    }

    /**
     * Показує розділ і позначає його в бічній панелі.
     *
     * @param key ключ розділу ({@link #HOME}, {@link #TROPHIES}, {@link #STATS} або {@link #PROFILE})
     */
    void showSection(String key) {
        section = key;
        sidebar.select(key);
        ((CardLayout) content.getLayout()).show(content, key);
    }

    /**
     * Повертає ключ розділу, який зараз показано.
     *
     * @return ключ розділу
     */
    String currentSection() {
        return section;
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

    /** Оновлює всі розділи за актуальними даними. */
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
     * Нове вікно стає на місце старого і показує той самий розділ.
     *
     * @param ctx контейнер застосунку
     */
    public static void recreate(AppContext ctx) {
        MainFrame old = current;
        MainFrame created = new MainFrame(ctx, false);
        if (old != null) {
            created.setBounds(old.getBounds());
            created.showSection(old.currentSection());
        }
        created.setVisible(true);
        if (old != null) {
            old.dispose();
        }
    }
}
