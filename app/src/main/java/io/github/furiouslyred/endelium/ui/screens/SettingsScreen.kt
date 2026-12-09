package io.github.furiouslyred.endelium.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.furiouslyred.endelium.BuildConfig
import io.github.furiouslyred.endelium.core.PrefKeys
import io.github.furiouslyred.endelium.ui.SettingsState
import io.github.furiouslyred.endelium.ui.components.SettingsActionRow
import io.github.furiouslyred.endelium.ui.components.SettingsInfoRow
import io.github.furiouslyred.endelium.ui.components.SettingsSection
import io.github.furiouslyred.endelium.ui.components.SettingsSwitchRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(state: SettingsState) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Endelium",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Endel, without the subscription scaffolding.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                    )
                }
            }

            item {
                SettingsSection(title = "Premium") {
                    SettingsSwitchRow(
                        title = "Unlock premium",
                        description = "Endel is told the account holds an active subscription.",
                        checked = state.unlockPremium,
                        onCheckedChange = state::updateUnlockPremium,
                    )
                }
            }

            item {
                SettingsSection(title = "Appearance") {
                    SettingsSwitchRow(
                        title = "Dynamic colour",
                        description = "Follow the system wallpaper palette on Android 12 and newer.",
                        checked = state.dynamicColor,
                        onCheckedChange = state::updateDynamicColor,
                    )
                    SettingsSwitchRow(
                        title = "Pure black",
                        description = "Use an AMOLED-friendly background in dark mode.",
                        checked = state.amoled,
                        onCheckedChange = state::updateAmoled,
                    )
                    SettingsSwitchRow(
                        title = "Dark mode",
                        description = "Off follows the system setting.",
                        checked = state.themeMode == PrefKeys.THEME_DARK,
                        onCheckedChange = { dark ->
                            state.updateThemeMode(if (dark) PrefKeys.THEME_DARK else PrefKeys.THEME_SYSTEM)
                        },
                    )
                }
            }

            item {
                SettingsSection(title = "Diagnostics") {
                    SettingsActionRow(
                        title = "Installed hooks",
                        description = "Tap to cycle which licence hooks are installed. " +
                            "Use it to bisect a startup crash.",
                        value = hookMaskLabel(state.hookMask),
                        onClick = { state.updateHookMask(nextHookMask(state.hookMask)) },
                    )
                }
            }

            item {
                SettingsSection(title = "Module") {
                    SettingsInfoRow(title = "Version", value = BuildConfig.VERSION_NAME)
                    SettingsInfoRow(title = "Scope", value = "com.endel.endel")
                    SettingsInfoRow(title = "Framework", value = "LSPosed 2.0+ / Vector")
                }
            }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Toggles apply the next time Endel reads its licence state, " +
                            "normally on the next launch. Hook results are written to the " +
                            "LSPosed module log.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Personal build. Not affiliated with Endel Sound GmbH.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
        }
    }
}

private fun hookMaskLabel(mask: Int): String = when (mask) {
    PrefKeys.HOOK_ALL -> "All three"
    PrefKeys.HOOK_SUBSCRIBED -> "isSubscribed"
    PrefKeys.HOOK_PAID -> "isPaid"
    PrefKeys.HOOK_TYPE -> "getType"
    0 -> "None"
    else -> "Custom ($mask)"
}

private fun nextHookMask(mask: Int): Int = when (mask) {
    PrefKeys.HOOK_ALL -> PrefKeys.HOOK_SUBSCRIBED
    PrefKeys.HOOK_SUBSCRIBED -> PrefKeys.HOOK_PAID
    PrefKeys.HOOK_PAID -> PrefKeys.HOOK_TYPE
    PrefKeys.HOOK_TYPE -> 0
    else -> PrefKeys.HOOK_ALL
}
