package com.example.habittracker

import org.junit.Assert.assertEquals
import org.junit.Test

class RegisterValidationTest {

    private fun validate(username: String, email: String, password: String, firstName: String): List<String> {
        val errors = mutableListOf<String>()
        if (username.isBlank()) errors.add("Логин обязателен")
        else if (username.length < 3 || username.length > 50) errors.add("Логин: 3–50 символов")
        if (email.isBlank()) errors.add("Email обязателен")
        else if (!email.contains("@") || !email.substringAfter("@").contains(".")) errors.add("Некорректный email")
        if (password.isBlank()) errors.add("Пароль обязателен")
        else if (password.length < 6) errors.add("Пароль: минимум 6 символов")
        if (firstName.isBlank()) errors.add("Имя обязательно")
        return errors
    }

    @Test
    fun validRegistration_hasNoErrors() {
        val errors = validate("testuser", "test@mail.ru", "123456", "Иван")
        assertEquals(0, errors.size)
    }

    @Test
    fun blankFields_shouldReportAll() {
        val errors = validate("", "", "", "")
        assertEquals(4, errors.size)
    }

    @Test
    fun shortUsername_shouldFail() {
        val errors = validate("ab", "test@mail.ru", "123456", "Иван")
        assertEquals(listOf("Логин: 3–50 символов"), errors)
    }

    @Test
    fun shortPassword_shouldFail() {
        val errors = validate("testuser", "test@mail.ru", "12345", "Иван")
        assertEquals(listOf("Пароль: минимум 6 символов"), errors)
    }

    @Test
    fun badEmail_shouldFail() {
        val errors = validate("testuser", "testmail.ru", "123456", "Иван")
        assertEquals(listOf("Некорректный email"), errors)
    }
}