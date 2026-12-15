package com.wordlearning.service;

/**
 * Загальна статистика вивчення однієї мови.
 *
 * @param newWords        кількість слів, до яких ще не було успішних повторень (коробка 0 або без запису)
 * @param inProgress      кількість слів у процесі вивчення (коробки 1-2)
 * @param learned         кількість засвоєних слів (коробка 3)
 * @param accuracyPercent відсоток правильних відповідей (0, якщо відповідей немає)
 */
public record LanguageStats(int newWords, int inProgress, int learned, int accuracyPercent) {
}
