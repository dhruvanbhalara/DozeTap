package com.dhruvanbhalara.dozetap.ui.screens.tile

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dhruvanbhalara.dozetap.MainActivity
import com.dhruvanbhalara.dozetap.R
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.ui.theme.DozeTapTheme
import com.dhruvanbhalara.dozetap.ui.util.localizedDisplayLabel
import com.dhruvanbhalara.dozetap.util.HapticFeedbackUtil
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

/**
 * Dialog Activity launched when long-pressing the Quick Settings tile.
 * Intercepts default App Info navigation and displays the preset selection dialog.
 */
@AndroidEntryPoint
class TilePresetDialogActivity : AppCompatActivity() {

    private val viewModel: TilePresetViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current

            LaunchedEffect(Unit) {
                viewModel.uiEffect.collect { effect ->
                    when (effect) {
                        is TilePresetUiEffect.Dismiss -> finish()
                        is TilePresetUiEffect.OpenFullApp -> {
                            val intent = Intent(this@TilePresetDialogActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(intent)
                            finish()
                        }
                    }
                }
            }

            val localizedContext = remember(context, uiState.appLanguage) {
                if (uiState.appLanguage.isEmpty()) {
                    context
                } else {
                    val locale = Locale.forLanguageTag(uiState.appLanguage)
                    val config = Configuration(context.resources.configuration)
                    config.setLocale(locale)
                    config.setLayoutDirection(locale)
                    val configContext = context.createConfigurationContext(config)
                    LocalizedDialogContext(context, configContext)
                }
            }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                DozeTapTheme(
                    darkThemeConfig = uiState.darkThemeConfig,
                    dynamicColor = uiState.isDynamicColorEnabled
                ) {
                    TilePresetDialog(
                        uiState = uiState,
                        onSelectPreset = { option ->
                            if (uiState.vibrateOnChange) {
                                HapticFeedbackUtil.performHapticClick(this)
                            }
                            viewModel.selectPreset(option)
                        },
                        onOpenFullApp = { viewModel.openFullApp() },
                        onDismiss = { viewModel.dismiss() }
                    )
                }
            }
        }
    }
}

private class LocalizedDialogContext(
    base: Context,
    private val localizedContext: Context
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedContext.resources
    override fun getAssets(): AssetManager = localizedContext.assets
}

/**
 * Preset selection dialog composable.
 *
 * @param uiState Current tile preset UI state.
 * @param onSelectPreset Invoked when the user taps a timeout preset option.
 * @param onOpenFullApp Invoked when the user requests to navigate to the full application.
 * @param onDismiss Invoked when the dialog is dismissed.
 * @param modifier Layout modifier.
 */
@Composable
fun TilePresetDialog(
    uiState: TilePresetUiState,
    onSelectPreset: (TimeoutOption) -> Unit,
    onOpenFullApp: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = {
            Text(
                text = stringResource(R.string.tile_preset_dialog_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                uiState.presets.forEach { option ->
                    val isSelected = uiState.currentTimeout.milliseconds == option.milliseconds
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectPreset(option) }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = option.localizedDisplayLabel(),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenFullApp) {
                Text(text = stringResource(R.string.tile_preset_dialog_open_app))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.btn_close))
            }
        }
    )
}
