package ru.matule.app.domain.usecase

/**
 * Проверка email по шаблону «name@domenname.ru»: имя и доменное имя состоят
 * только из маленьких латинских букв и цифр, зона — из маленьких букв.
 */
class ValidateEmailUseCase {
    private val pattern = Regex("^[a-z0-9]+@[a-z0-9]+\\.[a-z]{2,}$")

    /** @return `null`, если email корректен, иначе текст ошибки. */
    operator fun invoke(email: String): String? = when {
        email.isBlank() -> "Введите email"
        !pattern.matches(email) -> "Email должен быть вида name@domenname.ru (маленькие буквы и цифры)"
        else -> null
    }
}

/**
 * Требования к надёжному паролю: не менее 8 символов, заглавные и строчные буквы,
 * цифры и специальные символы (пробел тоже считается специальным символом).
 */
class ValidatePasswordUseCase {
    /** @return `null`, если пароль надёжный, иначе текст ошибки. */
    operator fun invoke(password: String): String? {
        val missing = buildList {
            if (password.length < 8) add("не менее 8 символов")
            if (password.none { it.isUpperCase() }) add("заглавную букву")
            if (password.none { it.isLowerCase() }) add("строчную букву")
            if (password.none { it.isDigit() }) add("цифру")
            if (password.none { !it.isLetterOrDigit() }) add("спецсимвол или пробел")
        }
        return if (missing.isEmpty()) null else "Пароль должен содержать: " + missing.joinToString(", ")
    }
}
