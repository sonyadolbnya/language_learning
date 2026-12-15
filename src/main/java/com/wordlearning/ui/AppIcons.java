package com.wordlearning.ui;

import com.wordlearning.model.Direction;
import com.wordlearning.model.exercise.ExerciseType;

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
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Taskbar;
import java.awt.Window;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Намальовані іконки застосунку: медалі трофеїв, знак помилки, лінійні значки бічної панелі
 * та кольорові значки напрямків і режимів. Усе малюється кодом, без файлів зображень.
 */
public final class AppIcons implements Icon {
    /** Золотий колір медалі. */
    static final Color GOLD = new Color(0xF2B705);
    /** Темно-золотий колір обведення. */
    static final Color GOLD_DARK = new Color(0xB07F00);

    /** Малюнок лінійного значка (координати в сітці 24×24). */
    enum Glyph {
        /** Будиночок («Головна»). */
        HOME,
        /** Кубок («Трофеї»). */
        TROPHY,
        /** Стовпчики («Статистика»). */
        CHART,
        /** Людина («Профіль»). */
        PERSON,
        /** Полум'я (серія днів). */
        FLAME,
        /** Горнятко (побут і їжа). */
        MUG,
        /** Глобус (подорожі). */
        GLOBE,
        /** Кнопка відтворення (розваги). */
        PLAY,
        /** Атом (наука). */
        ATOM,
        /** Портфель (робота). */
        BRIEFCASE,
        /** Серце (здоров'я). */
        HEART,
        /** Дві картки (режим «Картки»). */
        CARDS,
        /** Список варіантів (режим «Тест»). */
        LIST,
        /** Клавіатура (режим «Введення»). */
        KEYBOARD,
        /** Галочка і хрестик (режим «Правда чи ні»). */
        CHECK_CROSS,
        /** Плитки з літерами (режим «Збери слово»). */
        TILES,
        /** Перехресні стрілки (змішаний режим). */
        SHUFFLE
    }

    private enum Kind { STAR, LOCKED_STAR, ERROR, GLYPH, BADGE }

    private final Kind kind;
    private final int size;
    private final Glyph glyph;
    private final Color color;

    private AppIcons(Kind kind, int size, Glyph glyph, Color color) {
        this.kind = kind;
        this.size = size;
        this.glyph = glyph;
        this.color = color;
    }

    /**
     * Створює золоту медаль із зіркою.
     *
     * @param size розмір у пікселях
     * @return іконка
     */
    public static AppIcons star(int size) {
        return new AppIcons(Kind.STAR, size, null, null);
    }

    /**
     * Створює сіру медаль із зіркою (трофей ще не отримано).
     *
     * @param size розмір у пікселях
     * @return іконка
     */
    static AppIcons lockedStar(int size) {
        return new AppIcons(Kind.LOCKED_STAR, size, null, null);
    }

    /**
     * Створює червоне коло зі знаком оклику для повідомлень про помилки.
     *
     * @param size розмір у пікселях
     * @return іконка
     */
    public static AppIcons error(int size) {
        return new AppIcons(Kind.ERROR, size, null, null);
    }

    /**
     * Створює лінійний значок заданого кольору.
     *
     * @param glyph малюнок
     * @param size  розмір у пікселях
     * @param color колір ліній
     * @return іконка
     */
    static AppIcons glyph(Glyph glyph, int size, Color color) {
        return new AppIcons(Kind.GLYPH, size, glyph, color);
    }

    /**
     * Створює значок у кольоровому заокругленому квадраті (як у налаштуваннях macOS).
     *
     * @param glyph малюнок
     * @param size  розмір у пікселях
     * @param color колір квадрата
     * @return іконка
     */
    static AppIcons badge(Glyph glyph, int size, Color color) {
        return new AppIcons(Kind.BADGE, size, glyph, color);
    }

    /**
     * Повертає кольоровий значок напрямку.
     *
     * @param d    напрямок
     * @param size розмір у пікселях
     * @return іконка
     */
    static AppIcons direction(Direction d, int size) {
        return switch (d) {
            case DAILY -> badge(Glyph.MUG, size, new Color(0xFF9500));
            case TRAVEL -> badge(Glyph.GLOBE, size, new Color(0x32ADE6));
            case FUN -> badge(Glyph.PLAY, size, new Color(0xFF2D55));
            case SCIENCE -> badge(Glyph.ATOM, size, new Color(0x5856D6));
            case WORK -> badge(Glyph.BRIEFCASE, size, new Color(0xA2845E));
            case HEALTH -> badge(Glyph.HEART, size, new Color(0x34C759));
        };
    }

