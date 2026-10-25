package com.dhruvanbhalara.dozetap.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.dhruvanbhalara.dozetap.R
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import com.dhruvanbhalara.dozetap.domain.repository.IPreferencesRepository
import com.dhruvanbhalara.dozetap.domain.repository.ITimeoutRepository
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.domain.usecase.CycleTimeoutUseCase
import com.dhruvanbhalara.dozetap.domain.usecase.GetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.domain.usecase.SetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.domain.usecase.ToggleKeepScreenOnUseCase
import com.dhruvanbhalara.dozetap.util.HapticFeedbackUtil

val CurrentMsKey = intPreferencesKey("current_ms")
val CurrentLabelKey = stringPreferencesKey("current_label")
val TargetMsKeyParam = ActionParameters.Key<Int>("target_ms")

/**
 * Hilt EntryPoint for injecting dependencies into Glance Widgets and ActionCallbacks.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface DozeTapWidgetEntryPoint {
    fun preferencesRepository(): IPreferencesRepository
    fun timeoutRepository(): ITimeoutRepository
    fun cycleTimeoutUseCase(): CycleTimeoutUseCase
    fun setScreenTimeoutUseCase(): SetScreenTimeoutUseCase
    fun toggleKeepScreenOnUseCase(): ToggleKeepScreenOnUseCase
    fun getScreenTimeoutUseCase(): GetScreenTimeoutUseCase
}

/**
 * Responsive Glance AppWidget delivering 1x1, 2x1, 4x1, and 4x4 home screen widgets.
 */
class DozeTapGlanceWidget : GlanceAppWidget() {

    companion object {
        private val SMALL_SQUARE = DpSize(60.dp, 60.dp)
        private val MEDIUM_RECT = DpSize(140.dp, 60.dp)
        private val LARGE_RECT = DpSize(240.dp, 60.dp)
        private val EXTRA_LARGE_SQUARE = DpSize(200.dp, 160.dp)
    }

