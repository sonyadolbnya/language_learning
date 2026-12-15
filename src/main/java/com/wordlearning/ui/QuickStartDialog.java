package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.service.ProfileService;
import com.wordlearning.service.ValidationException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Майстер першого запуску з п'яти кроків: мова, дані, мови навчання, напрями, підсумок. */
public class QuickStartDialog extends JDialog {
    private static final int STEPS = 5;

    private final AppContext ctx;
    private final Runnable onFinished;

    private UiLanguage uiLang = I18n.getLanguage();
    private String name = "";
    private int age = 18;
    private Language nativeLang;
    private Language targetLang;
    private final Set<Direction> directions = EnumSet.noneOf(Direction.class);
    private int step = 0;

    private JTextField nameField;
    private JSpinner ageSpinner;
    private JComboBox<Language> nativeBox;
    private JComboBox<Language> targetBox;
    private final Map<Direction, JCheckBox> directionBoxes = new EnumMap<>(Direction.class);
    private JPanel cards;
    private JLabel stepLabel;
    private StepDots dots;
    private JButton backButton;
    private JButton nextButton;

    /**
     * Створює майстер і показує його.
     *
     * @param ctx        контейнер застосунку
     * @param onFinished дія після успішного збереження профілю
     */
    public QuickStartDialog(AppContext ctx, Runnable onFinished) {
        this(ctx, onFinished, true);
    }

    /**
     * Створює майстер.
     *
     * @param ctx        контейнер застосунку
     * @param onFinished дія після успішного збереження профілю
     * @param show       чи показати вікно одразу (без показу — для знімків екрана)
     */
    QuickStartDialog(AppContext ctx, Runnable onFinished, boolean show) {
        super((java.awt.Frame) null, I18n.t("app.title"), false);
        this.ctx = ctx;
        this.onFinished = onFinished;
        applyLanguageDefaults();
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        AppIcons.installAppIcon(this);
        build();
        setSize(600, 520);
        setMinimumSize(new Dimension(540, 500));
        setLocationRelativeTo(null);
        if (show) {
            setVisible(true);
        }
    }

    private void applyLanguageDefaults() {
        nativeLang = uiLang == UiLanguage.UK ? Language.UK : Language.EN;
        targetLang = nativeLang == Language.EN ? Language.UK : Language.EN;
    }

