package ua.edu.mobile.smartlife.ui.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import ua.edu.mobile.smartlife.data.preferences.UserSettings
import ua.edu.mobile.smartlife.ui.theme.SmartlifeTheme

class ProfileScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun profileScreenDisplaysSettings() {
        composeTestRule.setContent {
            SmartlifeTheme {
                ProfileScreen(
                    userSettings = UserSettings(),
                    profileState = ProfileUiState(),
                    onUserNameChange = {},
                    onThemeChange = {},
                    onWaterGoalChange = {},
                    onPhotoSelected = {},
                    onPhotoDeleted = {},
                    onLogout = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Налаштування")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Особистий профіль")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Тема оформлення")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Денна норма води")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Зберегти норму води")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Вийти з акаунта")
            .performScrollTo()
            .assertIsDisplayed()
    }
}

