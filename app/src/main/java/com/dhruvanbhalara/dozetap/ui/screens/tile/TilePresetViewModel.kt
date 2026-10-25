package com.dhruvanbhalara.dozetap.ui.screens.tile

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.domain.repository.DarkThemeConfig
import com.dhruvanbhalara.dozetap.domain.repository.IPreferencesRepository
import com.dhruvanbhalara.dozetap.domain.usecase.GetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.domain.usecase.SetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.util.PlatformSystemManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the Quick Settings tile long-press preset selection dialog.
 *
 * @property currentTimeout Currently active system screen off timeout.
 * @property presets Available timeout presets.
 * @property vibrateOnChange Whether haptic feedback is enabled when changing timeout.
 * @property darkThemeConfig Persisted user theme preference.
 * @property isDynamicColorEnabled Whether Material You dynamic colors are enabled.
 * @property appLanguage Persisted application language tag.
 */
@Immutable
data class TilePresetUiState(
    val currentTimeout: TimeoutOption = TimeoutOption.THIRTY_SEC,
    val presets: List<TimeoutOption> = TimeoutOption.DEFAULT_PRESETS,
    val vibrateOnChange: Boolean = true,
    val darkThemeConfig: DarkThemeConfig = DarkThemeConfig.FOLLOW_SYSTEM,
    val isDynamicColorEnabled: Boolean = true,
    val appLanguage: String = ""
)

/**
 * One-time side effects emitted by [TilePresetViewModel].
 */
sealed interface TilePresetUiEffect {
    /** Dismisses the dialog and finishes the host activity. */
    data object Dismiss : TilePresetUiEffect

    /** Launches the main application and finishes the dialog activity. */
    data object OpenFullApp : TilePresetUiEffect
}

/**
 * ViewModel managing preset selection for Quick Settings tile long-press dialog.
 */
@HiltViewModel
class TilePresetViewModel @Inject constructor(
    private val getScreenTimeoutUseCase: GetScreenTimeoutUseCase,
    private val setScreenTimeoutUseCase: SetScreenTimeoutUseCase,
    private val preferencesRepository: IPreferencesRepository,
    private val platformSystemManager: PlatformSystemManager
) : ViewModel() {

    private val _uiEffect = Channel<TilePresetUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    val uiState: StateFlow<TilePresetUiState> = combine(
        getScreenTimeoutUseCase.observe(),
        preferencesRepository.isVibrateOnChangeEnabled(),
        preferencesRepository.getDarkThemeConfig(),
        preferencesRepository.isDynamicColorEnabled(),
        preferencesRepository.getAppLanguage()
    ) { currentTimeout, vibrate, darkTheme, dynamicColor, language ->
        TilePresetUiState(
            currentTimeout = currentTimeout,
            presets = TimeoutOption.DEFAULT_PRESETS,
            vibrateOnChange = vibrate,
            darkThemeConfig = darkTheme,
            isDynamicColorEnabled = dynamicColor,
            appLanguage = language
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TilePresetUiState(
            currentTimeout = getScreenTimeoutUseCase()
        )
    )

    /**
     * Applies the selected timeout preset and dismisses the dialog.
     *
     * @param option The chosen [TimeoutOption].
     */
    fun selectPreset(option: TimeoutOption) {
        viewModelScope.launch {
            val success = setScreenTimeoutUseCase(option)
            if (success) {
                platformSystemManager.requestTileStateUpdate()
                platformSystemManager.refreshWidgets()
            }
            _uiEffect.send(TilePresetUiEffect.Dismiss)
        }
    }

    /**
     * Emits side-effect to open the full application.
     */
    fun openFullApp() {
        viewModelScope.launch {
            _uiEffect.send(TilePresetUiEffect.OpenFullApp)
        }
    }

    /**
     * Dismisses the dialog without modifying system timeout.
     */
    fun dismiss() {
        viewModelScope.launch {
            _uiEffect.send(TilePresetUiEffect.Dismiss)
        }
    }
}
