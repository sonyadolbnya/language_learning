package com.wordlearning.ui;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Значок-перемикач (як у налаштуваннях macOS) для прапорця: синій увімкнений, сірий вимкнений. */
final class SwitchIcon implements Icon {
    private static final int W = 34;
    private static final int H = 20;

    /**
     * Створює прапорець, що виглядає як перемикач.
     *
     * @return прапорець без тексту з іконкою-перемикачем
     */
    static JCheckBox switchBox() {
        JCheckBox box = new JCheckBox();
        SwitchIcon icon = new SwitchIcon();
        box.setIcon(icon);
        box.setSelectedIcon(icon);
        box.setRolloverIcon(icon);
        box.setRolloverSelectedIcon(icon);
        box.setOpaque(false);
        box.setFocusPainted(false);
        box.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 2, 2, 2));
        return box;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        boolean on = c instanceof AbstractButton b && b.isSelected();
        boolean enabled = c == null || c.isEnabled();
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color track = on ? Theme.ACCENT : new Color(0xDCDCE0);
            if (!enabled) {
                track = new Color(track.getRed(), track.getGreen(), track.getBlue(), 110);
            }
            g2.setColor(track);
            g2.fill(new RoundRectangle2D.Double(x, y, W, H, H, H));
            double d = H - 4;
            double kx = on ? x + W - d - 2 : x + 2;
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fill(new Ellipse2D.Double(kx, y + 2.6, d, d));
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(kx, y + 2, d, d));
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() {
        return W;
    }

    @Override
    public int getIconHeight() {
        return H;
    }
}