    override val sizeMode = SizeMode.Responsive(
        setOf(SMALL_SQUARE, MEDIUM_RECT, LARGE_RECT, EXTRA_LARGE_SQUARE)
    )

    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            DozeTapWidgetEntryPoint::class.java
        )
        val currentTimeout = entryPoint.getScreenTimeoutUseCase().invoke()
        val localizedLabel: String = when {
            currentTimeout.milliseconds == Int.MAX_VALUE -> context.getString(R.string.timeout_never_short)
            currentTimeout.milliseconds < 60_000 -> context.getString(
                R.string.timeout_seconds_short, currentTimeout.milliseconds / 1000
            )
            currentTimeout.milliseconds < 3_600_000 -> context.getString(
                R.string.timeout_minutes_short, currentTimeout.milliseconds / 60_000
            )
            else -> context.getString(
                R.string.timeout_hours_short, currentTimeout.milliseconds / 3_600_000
            )
        }

        provideContent {
            val state = currentState<androidx.datastore.preferences.core.Preferences>()
            val currentLabel = state[CurrentLabelKey] ?: localizedLabel
            val size = LocalSize.current

            GlanceTheme {
                when {
                    size.width >= EXTRA_LARGE_SQUARE.width && size.height >= EXTRA_LARGE_SQUARE.height -> {
                        ExtraLargeWidgetLayout(currentLabel = currentLabel)
                    }
                    size.width >= LARGE_RECT.width -> {
                        LargeWidgetLayout(currentLabel = currentLabel)
                    }
                    size.width >= MEDIUM_RECT.width -> {
                        MediumWidgetLayout(currentLabel = currentLabel)
                    }
                    else -> {
                        SmallWidgetLayout(currentLabel = currentLabel)
                    }
                }
            }
        }
    }

    @Composable
    private fun ExtraLargeWidgetLayout(currentLabel: String) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.widgetBackground)
                .cornerRadius(28.dp)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isKeepAwakeActive = currentLabel == "Never" || currentLabel.lowercase().contains("awake")

            // Top Hero Status Card matching in-app HeroStatusCard
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(GlanceTheme.colors.surfaceVariant)
                    .cornerRadius(20.dp)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .size(46.dp)
                        .background(if (isKeepAwakeActive) GlanceTheme.colors.primary else GlanceTheme.colors.primaryContainer)
                        .cornerRadius(23.dp)
                        .clickable(actionRunCallback<CycleTimeoutActionCallback>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(if (isKeepAwakeActive) R.drawable.ic_keep_awake else R.drawable.ic_timer),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (isKeepAwakeActive) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onPrimaryContainer
                        ),
                        modifier = GlanceModifier.size(24.dp)
                    )
                }

                Spacer(modifier = GlanceModifier.width(12.dp))

                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(actionRunCallback<CycleTimeoutActionCallback>()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CURRENT TIMEOUT",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlanceTheme.colors.onSurfaceVariant
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = currentLabel,
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlanceTheme.colors.onSurface
                        )
                    )
                }

                // Quick keep-awake button
                Box(
                    modifier = GlanceModifier
                        .size(38.dp)
                        .background(if (isKeepAwakeActive) GlanceTheme.colors.primary else GlanceTheme.colors.widgetBackground)
                        .cornerRadius(19.dp)
                        .clickable(actionRunCallback<ToggleKeepAwakeActionCallback>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_keep_awake),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (isKeepAwakeActive) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onSurfaceVariant
                        ),
                        modifier = GlanceModifier.size(20.dp)
                    )
                }

                Spacer(modifier = GlanceModifier.width(6.dp))

                // Quick cycle button
                Box(
                    modifier = GlanceModifier
                        .size(38.dp)
                        .background(GlanceTheme.colors.widgetBackground)
                        .cornerRadius(19.dp)
                        .clickable(actionRunCallback<CycleTimeoutActionCallback>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_sync),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurfaceVariant),
                        modifier = GlanceModifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Presets section title
            Text(
                text = "QUICK PRESETS",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlanceTheme.colors.primary
                ),
                modifier = GlanceModifier.padding(start = 4.dp, bottom = 4.dp)
            )

            val allOptions = TimeoutOption.DEFAULT_PRESETS
            val rows = allOptions.chunked(4)

            rows.forEach { rowItems ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .padding(vertical = 3.dp)
                ) {
                    rowItems.forEach { option ->
                        val isActive = currentLabel == option.shortLabel
                        val containerBg = if (isActive) {
                            GlanceTheme.colors.primary
                        } else {
                            GlanceTheme.colors.surfaceVariant
                        }
                        val contentColor = if (isActive) {
                            GlanceTheme.colors.onPrimary
                        } else {
                            GlanceTheme.colors.onSurfaceVariant
                        }

                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .fillMaxHeight()
                                .padding(horizontal = 3.dp)
                                .background(containerBg)
                                .cornerRadius(16.dp)
                                .clickable(
                                    actionRunCallback<SetPresetActionCallback>(
                                        actionParametersOf(TargetMsKeyParam to option.milliseconds)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.shortLabel,
                                style = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = contentColor
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun SmallWidgetLayout(currentLabel: String) {
        val isInfinity = currentLabel.equals("Never", ignoreCase = true) || currentLabel.lowercase().contains("awake")
        val iconRes = if (isInfinity) R.drawable.ic_keep_awake else R.drawable.ic_timer

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.widgetBackground)
                .cornerRadius(24.dp)
                .clickable(actionRunCallback<CycleTimeoutActionCallback>())
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        provider = ImageProvider(iconRes),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (isInfinity) GlanceTheme.colors.primary else GlanceTheme.colors.onSurfaceVariant
                        ),
                        modifier = GlanceModifier.size(13.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(4.dp))
                    Text(
                        text = "TIMEOUT",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlanceTheme.colors.onSurfaceVariant
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = currentLabel,
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isInfinity) GlanceTheme.colors.primary else GlanceTheme.colors.onSurface
                    )
                )
            }
        }
    }

    @Composable
    private fun MediumWidgetLayout(currentLabel: String) {
        val isKeepAwakeActive = currentLabel == "Never" || currentLabel.lowercase().contains("awake")

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.widgetBackground)
                .cornerRadius(24.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Leading hero circular badge matching in-app HeroStatusCard
            Box(
                modifier = GlanceModifier
                    .size(46.dp)
                    .background(if (isKeepAwakeActive) GlanceTheme.colors.primary else GlanceTheme.colors.primaryContainer)
                    .cornerRadius(23.dp)
                    .clickable(actionRunCallback<CycleTimeoutActionCallback>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(if (isKeepAwakeActive) R.drawable.ic_keep_awake else R.drawable.ic_timer),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(
                        if (isKeepAwakeActive) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onPrimaryContainer
                    ),
                    modifier = GlanceModifier.size(24.dp)
                )
            }

            Spacer(modifier = GlanceModifier.width(12.dp))

            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionRunCallback<CycleTimeoutActionCallback>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CURRENT TIMEOUT",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlanceTheme.colors.onSurfaceVariant
                    )
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = currentLabel,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlanceTheme.colors.onSurface
                    )
                )
            }

            // Quick keep-awake button
            Box(
                modifier = GlanceModifier
                    .size(40.dp)
                    .background(if (isKeepAwakeActive) GlanceTheme.colors.primary else GlanceTheme.colors.surfaceVariant)
                    .cornerRadius(20.dp)
                    .clickable(actionRunCallback<ToggleKeepAwakeActionCallback>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_keep_awake),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(
                        if (isKeepAwakeActive) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onSurfaceVariant
                    ),
                    modifier = GlanceModifier.size(20.dp)
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Quick cycle button
            Box(
                modifier = GlanceModifier
                    .size(40.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
                    .cornerRadius(20.dp)
                    .clickable(actionRunCallback<CycleTimeoutActionCallback>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_sync),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurfaceVariant),
                    modifier = GlanceModifier.size(20.dp)
                )
            }
        }
    }

    @Composable
    private fun LargeWidgetLayout(currentLabel: String) {
        val isKeepAwakeActive = currentLabel == "Never" || currentLabel.lowercase().contains("awake")

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.widgetBackground)
                .cornerRadius(24.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left hero status section
            Row(
                modifier = GlanceModifier
                    .clickable(actionRunCallback<CycleTimeoutActionCallback>())
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .size(38.dp)
                        .background(if (isKeepAwakeActive) GlanceTheme.colors.primary else GlanceTheme.colors.primaryContainer)
                        .cornerRadius(19.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(if (isKeepAwakeActive) R.drawable.ic_keep_awake else R.drawable.ic_timer),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (isKeepAwakeActive) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onPrimaryContainer
                        ),
                        modifier = GlanceModifier.size(20.dp)
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Column(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "TIMEOUT",
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlanceTheme.colors.onSurfaceVariant
                        )
                    )
                    Text(
                        text = currentLabel,
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlanceTheme.colors.onSurface
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Subtle divider
            Spacer(
                modifier = GlanceModifier
                    .width(1.dp)
                    .height(32.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
            )

            Spacer(modifier = GlanceModifier.width(6.dp))

            // Right presets strip
            val presets = listOf(
                TimeoutOption.FIFTEEN_SEC,
                TimeoutOption.ONE_MIN,
                TimeoutOption.FIVE_MIN,
                TimeoutOption.TEN_MIN
            )

            presets.forEach { option ->
                val isActive = currentLabel == option.shortLabel
                val bg = if (isActive) GlanceTheme.colors.primary else GlanceTheme.colors.surfaceVariant
                val textColor = if (isActive) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onSurfaceVariant

                Box(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .background(bg)
                        .cornerRadius(14.dp)
                        .clickable(
                            actionRunCallback<SetPresetActionCallback>(
                                actionParametersOf(TargetMsKeyParam to option.milliseconds)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.shortLabel,
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = textColor
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.width(2.dp))

            // Keep Awake toggle button
            val keepAwakeBg = if (isKeepAwakeActive) GlanceTheme.colors.primary else GlanceTheme.colors.surfaceVariant
            val iconTint = if (isKeepAwakeActive) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onSurfaceVariant

            Box(
                modifier = GlanceModifier
                    .size(36.dp)
                    .background(keepAwakeBg)
                    .cornerRadius(18.dp)
                    .clickable(actionRunCallback<ToggleKeepAwakeActionCallback>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_keep_awake),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(iconTint),
                    modifier = GlanceModifier.size(18.dp)
                )
            }
        }
    }
}

/** Glance ActionCallback handling cycle-to-next timeout action from widget tap. */
class CycleTimeoutActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val appContext = context.applicationContext
        HapticFeedbackUtil.performHapticClick(appContext)
        val entryPoint = EntryPointAccessors.fromApplication(
            appContext,
            DozeTapWidgetEntryPoint::class.java
        )
        entryPoint.cycleTimeoutUseCase().cycleToNext()
        refreshDozeTapWidgets(appContext)
    }
}

