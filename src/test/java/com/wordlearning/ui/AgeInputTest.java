package com.wordlearning.ui;

import com.wordlearning.service.ValidationException;
import org.junit.jupiter.api.Test;

import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Тести читання віку з лічильника. */
class AgeInputTest {
    private static JSpinner spinnerWithText(String text) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(18, 6, 99, 1));
        ((JSpinner.DefaultEditor) s.getEditor()).getTextField().setText(text);
        return s;
    }

    @Test
    void typedValidValueIsCommitted() {
        assertEquals(25, AgeInput.read(spinnerWithText("25")));
    }

    @Test
    void typedOutOfRangeValueIsRangeError() {
        ValidationException e = assertThrows(ValidationException.class, () -> AgeInput.read(spinnerWithText("5")));
        assertEquals("error.age.range", e.getMessageKey());
    }

    @Test
    void typedGarbageIsRangeError() {
        ValidationException e = assertThrows(ValidationException.class, () -> AgeInput.read(spinnerWithText("abc")));
        assertEquals("error.age.range", e.getMessageKey());
    }
}
