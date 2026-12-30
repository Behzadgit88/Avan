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

/** فاز حرکت درخشش (0 تا 1) برای نوار نور روی کارت‌ها و دکمه‌ها. */
@Composable
fun rememberSheenPhase(): Float {
    val reduce = LocalReduceMotion.current
    if (reduce) return 0.35f
    val t = rememberInfiniteTransition(label = "sheen")
    val phase by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "sheenPhase",
    )
    return phase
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

/** پس‌زمینه‌ی روشن و براق برنامه: آسمان آبی، تپه‌های سبز و ذرات شناور ملایم. */
@Composable
fun GlossyBackdrop(lightTop: Color, lightBottom: Color, grass: Color, starTint: Color, modifier: Modifier = Modifier) {
    val reduce = LocalReduceMotion.current
    val t = rememberInfiniteTransition(label = "bg")
    val drift by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift",
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        // آسمان
        drawRect(
            brush = Brush.verticalGradient(
                0f to lightTop,
                0.55f to lightBottom,
                1f to lightTop,
            ),
            size = size,
        )
        // خورشید/هاله‌ی نور
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.99f), Color.Transparent), center = Offset(w * 0.82f, h * 0.08f), radius = w * 0.42f),
            center = Offset(w * 0.82f, h * 0.08f),
            radius = w * 0.42f,
        )
        // تپه‌های سبز پایین
        val hill = Path().apply {
            moveTo(0f, h * 0.86f)
            cubicTo(w * 0.25f, h * 0.80f, w * 0.45f, h * 0.90f, w * 0.66f, h * 0.85f)
            cubicTo(w * 0.82f, h * 0.81f, w * 0.92f, h * 0.86f, w, h * 0.83f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hill, grass.copy(alpha = 0.55f))
        val hill2 = Path().apply {
            moveTo(0f, h * 0.94f)
            cubicTo(w * 0.3f, h * 0.90f, w * 0.55f, h * 0.98f, w, h * 0.92f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hill2, grass.copy(alpha = 0.75f))
        // ذرات شناور
        if (!reduce) {
            val rnd = Random(7)
            repeat(18) { i ->
                val bx = rnd.nextFloat() * w
                val by = rnd.nextFloat() * h * 0.8f
                val r = 2f + rnd.nextFloat() * 3.5f
                val dx = sin((drift * 2f + i) * 3.14f) * 6f
                val dy = sin((drift + i * 0.7f) * 6.28f) * 10f
                drawCircle(starTint.copy(alpha = 0.14f + 0.10f * sin((drift + i) * 6.28f).toFloat()), radius = r, center = Offset(bx + dx, by + dy))
            }
        }
    }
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
