package ru.matule.app.domain.service

/** Аналитика действий пользователя (реализация — Яндекс AppMetrica). */
interface Analytics {
    /**
     * Отправка события.
     *
     * @param name название события.
     * @param params параметры события.
     */
    fun event(name: String, params: Map<String, Any> = emptyMap())
}

/** Планирование локальных напоминаний. */
interface ReminderScheduler {
    /** Напоминание, если в открытом проекте нет активности 3 минуты. */
    fun scheduleProjectInactivity(projectId: String, title: String)
    /** Напоминание, если приложение не открывали больше минуты (один раз до следующего входа). */
    fun scheduleAppInactivity()
    /** Отмена напоминания о неактивности приложения (пользователь вернулся). */
    fun cancelAppInactivity()
}
