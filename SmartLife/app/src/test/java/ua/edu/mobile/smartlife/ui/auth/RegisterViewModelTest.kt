package ua.edu.mobile.smartlife.ui.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RegisterViewModelTest {

    @Test
    fun validateInvalidEmail() {
        val result = RegisterValidator.validate(
            username = "testuser",
            password = "password123",
            email = "invalid-email",
            firstName = "Test",
            lastName = "User"
        )

        assertEquals("Введіть коректну електронну адресу.", result)
    }

    @Test
    fun validateShortPassword() {
        val result = RegisterValidator.validate(
            username = "testuser",
            password = "123",
            email = "test@example.com",
            firstName = "Test",
            lastName = "User"
        )

        assertEquals(
            "Пароль повинен містити щонайменше 6 символів.",
            result
        )
    }

    @Test
    fun validateEmptyFields() {
        val result = RegisterValidator.validate(
            username = "testuser",
            password = "password123",
            email = "test@example.com",
            firstName = "",
            lastName = "User"
        )

        assertEquals("Заповніть усі поля!", result)
    }

    @Test
    fun validateCorrectData() {
        val result = RegisterValidator.validate(
            username = "testuser",
            password = "password123",
            email = "test@example.com",
            firstName = "Test",
            lastName = "User"
        )

        assertNull(result)
    }
}