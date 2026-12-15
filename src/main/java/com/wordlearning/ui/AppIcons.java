package com.wordlearning.ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.Taskbar;
import java.awt.Window;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Намальовані іконки застосунку: золота медаль із зіркою, сіра медаль і червоний знак помилки. */
public final class AppIcons implements Icon {
    /** Золотий колір медалі. */
    static final Color GOLD = new Color(0xF2B705);
    /** Темно-золотий колір обведення. */
    static final Color GOLD_DARK = new Color(0xB07F00);

    private enum Kind { STAR, LOCKED_STAR, ERROR }

    private final Kind kind;
    private final int size;

    private AppIcons(Kind kind, int size) {
        this.kind = kind;
        this.size = size;
    }

    /**
     * Створює золоту медаль із зіркою.
     *
     * @param size розмір у пікселях
     * @return іконка
     */
    public static AppIcons star(int size) {
        return new AppIcons(Kind.STAR, size);
    }

    /**
     * Створює сіру медаль із зіркою (трофей ще не отримано).
     *
     * @param size розмір у пікселях
     * @return іконка
     */
    static AppIcons lockedStar(int size) {
        return new AppIcons(Kind.LOCKED_STAR, size);
    }

    /**
     * Створює червоне коло зі знаком оклику для повідомлень про помилки.
     *
     * @param size розмір у пікселях
     * @return іконка
     */
    public static AppIcons error(int size) {
        return new AppIcons(Kind.ERROR, size);
    }

    /**
     * Ставить піктограму застосунку (золота медаль) вікну та, якщо система дозволяє, значку в панелі задач.
     *
     * @param window вікно, якому потрібна піктограма
     */
    public static void installAppIcon(Window window) {
        Image image = star(128).toImage();
        window.setIconImage(image);
        try {
            if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                Taskbar.getTaskbar().setIconImage(image);
            }
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // піктограма в панелі задач необов'язкова
        }
    }

    /**
     * Малює іконку в зображення, наприклад для піктограми вікна.
     *
     * @return зображення розміром іконки
     */
    public Image toImage() {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        paintIcon(null, g, 0, 0);
        g.dispose();
        return img;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int d = size - 4;
        int left = x + 2;
        int top = y + 2;
        float stroke = Math.max(1f, size / 28f);
        Color fill;
        Color edge;
        switch (kind) {
            case STAR -> {
                fill = GOLD;
                edge = GOLD_DARK;
            }
            case LOCKED_STAR -> {
                fill = new Color(0xC4C4C4);
                edge = new Color(0x9A9A9A);
            }
            default -> {
                fill = new Color(0xD93025);
                edge = new Color(0x9F1D14);
            }
        }
        g2.setColor(fill);
        g2.fillOval(left, top, d, d);
        g2.setColor(edge);
        g2.setStroke(new BasicStroke(stroke));
        g2.drawOval(left, top, d, d);
        double cx = x + size / 2.0;
        double cy = y + size / 2.0;
        if (kind == Kind.ERROR) {
            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, size * 0.62f));
            FontMetrics fm = g2.getFontMetrics();
            String mark = "!";
            g2.drawString(mark, (float) (cx - fm.stringWidth(mark) / 2.0),
                    (float) (cy + (fm.getAscent() - fm.getDescent()) / 2.0));
        } else {
            g2.setColor(kind == Kind.STAR ? Color.WHITE : new Color(0xE2E2E2));
            g2.fill(star(cx, cy, d * 0.34, d * 0.14));
        }
        g2.dispose();
    }

    private static Polygon star(double cx, double cy, double outer, double inner) {
        Polygon p = new Polygon();
        for (int i = 0; i < 10; i++) {
            double r = i % 2 == 0 ? outer : inner;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            p.addPoint((int) Math.round(cx + r * Math.cos(a)), (int) Math.round(cy + r * Math.sin(a)));
        }
        return p;
    }
}
