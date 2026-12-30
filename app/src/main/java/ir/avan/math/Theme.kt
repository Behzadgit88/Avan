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
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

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
    // هر سه پالت داخل همان دنیای جنگل‌اند؛ فقط رنگ تأکیدی‌شان فرق می‌کند.
    ThemePalette.BLUE -> listOf(Color(0xFF12805C), Color(0xFF2E7FC2), Color(0xFFFFC93C))
    ThemePalette.PINK -> listOf(Color(0xFF12805C), Color(0xFFE56B9F), Color(0xFFFFC93C))
    ThemePalette.GREEN -> listOf(Color(0xFF12805C), Color(0xFF7ED491), Color(0xFFFFC93C))
}

/** فونت فارسی وزیرمتن (مجوز OFL) که داخل خود اپ است تا آفلاین و یکدست دیده شود. */
val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_regular, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_bold, FontWeight.ExtraBold),
)

/** تایپوگرافی برنامه با فونت وزیرمتن برای همه‌ی سبک‌ها. */
fun avanTypography(): Typography {
    val base = Typography()
    fun TextStyle.withFont() = copy(fontFamily = VazirmatnFamily)
    return Typography(
        displayLarge = base.displayLarge.withFont(),
        displayMedium = base.displayMedium.withFont(),
        displaySmall = base.displaySmall.withFont(),
        headlineLarge = base.headlineLarge.withFont(),
        headlineMedium = base.headlineMedium.withFont(),
        headlineSmall = base.headlineSmall.withFont(),
        titleLarge = base.titleLarge.withFont(),
        titleMedium = base.titleMedium.withFont(),
        titleSmall = base.titleSmall.withFont(),
        bodyLarge = base.bodyLarge.withFont(),
        bodyMedium = base.bodyMedium.withFont(),
        bodySmall = base.bodySmall.withFont(),
        labelLarge = base.labelLarge.withFont(),
        labelMedium = base.labelMedium.withFont(),
        labelSmall = base.labelSmall.withFont(),
    )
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
    background = Color(0xFFDFF3E2), surface = Color(0xFFFFF6DE), surfaceAlt = Color(0xFFCDEBD2),
    ink = Color(0xFF173B2A), muted = Color(0xFF4A6B58), primary = Color(0xFF12805C), onPrimary = Color.White,
    soft = Color(0xFFD6F2DC), cream = Color(0xFFFFF3D6), orange = Color(0xFFF08A1C), purple = Color(0xFF6D5BD0),
    correct = Color(0xFF12805C), correctBg = Color(0xFFD6F7E6), wrong = Color(0xFFD9534F), wrongBg = Color(0xFFFFE3E3),
    gold = Color(0xFFD9930D), fadedStar = Color(0xFFB9D3BE),
    addColor = Color(0xFF1E9E57), subColor = Color(0xFF6D5BD0), mulColor = Color(0xFFF08A1C),
)

private val blueDark = AvanColors(
    isDark = true,
    background = Color(0xFF06231A), surface = Color(0xFF0E3B2A), surfaceAlt = Color(0xFF17503A),
    ink = Color(0xFFFFF3D6), muted = Color(0xFFA9CBB4), primary = Color(0xFF3FD694), onPrimary = Color(0xFF06231A),
    soft = Color(0xFF12402E), cream = Color(0xFF2A2118), orange = Color(0xFFFFB05C), purple = Color(0xFFB9A6FF),
    correct = Color(0xFF4FD69C), correctBg = Color(0xFF12402E), wrong = Color(0xFFFF9E8E), wrongBg = Color(0xFF4A2620),
    gold = Color(0xFFFFC93C), fadedStar = Color(0xFF2C5B45),
    addColor = Color(0xFF3FD694), subColor = Color(0xFFB9A6FF), mulColor = Color(0xFFFFB05C),
)

private val pinkLight = AvanColors(
    isDark = false,
    background = Color(0xFFDFF3E2), surface = Color(0xFFFFF6DE), surfaceAlt = Color(0xFFCDEBD2),
    ink = Color(0xFF173B2A), muted = Color(0xFF4A6B58), primary = Color(0xFFC94F83), onPrimary = Color.White,
    soft = Color(0xFFFBE3EE), cream = Color(0xFFFFF3D6), orange = Color(0xFFF08A1C), purple = Color(0xFF8B5CF6),
    correct = Color(0xFF12805C), correctBg = Color(0xFFD6F7E6), wrong = Color(0xFFD9534F), wrongBg = Color(0xFFFFE3E3),
    gold = Color(0xFFD9930D), fadedStar = Color(0xFFB9D3BE),
    addColor = Color(0xFF1E9E57), subColor = Color(0xFF8B5CF6), mulColor = Color(0xFFF08A1C),
)

