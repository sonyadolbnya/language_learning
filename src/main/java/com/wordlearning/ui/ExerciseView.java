package com.wordlearning.ui;

import javax.swing.JComponent;
import java.util.function.Consumer;

/** Подання однієї вправи в тренуванні: показує запитання і повідомляє про відповідь. */
public interface ExerciseView {
    /**
     * Повертає візуальний компонент вправи.
     *
     * @return компонент для вставки у вікно тренування
     */
    JComponent component();

    /**
     * Підписує слухача на відповідь користувача; викликається не більше одного разу на вправу.
     *
     * @param listener слухач, що отримує текст відповіді
     */
    void onAnswer(Consumer<String> listener);

    /**
     * Показує результат відповіді: підсвічує зеленим або червоним і блокує введення.
     *
     * @param correct       чи правильна відповідь
     * @param correctAnswer правильна відповідь для показу
     */
    void showFeedback(boolean correct, String correctAnswer);
}
