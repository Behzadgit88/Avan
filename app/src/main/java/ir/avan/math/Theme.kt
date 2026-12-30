package ir.avan.math

import android.content.SharedPreferences
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * مجموعه‌ی رنگ‌های برنامه برای یک تم مشخص (روشن/تیره × رنگ انتخابی).
 * همه‌ی صفحه‌ها فقط از همین رنگ‌ها استفاده می‌کنند تا تم یکدست عوض شود.
 */
@Immutable
data class AvanColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val muted: Color,
    val primary: Color,
    val onPrimary: Color,
    val soft: Color,
    val cream: Color,
    val orange: Color,
    val purple: Color,
    val correct: Color,
    val correctBg: Color,
    val wrong: Color,
    val wrongBg: Color,
    val gold: Color,
    val fadedStar: Color,
    val addColor: Color,
    val subColor: Color,
    val mulColor: Color,
)

val LocalAvanColors = staticCompositionLocalOf { blueLight }

/** رنگ هر درس بر اساس پالت انتخاب‌شده. */
val AvanColors.topicColorOf: (Topic) -> Color
    get() = { t ->
        when (t) {
            Topic.ADD -> addColor
            Topic.SUB -> subColor
            Topic.MUL -> mulColor
        }
    }

/** رنگ اصلی برای نشان‌دادن پالت کنار نامش در صفحه‌ی تم. */
fun ThemePalette.previewColors(): List<Color> = when (this) {
    ThemePalette.BLUE -> listOf(Color(0xFF2F80FF), Color(0xFF8B5CF6), Color(0xFF0FB5A0))
    ThemePalette.PINK -> listOf(Color(0xFFF2508E), Color(0xFFA855F7), Color(0xFF0FB5A0))
    ThemePalette.GREEN -> listOf(Color(0xFF12A86B), Color(0xFF8B5CF6), Color(0xFFFF9F43))
}

// ---------- کمک‌کننده‌های رنگ: برای ساخت سایه‌روشن و گرادیان‌های شاد ----------

/** ترکیب دو رنگ؛ t=0 همان این رنگ و t=1 رنگ دیگر است. */
fun Color.mix(other: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = red + (other.red - red) * k,
        green = green + (other.green - green) * k,
        blue = blue + (other.blue - blue) * k,
        alpha = alpha + (other.alpha - alpha) * k,
    )
}

/** رنگ روشن‌تر و شادتر (برای بالای گرادیان دکمه‌ها و کارت‌ها). */
fun Color.lighten(f: Float): Color = mix(Color.White, f)

/** رنگ تیره‌تر (برای لبه‌ی پایین دکمه‌ها و سایه‌ی رنگی). */
fun Color.darken(f: Float): Color = mix(Color.Black, f)

private val blueLight = AvanColors(
    isDark = false,
    background = Color(0xFFF2F8FF), surface = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFDCEBFF),
    ink = Color(0xFF1F2C46), muted = Color(0xFF64748F), primary = Color(0xFF2F80FF), onPrimary = Color.White,
    soft = Color(0xFFD9F7EE), cream = Color(0xFFFFF6DC), orange = Color(0xFFFF9F43), purple = Color(0xFF7B5CE6),
    correct = Color(0xFF16A36A), correctBg = Color(0xFFD6F7E6), wrong = Color(0xFFE04848), wrongBg = Color(0xFFFFE3E3),
    gold = Color(0xFFFFB300), fadedStar = Color(0xFFC5D3EA),
    addColor = Color(0xFF2F80FF), subColor = Color(0xFF8B5CF6), mulColor = Color(0xFF0FB5A0),
)

private val blueDark = AvanColors(
    isDark = true,
    background = Color(0xFF101827), surface = Color(0xFF1A2338), surfaceAlt = Color(0xFF26334F),
    ink = Color(0xFFF0F5FF), muted = Color(0xFFA3B2CC), primary = Color(0xFF6EB4FF), onPrimary = Color(0xFF0B1730),
    soft = Color(0xFF1B3348), cream = Color(0xFF33291C), orange = Color(0xFFFFC078), purple = Color(0xFFC0A6FF),
    correct = Color(0xFF4FD69C), correctBg = Color(0xFF163A2C), wrong = Color(0xFFFF8E8E), wrongBg = Color(0xFF422222),
    gold = Color(0xFFFFD24D), fadedStar = Color(0xFF3B4B6B),
    addColor = Color(0xFF6EB4FF), subColor = Color(0xFFC0A6FF), mulColor = Color(0xFF3FE0C8),
)

