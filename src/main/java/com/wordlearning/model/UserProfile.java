package com.wordlearning.model;

import java.time.LocalDateTime;

/** Профіль користувача застосунку. */
public class UserProfile extends Entity {
    private String name;
    private int age;
    private UiLanguage uiLanguage;
    private Language nativeLanguage;
    private Language targetLanguage;
    private final LocalDateTime createdAt;

    /**
     * Створює профіль.
     *
     * @param id             ідентифікатор
     * @param name           ім'я
     * @param age            вік
     * @param uiLanguage     мова інтерфейсу
     * @param nativeLanguage рідна мова
     * @param targetLanguage мова, що вивчається
     * @param createdAt      час створення
     */
    public UserProfile(long id, String name, int age, UiLanguage uiLanguage,
                       Language nativeLanguage, Language targetLanguage, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.uiLanguage = uiLanguage;
        this.nativeLanguage = nativeLanguage;
        this.targetLanguage = targetLanguage;
        this.createdAt = createdAt;
    }

    /** @return ім'я користувача */
    public String getName() {
        return name;
    }

    /** @param name нове ім'я */
    public void setName(String name) {
        this.name = name;
    }

    /** @return вік користувача */
    public int getAge() {
        return age;
    }

    /** @param age новий вік */
    public void setAge(int age) {
        this.age = age;
    }

    /** @return мова інтерфейсу */
    public UiLanguage getUiLanguage() {
        return uiLanguage;
    }

    /** @param uiLanguage нова мова інтерфейсу */
    public void setUiLanguage(UiLanguage uiLanguage) {
        this.uiLanguage = uiLanguage;
    }

    /** @return рідна мова */
    public Language getNativeLanguage() {
        return nativeLanguage;
    }

    /** @param nativeLanguage нова рідна мова */
    public void setNativeLanguage(Language nativeLanguage) {
        this.nativeLanguage = nativeLanguage;
    }

    /** @return мова, що вивчається */
    public Language getTargetLanguage() {
        return targetLanguage;
    }

    /** @param targetLanguage нова мова, що вивчається */
    public void setTargetLanguage(Language targetLanguage) {
        this.targetLanguage = targetLanguage;
    }

    /** @return час створення профілю */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
