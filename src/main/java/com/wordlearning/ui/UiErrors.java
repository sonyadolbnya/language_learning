package com.wordlearning.ui;

import com.wordlearning.service.ValidationException;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Допоміжний клас для показу помилок валідації користувачеві. */
public final class UiErrors {
    private UiErrors() {
    }

    /**
     * Показує діалог із локалізованим повідомленням про помилку.
     *
     * @param parent батьківський компонент діалогу
     * @param e      помилка валідації з ключем повідомлення
     */
    public static void show(Component parent, ValidationException e) {
        JOptionPane.showMessageDialog(parent, I18n.t(e.getMessageKey()),
                I18n.t("error.title"), JOptionPane.ERROR_MESSAGE, AppIcons.error(48));
    }
}
