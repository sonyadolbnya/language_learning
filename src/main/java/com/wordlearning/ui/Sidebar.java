package com.wordlearning.ui;

import com.formdev.flatlaf.util.SystemInfo;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Бічна панель головного вікна: назва застосунку і пункти розділів зі значками. */
class Sidebar extends JPanel {
    /** Ширина бічної панелі. */
    static final int WIDTH = 212;

    private final Map<String, Item> items = new LinkedHashMap<>();
    private final ButtonGroup group = new ButtonGroup();
    private final JPanel list = new JPanel();
    private final Consumer<String> onSelect;

    /**
     * Створює бічну панель.
     *
     * @param onSelect дія при виборі розділу (отримує ключ розділу)
     */
    Sidebar(Consumer<String> onSelect) {
        this.onSelect = onSelect;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.SIDEBAR);
        // на macOS вміст заходить під прозорий заголовок вікна: зверху лишаємо місце для кнопок вікна
        int top = SystemInfo.isMacFullWindowContentSupported ? 48 : 18;
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.SIDEBAR_EDGE),
                BorderFactory.createEmptyBorder(top, 10, 14, 10)));

        WrapLabel title = new WrapLabel(I18n.t("app.title"), Theme.font(13f, Font.BOLD), Theme.TEXT, false, 132);
        JPanel name = new JPanel(new java.awt.BorderLayout(9, 0));
        name.setOpaque(false);
        JLabel medal = new JLabel(AppIcons.star(26));
        medal.setVerticalAlignment(JLabel.TOP);
        name.add(medal, java.awt.BorderLayout.WEST);
        name.add(title, java.awt.BorderLayout.CENTER);
        name.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
        name.setAlignmentX(LEFT_ALIGNMENT);
        name.setMaximumSize(new Dimension(WIDTH, name.getPreferredSize().height));
        add(name);
        add(Box.createVerticalStrut(20));

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setAlignmentX(LEFT_ALIGNMENT);
        add(list);
        add(Box.createVerticalGlue());
    }

    /**
     * Додає пункт розділу.
     *
     * @param key   ключ розділу
     * @param text  підпис
     * @param glyph значок
     */
    void addItem(String key, String text, AppIcons.Glyph glyph) {
        Item item = new Item(text, glyph);
        item.addActionListener(e -> onSelect.accept(key));
        group.add(item);
        items.put(key, item);
        item.setAlignmentX(LEFT_ALIGNMENT);
        if (list.getComponentCount() > 0) {
            list.add(Box.createVerticalStrut(2));
        }
        list.add(item);
    }

    /**
     * Позначає пункт обраним (без виклику дії вибору).
     *
     * @param key ключ розділу
     */
    void select(String key) {
        Item item = items.get(key);
        if (item != null) {
            item.setSelected(true);
            repaint();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(WIDTH, super.getPreferredSize().height);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(WIDTH, super.getMinimumSize().height);
    }

    /** Пункт бічної панелі: значок і підпис, обраний пункт має заокруглене підсвічене тло. */
    private static final class Item extends JToggleButton {
        private static final int HEIGHT = 34;
        private final AppIcons.Glyph glyph;

        Item(String text, AppIcons.Glyph glyph) {
            super(text);
            this.glyph = glyph;
            setFont(Theme.font(13.5f, Font.PLAIN));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(WIDTH - 20, HEIGHT);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, HEIGHT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                boolean selected = isSelected();
                if (selected) {
                    g2.setColor(new Color(0, 122, 255, 38));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0xE2E2E7));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                }
                if (hasFocus()) {
                    g2.setColor(Theme.ACCENT);
                    g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 12, 12));
                }
                int iconSize = 18;
                AppIcons icon = AppIcons.glyph(glyph, iconSize, Theme.ACCENT);
                int iy = (getHeight() - iconSize) / 2;
                icon.paintIcon(this, g2, 10, iy);
                g2.setFont(selected ? getFont().deriveFont(Font.BOLD) : getFont());
                g2.setColor(Theme.TEXT);
                FontMetrics fm = g2.getFontMetrics();
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), 10 + iconSize + 10, ty);
            } finally {
                g2.dispose();
            }
        }
    }

    /**
     * Повертає пункт за ключем (для тестів і знімків екрана).
     *
     * @param key ключ розділу
     * @return компонент пункту або {@code null}
     */
    JComponent item(String key) {
        return items.get(key);
    }
}
