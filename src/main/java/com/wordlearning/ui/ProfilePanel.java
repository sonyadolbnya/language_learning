package com.wordlearning.ui;

import com.wordlearning.AppContext;
import com.wordlearning.model.Direction;
import com.wordlearning.model.Language;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Вкладка «Профіль»: редагування даних, мов і обраних напрямків, прогрес усіх напрямків. */
public class ProfilePanel extends JPanel {
    private final AppContext ctx;
    private final Runnable onLanguageChanged;

    private final JTextField nameField = new JTextField(20);
    private final JSpinner ageSpinner = new JSpinner(new SpinnerNumberModel(18, 6, 99, 1));
    private final JComboBox<UiLanguage> uiBox = new JComboBox<>(UiLanguage.values());
    private final JComboBox<Language> nativeBox = new JComboBox<>(Language.values());
    private final JComboBox<Language> targetBox = new JComboBox<>(Language.values());

    private final Map<Direction, JCheckBox> featuredBoxes = new EnumMap<>(Direction.class);
    private final Map<Direction, JLabel> levelLabels = new EnumMap<>(Direction.class);
    private final Map<Direction, JProgressBar> bars = new EnumMap<>(Direction.class);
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
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(buildForm());
        content.add(Box.createVerticalStrut(16));
        content.add(buildDirections());
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(content, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        loadForm();
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setAlignmentX(LEFT_ALIGNMENT);
        form.setBorder(BorderFactory.createTitledBorder(I18n.t("profile.form.title")));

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
        ageSpinner.setPreferredSize(new Dimension(80, ageSpinner.getPreferredSize().height));

        addRow(form, 0, "profile.name", nameField);
        addRow(form, 1, "profile.age", ageSpinner);
        addRow(form, 2, "profile.ui", uiBox);
        addRow(form, 3, "profile.native", nativeBox);
        addRow(form, 4, "profile.target", targetBox);

        JButton save = new JButton(I18n.t("profile.save"));
        save.addActionListener(e -> save());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = 5;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(10, 8, 8, 8);
        form.add(save, c);
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridx = 2;
        filler.gridy = 0;
        filler.weightx = 1;
        form.add(Box.createHorizontalGlue(), filler);
        return form;
    }

    private static void addRow(JPanel form, int row, String key, Component field) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0;
        l.gridy = row;
        l.anchor = GridBagConstraints.WEST;
        l.insets = new Insets(4, 8, 4, 8);
        form.add(new JLabel(I18n.t(key)), l);
        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 1;
        f.gridy = row;
        f.anchor = GridBagConstraints.WEST;
        f.insets = new Insets(4, 8, 4, 8);
        form.add(field, f);
    }

    private JPanel buildDirections() {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setAlignmentX(LEFT_ALIGNMENT);
        box.setBorder(BorderFactory.createTitledBorder(I18n.t("profile.directions.title")));
        JLabel hint = new JLabel(I18n.t("profile.directions.hint"));
        hint.setBorder(BorderFactory.createEmptyBorder(2, 8, 6, 8));
        hint.setAlignmentX(LEFT_ALIGNMENT);
        box.add(hint);

        for (Direction d : Direction.values()) {
            JCheckBox check = new JCheckBox();
            check.setPreferredSize(new Dimension(28, 24));
            check.addActionListener(e -> toggleFeatured(d, check));
            JLabel name = new JLabel(I18n.t(d.i18nKey()));
            name.setFont(name.getFont().deriveFont(Font.BOLD));
            name.setPreferredSize(new Dimension(190, 24));
            JLabel level = new JLabel();
            level.setPreferredSize(new Dimension(190, 24));
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setStringPainted(true);
            featuredBoxes.put(d, check);
            levelLabels.put(d, level);
            bars.put(d, bar);

            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            left.add(check);
            left.add(name);
            left.add(level);
            row.add(left, BorderLayout.WEST);
            row.add(bar, BorderLayout.CENTER);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            box.add(row);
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
            levelLabels.get(d).setText(I18n.t("home.level", I18n.t(dp.unlockedLevel().i18nKey())));
            bars.get(d).setValue(dp.percent());
            bars.get(d).setString(dp.percent() + "%  (" + dp.learned() + "/" + dp.total() + ")");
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
        try {
            ageSpinner.commitEdit();
        } catch (ParseException ignored) {
            // залишається попереднє коректне значення моделі
        }
        UiLanguage ui = (UiLanguage) uiBox.getSelectedItem();
        UiLanguage previous = ctx.getProfileService().getProfile().orElseThrow().getUiLanguage();
        try {
            UserProfile saved = ctx.getProfileService().updateProfile(nameField.getText(),
                    (Integer) ageSpinner.getValue(), ui, (Language) nativeBox.getSelectedItem(),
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
