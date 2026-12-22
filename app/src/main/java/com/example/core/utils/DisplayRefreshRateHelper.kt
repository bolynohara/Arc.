package com.example.core.utils

import android.app.Activity
import android.content.Context
import android.os.Build
import android.view.Display
import kotlin.math.abs
import kotlin.math.roundToInt

data class DisplayRefreshInfo(
    val maxSupportedHz: Int,
    val supportedHzList: List<Int>,
    val activeHz: Int
) {
    /** Returns the actual hardware Hz that will be applied for a user-selected target (60, 90, 120). */
    fun resolveAppliedHz(targetHz: Int): Int {
        if (supportedHzList.isEmpty()) return 60
        // Pick the closest supported rate that doesn't exceed targetHz + 2 Hz,
        // or the highest supported rate if target exceeds hardware capabilities.
        val candidates = supportedHzList.filter { it <= targetHz + 2 }
        return if (candidates.isNotEmpty()) {
            candidates.minByOrNull { abs(it - targetHz) } ?: maxSupportedHz
        } else {
            supportedHzList.minOrNull() ?: 60
        }
    }
}

object DisplayRefreshRateHelper {

    val SELECTABLE_RATES = listOf(60, 90, 120)

    @Suppress("DEPRECATION")
    private fun getActiveDisplay(context: Context): Display? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            (context as? Activity)?.display
                ?: context.display
        } else {
            val activity = context as? Activity
            activity?.windowManager?.defaultDisplay
        }
    }

    fun getDisplayRefreshInfo(context: Context): DisplayRefreshInfo {
        val display = runCatching { getActiveDisplay(context) }.getOrNull()
            ?: return DisplayRefreshInfo(maxSupportedHz = 60, supportedHzList = listOf(60), activeHz = 60)

        val currentMode = display.mode
        val modes = display.supportedModes
        val sameResModes = modes.filter {
            it.physicalWidth == currentMode.physicalWidth &&
                it.physicalHeight == currentMode.physicalHeight
        }.ifEmpty { modes.toList() }

        val hzList = sameResModes
            .map { it.refreshRate.roundToInt() }
            .filter { it > 0 }
            .distinct()
            .sorted()
            .ifEmpty { listOf(60) }

        val maxHz = hzList.maxOrNull() ?: 60
        val activeHz = currentMode.refreshRate.roundToInt().coerceAtLeast(1)
        return DisplayRefreshInfo(
            maxSupportedHz = maxHz,
            supportedHzList = hzList,
            activeHz = activeHz
        )
    }

    /**
     * Requests the closest matching display mode at the current screen resolution.
     * When [enabled] is false, resets preferredDisplayModeId/preferredRefreshRate to 0
     * so Android manages refresh rate automatically.
     */
    fun applyRefreshRate(activity: Activity, enabled: Boolean, targetHz: Int) {
        runCatching {
            val window = activity.window ?: return
            val params = window.attributes

            if (!enabled) {
                if (params.preferredDisplayModeId != 0 || params.preferredRefreshRate != 0f) {
                    params.preferredDisplayModeId = 0
                    params.preferredRefreshRate = 0f
                    window.attributes = params
                }
                return
            }

            val display = getActiveDisplay(activity) ?: return
            val currentMode = display.mode
            val sameResModes = display.supportedModes.filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight
            }.ifEmpty { display.supportedModes.toList() }

            if (sameResModes.isEmpty()) return

            val safeTarget = targetHz.coerceIn(60, 120)
            val underOrEqual = sameResModes.filter { it.refreshRate <= safeTarget + 2.0f }
            val bestMode = if (underOrEqual.isNotEmpty()) {
                underOrEqual.minByOrNull { abs(it.refreshRate - safeTarget) }
            } else {
                sameResModes.minByOrNull { it.refreshRate }
            } ?: return

            if (params.preferredDisplayModeId != bestMode.modeId ||
                abs(params.preferredRefreshRate - bestMode.refreshRate) > 0.5f
            ) {
                params.preferredDisplayModeId = bestMode.modeId
                params.preferredRefreshRate = bestMode.refreshRate
                window.attributes = params
            }
        }
    }
}
