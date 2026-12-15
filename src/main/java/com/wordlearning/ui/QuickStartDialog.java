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
    private JButton backButton;
    private JButton nextButton;

    /**
     * Створює майстер і показує його.
     *
     * @param ctx        контейнер застосунку
     * @param onFinished дія після успішного збереження профілю
     */
    public QuickStartDialog(AppContext ctx, Runnable onFinished) {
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
        setSize(560, 440);
        setLocationRelativeTo(null);
        setVisible(true);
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
        cards.add(stepLanguage(), "0");
        cards.add(stepAbout(), "1");
        cards.add(stepLanguages(), "2");
        cards.add(stepDirections(), "3");
        cards.add(new JPanel(new BorderLayout()), "4");

        JLabel title = new JLabel(I18n.t("quick.title"));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        stepLabel = new JLabel();
        stepLabel.setForeground(java.awt.Color.GRAY);
        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);
        header.add(stepLabel, BorderLayout.EAST);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        backButton = new JButton(I18n.t("common.back"));
        backButton.addActionListener(e -> goTo(step - 1));
        nextButton = new JButton();
        nextButton.addActionListener(e -> onNext());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        buttons.add(backButton);
        buttons.add(nextButton);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        root.add(header, BorderLayout.NORTH);
        root.add(cards, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        goTo(step);
    }

    private static JLabel heading(String key) {
        JLabel l = new JLabel(I18n.t(key));
        l.setFont(l.getFont().deriveFont(Font.BOLD, 16f));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static <T extends javax.swing.JComponent> T left(T c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    private JPanel stepLanguage() {
        JPanel p = column();
        p.add(heading("quick.step1.title"));
        p.add(Box.createVerticalStrut(6));
        p.add(left(new JLabel(I18n.t("quick.step1.hint"))));
        p.add(Box.createVerticalStrut(12));
        ButtonGroup group = new ButtonGroup();
        for (UiLanguage lang : UiLanguage.values()) {
            JRadioButton r = new JRadioButton(lang == UiLanguage.UK ? "Українська" : "English");
            r.setSelected(lang == uiLang);
            r.addActionListener(e -> changeUiLanguage(lang));
            group.add(r);
            p.add(left(r));
        }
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
        p.add(Box.createVerticalStrut(10));
        p.add(left(new JLabel(I18n.t("quick.step2.name"))));
        nameField = left(new JTextField(name, 24));
        nameField.setMaximumSize(new Dimension(320, nameField.getPreferredSize().height));
        p.add(nameField);
        p.add(Box.createVerticalStrut(10));
        p.add(left(new JLabel(I18n.t("quick.step2.age"))));
        ageSpinner = left(new JSpinner(new SpinnerNumberModel(age, 6, 99, 1)));
        ageSpinner.setMaximumSize(new Dimension(100, ageSpinner.getPreferredSize().height));
        p.add(ageSpinner);
        return p;
    }

    private JPanel stepLanguages() {
        JPanel p = column();
        p.add(heading("quick.step3.title"));
        p.add(Box.createVerticalStrut(10));
        p.add(left(new JLabel(I18n.t("quick.step3.native"))));
        nativeBox = left(new JComboBox<>(Language.values()));
        nativeBox.setSelectedItem(nativeLang);
        p.add(nativeBox);
        p.add(Box.createVerticalStrut(10));
        p.add(left(new JLabel(I18n.t("quick.step3.target"))));
        targetBox = left(new JComboBox<>(Language.values()));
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
            box.setMaximumSize(new Dimension(260, box.getPreferredSize().height));
        }
        p.add(targetBox);
        return p;
    }

    private JPanel stepDirections() {
        JPanel p = column();
        p.add(heading("quick.step4.title"));
        p.add(Box.createVerticalStrut(6));
        p.add(left(new JLabel(I18n.t("quick.step4.hint"))));
        p.add(Box.createVerticalStrut(8));
        for (Direction d : Direction.values()) {
            JCheckBox box = new JCheckBox(I18n.t(d.i18nKey()), directions.contains(d));
            directionBoxes.put(d, box);
            p.add(left(box));
        }
        return p;
    }

    private JPanel stepSummary() {
        JPanel p = column();
        p.add(heading("quick.step5.title"));
        p.add(Box.createVerticalStrut(10));
        p.add(left(new JLabel(I18n.t("quick.summary.name", name.trim()))));
        p.add(left(new JLabel(I18n.t("quick.summary.age", age))));
        p.add(left(new JLabel(I18n.t("quick.summary.ui", uiLang == UiLanguage.UK ? "Українська" : "English"))));
        p.add(left(new JLabel(I18n.t("quick.summary.languages", nativeLang.nativeName(), targetLang.nativeName()))));
        String dirs = EnumSet.copyOf(directions).stream()
                .map(d -> I18n.t(d.i18nKey()))
                .collect(Collectors.joining(", "));
        p.add(left(new JLabel("<html>" + I18n.t("quick.summary.directions", dirs) + "</html>")));
        return p;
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
}
