package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.model.PantryItem
import com.example.model.StorageLocation
import com.example.model.UiState
import com.example.ui.screens.AuthAndOnboardingScreen
import com.example.ui.theme.AppDisplayPrefs
import com.example.ui.theme.QadrTheme
import com.example.viewmodel.LocalSessionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuickEntryFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun authScreen_offersOneTapGoogleSignIn_andDirectLocalOpen() {
        var localOpened = false
        composeRule.setContent {
            QadrTheme(displayPrefs = AppDisplayPrefs(language = "ar")) {
                AuthAndOnboardingScreen(
                    currentLanguage = "ar",
                    onLanguageChange = {},
                    onboardingDone = false,
                    onOnboardingDone = {},
                    onOpenLocalMode = { localOpened = true },
                    onAuthSuccess = {}
                )
            }
        }

        composeRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("quick_local_open_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("quick_local_open_button").performClick()

        assertTrue(localOpened)
    }

    @Test
    fun localSessionViewModel_isPreSeeded_andMutatesInMemory() {
        val vm = LocalSessionViewModel("ar")
        assertTrue(vm.isLocalMode)
        val initial = (vm.pantryItemsState.value as UiState.Success).data
        assertTrue(initial.isNotEmpty())

        val initialCount = initial.size
        vm.addPantryItem(
            PantryItem(
                nameAr = "تمر سكري",
                nameEn = "Sukkari Dates",
                category = "PANTRY",
                storageLocation = StorageLocation.PANTRY.name,
                quantity = 2.0,
                initialQuantity = 2.0,
                unit = "kg"
            )
        )
        val updated = (vm.pantryItemsState.value as UiState.Success).data
        assertEquals(initialCount + 1, updated.size)
    }
}
