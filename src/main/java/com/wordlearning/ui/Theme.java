package com.wordlearning.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import com.formdev.flatlaf.util.SystemInfo;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.util.Map;

/**
 * Оформлення застосунку в стилі macOS: тема FlatLaf, кольори, шрифти й готові елементи
 * (заголовки, кнопки, прокрутка), спільні для всіх екранів.
 */
public final class Theme {
    /** Акцентний колір (системний синій macOS). */
    public static final Color ACCENT = new Color(0x007AFF);
    /** Темніший акцентний колір для тексту на світлому тлі. */
    static final Color ACCENT_TEXT = new Color(0x0062CC);
    /** Світлий відтінок акцентного кольору для виділення. */
    static final Color ACCENT_TINT = new Color(0xDCEBFF);
    /** Тло бічної панелі. */
    static final Color SIDEBAR = new Color(0xECECEF);
    /** Лінія між бічною панеллю і вмістом. */
    static final Color SIDEBAR_EDGE = new Color(0xD9D9DE);
    /** Тло області вмісту. */
    static final Color CONTENT = new Color(0xF7F7F9);
    /** Тло карток. */
    static final Color CARD = Color.WHITE;
    /** Межа карток. */
    static final Color CARD_BORDER = new Color(0xE2E2E7);
    /** Тонкий розділювач рядків. */
    static final Color SEPARATOR = new Color(0xE8E8EC);
    /** Основний текст. */
    static final Color TEXT = new Color(0x1D1D1F);
    /** Другорядний текст. */
    static final Color TEXT_SECONDARY = new Color(0x6E6E73);
    /** Третьорядний (найблідіший) текст. */
    static final Color TEXT_TERTIARY = new Color(0xA1A1A6);
    /** Доріжка смуги прогресу. */
    static final Color TRACK = new Color(0xE5E5EA);
    /** Тло неактивних елементів (наприклад, незаповненого слота). */
    static final Color FILL = new Color(0xF2F2F5);
    /** Зелений текст правильної відповіді. */
    static final Color GOOD = new Color(0x1E7B34);
    /** Зелене тло правильної відповіді. */
    static final Color GOOD_BG = new Color(0xE2F6E7);
    /** Зелена межа правильної відповіді. */
    static final Color GOOD_EDGE = new Color(0x34C759);
    /** Червоний текст помилки. */
    static final Color BAD = new Color(0xC4161C);
    /** Червоне тло помилки. */
    static final Color BAD_BG = new Color(0xFDE8E8);
    /** Червона межа помилки. */
    static final Color BAD_EDGE = new Color(0xFF3B30);

    /** Радіус заокруглення карток. */
    static final int ARC = 14;
    /** Відступ вмісту екрана від країв. */
    static final int PAD = 28;

    private Theme() {
    }

    /**
     * Вмикає світлу тему FlatLaf у стилі macOS і налаштовує акцентний колір та стилі кнопок.
     * Викликається один раз до створення будь-яких компонентів Swing.
     */
    public static void install() {
        if (SystemInfo.isMacOS) {
            // світла тема застосунку: заголовок вікна теж світлий, навіть якщо в системі темний режим
            System.setProperty("apple.awt.application.appearance", "NSAppearanceNameAqua");
        }
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#007AFF"));
        FlatMacLightLaf.setup();
        UIManager.put("Panel.background", CONTENT);
        UIManager.put("OptionPane.background", CONTENT);
        UIManager.put("ScrollPane.smoothScrolling", true);
        UIManager.put("ProgressBar.arc", 999);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("[style]Button.primary",
                "background: #007AFF; foreground: #FFFFFF; borderColor: #007AFF; focusedBorderColor: #007AFF;"
                        + " hoverBackground: #1A87FF; pressedBackground: #0062CC; hoverBorderColor: #1A87FF;"
                        + " pressedBorderColor: #0062CC; disabledBackground: #A9CFFF; disabledBorderColor: #A9CFFF;"
                        + " disabledText: #FFFFFF; font: bold");
    }

    /**
     * Повертає шрифт інтерфейсу заданого розміру і накреслення.
     *
     * @param size  розмір у пунктах
     * @param style накреслення ({@link Font#PLAIN} або {@link Font#BOLD})
     * @return шрифт на основі системного шрифту теми
     */
    static Font font(float size, int style) {
        Font base = UIManager.getFont("Label.font");
        if (base == null) {
            base = new JLabel().getFont();
        }
        return base.deriveFont(style, size);
    }

    /**
     * Створює мітку з заданим шрифтом і кольором.
     *
     * @param text  текст
     * @param size  розмір шрифту
     * @param style накреслення
     * @param color колір тексту
     * @return мітка
     */
    static JLabel label(String text, float size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(size, style));
        l.setForeground(color);
        return l;
    }

    /**
     * Створює великий заголовок екрана.
     *
     * @param text текст заголовка
     * @return мітка
     */
    static JLabel title(String text) {
        return label(text, 26f, Font.BOLD, TEXT);
    }

    /**
     * Створює заголовок розділу всередині екрана.
     *
     * @param text текст
     * @return мітка
     */
    static JLabel sectionTitle(String text) {
        return label(text, 15f, Font.BOLD, TEXT);
    }

    /**
     * Створює сіру другорядну мітку.
     *
     * @param text текст
     * @return мітка
     */
    static JLabel secondary(String text) {
        return label(text, 13f, Font.PLAIN, TEXT_SECONDARY);
    }

    /**
     * Створює основну (акцентну) кнопку.
     *
     * @param text напис
     * @return кнопка
     */
    static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE_CLASS, "primary");
        b.putClientProperty(FlatClientProperties.STYLE, "margin: 5,18,5,18");
        return b;
    }

    /**
     * Створює звичайну (другорядну) кнопку.
     *
     * @param text напис
     * @return кнопка
     */
    static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, "margin: 5,18,5,18");
        return b;
    }

    /**
     * Загортає вміст у прокрутку без рамки: вміст завжди займає ширину вікна, гортається лише вертикально.
     *
     * @param view вміст
     * @return панель прокрутки
     */
    static JScrollPane scroll(JComponent view) {
        TrackingPanel holder = new TrackingPanel();
        holder.add(view);
        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE,
                "track: #F7F7F9; width: 11; thumbInsets: 2,3,2,2");
        scroll.getViewport().setBackground(CONTENT);
        scroll.setBackground(CONTENT);
        return scroll;
    }

    /**
     * Створює мітку по центру.
     *
     * @param text  текст
     * @param size  розмір шрифту
     * @param style накреслення
     * @param color колір
     * @return мітка з центруванням тексту
     */
    static JLabel centered(String text, float size, int style, Color color) {
        JLabel l = label(text, size, style, color);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }
}
