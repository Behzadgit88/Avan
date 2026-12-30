package ir.avan.math

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * تصویر برداری صفحه‌های قصه: تعداد [StoryPage.total] شکل از جنس [StoryPage.art] را در ردیف‌هایی
 * با [StoryPage.perRow] ستون می‌چیند و [StoryPage.crossed] شکل اول را خط‌خورده و کم‌رنگ نشان می‌دهد.
 * چیدمان از راست به چپ است تا با متن فارسی هم‌خوان باشد.
 */
@Composable
fun StoryArt(page: StoryPage, accent: Color, modifier: Modifier = Modifier) {
    val c = LocalAvanColors.current
    val shape = RoundedCornerShape(18.dp)
    val top = accent.lighten(0.72f).copy(alpha = if (c.isDark) 0.16f else 0.35f)
    val bottom = accent.lighten(0.55f).copy(alpha = if (c.isDark) 0.08f else 0.18f)
    Canvas(
        modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(top, bottom))),
    ) {
        val cols = page.perRow.coerceAtLeast(1)
        val total = page.total.coerceAtLeast(0)
        if (total == 0) return@Canvas
        val rows = (total + cols - 1) / cols
        val padX = size.width * 0.05f
        val padY = size.height * 0.07f
        val cellW = (size.width - 2 * padX) / cols
        val cellH = (size.height - 2 * padY) / rows
        val r = min(cellW, cellH) * 0.33f
        val gridH = rows * cellH
        val startY = (size.height - gridH) / 2f
        for (i in 0 until total) {
            val row = i / cols
            val col = i % cols
            // راست‌به‌چپ: ستون اول در سمت راست تصویر است
            val cx = padX + cellW * (cols - 1 - col + 0.5f)
            val cy = startY + cellH * (row + 0.5f)
            val center = Offset(cx, cy)
            val dim = i < page.crossed
            storyItem(page.art, center, r, if (dim) 0.28f else 1f)
            if (dim) crossOut(center, r)
        }
    }
}

/** ضربدر قرمز روی شکل‌های خط‌خورده (کم‌شده). */
private fun DrawScope.crossOut(center: Offset, r: Float) {
    val d = r * 0.72f
    val w = (r * 0.24f).coerceAtLeast(1.6f)
    val red = Color(0xFFE04848)
    drawLine(red, Offset(center.x - d, center.y - d), Offset(center.x + d, center.y + d), w)
    drawLine(red, Offset(center.x - d, center.y + d), Offset(center.x + d, center.y - d), w)
}

private fun Color.a(alpha: Float): Color = copy(alpha = alpha)

