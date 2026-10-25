package com.dhruvanbhalara.dozetap.service

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.collection.LruCache
import com.dhruvanbhalara.dozetap.R
import com.dhruvanbhalara.dozetap.domain.repository.IPreferencesRepository
import com.dhruvanbhalara.dozetap.domain.usecase.CycleTimeoutUseCase
import com.dhruvanbhalara.dozetap.domain.usecase.GetScreenTimeoutUseCase
import com.dhruvanbhalara.dozetap.util.HapticFeedbackUtil
import com.dhruvanbhalara.dozetap.widget.refreshDozeTapWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * System Quick Settings TileService enabling one-tap screen timeout cycling from the Android notification shade.
 */
@AndroidEntryPoint
class DozeTapTileService : TileService() {

    @Inject
    lateinit var cycleTimeoutUseCase: CycleTimeoutUseCase

    @Inject
    lateinit var getScreenTimeoutUseCase: GetScreenTimeoutUseCase

    @Inject
    lateinit var preferencesRepository: IPreferencesRepository

    private var serviceScope: CoroutineScope? = null

    override fun onCreate() {
        super.onCreate()
        serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    }

    override fun onStartListening() {
        super.onStartListening()
        serviceScope?.launch {
            updateTileState()
        }
    }

    override fun onClick() {
        super.onClick()
        serviceScope?.launch {
            if (preferencesRepository.isVibrateOnChangeEnabled().first()) {
                HapticFeedbackUtil.performHapticClick(applicationContext)
            }
            cycleTimeoutUseCase.cycleToNext()
            updateTileState()
            refreshDozeTapWidgets(applicationContext)
        }
    }

    override fun onDestroy() {
        serviceScope?.cancel()
        serviceScope = null
        super.onDestroy()
    }

    private suspend fun updateTileState() {
        val tile = qsTile ?: return
        val current = getScreenTimeoutUseCase()
        val showLabels = preferencesRepository.isShowTextLabelsEnabled().first()

        tile.label = getString(R.string.app_name)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (showLabels) current.displayLabel else null
            tile.contentDescription = "${getString(R.string.app_name)}: ${current.displayLabel}"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            tile.stateDescription = current.displayLabel
        }

        tile.state = Tile.STATE_ACTIVE
        tile.icon = createTileTextIcon(applicationContext, current.shortLabel)
        tile.updateTile()
    }
}

/** LRU Cache for rendered Quick Settings tile bitmap icons to avoid garbage allocation on cycle. */
private object TileIconCache {
    val cache = LruCache<String, Icon>(16)
}

/**
 * Resolves short label into display text or infinity mathematical symbol for the Quick Settings tile icon.
 */
fun resolveTileDisplayLabel(labelText: String): String {
    return if (labelText.equals("Never", ignoreCase = true) || labelText.equals("Awake", ignoreCase = true)) {
        "∞"
    } else {
        labelText
    }
}

/**
 * Renders or retrieves cached text badge [Icon] for Quick Settings tile canvas.
 *
 * @param context Application context.
 * @param labelText Short duration text label to render inside tile icon.
 * @return Drawn or cached [Icon] containing text badge.
 */
fun createTileTextIcon(context: Context, labelText: String): Icon {
    val displayLabel = resolveTileDisplayLabel(labelText)

    TileIconCache.cache.get(displayLabel)?.let { cachedIcon ->
        return cachedIcon
    }

    val density = context.resources.displayMetrics.density
    val size = (48 * density).toInt().coerceAtLeast(96)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (displayLabel == "∞") 3.5f * density else 2.5f * density
    }
    canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - (3f * density), bgPaint)

    val isInfinity = displayLabel == "∞"
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.DITHER_FLAG).apply {
        color = Color.WHITE
        textSize = when {
            isInfinity -> 22f * density
            displayLabel.length > 3 -> 13f * density
            else -> 17f * density
        }
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    val fontMetrics = textPaint.fontMetrics
    val yOffset = (size / 2f) - ((fontMetrics.descent + fontMetrics.ascent) / 2f)
    canvas.drawText(displayLabel, size / 2f, yOffset, textPaint)

    val icon = Icon.createWithBitmap(bitmap)
    TileIconCache.cache.put(displayLabel, icon)
    return icon
}

/**
 * Requests system Quick Settings tile refresh via [TileService.requestListeningState].
 *
 * @param context Context used to resolve ComponentName.
 */
fun requestDozeTapTileUpdate(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        TileService.requestListeningState(
            context,
            ComponentName(context, DozeTapTileService::class.java)
        )
    }
}