/** Glance ActionCallback setting specific [TimeoutOption] from widget button tap. */
class SetPresetActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val targetMs = parameters[TargetMsKeyParam] ?: return
        val appContext = context.applicationContext
        HapticFeedbackUtil.performHapticClick(appContext)
        val entryPoint = EntryPointAccessors.fromApplication(
            appContext,
            DozeTapWidgetEntryPoint::class.java
        )
        val option = TimeoutOption.fromMilliseconds(targetMs)
        entryPoint.setScreenTimeoutUseCase().invoke(option)
        refreshDozeTapWidgets(appContext)
    }
}

/** Glance ActionCallback toggling Keep Screen On state from widget tap. */
class ToggleKeepAwakeActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val appContext = context.applicationContext
        HapticFeedbackUtil.performHapticClick(appContext)
        val entryPoint = EntryPointAccessors.fromApplication(
            appContext,
            DozeTapWidgetEntryPoint::class.java
        )
        entryPoint.toggleKeepScreenOnUseCase().invoke()
        refreshDozeTapWidgets(appContext)
    }
}

/** BroadcastReceiver hosting Glance widget. */
class DozeTapWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DozeTapGlanceWidget()
}

/**
 * Triggers state update across all active Glance AppWidget instances and updates Quick Settings Tile.
 *
 * @param context Application context.
 */