    /**
     * Повертає кольоровий значок режиму тренування.
     *
     * @param type режим
     * @param size розмір у пікселях
     * @return іконка
     */
    static AppIcons mode(ExerciseType type, int size) {
        return switch (type) {
            case FLASHCARD -> badge(Glyph.CARDS, size, new Color(0xFF9500));
            case MULTIPLE_CHOICE -> badge(Glyph.LIST, size, new Color(0x007AFF));
            case TYPING -> badge(Glyph.KEYBOARD, size, new Color(0x5856D6));
            case TRUE_FALSE -> badge(Glyph.CHECK_CROSS, size, new Color(0x34C759));
            case ASSEMBLE -> badge(Glyph.TILES, size, new Color(0xFF2D55));
            case MIXED -> badge(Glyph.SHUFFLE, size, new Color(0xAF52DE));
        };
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
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        try {
            switch (kind) {
                case GLYPH -> paintGlyph(g2, glyph, x, y, size, color);
                case BADGE -> paintBadge(g2, x, y);
                default -> paintMedal(g2, x, y);
            }
        } finally {
            g2.dispose();
        }
    }

    private void paintBadge(Graphics2D g2, int x, int y) {
        g2.setColor(color);
        double arc = size * 0.46;
        g2.fill(new RoundRectangle2D.Double(x, y, size, size, arc, arc));
        double inner = size * 0.66;
        double offset = (size - inner) / 2.0;
        paintGlyph(g2, glyph, x + offset, y + offset, inner, Color.WHITE);
    }

    private void paintMedal(Graphics2D g2, int x, int y) {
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
                fill = new Color(0xD6D6DB);
                edge = new Color(0xB4B4BA);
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
            g2.setColor(kind == Kind.STAR ? Color.WHITE : new Color(0xF2F2F5));
            g2.fill(star(cx, cy, d * 0.34, d * 0.14));
        }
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

