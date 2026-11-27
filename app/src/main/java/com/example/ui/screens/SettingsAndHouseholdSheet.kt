package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.FormatUtils
import com.example.model.Household
import com.example.model.HouseholdRole
import com.example.model.NumeralStyle
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.example.ui.theme.LocalDisplayPrefs
import com.example.ui.theme.LocalStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsAndHouseholdSheet(
    household: Household,
    allHouseholds: List<Household>,
    currentUid: String,
    userProfile: UserProfile?,
    isLocalMode: Boolean = false,
    onJoinHousehold: (String, (String) -> Unit) -> Unit = { _, _ -> },
    onConnectGoogle: (() -> Unit)? = null,
    onSwitchHousehold: (String) -> Unit,
    onUpdateRole: (String, HouseholdRole) -> Unit,
    onRemoveMember: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onUpdateUserPrefs: (Map<String, Any>) -> Unit,
    onSignOut: () -> Unit,
    onWipeAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val prefs = LocalDisplayPrefs.current
    val clipboard = LocalClipboardManager.current
    val isOwner = household.ownerId == currentUid

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var joinCode by remember { mutableStateOf("") }
    var joinError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(strings.settingsTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            if (isLocalMode) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(strings.localModeBanner, style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = {
                                onDismiss()
                                onConnectGoogle?.invoke()
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_connect_google_btn")
                        ) {
                            Text(strings.connectGoogleBtn)
                        }
                    }
                }
            } else {
                // Household Switcher if multiple
                if (allHouseholds.size > 1) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        allHouseholds.forEach { hh ->
                            FilterChip(
                                selected = hh.id == household.id,
                                onClick = { onSwitchHousehold(hh.id) },
                                label = { Text(hh.name) }
                            )
                        }
                    }
                }

                // Invite Code Card
                Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), shape = MaterialTheme.shapes.large) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(strings.inviteCodeShareLabel, style = MaterialTheme.typography.labelMedium)
                            Text(household.inviteCode, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = { clipboard.setText(AnnotatedString(household.inviteCode)) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = strings.inviteCodeShareLabel)
                        }
                    }
                }

                // Join another household by invite code
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = MaterialTheme.shapes.medium) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.joinHouseholdTab, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.OutlinedTextField(
                                value = joinCode,
                                onValueChange = { joinCode = it.uppercase(); joinError = null },
                                label = { Text(strings.inviteCodeLabel) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("settings_join_code_input")
                            )
                            Button(
                                onClick = {
                                    joinError = null
                                    onJoinHousehold(joinCode) { joinError = it }
                                },
                                enabled = joinCode.trim().length >= 6,
                                modifier = Modifier.height(50.dp).testTag("settings_join_household_btn")
                            ) {
                                Text(strings.joinHouseholdBtn)
                            }
                        }
                        joinError?.let { err ->
                            Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Members & Roles
                Text(strings.householdMembersTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                household.memberUids.forEach { uid ->
                    val name = household.memberNames[uid] ?: uid.take(8)
                    val role = household.roleOf(uid)
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (uid == currentUid) "$name (${if (prefs.isArabic) "أنت" else "You"})" else name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isOwner && uid != household.ownerId) {
                                    IconButton(onClick = { onRemoveMember(uid) }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Rounded.PersonRemove, contentDescription = strings.deleteAction, tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            if (isOwner && uid != household.ownerId) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(HouseholdRole.MANAGER, HouseholdRole.MEMBER, HouseholdRole.VIEWER).forEach { r ->
                                        FilterChip(
                                            selected = role == r,
                                            onClick = { onUpdateRole(uid, r) },
                                            label = { Text(FormatUtils.roleLabel(r, prefs.isArabic)) }
                                        )
                                    }
                                }
                            } else {
                                Text(FormatUtils.roleLabel(role, prefs.isArabic), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                HorizontalDivider()
            }

            // Language
            Text(strings.languageSetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = prefs.language == "ar",
                    onClick = { onLanguageChange("ar") },
                    label = { Text(strings.arabicLabel) },
                    modifier = Modifier.testTag("settings_lang_ar")
                )
                FilterChip(
                    selected = prefs.language == "en",
                    onClick = { onLanguageChange("en") },
                    label = { Text(strings.englishLabel) },
                    modifier = Modifier.testTag("settings_lang_en")
                )
            }

            // Theme
            Text(strings.themeSetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            val curTheme = userProfile?.themeModeEnum() ?: ThemeMode.LIGHT
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m ->
                    FilterChip(
                        selected = curTheme == m,
                        onClick = { onThemeChange(m) },
                        label = { Text(m.name) }
                    )
                }
            }

            // Numerals
            Text(strings.numeralsSetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = prefs.numeralStyle == NumeralStyle.WESTERN,
                    onClick = { onUpdateUserPrefs(mapOf("numeralStyle" to NumeralStyle.WESTERN.name)) },
                    label = { Text("0-9") }
                )
                FilterChip(
                    selected = prefs.numeralStyle == NumeralStyle.EASTERN,
                    onClick = { onUpdateUserPrefs(mapOf("numeralStyle" to NumeralStyle.EASTERN.name)) },
                    label = { Text("٠-٩") }
                )
            }

            // Currency
            Text(strings.currencySetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("SAR", "AED", "KWD", "EGP", "USD").forEach { cur ->
                    FilterChip(
                        selected = prefs.currency == cur,
                        onClick = { onUpdateUserPrefs(mapOf("currency" to cur)) },
                        label = { Text(cur) }
                    )
                }
            }

            // Alert window
            Text(strings.alertWindowLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            val alertDays = (userProfile?.expiryAlertDays ?: 3L).toInt()
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 3, 5, 7).forEach { d ->
                    FilterChip(
                        selected = alertDays == d,
                        onClick = { onUpdateUserPrefs(mapOf("expiryAlertDays" to d.toLong())) },
                        label = { Text("${FormatUtils.formatDigits(d.toString(), prefs.numeralStyle)} ${strings.daysOutSuffix}") }
                    )
                }
            }

            // Toggles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.hijriToggle, style = MaterialTheme.typography.bodyLarge)
                Switch(checked = prefs.useHijri, onCheckedChange = { onUpdateUserPrefs(mapOf("useHijri" to it)) })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.quietHoursToggle, style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = userProfile?.quietHoursEnabled ?: true,
                    onCheckedChange = { onUpdateUserPrefs(mapOf("quietHoursEnabled" to it)) }
                )
            }

            HorizontalDivider()

            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_sign_out_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (isLocalMode) {
                        if (prefs.isArabic) "العودة لشاشة الدخول" else "Back to Welcome Screen"
                    } else {
                        strings.signOut
                    }
                )
            }

            if (!isLocalMode) {
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.deleteAccountData, color = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteAccountData) },
            text = { Text(strings.deleteConfirmMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onWipeAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
}
