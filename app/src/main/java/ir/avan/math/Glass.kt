package ir.avan.math

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.sin
import kotlin.random.Random

/** تنظیم «کاهش انیمیشن‌ها»: وقتی روشن باشد درخشش و ذرات متحرک خاموش می‌شوند. */
val LocalReduceMotion = compositionLocalOf { false }

/**
 * فاز مشترک درخشش برای کل صفحه: فقط یک انیمیشن بی‌نهایت در ریشه ساخته می‌شود و همه‌ی
 * کارت‌ها و دکمه‌ها از همان استفاده می‌کنند (به‌جای ده‌ها انیمیشن هم‌زمان روی نقشه‌ی مراحل).
 */
val LocalSheenPhase = compositionLocalOf<Float?> { null }

@Composable
fun ProvideSheenPhase(content: @Composable () -> Unit) {
    val reduce = LocalReduceMotion.current
    val phase = if (reduce) {
        0.35f
    } else {
        val t = rememberInfiniteTransition(label = "sheen")
        val animated by t.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart),
            label = "sheenPhase",
        )
        animated
    }
    CompositionLocalProvider(LocalSheenPhase provides phase, content = content)
}

/** فاز حرکت درخشش (0 تا 1) برای نوار نور روی کارت‌ها و دکمه‌ها. */
@Composable
fun rememberSheenPhase(): Float {
    val reduce = LocalReduceMotion.current
    if (reduce) return 0.35f
    return LocalSheenPhase.current ?: 0.35f
}

/** درخشش براق و لبه‌ی نورانی روی هر شکل: یک نوار نور که آرام از بالا به پایین می‌لغزد. */
fun Modifier.glassWash(shape: Shape, phase: Float = 0f, tint: Color = Color.White): Modifier = drawWithContent {
    drawContent()
    val w = size.width
    val h = size.height
    clipPathCompat(shape) {
        // لایه‌ی شیشه‌ای: نور از بالا
        drawRect(
            brush = Brush.verticalGradient(
                0f to tint.copy(alpha = 0.22f),
                0.45f to tint.copy(alpha = 0.04f),
                1f to Color.Transparent,
                endY = h * 0.7f,
            ),
            size = Size(w, h),
        )
        // نوار درخشش مورب
        val bandX = (-0.35f + phase * 1.7f) * w
        drawRect(
            brush = Brush.linearGradient(
                0f to Color.Transparent,
                0.5f to tint.copy(alpha = 0.28f),
                1f to Color.Transparent,
                start = Offset(bandX, 0f),
                end = Offset(bandX + h * 0.5f, h),
            ),
            size = Size(w, h),
        )
        // لبه‌ی نورانی
        drawOutline(
            brush = Brush.linearGradient(
                0f to tint.copy(alpha = 0.85f),
                0.5f to tint.copy(alpha = 0.15f),
                1f to tint.copy(alpha = 0.55f),
            ),
            width = 3f,
        )
    }
}

/** کمکی: برش محتوا به شکل دلخواه برای ترسیم داخلش (بدون وابستگی به نسخه‌ی خاص Compose). */
private inline fun androidx.compose.ui.graphics.drawscope.DrawScope.clipPathCompat(
    shape: Shape,
    crossinline block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
) {
    val path = Path()
    val outline = shape.createOutline(size, layoutDirection, this)
    // createOutline معمولاً RoundedRectangle را به صورت Path برمی‌گرداند
    when (outline) {
        is androidx.compose.ui.graphics.Outline.Rounded -> path.addRoundRect(outline.roundRect)
        is androidx.compose.ui.graphics.Outline.Generic -> path.addPath(outline.path)
        else -> path.addRect(androidx.compose.ui.geometry.Rect(Offset.Zero, size))
    }
    clipPath(path) { block() }
}

private inline fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOutline(
    brush: Brush,
    width: Float,
) {
    drawRoundRect(brush = brush, style = Stroke(width = width), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height * 0.22f))
}

/** برس دکمه‌ی برجسته‌ی سه‌بعدی: روشنایی بالا، رنگ اصلی در میانه و سایه در پایین. */
fun vividBrush(base: Color, enabled: Boolean = true): Brush =
    if (enabled) Brush.verticalGradient(
        listOf(base.lighten(0.38f), base.lighten(0.10f), base.darken(0.12f)),
    ) else Brush.verticalGradient(
        listOf(base.copy(alpha = 0.45f), base.copy(alpha = 0.40f)),
    )

/** پس‌زمینه‌ی جنگل جادویی برنامه (سازگار با امضای قبلی): زمرد عمیق، نور طلایی و ذرات درخشان. */
@Composable
fun GlossyBackdrop(lightTop: Color, lightBottom: Color, grass: Color, starTint: Color, modifier: Modifier = Modifier) {
    val c = LocalAvanColors.current
    val phase = rememberSheenPhase()
    ForestScene(growth = 0.35f, phase = phase, modifier = modifier, dark = c.isDark)
}

/** جرقه‌های کارت‌ها: درخشش کوچک وقتی کارت تازه باز شده است. */
@Composable
fun rememberPopTarget(trigger: Any?, active: Boolean): Float {
    var pop by remember { mutableStateOf(1f) }
    val v by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (active) 1.05f else 1f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMedium,
        ),
        label = "pop",
    )
    return v
}
