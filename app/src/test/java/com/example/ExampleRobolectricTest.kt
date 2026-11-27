package com.example

import android.content.Context
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.ui.theme.AppDisplayPrefs
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.QadrTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appName_matchesQadrAi() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("QADR AI", appName)
    }

    @Test
    fun qadrTheme_providesRtlInArabic_andLtrInEnglish() {
        var arDir: LayoutDirection? = null
        var enDir: LayoutDirection? = null
        var arTitle = ""
        var enTitle = ""

        composeRule.setContent {
            QadrTheme(displayPrefs = AppDisplayPrefs(language = "ar")) {
                arDir = LocalLayoutDirection.current
                arTitle = LocalStrings.current.appName
            }
            QadrTheme(displayPrefs = AppDisplayPrefs(language = "en")) {
                enDir = LocalLayoutDirection.current
                enTitle = LocalStrings.current.appName
            }
        }

        assertEquals(LayoutDirection.Rtl, arDir)
        assertEquals(LayoutDirection.Ltr, enDir)
        assertEquals("قَدْر AI", arTitle)
        assertEquals("QADR AI", enTitle)
    }
}
