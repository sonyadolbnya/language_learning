package com.wordlearning.service;

/** Помилка валідації введених даних; несе ключ локалізованого повідомлення. */
public class ValidationException extends RuntimeException {
    private final String messageKey;

    /**
     * Створює виняток.
     *
     * @param messageKey ключ повідомлення в I18n
     */
    public ValidationException(String messageKey) {
        super(messageKey);
        this.messageKey = messageKey;
    }

    /**
     * Повертає ключ повідомлення.
     *
     * @return ключ для {@code I18n.t}
     */
    public String getMessageKey() {
        return messageKey;
    }
}
