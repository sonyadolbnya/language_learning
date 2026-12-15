package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.UserProfile;
import com.wordlearning.service.DirectionProgress;
import com.wordlearning.service.ValidationException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Розділ «Профіль»: редагування даних, мов і обраних напрямків, прогрес усіх напрямків. */
public class ProfilePanel extends JPanel {
    private final AppContext ctx;
    private final Runnable onLanguageChanged;

    private final JTextField nameField = new JTextField(20);
    private final JSpinner ageSpinner = new JSpinner(new SpinnerNumberModel(18, 6, 99, 1));
    private final JComboBox<UiLanguage> uiBox = new JComboBox<>(UiLanguage.values());
    private final JComboBox<Language> nativeBox = new JComboBox<>(Language.values());
    private final JComboBox<Language> targetBox = new JComboBox<>(Language.values());

    private final Map<Direction, JCheckBox> featuredBoxes = new EnumMap<>(Direction.class);
    private final Map<Direction, DirectionRow> rows = new EnumMap<>(Direction.class);
    private boolean updating;

    /**
     * Створює панель і заповнює форму даними профілю.
     *
     * @param ctx               контейнер застосунку
     * @param onLanguageChanged дія після зміни мови інтерфейсу (перестворення вікна)
     */
    public ProfilePanel(AppContext ctx, Runnable onLanguageChanged) {
        this.ctx = ctx;
        this.onLanguageChanged = onLanguageChanged;
        setLayout(new BorderLayout());
        setBackground(Theme.CONTENT);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));
        content.add(left(Theme.title(I18n.t("profile.heading"))));
        content.add(Box.createVerticalStrut(22));
        content.add(left(Theme.sectionTitle(I18n.t("profile.form.title"))));
        content.add(Box.createVerticalStrut(10));
        content.add(buildForm());
        content.add(Box.createVerticalStrut(12));
        JButton save = Theme.primaryButton(I18n.t("profile.save"));
        save.addActionListener(e -> save());
        JPanel saveRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        saveRow.setOpaque(false);
        saveRow.add(save);
        content.add(left(saveRow));
        content.add(Box.createVerticalStrut(26));
        content.add(left(Theme.sectionTitle(I18n.t("profile.directions.title"))));
        content.add(Box.createVerticalStrut(4));
        content.add(left(Theme.secondary(I18n.t("profile.directions.hint"))));
        content.add(Box.createVerticalStrut(10));
        content.add(buildDirections());
        add(Theme.scroll(content), BorderLayout.CENTER);

        loadForm();
        refresh();
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (!(c instanceof JLabel)) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        }
        return c;
    }

    private GroupBox buildForm() {
        uiBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                String text = value == UiLanguage.UK ? "Українська" : "English";
                return super.getListCellRendererComponent(list, text, index, selected, focus);
            }
        });
        for (JComboBox<Language> box : List.of(nativeBox, targetBox)) {
            box.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean selected, boolean focus) {
                    return super.getListCellRendererComponent(list,
                            value instanceof Language l ? l.nativeName() : value, index, selected, focus);
                }
            });
        }
        Dimension fieldSize = new Dimension(220, nameField.getPreferredSize().height);
        nameField.setPreferredSize(fieldSize);
        ageSpinner.setPreferredSize(new Dimension(90, ageSpinner.getPreferredSize().height));
        for (JComboBox<?> box : List.of(uiBox, nativeBox, targetBox)) {
            box.setPreferredSize(new Dimension(220, box.getPreferredSize().height));
        }

        GroupBox form = new GroupBox();
        form.addRow(I18n.t("profile.name"), nameField);
        form.addRow(I18n.t("profile.age"), ageSpinner);
        form.addRow(I18n.t("profile.ui"), uiBox);
        form.addRow(I18n.t("profile.native"), nativeBox);
        form.addRow(I18n.t("profile.target"), targetBox);
        return form;
    }

    private GroupBox buildDirections() {
        GroupBox box = new GroupBox();
        for (Direction d : Direction.values()) {
            JCheckBox check = SwitchIcon.switchBox();
            check.getAccessibleContext().setAccessibleName(I18n.t(d.i18nKey()));
            check.addActionListener(e -> toggleFeatured(d, check));
            featuredBoxes.put(d, check);
            DirectionProgress empty = new DirectionProgress(d, Level.BEGINNER, 0, 0, 0);
            DirectionRow row = new DirectionRow(empty, check);
            rows.put(d, row);
            box.addRow(row);
        }
        return box;
    }

    private void loadForm() {
        UserProfile p = ctx.getProfileService().getProfile().orElse(null);
        if (p == null) {
            return;
        }
        nameField.setText(p.getName());
        ageSpinner.setValue(p.getAge());
        uiBox.setSelectedItem(p.getUiLanguage());
        nativeBox.setSelectedItem(p.getNativeLanguage());
        targetBox.setSelectedItem(p.getTargetLanguage());
    }

    /** Оновлює обрані напрямки та прогрес за збереженою мовою, не чіпаючи введених у форму значень. */
    public void refresh() {
        UserProfile p = ctx.getProfileService().getProfile().orElse(null);
        if (p == null) {
            return;
        }
        Set<Direction> featured = ctx.getProfileService().getFeatured();
        updating = true;
        for (DirectionProgress dp : ctx.getStatsService().allDirections(p.getTargetLanguage())) {
            Direction d = dp.direction();
            featuredBoxes.get(d).setSelected(featured.contains(d));
            rows.get(d).update(dp);
        }
        updating = false;
    }

    private void toggleFeatured(Direction d, JCheckBox check) {
        if (updating) {
            return;
        }
        try {
            ctx.getProfileService().setFeatured(d, check.isSelected());
            ctx.getEvents().fireProgressChanged();
        } catch (ValidationException ex) {
            check.setSelected(true);
            UiErrors.show(this, ex);
        }
    }

    private void save() {
        UiLanguage ui = (UiLanguage) uiBox.getSelectedItem();
        UiLanguage previous = ctx.getProfileService().getProfile().orElseThrow().getUiLanguage();
        try {
            UserProfile saved = ctx.getProfileService().updateProfile(nameField.getText(),
                    AgeInput.read(ageSpinner), ui, (Language) nativeBox.getSelectedItem(),
                    (Language) targetBox.getSelectedItem());
            nameField.setText(saved.getName());
        } catch (ValidationException ex) {
            UiErrors.show(this, ex);
            return;
        }
        if (ui != previous) {
            I18n.setLanguage(ui);
            onLanguageChanged.run();
        } else {
            ctx.getEvents().fireProgressChanged();
        }
    }
}