private val pinkDark = AvanColors(
    isDark = true,
    background = Color(0xFF06231A), surface = Color(0xFF0E3B2A), surfaceAlt = Color(0xFF17503A),
    ink = Color(0xFFFFF3D6), muted = Color(0xFFA9CBB4), primary = Color(0xFFFF8FB3), onPrimary = Color(0xFF3A1020),
    soft = Color(0xFF3A2432), cream = Color(0xFF2A2118), orange = Color(0xFFFFB05C), purple = Color(0xFFC9A6FF),
    correct = Color(0xFF4FD69C), correctBg = Color(0xFF12402E), wrong = Color(0xFFFF9E8E), wrongBg = Color(0xFF4A2620),
    gold = Color(0xFFFFC93C), fadedStar = Color(0xFF2C5B45),
    addColor = Color(0xFF3FD694), subColor = Color(0xFFC9A6FF), mulColor = Color(0xFFFFB05C),
)

private val greenLight = AvanColors(
    isDark = false,
    background = Color(0xFFDFF3E2), surface = Color(0xFFFFF6DE), surfaceAlt = Color(0xFFCDEBD2),
    ink = Color(0xFF173B2A), muted = Color(0xFF4A6B58), primary = Color(0xFF12805C), onPrimary = Color.White,
    soft = Color(0xFFD6F2DC), cream = Color(0xFFFFF3D6), orange = Color(0xFFF08A1C), purple = Color(0xFF6D5BD0),
    correct = Color(0xFF12805C), correctBg = Color(0xFFD6F7E6), wrong = Color(0xFFD9534F), wrongBg = Color(0xFFFFE3E3),
    gold = Color(0xFFD9930D), fadedStar = Color(0xFFB9D3BE),
    addColor = Color(0xFF1E9E57), subColor = Color(0xFF6D5BD0), mulColor = Color(0xFFF08A1C),
)

private val greenDark = AvanColors(
    isDark = true,
    background = Color(0xFF06231A), surface = Color(0xFF0E3B2A), surfaceAlt = Color(0xFF17503A),
    ink = Color(0xFFFFF3D6), muted = Color(0xFFA9CBB4), primary = Color(0xFF3FD694), onPrimary = Color(0xFF06231A),
    soft = Color(0xFF12402E), cream = Color(0xFF2A2118), orange = Color(0xFFFFB05C), purple = Color(0xFFB9A6FF),
    correct = Color(0xFF4FD69C), correctBg = Color(0xFF12402E), wrong = Color(0xFFFF9E8E), wrongBg = Color(0xFF4A2620),
    gold = Color(0xFFFFC93C), fadedStar = Color(0xFF2C5B45),
    addColor = Color(0xFF3FD694), subColor = Color(0xFFB9A6FF), mulColor = Color(0xFFFFB05C),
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
    // خواندن دفاعی: اگر نوع ذخیره‌شده با نوع مورد انتظار نخواند، مقدار پیش‌فرض برمی‌گردد
    // تا داده‌ی خراب هرگز اپ را وارد کرش‌لوپ نکند.
    override fun getInt(key: String, default: Int): Int =
        try { prefs.getInt(key, default) } catch (e: ClassCastException) { default }
    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).commit()
    }

    override fun getString(key: String, default: String?): String? =
        try { prefs.getString(key, default) } catch (e: ClassCastException) { default }
    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).commit()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).commit()
    }

    override fun all(): Map<String, Any?> = prefs.all

    /** جایگزینی اتمیک با یک Editor واحد؛ نتیجه‌ی commit چک می‌شود. */
    override fun replaceAll(entries: Map<String, Any>): Boolean {
        val editor = prefs.edit().clear()
        for ((k, v) in entries) {
            when (v) {
                is Int -> editor.putInt(k, v)
                is String -> editor.putString(k, v)
                else -> return false
            }
        }
        return editor.commit()
    }
}

/** همه‌ی عددها در برنامه با رقم‌های انگلیسی (0-9) نمایش داده می‌شوند. */
fun num(n: Int): String = n.toString()
