package dev.boardmydelulu.anupam.util

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.runtime.staticCompositionLocalOf

val LocalLowBatteryMode = staticCompositionLocalOf { false }

object BatteryPowerUtil {
    fun isSystemPowerSaveOrReducedMotion(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = pm?.isPowerSaveMode == true
        val animScale = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
        return isPowerSave || animScale == 0f
    }
}
