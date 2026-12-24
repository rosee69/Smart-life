package ua.edu.mobile.smartlife.ui.auth

object RegisterValidator {

    fun validate(
        username: String,
        password: String,
        email: String,
        firstName: String,
        lastName: String
    ): String? {

        if (
            username.isBlank() ||
            password.isBlank() ||
            email.isBlank() ||
            firstName.isBlank() ||
            lastName.isBlank()
        ) {
            return "Заповніть усі поля!"
        }

        if (!email.contains("@")) {
            return "Введіть коректну електронну адресу."
        }

        if (password.length < 6) {
            return "Пароль повинен містити щонайменше 6 символів."
        }

        return null
    }
}