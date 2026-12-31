package ir.avan.math

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * «عمق سه‌بعدی» سبک برنامه:
 * - کارت‌ها و دکمه‌ها با سایه‌ی نرم بالا آمده‌اند (shadowElevation + shape).
 * - وقتی انگشت روی صفحه حرکت می‌کند، لایه‌ها کمی به سمت مخالف خم می‌شوند (پارالاکس/تِلْت خفیف).
 * - دکمه‌ها هنگام فشردن کمی پایین می‌روند و سایه‌شان کم می‌شود.
 * همه‌چیز فقط با graphicsLayer انجام می‌شود؛ بدون کتابخانه‌ی اضافه و بدون افت محسوس کارایی.
 */

/** تیلت فعلی صفحه: x و y در بازه‌ی -1 تا 1 (نسبت به مرکز صفحه). */
@Stable
class TiltState {
    val offset = mutableStateOf(Offset.Zero)
}

val LocalTilt = staticCompositionLocalOf { TiltState() }

/** ریشه‌ی صفحه را می‌پوشاند و حرکت انگشت را (بدون بلعیدن کلیک‌ها) به‌صورت تیلت خفیف می‌گیرد. */
@Composable
fun Tilt3D(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val tilt = remember { TiltState() }
    val reduce = LocalReduceMotion.current
    CompositionLocalProvider(LocalTilt provides tilt) {
        Box(
            modifier.pointerInput(reduce) {
                if (reduce) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        // در مرحله‌ی Initial نگاه می‌کنیم و هیچ رویدادی را مصرف نمی‌کنیم؛ پس دکمه‌ها و اسکرول عادی کار می‌کنند.
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.pressed } ?: event.changes.firstOrNull()
                        if (change == null || !change.pressed) {
                            if (tilt.offset.value != Offset.Zero) tilt.offset.value = Offset.Zero
                        } else {
                            val w = size.width.coerceAtLeast(1)
                            val h = size.height.coerceAtLeast(1)
                            val nx = ((change.position.x - w / 2f) / (w / 2f)).coerceIn(-1f, 1f)
                            val ny = ((change.position.y - h / 2f) / (h / 2f)).coerceIn(-1f, 1f)
                            tilt.offset.value = Offset(nx, ny)
                        }
                    }
                }
            },
            content = content,
        )
    }
}

/** شدت خیلی کم تیلت (درجه)؛ در حدی که فقط «عمق» حس شود نه چرخش آزاردهنده. */
private const val TILT_RX = 2.2f
private const val TILT_RY = 2.2f

/**
 * لایه‌ی سه‌بعدی برای کارت‌ها: سایه‌ی واقعی + چرخش خیلی کم با حرکت انگشت.
 * خواندن تیلت داخل لامبدای graphicsLayer انجام می‌شود تا فقط رسم دوباره شود، نه recomposition.
 */
fun Modifier.depthLayer(elevation: Dp, shape: androidx.compose.ui.graphics.Shape, parallax: Float = 1f): Modifier = composed {
    val tilt = LocalTilt.current
    val reduce = LocalReduceMotion.current
    val den = LocalDensity.current
    val elevPx = with(den) { elevation.toPx() }
    val cam = with(den) { 14f * density }
    graphicsLayer {
        this.shape = shape
        clip = true
        shadowElevation = elevPx
        cameraDistance = cam
        val o = tilt.offset.value
        if (!reduce) {
            rotationX = -o.y * TILT_RX * parallax
            rotationY = o.x * TILT_RY * parallax
        }
    }
}

/** افکت فشردن دکمه: کمی کوچک‌تر و کم‌سایه‌تر می‌شود (حس «فرو رفتن» کلید). */
@Composable
fun rememberPressScale(interaction: MutableInteractionSource): Float {
    if (LocalReduceMotion.current) return 1f
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    return scale
}

/**
 * ماژولار کردن افکت فشردن روی هر Modifier: مقیاس + سایه‌ی عمق.
 * (برای دکمه‌ها و گزینه‌های سؤال استفاده می‌شود.)
 */
@Composable
fun Modifier.press3D(
    interaction: MutableInteractionSource,
    elevation: Dp = 6.dp,
    pressedElevation: Dp = 2.dp,
    shape: androidx.compose.ui.graphics.Shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
    parallax: Float = 0.6f,
): Modifier {
    val scale = rememberPressScale(interaction)
    val tilt = LocalTilt.current
    val reduce = LocalReduceMotion.current
    val den = LocalDensity.current
    val elev = animateFloatAsState(
        targetValue = if (scale < 0.99f) pressedElevation.value else elevation.value,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "elev",
    )
    val elevPx = with(den) { elev.value * density }
    val cam = with(den) { 14f * density }
    return this.graphicsLayer {
        this.shape = shape
        clip = true
        shadowElevation = elevPx
        cameraDistance = cam
        val o = tilt.offset.value
        if (!reduce) {
            rotationX = -o.y * TILT_RX * parallax
            rotationY = o.x * TILT_RY * parallax
        }
        scaleX = scale
        scaleY = scale
    }
}