private val pinkLight = AvanColors(
    isDark = false,
    background = Color(0xFFFFF2F8), surface = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFFFDFEE),
    ink = Color(0xFF3A1F33), muted = Color(0xFF9A6B85), primary = Color(0xFFF2508E), onPrimary = Color.White,
    soft = Color(0xFFFFE3F0), cream = Color(0xFFFFF6DC), orange = Color(0xFFFF9F43), purple = Color(0xFFA855F7),
    correct = Color(0xFF16A36A), correctBg = Color(0xFFD6F7E6), wrong = Color(0xFFE04848), wrongBg = Color(0xFFFFE3E3),
    gold = Color(0xFFFFB300), fadedStar = Color(0xFFF0C6DA),
    addColor = Color(0xFFF2508E), subColor = Color(0xFFA855F7), mulColor = Color(0xFF0FB5A0),
)

private val pinkDark = AvanColors(
    isDark = true,
    background = Color(0xFF1D1220), surface = Color(0xFF2A1B2E), surfaceAlt = Color(0xFF3B2742),
    ink = Color(0xFFFDEEF6), muted = Color(0xFFC6A6BC), primary = Color(0xFFFF8DC0), onPrimary = Color(0xFF36102A),
    soft = Color(0xFF3A2138), cream = Color(0xFF33291C), orange = Color(0xFFFFC078), purple = Color(0xFFC9A6FF),
    correct = Color(0xFF4FD69C), correctBg = Color(0xFF163A2C), wrong = Color(0xFFFF8E8E), wrongBg = Color(0xFF422222),
    gold = Color(0xFFFFD24D), fadedStar = Color(0xFF553A50),
    addColor = Color(0xFFFF8DC0), subColor = Color(0xFFC9A6FF), mulColor = Color(0xFF3FE0C8),
)

private val greenLight = AvanColors(
    isDark = false,
    background = Color(0xFFEFFBF5), surface = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFD4F5E3),
    ink = Color(0xFF12382A), muted = Color(0xFF5A8474), primary = Color(0xFF12A86B), onPrimary = Color.White,
    soft = Color(0xFFD4F5E3), cream = Color(0xFFFFF6DC), orange = Color(0xFFFF9F43), purple = Color(0xFF8B5CF6),
    correct = Color(0xFF12A86B), correctBg = Color(0xFFD6F7E6), wrong = Color(0xFFE04848), wrongBg = Color(0xFFFFE3E3),
    gold = Color(0xFFFFB300), fadedStar = Color(0xFFBFDCCB),
    addColor = Color(0xFF12A86B), subColor = Color(0xFF8B5CF6), mulColor = Color(0xFFF08A1C),
)

private val greenDark = AvanColors(
    isDark = true,
    background = Color(0xFF0D1A15), surface = Color(0xFF152720), surfaceAlt = Color(0xFF203A2F),
    ink = Color(0xFFEAF8F0), muted = Color(0xFF9BB8AA), primary = Color(0xFF3FD694), onPrimary = Color(0xFF06291A),
    soft = Color(0xFF173328), cream = Color(0xFF33291C), orange = Color(0xFFFFC078), purple = Color(0xFFC0A6FF),
    correct = Color(0xFF4FD69C), correctBg = Color(0xFF163A2C), wrong = Color(0xFFFF8E8E), wrongBg = Color(0xFF422222),
    gold = Color(0xFFFFD24D), fadedStar = Color(0xFF35503F),
    addColor = Color(0xFF3FD694), subColor = Color(0xFFC0A6FF), mulColor = Color(0xFFFFB05C),
)

fun avanColors(palette: ThemePalette, dark: Boolean): AvanColors = when (palette) {
    ThemePalette.BLUE -> if (dark) blueDark else blueLight
    ThemePalette.PINK -> if (dark) pinkDark else pinkLight
    ThemePalette.GREEN -> if (dark) greenDark else greenLight
}

fun AvanColors.toColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = primary, onPrimary = onPrimary, background = background, onBackground = ink,
        surface = surface, onSurface = ink, surfaceVariant = surfaceAlt, onSurfaceVariant = muted,
    )
} else {
    lightColorScheme(
        primary = primary, onPrimary = onPrimary, background = background, onBackground = ink,
        surface = surface, onSurface = ink, surfaceVariant = surfaceAlt, onSurfaceVariant = muted,
    )
}

/** آیا تم باید تیره باشد؟ حالت «مطابق سیستم» از تنظیم گوشی پیروی می‌کند. */
@Composable
@ReadOnlyComposable
fun resolveDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/** پیاده‌سازی KeyValueStore روی SharedPreferences گوشی. */
class SharedPrefsStore(private val prefs: SharedPreferences) : KeyValueStore {
    override fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)
    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).commit()
    }

    override fun getString(key: String, default: String?): String? = prefs.getString(key, default)
    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).commit()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).commit()
    }

    override fun all(): Map<String, Any?> = prefs.all
}

/** همه‌ی عددها در برنامه با رقم‌های انگلیسی (0-9) نمایش داده می‌شوند. */
fun num(n: Int): String = n.toString()
