package com.wordlearning.ui;

import com.wordlearning.service.ValidationException;

import javax.swing.JSpinner;
import java.text.ParseException;

/** Допоміжний клас для читання віку з поля-лічильника разом з уведеним вручну текстом. */
final class AgeInput {
    private AgeInput() {
    }

    /**
     * Фіксує текст, уведений у лічильник, і повертає вік.
     * Некоректне або поза межами моделі значення вважається помилкою діапазону віку.
     *
     * @param spinner лічильник віку
     * @return вік
     * @throws ValidationException з ключем {@code error.age.range}, якщо текст не вдалося прийняти
     */
    static int read(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException e) {
            throw new ValidationException("error.age.range");
        }
        return (Integer) spinner.getValue();
    }
}