    /** Будує весь вміст майстра за поточними значеннями полів і мовою. */
    private void build() {
        setTitle(I18n.t("app.title"));
        directionBoxes.clear();

        cards = new JPanel(new CardLayout());
        cards.setOpaque(false);
        cards.add(stepLanguage(), "0");
        cards.add(stepAbout(), "1");
        cards.add(stepLanguages(), "2");
        cards.add(stepDirections(), "3");
        cards.add(new JPanel(new BorderLayout()), "4");

        dots = new StepDots(STEPS);
        stepLabel = Theme.label(" ", 12.5f, Font.PLAIN, Theme.TEXT_SECONDARY);
        JPanel progressRow = new JPanel(new BorderLayout());
        progressRow.setOpaque(false);
        JPanel dotsHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        dotsHolder.setOpaque(false);
        dotsHolder.add(dots);
        progressRow.add(dotsHolder, BorderLayout.WEST);
        progressRow.add(stepLabel, BorderLayout.EAST);
        JLabel welcome = Theme.label(I18n.t("quick.title"), 13f, Font.BOLD, Theme.ACCENT_TEXT);
        welcome.setBorder(BorderFactory.createEmptyBorder(18, 0, 2, 0));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(progressRow, BorderLayout.NORTH);
        header.add(welcome, BorderLayout.SOUTH);

        backButton = Theme.secondaryButton(I18n.t("common.back"));
        backButton.addActionListener(e -> goTo(step - 1));
        nextButton = Theme.primaryButton(" ");
        nextButton.addActionListener(e -> onNext());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, -10));
        buttons.add(backButton);
        buttons.add(nextButton);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CONTENT);
        root.setBorder(BorderFactory.createEmptyBorder(22, 32, 22, 32));
        root.add(header, BorderLayout.NORTH);
        root.add(cards, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(nextButton);
        goTo(step);
    }

    private static JLabel heading(String key) {
        JLabel l = Theme.title(I18n.t(key));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static <T extends javax.swing.JComponent> T left(T c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    private static JLabel hint(String key) {
        return left(Theme.secondary(I18n.t(key)));
    }

    private JPanel stepLanguage() {
        JPanel p = column();
        p.add(heading("quick.step1.title"));
        p.add(Box.createVerticalStrut(4));
        p.add(hint("quick.step1.hint"));
        p.add(Box.createVerticalStrut(18));
        ButtonGroup group = new ButtonGroup();
        GroupBox box = new GroupBox();
        for (UiLanguage lang : UiLanguage.values()) {
            JRadioButton r = new JRadioButton(lang == UiLanguage.UK ? "Українська" : "English");
            r.setFont(Theme.font(13.5f, Font.PLAIN));
            r.setOpaque(false);
            r.setSelected(lang == uiLang);
            r.addActionListener(e -> changeUiLanguage(lang));
            group.add(r);
            r.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            box.addRow(r);
        }
        p.add(box);
        return p;
    }

    private void changeUiLanguage(UiLanguage lang) {
        if (lang == uiLang) {
            return;
        }
        collect();
        uiLang = lang;
        I18n.setLanguage(lang);
        applyLanguageDefaults();
        build();
        revalidate();
        repaint();
    }

    private JPanel stepAbout() {
        JPanel p = column();
        p.add(heading("quick.step2.title"));
        p.add(Box.createVerticalStrut(18));
        nameField = new JTextField(name, 24);
        nameField.setPreferredSize(new Dimension(240, nameField.getPreferredSize().height));
        ageSpinner = new JSpinner(new SpinnerNumberModel(age, 6, 99, 1));
        ageSpinner.setPreferredSize(new Dimension(90, ageSpinner.getPreferredSize().height));
        GroupBox box = new GroupBox();
        box.addRow(I18n.t("quick.step2.name"), nameField);
        box.addRow(I18n.t("quick.step2.age"), ageSpinner);
        p.add(box);
        return p;
    }

    private JPanel stepLanguages() {
        JPanel p = column();
        p.add(heading("quick.step3.title"));
        p.add(Box.createVerticalStrut(18));
        nativeBox = new JComboBox<>(Language.values());
        nativeBox.setSelectedItem(nativeLang);
        targetBox = new JComboBox<>(Language.values());
        targetBox.setSelectedItem(targetLang);
        for (JComboBox<Language> box : java.util.List.of(nativeBox, targetBox)) {
            box.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                        int index, boolean selected, boolean focus) {
                    return super.getListCellRendererComponent(list,
                            value instanceof Language l ? l.nativeName() : value, index, selected, focus);
                }
            });
            box.setPreferredSize(new Dimension(200, box.getPreferredSize().height));
        }
        GroupBox group = new GroupBox();
        group.addRow(I18n.t("quick.step3.native"), nativeBox);
        group.addRow(I18n.t("quick.step3.target"), targetBox);
        p.add(group);
        return p;
    }

    private JPanel stepDirections() {
        JPanel p = column();
        p.add(heading("quick.step4.title"));
        p.add(Box.createVerticalStrut(4));
        p.add(hint("quick.step4.hint"));
        p.add(Box.createVerticalStrut(14));
        GroupBox group = new GroupBox();
        for (Direction d : Direction.values()) {
            JCheckBox box = SwitchIcon.switchBox();
            box.setSelected(directions.contains(d));
            box.getAccessibleContext().setAccessibleName(I18n.t(d.i18nKey()));
            directionBoxes.put(d, box);
            JLabel name = Theme.label(I18n.t(d.i18nKey()), 13.5f, Font.PLAIN, Theme.TEXT);
            name.setIcon(AppIcons.direction(d, 22));
            name.setIconTextGap(10);
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.add(name, BorderLayout.CENTER);
            row.add(box, BorderLayout.EAST);
            row.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 12));
            row.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    box.doClick();
                }
            });
            group.addRow(row);
        }
        p.add(group);
        return p;
    }

    private JPanel stepSummary() {
        JPanel p = column();
        p.add(heading("quick.step5.title"));
        p.add(Box.createVerticalStrut(18));
        String dirs = EnumSet.copyOf(directions).stream()
                .map(d -> I18n.t(d.i18nKey()))
                .collect(Collectors.joining(", "));
        GroupBox box = new GroupBox();
        box.addRow(I18n.t("quick.step2.name"), value(name.trim()));
        box.addRow(I18n.t("quick.step2.age"), value(String.valueOf(age)));
        box.addRow(I18n.t("quick.step1.title"), value(uiLang == UiLanguage.UK ? "Українська" : "English"));
        box.addRow(I18n.t("quick.step3.title"), value(nativeLang.nativeName() + " → " + targetLang.nativeName()));
        box.addRow(I18n.t("quick.step4.title"), value("<html><div style='width:250px;text-align:right'>"
                + dirs.replace("&", "&amp;").replace("<", "&lt;") + "</div></html>"));
        p.add(box);
        return p;
    }

    private static JLabel value(String text) {
        JLabel l = Theme.label(text, 13f, Font.PLAIN, Theme.TEXT_SECONDARY);
        l.setHorizontalAlignment(JLabel.RIGHT);
        return l;
    }

    /** Зчитує значення з компонентів поточного кроку в поля. */
    private void collect() {
        if (nameField != null) {
            name = nameField.getText();
            age = (Integer) ageSpinner.getValue();
        }
        if (nativeBox != null) {
            nativeLang = (Language) nativeBox.getSelectedItem();
            targetLang = (Language) targetBox.getSelectedItem();
        }
        if (!directionBoxes.isEmpty()) {
            directions.clear();
            directionBoxes.forEach((d, b) -> {
                if (b.isSelected()) {
                    directions.add(d);
                }
            });
        }
    }

    private void goTo(int newStep) {
        step = newStep;
        if (step == STEPS - 1) {
            cards.remove(4);
            cards.add(stepSummary(), "4");
        }
        ((CardLayout) cards.getLayout()).show(cards, String.valueOf(step));
        stepLabel.setText(I18n.t("quick.step", step + 1, STEPS));
        dots.setCurrent(step);
        backButton.setEnabled(step > 0);
        nextButton.setText(I18n.t(step == STEPS - 1 ? "quick.start" : "common.next"));
        revalidate();
        repaint();
    }

    private void onNext() {
        try {
            if (step == 1) {
                age = AgeInput.read(ageSpinner);
            }
            collect();
            if (step == 1) {
                ProfileService.validate(name, age, Language.UK, Language.EN);
            } else if (step == 2) {
                ProfileService.validate(name, age, nativeLang, targetLang);
            } else if (step == 3 && directions.isEmpty()) {
                throw new ValidationException("error.featured.min");
            } else if (step == STEPS - 1) {
                finish();
                return;
            }
        } catch (ValidationException ex) {
            UiErrors.show(this, ex);
            return;
        }
        goTo(step + 1);
    }

    private void finish() {
        try {
            ctx.getProfileService().createProfile(name, age, uiLang, nativeLang, targetLang, directions);
        } catch (ValidationException ex) {
            UiErrors.show(this, ex);
            return;
        }
        dispose();
        onFinished.run();
    }

    /** Індикатор кроків: крапки, поточний крок — видовжена синя «пігулка». */
    private static final class StepDots extends javax.swing.JComponent {
        private final int count;
        private int current;

        /**
         * Створює індикатор.
         *
         * @param count кількість кроків
         */
        StepDots(int count) {
            this.count = count;
        }

        /**
         * Позначає поточний крок.
         *
         * @param current номер кроку з нуля
         */
        void setCurrent(int current) {
            this.current = current;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(count * 8 + (count - 1) * 6 + 14, 8);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            try {
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                int x = 0;
                for (int i = 0; i < count; i++) {
                    int w = i == current ? 22 : 8;
                    g2.setColor(i <= current ? Theme.ACCENT : new java.awt.Color(0xD1D1D6));
                    g2.fillRoundRect(x, 0, w, 8, 8, 8);
                    x += w + 6;
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
