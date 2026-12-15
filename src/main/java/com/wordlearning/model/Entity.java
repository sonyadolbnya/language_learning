package com.wordlearning.model;

/** Базовий клас сутностей, що мають числовий ідентифікатор. */
public abstract class Entity {
    /** Створює сутність без ідентифікатора (він задається пізніше). */
    protected Entity() {
    }

    /** Ідентифікатор сутності. */
    protected long id;

    /**
     * Повертає ідентифікатор.
     *
     * @return ідентифікатор сутності
     */
    public long getId() {
        return id;
    }

    /**
     * Встановлює ідентифікатор.
     *
     * @param id новий ідентифікатор
     */
    public void setId(long id) {
        this.id = id;
    }
}