    /** Малює значок у квадраті (x, y, size) у сітці 24×24: лінії товщиною 1,8 одиниці із заокругленими кінцями. */
    private static void paintGlyph(Graphics2D g, Glyph glyph, double x, double y, double size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.translate(x, y);
            g2.scale(size / 24.0, size / 24.0);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            drawGlyph(g2, glyph);
        } finally {
            g2.dispose();
        }
    }

    private static void drawGlyph(Graphics2D g, Glyph glyph) {
        switch (glyph) {
            case HOME -> {
                g.draw(poly(3, 11.5, 12, 3.8, 21, 11.5));
                g.draw(poly(5.5, 9.8, 5.5, 20.2, 18.5, 20.2, 18.5, 9.8));
                g.draw(poly(10, 20.2, 10, 14.5, 14, 14.5, 14, 20.2));
            }
            case TROPHY -> {
                Path2D cup = new Path2D.Double();
                cup.moveTo(6.5, 4);
                cup.lineTo(17.5, 4);
                cup.lineTo(17.5, 9);
                cup.curveTo(17.5, 12.6, 15.2, 14.6, 12, 14.6);
                cup.curveTo(8.8, 14.6, 6.5, 12.6, 6.5, 9);
                cup.closePath();
                g.draw(cup);
                g.draw(new Arc2D.Double(3.2, 5.4, 4.6, 5.2, 90, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(16.2, 5.4, 4.6, 5.2, 90, -180, Arc2D.OPEN));
                g.draw(new Line2D.Double(12, 14.6, 12, 18));
                g.draw(new Line2D.Double(8, 20, 16, 20));
            }
            case CHART -> {
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(6, 19.5, 6, 13));
                g.draw(new Line2D.Double(12, 19.5, 12, 5));
                g.draw(new Line2D.Double(18, 19.5, 18, 9.5));
            }
            case PERSON -> {
                g.draw(new Ellipse2D.Double(8.3, 3.8, 7.4, 7.4));
                Path2D body = new Path2D.Double();
                body.moveTo(4.5, 20.5);
                body.curveTo(4.5, 16, 7.8, 13.8, 12, 13.8);
                body.curveTo(16.2, 13.8, 19.5, 16, 19.5, 20.5);
                g.draw(body);
            }
            case FLAME -> {
                Path2D f = new Path2D.Double();
                f.moveTo(12, 2.5);
                f.curveTo(13, 6.5, 18.5, 9, 18.5, 14.5);
                f.curveTo(18.5, 18.3, 15.6, 21.2, 12, 21.2);
                f.curveTo(8.4, 21.2, 5.5, 18.3, 5.5, 14.5);
                f.curveTo(5.5, 11.5, 7.2, 9.6, 8.3, 8.6);
                f.curveTo(8.4, 11, 9.4, 12.3, 10.3, 12.8);
                f.curveTo(10.3, 8.5, 11.2, 5, 12, 2.5);
                f.closePath();
                g.fill(f);
            }
            case MUG -> {
                Path2D body = new Path2D.Double();
                body.moveTo(4.5, 8.5);
                body.lineTo(16, 8.5);
                body.lineTo(16, 15);
                body.curveTo(16, 18, 14, 20, 11, 20);
                body.lineTo(9.5, 20);
                body.curveTo(6.5, 20, 4.5, 18, 4.5, 15);
                body.closePath();
                g.draw(body);
                g.draw(new Arc2D.Double(13.6, 9.6, 6.4, 5.6, 90, -180, Arc2D.OPEN));
                g.draw(new Line2D.Double(8.2, 3.5, 8.2, 5.5));
                g.draw(new Line2D.Double(12.2, 3.5, 12.2, 5.5));
            }
            case GLOBE -> {
                g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g.draw(new Ellipse2D.Double(8.2, 3.5, 7.6, 17));
                g.draw(new Line2D.Double(3.8, 12, 20.2, 12));
            }
            case PLAY -> {
                g.draw(new RoundRectangle2D.Double(3, 5, 18, 14, 5, 5));
                g.fill(poly(10, 8.8, 10, 15.2, 15.4, 12));
            }
            case ATOM -> {
                for (int angle : new int[] {0, 60, 120}) {
                    Shape orbit = new Ellipse2D.Double(2.8, 8.6, 18.4, 6.8);
                    g.draw(AffineTransform.getRotateInstance(Math.toRadians(angle), 12, 12).createTransformedShape(orbit));
                }
                g.fill(new Ellipse2D.Double(10.4, 10.4, 3.2, 3.2));
            }
            case BRIEFCASE -> {
                g.draw(new RoundRectangle2D.Double(3.5, 7.5, 17, 12, 4, 4));
                g.draw(poly(9, 7.5, 9, 4.5, 15, 4.5, 15, 7.5));
                g.draw(new Line2D.Double(3.8, 12.8, 20.2, 12.8));
            }
            case HEART -> {
                Path2D h = new Path2D.Double();
                h.moveTo(12, 20.2);
                h.curveTo(8, 17.5, 3.5, 14, 3.5, 9.2);
                h.curveTo(3.5, 6.3, 5.6, 4.2, 8.2, 4.2);
                h.curveTo(9.8, 4.2, 11.2, 5, 12, 6.4);
                h.curveTo(12.8, 5, 14.2, 4.2, 15.8, 4.2);
                h.curveTo(18.4, 4.2, 20.5, 6.3, 20.5, 9.2);
                h.curveTo(20.5, 14, 16, 17.5, 12, 20.2);
                h.closePath();
                g.fill(h);
            }
            case CARDS -> {
                g.draw(new RoundRectangle2D.Double(8.5, 3.5, 12, 9, 3, 3));
                g.fill(new RoundRectangle2D.Double(3.5, 9, 12, 11.5, 3, 3));
            }
            case LIST -> {
                for (double row : new double[] {6.5, 12, 17.5}) {
                    g.fill(new Ellipse2D.Double(3.6, row - 1.6, 3.2, 3.2));
                    g.draw(new Line2D.Double(9.5, row, 20.5, row));
                }
            }
            case KEYBOARD -> {
                g.draw(new RoundRectangle2D.Double(2.5, 6, 19, 12.5, 4, 4));
                g.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (double kx = 6.5; kx <= 17.6; kx += 3.7) {
                    g.draw(new Line2D.Double(kx, 10, kx, 10));
                }
                g.draw(new Line2D.Double(8, 14.5, 16, 14.5));
            }
            case CHECK_CROSS -> {
                g.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(poly(3, 12.5, 6.3, 16, 11, 8.5));
                g.draw(new Line2D.Double(14.5, 9, 20.5, 15));
                g.draw(new Line2D.Double(20.5, 9, 14.5, 15));
            }
            case TILES -> {
                g.fill(new RoundRectangle2D.Double(3.5, 3.5, 7.5, 7.5, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(13, 3.5, 7.5, 7.5, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(3.5, 13, 7.5, 7.5, 2.5, 2.5));
                g.fill(new RoundRectangle2D.Double(13, 13, 7.5, 7.5, 2.5, 2.5));
            }
            case SHUFFLE -> {
                Path2D a = new Path2D.Double();
                a.moveTo(3, 7);
                a.lineTo(6.5, 7);
                a.curveTo(11, 7, 13, 17, 17.5, 17);
                a.lineTo(20.5, 17);
                Path2D b = new Path2D.Double();
                b.moveTo(3, 17);
                b.lineTo(6.5, 17);
                b.curveTo(11, 17, 13, 7, 17.5, 7);
                b.lineTo(20.5, 7);
                g.draw(a);
                g.draw(b);
                g.draw(poly(18, 4.5, 20.5, 7, 18, 9.5));
                g.draw(poly(18, 14.5, 20.5, 17, 18, 19.5));
            }
            default -> {
                // інших малюнків немає
            }
        }
    }

    private static Path2D poly(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) {
            p.lineTo(xy[i], xy[i + 1]);
        }
        return p;
    }
}
