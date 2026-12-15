package com.wordlearning.ui;

import com.wordlearning.model.exercise.ExerciseType;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Optional;

/** Модальний діалог вибору режиму тренування: сітка плиток зі значком, назвою й коротким описом. */
public final class ModeChooserDialog {
    private ModeChooserDialog() {
    }

    /**
     * Показує діалог і повертає обраний режим.
     *
     * @param parent компонент-власник діалогу
     * @return обраний режим або порожнє значення, якщо діалог закрито без вибору
     */
    public static Optional<ExerciseType> choose(Component parent) {
        ExerciseType[] picked = new ExerciseType[1];
        JDialog dialog = build(parent, picked);
        dialog.setVisible(true);
        return Optional.ofNullable(picked[0]);
    }

    /**
     * Будує діалог, не показуючи його.
     *
     * @param parent компонент-власник діалогу
     * @param picked масив з одного елемента, куди записується обраний режим
     * @return готовий діалог
     */
    static JDialog build(Component parent, ExerciseType[] picked) {
        Window owner = parent == null ? null
                : parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, I18n.t("mode.title"), JDialog.DEFAULT_MODALITY_TYPE);

        JLabel title = Theme.label(I18n.t("mode.title"), 20f, Font.BOLD, Theme.TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 2, 16, 0));

        JPanel grid = new JPanel(new GridLayout(0, 3, 12, 12));
        grid.setOpaque(false);
        for (ExerciseType type : ExerciseType.values()) {
            ModeTile tile = new ModeTile(type);
            tile.addActionListener(e -> {
                picked[0] = type;
                dialog.dispose();
            });
            grid.add(tile);
        }

        JButton cancel = Theme.secondaryButton(I18n.t("common.cancel"));
        cancel.addActionListener(e -> dialog.dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        south.setOpaque(false);
        south.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        south.add(cancel);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.CONTENT);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        content.add(title, BorderLayout.NORTH);
        content.add(grid, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);
        content.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        content.getActionMap().put("close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        return dialog;
    }

    /** Плитка режиму: кольоровий значок, назва й однорядковий опис на білій заокругленій картці. */
    private static final class ModeTile extends JButton {
        ModeTile(ExerciseType type) {
            super(I18n.t(type.i18nKey()));
            setLayout(new BorderLayout(0, 10));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            JLabel icon = new JLabel(AppIcons.mode(type, 36));
            JLabel name = Theme.label(I18n.t(type.i18nKey()), 14f, Font.BOLD, Theme.TEXT);
            WrapLabel desc = new WrapLabel(I18n.t(type.i18nKey() + ".desc"), Theme.font(12f, Font.PLAIN),
                    Theme.TEXT_SECONDARY, false, 146);
            JPanel texts = new JPanel(new BorderLayout(0, 3));
            texts.setOpaque(false);
            texts.add(name, BorderLayout.NORTH);
            texts.add(desc, BorderLayout.CENTER);
            JPanel iconRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            iconRow.setOpaque(false);
            iconRow.add(icon);
            add(iconRow, BorderLayout.NORTH);
            add(texts, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(178, 128);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hover = getModel().isRollover();
                boolean pressed = getModel().isPressed();
                double w = getWidth();
                double h = getHeight();
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fill(new RoundRectangle2D.Double(0, 1.5, w, h - 1.5, Theme.ARC, Theme.ARC));
                g2.setColor(pressed ? new Color(0xEEF4FF) : Theme.CARD);
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h - 1.5, Theme.ARC, Theme.ARC));
                boolean accent = hover || hasFocus();
                g2.setColor(accent ? Theme.ACCENT : Theme.CARD_BORDER);
                g2.setStroke(new java.awt.BasicStroke(accent ? 1.5f : 1f));
                g2.draw(new RoundRectangle2D.Double(0.75, 0.75, w - 1.5, h - 3, Theme.ARC, Theme.ARC));
            } finally {
                g2.dispose();
            }
        }
    }
}
