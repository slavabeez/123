package ru.matule.app.presentation.common

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Форматирование значений для экрана. */
object Formatters {
    private val ru = Locale.forLanguageTag("ru")
    private val longDate = DateTimeFormatter.ofPattern("d MMMM yyyy", ru)
    private val shortDate = DateTimeFormatter.ofPattern("dd.MM.yyyy", ru)

    /** «300 ₽», «2 490 ₽». */
    fun price(value: Double): String {
        val rounded = if (value % 1.0 == 0.0) "%,d".format(ru, value.toLong()) else "%,.2f".format(ru, value)
        return "$rounded ₽"
    }

    /** «26 февраля 1991». */
    fun longDate(date: LocalDate): String = longDate.format(date)

    /** «26.02.1991». */
    fun shortDate(date: LocalDate): String = shortDate.format(date)

    /** «Прошло 2 дня», «Создан сегодня». */
    fun since(created: LocalDateTime?, now: LocalDateTime = LocalDateTime.now()): String {
        if (created == null) return ""
        val days = ChronoUnit.DAYS.between(created.toLocalDate(), now.toLocalDate())
        return if (days <= 0) "Создан сегодня" else "Прошло $days ${plural(days, "день", "дня", "дней")}"
    }

    /** Русское склонение по числу: 1 день, 2 дня, 5 дней. */
    fun plural(n: Long, one: String, few: String, many: String): String {
        val mod100 = n % 100
        val mod10 = n % 10
        return when {
            mod100 in 11..14 -> many
            mod10 == 1L -> one
            mod10 in 2..4 -> few
            else -> many
        }
    }
}
