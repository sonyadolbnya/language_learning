package com.wordlearning.service;

import com.wordlearning.dao.DirectionDao;
import com.wordlearning.dao.ProfileDao;
import com.wordlearning.model.Direction;
import com.wordlearning.model.DirectionState;
import com.wordlearning.model.Language;
import com.wordlearning.model.Level;
import com.wordlearning.model.UiLanguage;
import com.wordlearning.model.UserProfile;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/** Сервіс профілю користувача та обраних напрямків. */
public class ProfileService {
    private static final int MAX_NAME_LENGTH = 40;
    private static final int MIN_AGE = 6;
    private static final int MAX_AGE = 99;

    private final ProfileDao profileDao;
    private final DirectionDao directionDao;
    private final Clock clock;

    /**
     * Створює сервіс.
     *
     * @param profileDao   DAO профілю
     * @param directionDao DAO напрямків
     * @param clock        годинник
     */
    public ProfileService(ProfileDao profileDao, DirectionDao directionDao, Clock clock) {
        this.profileDao = profileDao;
        this.directionDao = directionDao;
        this.clock = clock;
    }

    /**
     * Повертає профіль, якщо його створено.
     *
     * @return профіль або порожній результат
     */
    public Optional<UserProfile> getProfile() {
        return profileDao.find();
    }

    /**
     * Створює профіль, зберігає обрані напрямки та початкові стани напрямків.
     *
     * @param name       ім'я
     * @param age        вік
     * @param ui         мова інтерфейсу
     * @param nativeLang рідна мова
     * @param targetLang мова, що вивчається
     * @param featured   обрані напрямки (щонайменше один)
     * @return створений профіль
     * @throws ValidationException якщо дані некоректні
     */
    public UserProfile createProfile(String name, int age, UiLanguage ui, Language nativeLang,
                                     Language targetLang, Set<Direction> featured) {
        validate(name, age, nativeLang, targetLang);
        if (featured == null || featured.isEmpty()) {
            throw new ValidationException("error.featured.min");
        }
        UserProfile profile = new UserProfile(1, name.trim(), age, ui, nativeLang, targetLang,
                LocalDateTime.now(clock));
        profileDao.save(profile);
        directionDao.setFeatured(featured);
        for (Direction d : Direction.values()) {
            directionDao.saveState(new DirectionState(targetLang, d, Level.BEGINNER));
        }
        return profile;
    }

    /**
     * Оновлює дані профілю.
     *
     * @param name       ім'я
     * @param age        вік
     * @param ui         мова інтерфейсу
     * @param nativeLang рідна мова
     * @param targetLang мова, що вивчається
     * @return оновлений профіль
     * @throws ValidationException   якщо дані некоректні
     * @throws IllegalStateException якщо профіль ще не створено
     */
    public UserProfile updateProfile(String name, int age, UiLanguage ui, Language nativeLang,
                                     Language targetLang) {
        validate(name, age, nativeLang, targetLang);
        UserProfile profile = profileDao.find()
                .orElseThrow(() -> new IllegalStateException("Profile not created"));
        profile.setName(name.trim());
        profile.setAge(age);
        profile.setUiLanguage(ui);
        profile.setNativeLanguage(nativeLang);
        profile.setTargetLanguage(targetLang);
        profileDao.save(profile);
        return profile;
    }

    /**
     * Повертає обрані напрямки.
     *
     * @return множина обраних напрямків
     */
    public Set<Direction> getFeatured() {
        return directionDao.findFeatured();
    }

    /**
     * Додає напрямок до обраних або прибирає його.
     *
     * @param d        напрямок
     * @param featured {@code true} — обрати, {@code false} — зняти
     * @throws ValidationException якщо знімається останній обраний напрямок
     */
    public void setFeatured(Direction d, boolean featured) {
        Set<Direction> current = EnumSet.noneOf(Direction.class);
        current.addAll(directionDao.findFeatured());
        if (featured) {
            current.add(d);
        } else {
            current.remove(d);
        }
        if (current.isEmpty()) {
            throw new ValidationException("error.featured.min");
        }
        directionDao.setFeatured(current);
    }

    /**
     * Перевіряє дані профілю.
     *
     * @param name       ім'я (після trim непорожнє, не довше 40 символів)
     * @param age        вік (6..99)
     * @param nativeLang рідна мова
     * @param targetLang мова, що вивчається (відмінна від рідної)
     * @throws ValidationException з ключем помилки, якщо дані некоректні
     */
    public static void validate(String name, int age, Language nativeLang, Language targetLang) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("error.name.empty");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("error.name.tooLong");
        }
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new ValidationException("error.age.range");
        }
        if (nativeLang == targetLang) {
            throw new ValidationException("error.languages.same");
        }
    }
}