private fun DrawScope.starPath(center: Offset, r: Float, points: Int = 5, inner: Float = 0.45f): Path {
    val p = Path()
    for (i in 0 until points * 2) {
        val rad = if (i % 2 == 0) r else r * inner
        val ang = -PI / 2 + i * PI / points
        val x = center.x + (rad * cos(ang)).toFloat()
        val y = center.y + (rad * sin(ang)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    return p
}

/** یک شکل کوچک از جنس [kind] را با مرکز [c] و شعاع [r] می‌کشد؛ [alpha] برای حالت کم‌رنگ (خط‌خورده). */
private fun DrawScope.storyItem(kind: ArtKind, c: Offset, r: Float, alpha: Float) {
    when (kind) {
        ArtKind.APPLE -> {
            drawOval(Color(0xFFFF5A5F).a(alpha), Offset(c.x - r * 0.8f, c.y - r * 0.45f), Size(r * 1.35f, r * 1.35f))
            drawOval(Color(0xFFFF6B70).a(alpha), Offset(c.x - r * 0.55f, c.y - r * 0.45f), Size(r * 1.35f, r * 1.35f))
            drawCircle(Color(0xFFFF8A8D).a(alpha * 0.7f), r * 0.22f, Offset(c.x - r * 0.35f, c.y - r * 0.02f))
            drawLine(Color(0xFF8B5A2B).a(alpha), Offset(c.x, c.y - r * 0.62f), Offset(c.x + r * 0.12f, c.y - r * 1.05f), r * 0.13f)
            drawOval(Color(0xFF3DBE6B).a(alpha), Offset(c.x + r * 0.12f, c.y - r * 1.12f), Size(r * 0.62f, r * 0.34f))
        }
        ArtKind.BUS -> {
            drawRoundRect(Color(0xFFFFC93C).a(alpha), Offset(c.x - r * 0.95f, c.y - r * 0.65f), Size(r * 1.9f, r * 1.2f), CornerRadius(r * 0.28f))
            val win = Color(0xFF5EC8F2).a(alpha)
            drawRoundRect(win, Offset(c.x - r * 0.72f, c.y - r * 0.42f), Size(r * 0.62f, r * 0.42f), CornerRadius(r * 0.1f))
            drawRoundRect(win, Offset(c.x + r * 0.1f, c.y - r * 0.42f), Size(r * 0.62f, r * 0.42f), CornerRadius(r * 0.1f))
            drawCircle(Color(0xFF33405A).a(alpha), r * 0.26f, Offset(c.x - r * 0.55f, c.y + r * 0.55f))
            drawCircle(Color(0xFF33405A).a(alpha), r * 0.26f, Offset(c.x + r * 0.55f, c.y + r * 0.55f))
            drawCircle(Color(0xFFFFF3B0).a(alpha), r * 0.12f, Offset(c.x - r * 0.55f, c.y + r * 0.55f))
            drawCircle(Color(0xFFFFF3B0).a(alpha), r * 0.12f, Offset(c.x + r * 0.55f, c.y + r * 0.55f))
        }
        ArtKind.PENCIL -> {
            drawRoundRect(Color(0xFFFFC93C).a(alpha), Offset(c.x - r * 0.34f, c.y - r * 0.85f), Size(r * 0.68f, r * 1.5f), CornerRadius(r * 0.08f))
            drawRect(Color(0xFFFFE08A).a(alpha), Offset(c.x - r * 0.34f, c.y - r * 0.85f), Size(r * 0.2f, r * 1.5f))
            val tip = Path().apply {
                moveTo(c.x - r * 0.34f, c.y + r * 0.65f); lineTo(c.x + r * 0.34f, c.y + r * 0.65f)
                lineTo(c.x, c.y + r * 1.2f); close()
            }
            drawPath(tip, Color(0xFFF3D6A8).a(alpha))
            drawCircle(Color(0xFF5A4A6A).a(alpha), r * 0.11f, Offset(c.x, c.y + r * 1.02f))
            drawRoundRect(Color(0xFFFF7AA8).a(alpha), Offset(c.x - r * 0.34f, c.y - r * 1.05f), Size(r * 0.68f, r * 0.32f), CornerRadius(r * 0.12f))
        }
        ArtKind.FLOWER -> {
            drawLine(Color(0xFF3DBE6B).a(alpha), Offset(c.x, c.y + r * 0.15f), Offset(c.x, c.y + r * 1.15f), r * 0.14f)
            drawOval(Color(0xFF3DBE6B).a(alpha), Offset(c.x + r * 0.02f, c.y + r * 0.5f), Size(r * 0.5f, r * 0.28f))
            val petal = Color(0xFFFF6FA5).a(alpha)
            for (i in 0 until 5) {
                val ang = -PI / 2 + i * 2 * PI / 5
                drawCircle(petal, r * 0.36f, Offset(c.x + (r * 0.44f * cos(ang)).toFloat(), c.y + (r * 0.44f * sin(ang)).toFloat()))
            }
            drawCircle(Color(0xFFFFD23F).a(alpha), r * 0.28f, c)
        }
        ArtKind.COOKIE -> {
            drawCircle(Color(0xFFD99A52).a(alpha), r * 0.85f, c)
            drawCircle(Color(0xFFE8B06A).a(alpha), r * 0.72f, c)
            val chip = Color(0xFF7A4A21).a(alpha)
            drawCircle(chip, r * 0.13f, Offset(c.x - r * 0.28f, c.y - r * 0.22f))
            drawCircle(chip, r * 0.12f, Offset(c.x + r * 0.3f, c.y - r * 0.08f))
            drawCircle(chip, r * 0.11f, Offset(c.x - r * 0.04f, c.y + r * 0.3f))
        }
        ArtKind.FISH -> {
            drawOval(Color(0xFFFF8A3D).a(alpha), Offset(c.x - r * 0.8f, c.y - r * 0.42f), Size(r * 1.45f, r * 0.84f))
            val tail = Path().apply {
                moveTo(c.x + r * 0.5f, c.y); lineTo(c.x + r * 1.1f, c.y - r * 0.42f)
                lineTo(c.x + r * 1.1f, c.y + r * 0.42f); close()
            }
            drawPath(tail, Color(0xFFFF6A2B).a(alpha))
            drawCircle(Color(0xFFFFFFFF).a(alpha), r * 0.16f, Offset(c.x - r * 0.48f, c.y - r * 0.1f))
            drawCircle(Color(0xFF24324A).a(alpha), r * 0.08f, Offset(c.x - r * 0.5f, c.y - r * 0.1f))
        }
        ArtKind.BOOK -> {
            drawRoundRect(Color(0xFF3D7BF2).a(alpha), Offset(c.x - r * 0.85f, c.y - r * 0.78f), Size(r * 1.7f, r * 1.6f), CornerRadius(r * 0.12f))
            drawRoundRect(Color(0xFFFFFFFF).a(alpha), Offset(c.x - r * 0.62f, c.y - r * 0.6f), Size(r * 1.35f, r * 1.12f), CornerRadius(r * 0.06f))
            drawLine(Color(0xFFB9CDF2).a(alpha), Offset(c.x - r * 0.45f, c.y - r * 0.22f), Offset(c.x + r * 0.5f, c.y - r * 0.22f), r * 0.1f)
            drawLine(Color(0xFFB9CDF2).a(alpha), Offset(c.x - r * 0.45f, c.y + r * 0.08f), Offset(c.x + r * 0.5f, c.y + r * 0.08f), r * 0.1f)
            drawLine(Color(0xFF2B5FD0).a(alpha), Offset(c.x - r * 0.85f, c.y - r * 0.78f), Offset(c.x - r * 0.85f, c.y + r * 0.82f), r * 0.16f)
        }
        ArtKind.KITE -> {
            val d = r * 0.92f
            val kite = Path().apply {
                moveTo(c.x, c.y - d); lineTo(c.x + d * 0.72f, c.y - d * 0.1f)
                lineTo(c.x, c.y + d * 0.78f); lineTo(c.x - d * 0.72f, c.y - d * 0.1f); close()
            }
            drawPath(kite, Color(0xFF9B5CF0).a(alpha))
            drawLine(Color(0xFFFFFFFF).a(alpha * 0.85f), Offset(c.x, c.y - d), Offset(c.x, c.y + d * 0.78f), r * 0.08f)
            drawLine(Color(0xFFFFFFFF).a(alpha * 0.85f), Offset(c.x - d * 0.72f, c.y - d * 0.1f), Offset(c.x + d * 0.72f, c.y - d * 0.1f), r * 0.08f)
            val tail = Path().apply {
                moveTo(c.x, c.y + d * 0.78f)
                lineTo(c.x + r * 0.28f, c.y + r * 1.0f)
                lineTo(c.x + r * 0.04f, c.y + r * 1.1f)
                lineTo(c.x + r * 0.24f, c.y + r * 1.32f)
            }
            drawPath(tail, Color(0xFFFF6FA5).a(alpha), style = Stroke(width = r * 0.1f))
        }
        ArtKind.CANDY -> {
            val wrap = Path().apply {
                moveTo(c.x - r * 0.55f, c.y); lineTo(c.x - r * 1.15f, c.y - r * 0.5f); lineTo(c.x - r * 1.15f, c.y + r * 0.5f); close()
            }
            drawPath(wrap, Color(0xFFFF6FA5).a(alpha))
            val wrap2 = Path().apply {
                moveTo(c.x + r * 0.55f, c.y); lineTo(c.x + r * 1.15f, c.y - r * 0.5f); lineTo(c.x + r * 1.15f, c.y + r * 0.5f); close()
            }
            drawPath(wrap2, Color(0xFFFF6FA5).a(alpha))
            drawCircle(Color(0xFFFF8FC0).a(alpha), r * 0.68f, c)
            drawArc(Color(0xFFFFFFFF).a(alpha * 0.8f), 200f, 120f, false, Offset(c.x - r * 0.42f, c.y - r * 0.42f), Size(r * 0.84f, r * 0.84f), style = Stroke(width = r * 0.12f))
        }
        ArtKind.BALLOON -> {
            drawLine(Color(0xFF7A8AA8).a(alpha), Offset(c.x, c.y + r * 0.75f), Offset(c.x + r * 0.12f, c.y + r * 1.35f), r * 0.07f)
            drawOval(Color(0xFFFF5A8A).a(alpha), Offset(c.x - r * 0.62f, c.y - r * 0.95f), Size(r * 1.24f, r * 1.62f))
            val knot = Path().apply {
                moveTo(c.x - r * 0.18f, c.y + r * 0.62f); lineTo(c.x + r * 0.18f, c.y + r * 0.62f); lineTo(c.x, c.y + r * 0.85f); close()
            }
            drawPath(knot, Color(0xFFFF5A8A).a(alpha))
            drawOval(Color(0xFFFFFFFF).a(alpha * 0.4f), Offset(c.x - r * 0.42f, c.y - r * 0.72f), Size(r * 0.3f, r * 0.5f))
        }
        ArtKind.STAR -> {
            drawPath(starPath(c, r * 1.02f), Color(0xFFFFC93C).a(alpha))
            drawCircle(Color(0xFFFFFFFF).a(alpha * 0.55f), r * 0.17f, Offset(c.x - r * 0.2f, c.y - r * 0.08f))
        }
        ArtKind.ORANGE -> {
            drawCircle(Color(0xFFFF8A1F).a(alpha), r * 0.88f, c)
            drawCircle(Color(0xFFFFA33D).a(alpha), r * 0.7f, Offset(c.x - r * 0.12f, c.y - r * 0.1f))
            drawLine(Color(0xFF3DBE6B).a(alpha), Offset(c.x, c.y - r * 0.8f), Offset(c.x + r * 0.1f, c.y - r * 1.08f), r * 0.12f)
            drawOval(Color(0xFF3DBE6B).a(alpha), Offset(c.x + r * 0.1f, c.y - r * 1.12f), Size(r * 0.55f, r * 0.3f))
        }
    }
}
