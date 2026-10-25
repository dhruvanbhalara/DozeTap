package com.dhruvanbhalara.dozetap.ui.screens.home

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dhruvanbhalara.dozetap.R
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.ui.components.PermissionBanner
import com.dhruvanbhalara.dozetap.ui.util.localizedDisplayLabel
import com.dhruvanbhalara.dozetap.ui.util.localizedShortLabel
import com.dhruvanbhalara.dozetap.util.HapticFeedbackUtil

/**
 * Main dashboard screen designed in the Android System / Pixel Settings Material 3 aesthetic.
 *
 * Displays the active screen timeout in a tonal hero status card, provides standard
 * list item presets with native radio button selection, and houses quick actions
 * for continuous awake toggle and previous timeout restoration.
 *
 * @param viewModel ViewModel managing home dashboard state and side effects.
 * @param onNavigateToSettings Callback invoked to navigate to the settings screen.
 * @param modifier Root layout modifier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showTileDialog by remember { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshState()
        onPauseOrDispose { }
    }

    val widgetHintMessage = stringResource(R.string.home_toast_widget_hint)

    LaunchedEffect(viewModel.uiEffect) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is HomeUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is HomeUiEffect.RequestWriteSettingsPermission -> {
                    context.startActivity(viewModel.getWriteSettingsPermissionIntent())
                }
                is HomeUiEffect.ShowAddTileInstructions -> {
                    if (!viewModel.requestAddTileNative()) {
                        showTileDialog = true
                    }
                }
                is HomeUiEffect.RequestAddWidget -> {
                    if (!viewModel.requestAddWidget()) {
                        Toast.makeText(context, widgetHintMessage, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    if (showTileDialog) {
        AlertDialog(
            onDismissRequest = { showTileDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.AddCircleOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.home_dialog_add_tile_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.home_dialog_add_tile_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { showTileDialog = false }) {
                    Text(stringResource(R.string.btn_got_it))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.home_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.nav_settings),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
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
            Spacer(modifier = Modifier.height(4.dp))

            // Permission Banner (if WRITE_SETTINGS is not granted)
            AnimatedVisibility(
                visible = !uiState.canWriteSettings,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                PermissionBanner(
                    onRequestPermission = {
                        val intent = viewModel.getWriteSettingsPermissionIntent()
                        context.startActivity(intent)
                    },
                    isShizukuRunning = uiState.isShizukuRunning,
                    onRequestShizukuPermission = if (uiState.isShizukuRunning) {
                        { viewModel.grantPermissionWithShizuku() }
                    } else null,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Hero Status Card
            HeroStatusCard(
                uiState = uiState,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Presets Group
            HomeSectionHeader(title = stringResource(R.string.home_section_quick_presets))
            PresetsGroupContainer(
                uiState = uiState,
                onSelectTimeout = { option ->
                    if (uiState.vibrateOnChange) {
                        HapticFeedbackUtil.performHapticClick(context)
                    }
                    viewModel.applyTimeout(option)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Actions Group
            HomeSectionHeader(title = stringResource(R.string.quick_actions_title))
            QuickActionsGroupContainer(
                uiState = uiState,
                onToggleKeepScreenOn = {
                    if (uiState.vibrateOnChange) {
                        HapticFeedbackUtil.performHapticHeavy(context)
                    }
                    viewModel.toggleKeepScreenOn()
                },
                onRestorePrevious = {
                    if (uiState.vibrateOnChange) {
                        HapticFeedbackUtil.performHapticClick(context)
                    }
                    viewModel.restorePreviousTimeout()
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Access Setup
            HomeSectionHeader(title = stringResource(R.string.home_quick_setup_title))
            QuickSetupGroupContainer(
                onAddTileClick = {
                    if (uiState.vibrateOnChange) {
                        HapticFeedbackUtil.performHapticClick(context)
                    }
                    if (!viewModel.requestAddTileNative()) {
                        showTileDialog = true
                    }
                },
                onAddWidgetClick = {
                    if (uiState.vibrateOnChange) {
                        HapticFeedbackUtil.performHapticClick(context)
                    }
                    if (!viewModel.requestAddWidget()) {
                        Toast.makeText(context, widgetHintMessage, Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/**
 * Hero status card displaying the current active system timeout or awake state.
 *
 * @param uiState Current home screen UI state.
 * @param modifier Layout modifier.
 */
