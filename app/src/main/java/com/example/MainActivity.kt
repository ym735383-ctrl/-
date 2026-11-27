package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.data.firebase.AuthManager
import com.example.data.firebase.AuthManager.authStateFlow
import com.example.data.firebase.HouseholdCoreRepository
import com.example.data.firebase.PantryAndPlanRepository
import com.example.data.prefs.LocalPreferencesStore
import com.example.model.NumeralStyle
import com.example.model.ThemeMode
import com.example.model.UiState
import com.example.ui.components.QadrBrandMark
import com.example.ui.screens.AuthAndOnboardingScreen
import com.example.ui.screens.HouseholdSetupScreen
import com.example.ui.screens.MainShellScreen
import com.example.ui.theme.AppDisplayPrefs
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.QadrTheme
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.HouseholdViewModel
import com.example.viewmodel.LocalSessionViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // MUST initialize App Check immediately after super.onCreate before any Firebase AI calls or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            QadrRootApp()
        }
    }
}

@Composable
fun QadrRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localPrefs = remember(context) { LocalPreferencesStore(context.applicationContext) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val authUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val savedLang by localPrefs.languageFlow.collectAsStateWithLifecycle(initialValue = "ar")
    val onboardingDone by localPrefs.onboardingDoneFlow.collectAsStateWithLifecycle(initialValue = false)
    val savedTheme by localPrefs.themeModeFlow.collectAsStateWithLifecycle(initialValue = "LIGHT")
    val isOnline by remember(localPrefs) { localPrefs.observeOnlineStatus() }
        .collectAsStateWithLifecycle(initialValue = true)

    var useLocalMode by rememberSaveable { mutableStateOf(false) }

    val localThemeMode = remember(savedTheme) {
        enumValues<ThemeMode>().firstOrNull { it.name == savedTheme } ?: ThemeMode.LIGHT
    }

    val user = authUser
    if (user == null) {
        if (useLocalMode) {
            val localVm: LocalSessionViewModel = viewModel(
                key = "local_session",
                factory = remember {
                    object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return LocalSessionViewModel(savedLang) as T
                        }
                    }
                }
            )
            val localAiVm: AiAssistantViewModel = viewModel(key = "ai_local")
            val localHousehold by localVm.localHousehold.collectAsStateWithLifecycle()
            val localProfileState by localVm.userProfileState.collectAsStateWithLifecycle()
            val localProfile = (localProfileState as? UiState.Success)?.data
            val displayLang = localProfile?.language ?: savedLang
            val themeMode = localProfile?.themeModeEnum() ?: localThemeMode
            val displayPrefs = AppDisplayPrefs(
                language = displayLang,
                numeralStyle = localProfile?.numeralStyleEnum() ?: NumeralStyle.WESTERN,
                currency = localProfile?.currency ?: localHousehold.currency,
                useHijri = localProfile?.useHijri ?: localHousehold.useHijri
            )

            QadrTheme(themeMode = themeMode, displayPrefs = displayPrefs) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainShellScreen(
                        household = localHousehold,
                        allHouseholds = listOf(localHousehold),
                        session = localVm,
                        aiVm = localAiVm,
                        isOnline = isOnline,
                        onLanguageChange = { lang -> scope.launch { localPrefs.setLanguage(lang) } },
                        onThemeChange = { mode -> scope.launch { localPrefs.setThemeMode(mode.name) } },
                        onConnectGoogle = {
                            AuthManager.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { useLocalMode = false },
                                onAuthError = { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                },
                                scope = scope
                            )
                        },
                        onSignOut = { useLocalMode = false }
                    )
                }
            }
        } else {
            QadrTheme(
                themeMode = localThemeMode,
                displayPrefs = AppDisplayPrefs(language = savedLang)
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AuthAndOnboardingScreen(
                        currentLanguage = savedLang,
                        onLanguageChange = { lang -> scope.launch { localPrefs.setLanguage(lang) } },
                        onboardingDone = onboardingDone,
                        onOnboardingDone = { scope.launch { localPrefs.setOnboardingDone(true) } },
                        onOpenLocalMode = { useLocalMode = true },
                        onAuthSuccess = { useLocalMode = false }
                    )
                }
            }
        }
    } else {
        key(user.uid) {
            val uid = user.uid
            val householdVm: HouseholdViewModel = viewModel(
                key = "hh_$uid",
                factory = remember(uid, context) {
                    object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            val appCtx = context.applicationContext
                            val coreRepo = HouseholdCoreRepository(appCtx)
                            val pantryRepo = PantryAndPlanRepository(appCtx)
                            return HouseholdViewModel(coreRepo, pantryRepo, uid, savedLang) as T
                        }
                    }
                }
            )
            val aiVm: AiAssistantViewModel = viewModel(key = "ai_$uid")

            val userProfileState by householdVm.userProfileState.collectAsStateWithLifecycle()
            val householdsState by householdVm.householdsState.collectAsStateWithLifecycle()
            val activeHousehold by householdVm.activeHousehold.collectAsStateWithLifecycle()
            val busy by householdVm.actionBusy.collectAsStateWithLifecycle()
            val autoSetupError by householdVm.autoSetupError.collectAsStateWithLifecycle()

            val profile = (userProfileState as? UiState.Success)?.data
            val displayLang = profile?.language ?: savedLang
            val themeMode = profile?.themeModeEnum() ?: localThemeMode
            val displayPrefs = AppDisplayPrefs(
                language = displayLang,
                numeralStyle = profile?.numeralStyleEnum() ?: NumeralStyle.WESTERN,
                currency = profile?.currency ?: activeHousehold?.currency ?: "SAR",
                useHijri = profile?.useHijri ?: activeHousehold?.useHijri ?: true
            )

            QadrTheme(themeMode = themeMode, displayPrefs = displayPrefs) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when (val hhState = householdsState) {
                        is UiState.Loading -> LoadingSplash()
                        is UiState.Error -> {
                            val strings = LocalStrings.current
                            Box(
                                modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(hhState.message, color = MaterialTheme.colorScheme.error)
                                    Button(onClick = {
                                        AuthManager.signOut(credentialManager, scope)
                                    }) {
                                        Text(strings.signOut)
                                    }
                                }
                            }
                        }
                        is UiState.Success -> {
                            val hhList = hhState.data
                            val active = activeHousehold
                            if (hhList.isEmpty() || active == null) {
                                LaunchedEffect(uid, hhList.size) {
                                    if (hhList.isEmpty()) {
                                        householdVm.ensureDefaultHouseholdIfEmpty(displayLang)
                                    }
                                }
                                if (autoSetupError == null) {
                                    LoadingSplash()
                                } else {
                                    HouseholdSetupScreen(
                                        busy = busy,
                                        onCreateHousehold = { name, adults, children, cur, hijri, staples, onErr ->
                                            householdVm.createHousehold(name, adults, children, cur, hijri, staples, onErr)
                                        },
                                        onJoinHousehold = { code, onErr ->
                                            householdVm.joinHousehold(code, onErr)
                                        },
                                        onSignOut = {
                                            AuthManager.signOut(credentialManager, scope)
                                        }
                                    )
                                }
                            } else {
                                MainShellScreen(
                                    household = active,
                                    allHouseholds = hhList,
                                    session = householdVm,
                                    aiVm = aiVm,
                                    isOnline = isOnline,
                                    onLanguageChange = { lang ->
                                        scope.launch { localPrefs.setLanguage(lang) }
                                    },
                                    onThemeChange = { mode ->
                                        scope.launch { localPrefs.setThemeMode(mode.name) }
                                    },
                                    onSignOut = {
                                        AuthManager.signOut(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingSplash() {
    val strings = LocalStrings.current
    Box(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QadrBrandMark(size = 56.dp, showWordmark = true)
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text(strings.loading, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
