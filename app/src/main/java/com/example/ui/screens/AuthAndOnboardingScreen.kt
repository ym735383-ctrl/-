package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.AuthManager
import com.example.domain.FoodKnowledgeEntry
import com.example.domain.ShelfLifeCatalog
import com.example.ui.components.QadrBrandMark
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.QadrGreen50
import com.example.ui.theme.QadrSaffron50
import com.example.ui.theme.QadrTeal50
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AuthAndOnboardingScreen(
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    onboardingDone: Boolean,
    onOnboardingDone: () -> Unit,
    onOpenLocalMode: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showHowItWorks by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        AuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        QadrGreen50,
                        MaterialTheme.colorScheme.background,
                        QadrTeal50.copy(alpha = 0.55f),
                        QadrSaffron50.copy(alpha = 0.55f)
                    )
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Brand + instant language toggle (Arabic / English)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QadrBrandMark(size = 40.dp, showWordmark = true)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.testTag("language_selector")) {
                    SegmentedButton(
                        selected = currentLanguage == "ar",
                        onClick = { onLanguageChange("ar") },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text(strings.arabicLabel) }
                    SegmentedButton(
                        selected = currentLanguage == "en",
                        onClick = { onLanguageChange("en") },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text(strings.englishLabel) }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Single clean ready-to-enter card (no multi-step barrier)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_qadr_hero_kitchen),
                        contentDescription = strings.appName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(MaterialTheme.shapes.large),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = strings.brandTagline,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.simpleLoginSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    authError?.let { err ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!onboardingDone) onOnboardingDone()
                            authError = null
                            isSigningIn = true
                            AuthManager.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isSigningIn = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isSigningIn = false
                                    authError = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isSigningIn = false }
                            )
                        },
                        enabled = !isSigningIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(strings.signInWithGoogle, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            if (!onboardingDone) onOnboardingDone()
                            onOpenLocalMode()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quick_local_open_button")
                    ) {
                        Text(strings.quickOpenLocal, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            TextButton(
                onClick = { showHowItWorks = true },
                modifier = Modifier.testTag("how_it_works_button")
            ) {
                Text(strings.howItWorks)
            }
        }
    }

    if (showHowItWorks) {
        androidx.compose.material3.ModalBottomSheet(onDismissRequest = { showHowItWorks = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.howItWorks, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                listOf(
                    Triple(Icons.Rounded.Kitchen, strings.onboardingTitle1, strings.onboardingDesc1),
                    Triple(Icons.Rounded.AutoAwesome, strings.onboardingTitle2, strings.onboardingDesc2),
                    Triple(Icons.Rounded.Savings, strings.onboardingTitle3, strings.onboardingDesc3)
                ).forEach { (icon, title, desc) ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HouseholdSetupScreen(
    busy: Boolean,
    onCreateHousehold: (
        name: String,
        adults: Int,
        children: Int,
        currency: String,
        useHijri: Boolean,
        staples: List<FoodKnowledgeEntry>,
        onError: (String) -> Unit
    ) -> Unit,
    onJoinHousehold: (code: String, onError: (String) -> Unit) -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    var modeTab by remember { mutableIntStateOf(0) } // 0 = create, 1 = join
    var householdName by remember { mutableStateOf(if (prefs.isArabic) "منزلنا" else "Our Home") }
    var adults by remember { mutableIntStateOf(2) }
    var children by remember { mutableIntStateOf(2) }
    var currency by remember { mutableStateOf("SAR") }
    var useHijri by remember { mutableStateOf(true) }
    var inviteCode by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val selectedStaples = remember {
        mutableStateListOf<FoodKnowledgeEntry>().apply {
            addAll(ShelfLifeCatalog.starterStaples.take(6))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QadrBrandMark(size = 36.dp)
                TextButton(onClick = onSignOut) {
                    Text(strings.signOut)
                }
            }

            Text(strings.setupHouseholdTitle, style = MaterialTheme.typography.headlineMedium)

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = modeTab == 0,
                    onClick = { modeTab = 0; errorMsg = null },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text(strings.createHouseholdTab) }
                SegmentedButton(
                    selected = modeTab == 1,
                    onClick = { modeTab = 1; errorMsg = null },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text(strings.joinHouseholdTab) }
            }

            errorMsg?.let {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp))
                }
            }

            if (modeTab == 0) {
                OutlinedTextField(
                    value = householdName,
                    onValueChange = { householdName = it },
                    label = { Text(strings.householdNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("household_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StepperTile(
                        label = strings.adultsLabel,
                        value = adults,
                        min = 1,
                        onValueChange = { adults = it },
                        modifier = Modifier.weight(1f)
                    )
                    StepperTile(
                        label = strings.childrenLabel,
                        value = children,
                        min = 0,
                        onValueChange = { children = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SAR", "AED", "KWD", "EGP", "USD").forEach { cur ->
                        FilterChip(
                            selected = currency == cur,
                            onClick = { currency = cur },
                            label = { Text(cur) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.hijriToggle, style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = useHijri, onCheckedChange = { useHijri = it })
                }

                Text(strings.starterPantryTitle, style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShelfLifeCatalog.starterStaples.forEach { entry ->
                        val isSelected = selectedStaples.any { it.key == entry.key }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedStaples.removeAll { it.key == entry.key }
                                else selectedStaples.add(entry)
                            },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text(if (prefs.isArabic) entry.nameAr else entry.nameEn) }
                        )
                    }
                }

                Button(
                    onClick = {
                        errorMsg = null
                        onCreateHousehold(
                            householdName, adults, children, currency, useHijri,
                            selectedStaples.toList()
                        ) { errorMsg = it }
                    },
                    enabled = !busy && householdName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("create_household_button")
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary)
                    else Text(strings.createAndEnter)
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                        OutlinedTextField(
                            value = inviteCode,
                            onValueChange = { inviteCode = it.uppercase() },
                            label = { Text(strings.inviteCodeLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("invite_code_input")
                        )
                        OutlinedButton(
                            onClick = {
                                errorMsg = null
                                onJoinHousehold(inviteCode) { errorMsg = it }
                            },
                            enabled = !busy && inviteCode.length >= 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("join_household_button")
                        ) {
                            if (busy) CircularProgressIndicator(Modifier.size(20.dp))
                            else Text(strings.joinHouseholdBtn)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepperTile(
    label: String,
    value: Int,
    min: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { if (value > min) onValueChange(value - 1) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label")
                }
                Text(value.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = { onValueChange(value + 1) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase $label")
                }
            }
        }
    }
}
