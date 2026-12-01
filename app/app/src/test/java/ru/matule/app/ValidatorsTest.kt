package ru.matule.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import ru.matule.app.domain.usecase.ValidateEmailUseCase
import ru.matule.app.domain.usecase.ValidatePasswordUseCase
import ru.matule.app.presentation.common.Formatters
import java.time.LocalDateTime

class ValidatorsTest {
    private val email = ValidateEmailUseCase()
    private val password = ValidatePasswordUseCase()

    @Test
    fun `email matches name@domenname ru pattern`() {
        assertNull(email("name@domenname.ru"))
        assertNull(email("user123@mail2.com"))
        assertNotNull(email("Name@domenname.ru"))
        assertNotNull(email("name.surname@mail.ru"))
        assertNotNull(email("name@mail"))
        assertNotNull(email(""))
    }

    @Test
    fun `password requires length, cases, digits and special symbols`() {
        assertNull(password("oNQZnz\$Hx2"))
        assertNull(password("Abc def 12"))
        assertNotNull(password("Short1!"))
        assertNotNull(password("alllower1!"))
        assertNotNull(password("NoDigits!!"))
        assertNotNull(password("NoSpecial12"))
    }

    @Test
    fun `price and plural formatting`() {
        assertEquals("300 ₽", Formatters.price(300.0).replace(' ', ' '))
        assertEquals("Прошло 2 дня", Formatters.since(LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 3, 9, 0)))
        assertEquals("Прошло 5 дней", Formatters.since(LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 6, 9, 0)))
        assertEquals("Прошло 21 день", Formatters.since(LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 22, 9, 0)))
    }
}
