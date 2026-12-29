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
    ThemePalette.BLUE -> listOf(Color(0xFF4778D0), Color(0xFF8067C8), Color(0xFF159B83))
    ThemePalette.PINK -> listOf(Color(0xFFE5679A), Color(0xFF9B6BD6), Color(0xFF1F9E8B))
    ThemePalette.GREEN -> listOf(Color(0xFF2E9E6B), Color(0xFF8067C8), Color(0xFFE08A2E))
}

private val blueLight = AvanColors(
    isDark = false,
    background = Color(0xFFF5F7FC), surface = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFEAF0FA),
    ink = Color(0xFF24324A), muted = Color(0xFF6F7C93), primary = Color(0xFF4778D0), onPrimary = Color.White,
    soft = Color(0xFFE7F6F1), cream = Color(0xFFFFF8E9), orange = Color(0xFFFFB45B), purple = Color(0xFF8067C8),
    correct = Color(0xFF2E9E6B), correctBg = Color(0xFFE3F6EC), wrong = Color(0xFFD9534F), wrongBg = Color(0xFFFDE8E8),
    gold = Color(0xFFFFB300), fadedStar = Color(0xFFC9D3E3),
    addColor = Color(0xFF4778D0), subColor = Color(0xFF8067C8), mulColor = Color(0xFF159B83),
)

private val blueDark = AvanColors(
    isDark = true,
    background = Color(0xFF121826), surface = Color(0xFF1C2436), surfaceAlt = Color(0xFF26314A),
    ink = Color(0xFFEDF2FB), muted = Color(0xFF9AA8C0), primary = Color(0xFF7FA8F0), onPrimary = Color(0xFF10182A),
    soft = Color(0xFF1E2C44), cream = Color(0xFF2C2820), orange = Color(0xFFFFC178), purple = Color(0xFFB39DEE),
    correct = Color(0xFF58C795), correctBg = Color(0xFF1B3329), wrong = Color(0xFFF08A86), wrongBg = Color(0xFF3A2323),
    gold = Color(0xFFFFC94D), fadedStar = Color(0xFF3E4A63),
    addColor = Color(0xFF7FA8F0), subColor = Color(0xFFB39DEE), mulColor = Color(0xFF4FC3AE),
)

private val pinkLight = AvanColors(
    isDark = false,
    background = Color(0xFFFFF5F8), surface = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFFCE7EF),
    ink = Color(0xFF3A2430), muted = Color(0xFF8A7080), primary = Color(0xFFD9558C), onPrimary = Color.White,
    soft = Color(0xFFFDEBF2), cream = Color(0xFFFFF8E9), orange = Color(0xFFFFB45B), purple = Color(0xFF9B6BD6),
    correct = Color(0xFF2E9E6B), correctBg = Color(0xFFE3F6EC), wrong = Color(0xFFD9534F), wrongBg = Color(0xFFFDE8E8),
    gold = Color(0xFFFFB300), fadedStar = Color(0xFFE3C9D4),
    addColor = Color(0xFFD9558C), subColor = Color(0xFF9B6BD6), mulColor = Color(0xFF1F9E8B),
)

private val pinkDark = AvanColors(
    isDark = true,
    background = Color(0xFF1B1218), surface = Color(0xFF261A22), surfaceAlt = Color(0xFF35242F),
    ink = Color(0xFFF8EDF3), muted = Color(0xFFB9A1AE), primary = Color(0xFFF08DB6), onPrimary = Color(0xFF2B1420),
    soft = Color(0xFF2F1F2A), cream = Color(0xFF2C2820), orange = Color(0xFFFFC178), purple = Color(0xFFB79DEE),
    correct = Color(0xFF58C795), correctBg = Color(0xFF1B3329), wrong = Color(0xFFF08A86), wrongBg = Color(0xFF3A2323),
    gold = Color(0xFFFFC94D), fadedStar = Color(0xFF4A3540),
    addColor = Color(0xFFF08DB6), subColor = Color(0xFFB79DEE), mulColor = Color(0xFF4FC3AE),
)

private val greenLight = AvanColors(
    isDark = false,
    background = Color(0xFFF1FAF6), surface = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFE1F3EA),
    ink = Color(0xFF1E3A31), muted = Color(0xFF66807A), primary = Color(0xFF2E9E6B), onPrimary = Color.White,
    soft = Color(0xFFDDF3E9), cream = Color(0xFFFFF8E9), orange = Color(0xFFE08A2E), purple = Color(0xFF8067C8),
    correct = Color(0xFF2E9E6B), correctBg = Color(0xFFDCF3E6), wrong = Color(0xFFD9534F), wrongBg = Color(0xFFFDE8E8),
    gold = Color(0xFFF5A800), fadedStar = Color(0xFFC4D8CE),
    addColor = Color(0xFF2E9E6B), subColor = Color(0xFF8067C8), mulColor = Color(0xFFD97A1E),
)

private val greenDark = AvanColors(
    isDark = true,
    background = Color(0xFF0F1A16), surface = Color(0xFF17251F), surfaceAlt = Color(0xFF22352C),
    ink = Color(0xFFEAF5EF), muted = Color(0xFF95AEA1), primary = Color(0xFF56C08E), onPrimary = Color(0xFF0D2419),
    soft = Color(0xFF1A2B24), cream = Color(0xFF2B271F), orange = Color(0xFFFFC178), purple = Color(0xFFB39DEE),
    correct = Color(0xFF58C795), correctBg = Color(0xFF1B3329), wrong = Color(0xFFF08A86), wrongBg = Color(0xFF3A2323),
    gold = Color(0xFFFFC94D), fadedStar = Color(0xFF36483F),
    addColor = Color(0xFF56C08E), subColor = Color(0xFFB39DEE), mulColor = Color(0xFFF0A85C),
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
        prefs.edit().putInt(key, value).apply()
    }

    override fun getString(key: String, default: String?): String? = prefs.getString(key, default)
    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    override fun all(): Map<String, Any?> = prefs.all
}

/** همه‌ی عددها در برنامه با رقم‌های انگلیسی (0-9) نمایش داده می‌شوند. */
fun num(n: Int): String = n.toString()
