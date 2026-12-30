package ir.avan.math

import android.content.Context
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * بازخورد شنیداری و لمسی پاسخ‌ها با فایل‌های صوتی بسیار کوتاه (ogg) و لرزش سبک.
 * - پاسخ درست: زنگ شاد + لرزش کوچک
 * - پاسخ غلط: صدای نرم و آرام (بدون سرزنش) + لرزش دوپله‌ی ملایم
 * - پایان تمرین: زنگ جشن
 * اگر گوشی در حالت بی‌صدا باشد یا صدا در تنظیمات خاموش شده باشد، فقط لرزش انجام می‌شود.
 */
class AnswerFeedback(context: Context, private val soundEnabled: () -> Boolean) {
    private val appContext = context.applicationContext
    private val pool: SoundPool? = runCatching {
        SoundPool.Builder().setMaxStreams(3).build()
    }.getOrNull()
    private val correctId = load(R.raw.correct)
    private val gentleId = load(R.raw.gentle)
    private val winId = load(R.raw.win)

    private fun load(res: Int): Int = runCatching { pool?.load(appContext, res, 1) ?: 0 }.getOrDefault(0)

    private fun audio(): AudioManager? =
        runCatching { appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()

    /** آیا صدا قابل پخش است؟ (هم روشن بودن تنظیم، هم بی‌صدا نبودن گوشی) */
    private fun canPlay(): Boolean {
        if (pool == null || !soundEnabled()) return false
        val am = audio()
        val mode = am?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        return mode != AudioManager.RINGER_MODE_SILENT
    }

    private fun play(id: Int) {
        if (id == 0 || !canPlay()) return
        runCatching { pool?.play(id, 0.9f, 0.9f, 1, 0, 1f) }
    }

    fun onCorrect() {
        play(correctId)
        vibrate(longArrayOf(0, 35), 120)
    }

    fun onWrong() {
        play(gentleId)
        vibrate(longArrayOf(0, 45, 70, 45), 70)
    }

    fun onFinish() {
        play(winId)
    }

    private fun vibrator(): Vibrator? {
        val ctx = appContext
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun vibrate(pattern: LongArray, amplitude: Int) {
        val v = vibrator() ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(pattern, -1)
            }
        }
    }

    fun release() {
        runCatching { pool?.release() }
    }
}

@Composable
fun rememberAnswerFeedback(soundEnabled: () -> Boolean): AnswerFeedback {
    val context = LocalContext.current
    val feedback = remember(context) { AnswerFeedback(context, soundEnabled) }
    DisposableEffect(feedback) {
        onDispose { feedback.release() }
    }
    return feedback
}
