package com.wordlearning.model.trophy;

/**
 * Знімок статистики користувача, за яким перевіряються трофеї.
 *
 * @param finishedSessions             кількість завершених тренувань
 * @param learnedWordsTotal            засвоєно слів (сума за всіма мовами)
 * @param lastSessionPerfect           чи останнє завершене тренування без помилок
 * @param streakDays                   поточна серія днів
 * @param maxUnlockedLevel             максимальний відкритий рівень в будь-якому напрямі
 * @param anyDirectionMastered         чи засвоєно всі слова хоча б в одному напрямі
 * @param directionsWithAnswers        кількість напрямів, в яких були відповіді
 * @param languagesWithFinishedSessions кількість мов, що вивчаються, із завершеними тренуваннями
 */
public record TrophyContext(int finishedSessions, int learnedWordsTotal, boolean lastSessionPerfect,
                            int streakDays, int maxUnlockedLevel, boolean anyDirectionMastered,
                            int directionsWithAnswers, int languagesWithFinishedSessions) {
}