@Composable
private fun HeroStatusCard(
    uiState: HomeUiState,
    modifier: Modifier = Modifier
) {
    val iconContainerColor by animateColorAsState(
        targetValue = if (uiState.isKeepScreenOnActive) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = spring(),
        label = "hero_icon_bg"
    )

    val iconColor by animateColorAsState(
        targetValue = if (uiState.isKeepScreenOnActive) {
            MaterialTheme.colorScheme.onTertiaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        },
        animationSpec = spring(),
        label = "hero_icon_color"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = uiState.isKeepScreenOnActive,
                    transitionSpec = {
                        (fadeIn() + scaleIn()).togetherWith(fadeOut() + scaleOut())
                    },
                    label = "hero_icon_anim"
                ) { isKeepAwake ->
                    Icon(
                        imageVector = if (isKeepAwake) {
                            Icons.Rounded.WbSunny
                        } else {
                            Icons.Rounded.Schedule
                        },
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .animateContentSize()
            ) {
                Text(
                    text = stringResource(R.string.home_current_timeout_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                AnimatedContent(
                    targetState = if (uiState.isKeepScreenOnActive) {
                        stringResource(R.string.home_btn_keep_awake)
                    } else {
                        uiState.selectedOption.localizedDisplayLabel()
                    },
                    transitionSpec = {
                        (slideInVertically { height -> height / 2 } + fadeIn())
                            .togetherWith(slideOutVertically { height -> -height / 2 } + fadeOut())
                    },
                    label = "hero_title_anim"
                ) { labelText ->
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (uiState.isKeepScreenOnActive) {
                        "Display will remain on continuously until toggled off."
                    } else {
                        "Screen turns off automatically after ${uiState.selectedOption.localizedShortLabel()} of inactivity."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Section header text styled consistently with Pixel Settings headers.
 *
 * @param title Header title text.
 * @param modifier Layout modifier.
 */
@Composable
private fun HomeSectionHeader(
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
            .padding(start = 8.dp, bottom = 8.dp)
    )
}

/**
 * Clean container holding the 8 standard timeout option preset rows with native radio selection.
 *
 * @param uiState Current home screen UI state.
 * @param onSelectTimeout Callback invoked when a timeout preset is clicked.
 * @param modifier Layout modifier.
 */
@Composable
private fun PresetsGroupContainer(
    uiState: HomeUiState,
    onSelectTimeout: (TimeoutOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column {
            val presets = remember { TimeoutOption.DEFAULT_PRESETS }
            presets.forEachIndexed { index, option ->
                val isSelected = !uiState.isKeepScreenOnActive &&
                    uiState.selectedOption.milliseconds == option.milliseconds

                ListItem(
                    headlineContent = {
                        Text(
                            text = option.localizedDisplayLabel(),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    supportingContent = {
                        Text(
                            text = getPresetSubtitle(option),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = getPresetIcon(option),
                            contentDescription = null,
                            tint = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    },
                    trailingContent = {
                        RadioButton(
                            selected = isSelected,
                            onClick = null
                        )
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectTimeout(option) }
                )

                if (index < presets.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Container grouping quick utility actions (Keep Screen Awake toggle and Restore Previous timeout).
 *
 * @param uiState Current home screen UI state.
 * @param onToggleKeepScreenOn Callback to toggle continuous screen awake mode.
 * @param onRestorePrevious Callback to restore the previously configured timeout.
 * @param modifier Layout modifier.
 */
@Composable
private fun QuickActionsGroupContainer(
    uiState: HomeUiState,
    onToggleKeepScreenOn: () -> Unit,
    onRestorePrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column {
            // Keep Screen Awake
            ListItem(
                headlineContent = {
                    Text(
                        text = stringResource(R.string.quick_action_keep_screen_on),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (uiState.isKeepScreenOnActive) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                supportingContent = {
                    Text(
                        text = if (uiState.isKeepScreenOnActive) {
                            "Display will remain on continuously"
                        } else {
                            "Keep display on until toggled off"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = if (uiState.isKeepScreenOnActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                },
                trailingContent = {
                    Switch(
                        checked = uiState.isKeepScreenOnActive,
                        onCheckedChange = null
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleKeepScreenOn() }
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // Restore Previous
            ListItem(
                headlineContent = {
                    Text(
                        text = stringResource(R.string.quick_action_restore_previous),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                supportingContent = {
                    Text(
                        text = "Return to previously configured timeout",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onRestorePrevious() }
            )
        }
    }
}

/**
 * Container holding Quick Access shortcuts for adding the QS Tile and Home Screen Widget.
 */
@Composable
private fun QuickSetupGroupContainer(
    onAddTileClick: () -> Unit,
    onAddWidgetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column {
            ListItem(
                headlineContent = {
                    Text(
                        text = stringResource(R.string.home_btn_add_qs_tile),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                supportingContent = {
                    Text(
                        text = "Add one-tap screen timeout tile to notification shade",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.AddCircleOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAddTileClick() }
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            ListItem(
                headlineContent = {
                    Text(
                        text = stringResource(R.string.home_btn_add_widget),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                supportingContent = {
                    Text(
                        text = "Place quick timeout controls directly on home screen",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.HourglassTop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAddWidgetClick() }
            )
        }
    }
}

/**
 * Resolves a descriptive subtitle for each [TimeoutOption] preset row.
 */
private fun getPresetSubtitle(option: TimeoutOption): String = when (option.milliseconds) {
    15_000 -> "Maximum battery saving"
    30_000 -> "System default"
    60_000 -> "Balanced screen on time"
    120_000 -> "Comfortable for reading"
    300_000 -> "Extended viewing & multitasking"
    600_000 -> "Long tasks & reference"
    1_800_000 -> "Maximum standard timeout"
    Int.MAX_VALUE -> "Display remains awake continuously"
    else -> "Custom system timeout"
}

/**
 * Resolves an icon representative of the timeout duration.
 */
private fun getPresetIcon(option: TimeoutOption): ImageVector = when (option.milliseconds) {
    15_000 -> Icons.Rounded.BatterySaver
    30_000 -> Icons.Rounded.HourglassTop
    60_000 -> Icons.Rounded.Timer
    120_000 -> Icons.Rounded.Timer
    300_000 -> Icons.Rounded.Visibility
    600_000 -> Icons.Rounded.Schedule
    1_800_000 -> Icons.Rounded.AccessTime
    Int.MAX_VALUE -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.Timer
}
