package com.dhruvanbhalara.dozetap.ui.screens.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dhruvanbhalara.dozetap.R
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.domain.repository.DarkThemeConfig
import com.dhruvanbhalara.dozetap.ui.util.localizedDisplayLabel
import com.dhruvanbhalara.dozetap.util.HapticFeedbackUtil

/** Maps [DarkThemeConfig] to its localized string resource ID. Lives in the UI layer to keep domain clean. */
@StringRes
private fun DarkThemeConfig.labelRes(): Int = when (this) {
    DarkThemeConfig.FOLLOW_SYSTEM -> R.string.settings_theme_follow_system
    DarkThemeConfig.LIGHT -> R.string.settings_theme_light
    DarkThemeConfig.DARK -> R.string.settings_theme_dark
    DarkThemeConfig.AMOLED -> R.string.settings_theme_amoled
}

/**
 * Settings screen displaying app preferences, appearance configuration, general settings,
 * and system about disclosures using system-native Material 3 design.
 *
 * @param viewModel ViewModel managing application settings.
 * @param onNavigateBack Callback for navigating back to the home screen.
 * @param modifier Root layout modifier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var showDefaultTimeoutDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showShizukuDialog by remember { mutableStateOf(false) }

    val currentLanguageLabel = when (uiState.appLanguage) {
        "hi" -> stringResource(R.string.lang_hindi)
        else -> stringResource(R.string.lang_english)
    }

    val triggerHapticClick = {
        if (uiState.vibrateOnChange) {
            HapticFeedbackUtil.performHapticClick(context)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        triggerHapticClick()
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_close)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Section: Preferences
            SettingsSectionHeader(title = stringResource(R.string.settings_section_preferences))
            SettingsGroupContainer {
                SettingsClickableItem(
                    icon = Icons.Rounded.Timer,
                    title = stringResource(R.string.settings_item_default_timeout),
                    summary = uiState.defaultTimeout.localizedDisplayLabel(),
                    onClick = {
                        triggerHapticClick()
                        showDefaultTimeoutDialog = true
                    }
                )
                SettingsDivider()
                SettingsSwitchItem(
                    icon = Icons.Rounded.Subtitles,
                    title = stringResource(R.string.tiles_show_labels_title),
                    summary = stringResource(R.string.tiles_show_labels_sub),
                    checked = uiState.showTextLabels,
                    onCheckedChange = { checked ->
                        triggerHapticClick()
                        viewModel.setShowTextLabelsEnabled(checked)
                    }
                )
                SettingsDivider()
                SettingsSwitchItem(
                    icon = Icons.Rounded.Vibration,
                    title = stringResource(R.string.tiles_vibrate_title),
                    summary = stringResource(R.string.tiles_vibrate_sub),
                    checked = uiState.vibrateOnChange,
                    onCheckedChange = { checked ->
                        if (checked) {
                            HapticFeedbackUtil.performHapticClick(context)
                        }
                        viewModel.setVibrateOnChangeEnabled(checked)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section: Appearance
            SettingsSectionHeader(title = stringResource(R.string.settings_section_appearance))
            SettingsGroupContainer {
                SettingsClickableItem(
                    icon = Icons.Rounded.DarkMode,
                    title = stringResource(R.string.settings_item_dark_mode),
                    summary = stringResource(uiState.darkThemeConfig.labelRes()),
                    onClick = {
                        triggerHapticClick()
                        showThemeDialog = true
                    }
                )
                SettingsDivider()
                SettingsSwitchItem(
                    icon = Icons.Rounded.Palette,
                    title = stringResource(R.string.settings_item_dynamic_color),
                    summary = stringResource(R.string.settings_item_dynamic_color_sub),
                    checked = uiState.isDynamicColorEnabled,
                    onCheckedChange = { checked ->
                        triggerHapticClick()
                        viewModel.setDynamicColorEnabled(checked)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section: General
            SettingsSectionHeader(title = stringResource(R.string.settings_section_general))
            SettingsGroupContainer {
                SettingsClickableItem(
                    icon = Icons.Rounded.Language,
                    title = stringResource(R.string.settings_item_language),
                    summary = currentLanguageLabel,
                    onClick = {
                        triggerHapticClick()
                        showLanguageDialog = true
                    }
                )
                SettingsDivider()
                SettingsClickableItem(
                    icon = Icons.Rounded.BatteryFull,
                    title = stringResource(R.string.settings_item_battery_opt),
                    summary = stringResource(R.string.settings_item_battery_opt_sub),
                    onClick = {
                        triggerHapticClick()
                        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            try {
                                val appIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(appIntent)
                            } catch (_: Exception) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        }
                    }
                )
                SettingsDivider()
                SettingsClickableItem(
                    icon = Icons.Rounded.Bolt,
                    title = stringResource(R.string.settings_item_shizuku),
                    summary = stringResource(R.string.settings_item_shizuku_sub),
                    onClick = {
                        triggerHapticClick()
                        showShizukuDialog = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section: About & Support
            SettingsSectionHeader(title = stringResource(R.string.settings_section_about_support))
            SettingsGroupContainer {
                ListItem(
                    headlineContent = {
                        Text(
                            text = stringResource(R.string.settings_item_about, stringResource(R.string.app_name)),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    supportingContent = {
                        Text(
                            text = stringResource(R.string.settings_item_about_sub, uiState.appVersion),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                SettingsDivider()
                SettingsClickableItem(
                    icon = Icons.Rounded.Security,
                    title = stringResource(R.string.settings_item_privacy),
                    summary = stringResource(R.string.settings_item_privacy_sub),
                    onClick = {
                        triggerHapticClick()
                        showPrivacyDialog = true
                    }
                )
                SettingsDivider()
                SettingsClickableItem(
                    icon = Icons.Rounded.Code,
                    title = stringResource(R.string.settings_item_github),
                    summary = stringResource(R.string.settings_item_github_sub),
                    onClick = {
                        triggerHapticClick()
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(com.dhruvanbhalara.dozetap.util.AppConstants.GITHUB_REPO_URL))
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            // Ignored if browser unavailable
                        }
                    }
                )
                SettingsDivider()
                SettingsClickableItem(
                    icon = Icons.Rounded.Feedback,
                    title = stringResource(R.string.settings_item_feedback),
                    summary = stringResource(R.string.settings_item_feedback_sub),
                    onClick = {
                        triggerHapticClick()
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:${com.dhruvanbhalara.dozetap.util.AppConstants.SUPPORT_EMAIL}?subject=${Uri.encode(com.dhruvanbhalara.dozetap.util.AppConstants.FEEDBACK_SUBJECT)}")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            // Ignored if email client unavailable
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Dialog: Default Timeout Selection
    if (showDefaultTimeoutDialog) {
        val presets = remember { TimeoutOption.DEFAULT_PRESETS }
        AlertDialog(
            onDismissRequest = { showDefaultTimeoutDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = stringResource(R.string.settings_dialog_select_timeout),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column {
                    presets.forEach { option ->
                        val isOptionSelected = uiState.defaultTimeout.milliseconds == option.milliseconds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    triggerHapticClick()
                                    viewModel.setDefaultTimeout(option)
                                    showDefaultTimeoutDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                        ) {
                            RadioButton(
                                selected = isOptionSelected,
                                onClick = {
                                    triggerHapticClick()
                                    viewModel.setDefaultTimeout(option)
                                    showDefaultTimeoutDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = option.localizedDisplayLabel(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDefaultTimeoutDialog = false }) {
                    Text(text = stringResource(R.string.btn_close))
                }
            }
        )
    }

    // Dialog: Theme Selection
    if (showThemeDialog) {
        val themes = remember {
            listOf(
                DarkThemeConfig.FOLLOW_SYSTEM,
                DarkThemeConfig.LIGHT,
                DarkThemeConfig.DARK,
                DarkThemeConfig.AMOLED
            )
        }
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = stringResource(R.string.settings_dialog_select_theme),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column {
                    themes.forEach { config ->
                        val isConfigSelected = uiState.darkThemeConfig == config
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    triggerHapticClick()
                                    viewModel.setDarkThemeConfig(config)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                        ) {
                            RadioButton(
                                selected = isConfigSelected,
                                onClick = {
                                    triggerHapticClick()
                                    viewModel.setDarkThemeConfig(config)
                                    showThemeDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = stringResource(config.labelRes()),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text(text = stringResource(R.string.btn_close))
                }
            }
        )
    }

    // Dialog: Language Selection
    if (showLanguageDialog) {
        val languages = remember {
            listOf(
                "en" to R.string.lang_english,
                "hi" to R.string.lang_hindi
            )
        }
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = stringResource(R.string.settings_dialog_select_language),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column {
                    languages.forEach { (tag, labelResId) ->
                        val isLangSelected = uiState.appLanguage == tag
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    triggerHapticClick()
                                    viewModel.setAppLanguage(tag)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                        ) {
                            RadioButton(
                                selected = isLangSelected,
                                onClick = {
                                    triggerHapticClick()
                                    viewModel.setAppLanguage(tag)
                                    showLanguageDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = stringResource(labelResId),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(text = stringResource(R.string.btn_close))
                }
            }
        )
    }

    // Dialog: Privacy Policy
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.settings_item_privacy),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = com.dhruvanbhalara.dozetap.util.AppConstants.PRIVACY_POLICY_TEXT,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(text = stringResource(R.string.btn_got_it))
                }
            }
        )
    }

    // Dialog: Shizuku Information
    if (showShizukuDialog) {
        AlertDialog(
            onDismissRequest = { showShizukuDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.settings_item_shizuku),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_dialog_shizuku_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { showShizukuDialog = false }) {
                    Text(text = stringResource(R.string.btn_got_it))
                }
            }
        )
    }
}

/**
 * Section header text styled consistently with Pixel Settings category headers.
 *
 * @param title Header title text.
 * @param modifier Layout modifier.
 */
@Composable
private fun SettingsSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
    )
}

/**
 * Tonal surface container grouping settings items into a card shape.
 *
 * @param modifier Layout modifier.
 * @param content Grouped settings items.
 */
@Composable
private fun SettingsGroupContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            content()
        }
    }
}

/**
 * Horizontal divider separating items within a [SettingsGroupContainer].
 */
@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

/**
 * Clickable settings item displaying an icon, title, and summary using standard M3 [ListItem].
 *
 * @param icon Leading item icon.
 * @param title Item headline title.
 * @param summary Item supporting summary text.
 * @param onClick Invoked when the item row is clicked.
 * @param modifier Layout modifier.
 */
@Composable
private fun SettingsClickableItem(
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        },
        supportingContent = {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
}

/**
 * Settings item with a trailing toggle switch using standard M3 [ListItem] and [Switch].
 *
 * @param icon Leading item icon.
 * @param title Item headline title.
 * @param summary Item supporting summary text.
 * @param checked Current switch state.
 * @param onCheckedChange Invoked when the switch toggle state changes.
 * @param modifier Layout modifier.
 */
@Composable
private fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        },
        supportingContent = {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    )
}