suspend fun refreshDozeTapWidgets(context: Context) {
    val appContext = context.applicationContext
    val entryPoint = EntryPointAccessors.fromApplication(
        appContext,
        DozeTapWidgetEntryPoint::class.java
    )
    val current = entryPoint.getScreenTimeoutUseCase().invoke()

    // Build a localized label for the current timeout using context strings
    val localizedLabel: String = when {
        current.milliseconds == Int.MAX_VALUE -> appContext.getString(R.string.timeout_never_short)
        current.milliseconds < 60_000 -> appContext.getString(
            R.string.timeout_seconds_short, current.milliseconds / 1000
        )
        current.milliseconds < 3_600_000 -> appContext.getString(
            R.string.timeout_minutes_short, current.milliseconds / 60_000
        )
        else -> appContext.getString(
            R.string.timeout_hours_short, current.milliseconds / 3_600_000
        )
    }

    val widget = DozeTapGlanceWidget()
    try {
        val glanceManager = GlanceAppWidgetManager(appContext)
        val glanceIds = glanceManager.getGlanceIds(DozeTapGlanceWidget::class.java)

        glanceIds.forEach { id ->
            updateAppWidgetState(appContext, PreferencesGlanceStateDefinition, id) { prefs ->
                prefs.toMutablePreferences().apply {
                    this[CurrentMsKey] = current.milliseconds
                    this[CurrentLabelKey] = localizedLabel
                }
            }
            widget.update(appContext, id)
        }
    } catch (_: Exception) {}

    com.dhruvanbhalara.dozetap.service.requestDozeTapTileUpdate(appContext)
}

