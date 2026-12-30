package ir.avan.math

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin
import kotlin.random.Random

/**
 * سیستم طراحی «ماجراجویی جنگل قهرمان ریاضی»:
 * جنگل زمردی عمیق، نور طلایی گرم، قاب‌های چوبی، سطح‌های کاغذی کرم و جوجه‌ی زرد همراه کودک.
 * همه‌چیز برداری (Canvas) است تا اپ آفلاین و سبک بماند و شخصیت در همه‌ی صفحه‌ها یکدست باشد.
 */
object Forest {
    val deep = Color(0xFF06231A)
    val emerald = Color(0xFF0B3D2A)
    val moss = Color(0xFF14532D)
    val leaf = Color(0xFF22A35C)
    val leafLight = Color(0xFF7ED491)
    val gold = Color(0xFFFFC93C)
    val goldDeep = Color(0xFFD9930D)
    val wood = Color(0xFF8A5A33)
    val woodDark = Color(0xFF5D3A1E)
    val woodLight = Color(0xFFB57E4A)
    val parchment = Color(0xFFFFF3D6)
    val parchmentDeep = Color(0xFFF3DFB2)
    val ink = Color(0xFF173B2A)
    val chick = Color(0xFFFFD93B)
    val chickDeep = Color(0xFFF5B921)
    val beak = Color(0xFFFF8A3D)
    val cheek = Color(0xFFFF9E9E)
    val backpack = Color(0xFF1F9D63)
}

/** حالت‌های جوجه‌ی همراه کودک در سراسر برنامه. */
enum class MascotMood { HAPPY, CELEBRATE, ENCOURAGE, THINKING }

/**
 * جوجه‌ی همراه کودک: زرد، چشم‌های بزرگ و درخشان، لبخند دوستانه و کوله‌پشتی سبز کوچک.
 * در همه‌ی صفحه‌ها با همین تناسبات و رنگ‌ها رسم می‌شود؛ فقط حالت چهره و بال‌ها عوض می‌شود.
 */
@Composable
fun AvanMascot(
    mood: MascotMood = MascotMood.HAPPY,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
) {
    val label = when (mood) {
        MascotMood.HAPPY -> "جوجه‌ی همراه"
        MascotMood.CELEBRATE -> "جوجه‌ی همراه در حال جشن گرفتن"
        MascotMood.ENCOURAGE -> "جوجه‌ی همراه در حال دلداری دادن"
        MascotMood.THINKING -> "جوجه‌ی همراه در حال فکر کردن"
    }
    Canvas(
        modifier
            .size(size)
            .semantics { contentDescription = label },
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val u = minOf(w, h) / 100f // واحد مقیاس

        // سایه‌ی نرم زیر پا
        drawOval(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(cx - 30f * u, h - 12f * u),
            size = Size(60f * u, 10f * u),
        )

        // کوله‌پشتی سبز (پشت بدن، سمت راست)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Forest.backpack.lighten(0.18f), Forest.backpack.darken(0.15f))),
            topLeft = Offset(cx + 16f * u, 42f * u),
            size = Size(24f * u, 34f * u),
            cornerRadius = CornerRadius(9f * u),
        )
        drawRoundRect(
            color = Forest.gold,
            topLeft = Offset(cx + 21f * u, 52f * u),
            size = Size(14f * u, 12f * u),
            cornerRadius = CornerRadius(5f * u),
        )
        // بند کوله روی سینه
        drawLine(
            Forest.backpack.darken(0.1f),
            Offset(cx - 18f * u, 58f * u), Offset(cx + 18f * u, 76f * u),
            strokeWidth = 5f * u, cap = StrokeCap.Round,
        )

        // پاها
        for (dx in listOf(-13f, 13f)) {
            drawLine(
                Forest.beak,
                Offset(cx + dx * u, 86f * u), Offset(cx + dx * u, 94f * u),
                strokeWidth = 4.5f * u, cap = StrokeCap.Round,
            )
            for (toe in listOf(-6f, 0f, 6f)) {
                drawLine(
                    Forest.beak,
                    Offset(cx + dx * u, 94f * u), Offset(cx + (dx + toe) * u, 97.5f * u),
                    strokeWidth = 3.5f * u, cap = StrokeCap.Round,
                )
            }
        }

        // بدن گرد با گرادیان سه‌بعدی
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF3A6), Forest.chick, Forest.chickDeep),
                center = Offset(cx - 12f * u, 34f * u),
                radius = 62f * u,
            ),
            topLeft = Offset(cx - 34f * u, 14f * u),
            size = Size(68f * u, 76f * u),
        )
        // شکم کرم
        drawOval(
            color = Color(0xFFFFF8DC).copy(alpha = 0.92f),
            topLeft = Offset(cx - 19f * u, 56f * u),
            size = Size(38f * u, 30f * u),
        )

        // بال‌ها: در جشن بالا، در دلداری باز و مهربان، در حالت عادی کنار بدن
        val wingColor = Forest.chickDeep
        when (mood) {
            MascotMood.CELEBRATE -> {
                drawWing(Offset(cx - 30f * u, 52f * u), -1f, raised = true, u, wingColor)
                drawWing(Offset(cx + 30f * u, 52f * u), 1f, raised = true, u, wingColor)
            }
            MascotMood.ENCOURAGE -> {
                drawWing(Offset(cx - 31f * u, 60f * u), -1f, raised = false, u, wingColor)
                drawWing(Offset(cx + 31f * u, 60f * u), 1f, raised = false, u, wingColor)
            }
            else -> {
                drawWing(Offset(cx - 31f * u, 58f * u), -1f, raised = false, u, wingColor)
                drawWing(Offset(cx + 31f * u, 58f * u), 1f, raised = false, u, wingColor)
            }
        }

        // کاکل
        for ((dx, tilt) in listOf(-8f to -14f, 0f to 0f, 8f to 14f)) {
            val tuft = Path().apply {
                moveTo(cx + dx * u, 16f * u)
                quadraticTo(cx + (dx + tilt) * u, 2f * u, cx + (dx + tilt * 0.4f) * u, 0.5f * u)
                quadraticTo(cx + (dx + 5f) * u, 8f * u, cx + (dx + 6f) * u, 16f * u)
                close()
            }
            drawPath(tuft, Forest.chickDeep)
        }

        // لپ‌های صورتی
        drawCircle(Forest.cheek.copy(alpha = 0.65f), radius = 7f * u, center = Offset(cx - 21f * u, 50f * u))
        drawCircle(Forest.cheek.copy(alpha = 0.65f), radius = 7f * u, center = Offset(cx + 21f * u, 50f * u))

        // چشم‌های بزرگ و درخشان
        val eyeY = 40f * u
        val lookX = if (mood == MascotMood.THINKING) 2.5f * u else 0f
        val lookY = if (mood == MascotMood.THINKING) -2f * u else 0f
        for (dx in listOf(-13f, 13f)) {
            val ex = cx + dx * u
            drawOval(Color.White, topLeft = Offset(ex - 8.5f * u, eyeY - 10f * u), size = Size(17f * u, 20f * u))
            drawCircle(Color(0xFF263238), radius = 5.6f * u, center = Offset(ex + lookX, eyeY + lookY))
            drawCircle(Color.White, radius = 2.1f * u, center = Offset(ex + lookX - 1.8f * u, eyeY + lookY - 2.2f * u))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = 1.1f * u, center = Offset(ex + lookX + 2.2f * u, eyeY + lookY + 2.4f * u))
        }
        // ابروها بر اساس حالت
        val browColor = Color(0xFF8A5A00)
        when (mood) {
            MascotMood.ENCOURAGE -> {
                drawLine(browColor, Offset(cx - 20f * u, 27f * u), Offset(cx - 7f * u, 24f * u), 3f * u, StrokeCap.Round)
                drawLine(browColor, Offset(cx + 20f * u, 27f * u), Offset(cx + 7f * u, 24f * u), 3f * u, StrokeCap.Round)
            }
            MascotMood.THINKING -> {
                drawLine(browColor, Offset(cx - 20f * u, 25f * u), Offset(cx - 7f * u, 27f * u), 3f * u, StrokeCap.Round)
                drawLine(browColor, Offset(cx + 7f * u, 24f * u), Offset(cx + 20f * u, 25f * u), 3f * u, StrokeCap.Round)
            }
            else -> {
                drawLine(browColor, Offset(cx - 20f * u, 26f * u), Offset(cx - 7f * u, 24.5f * u), 3f * u, StrokeCap.Round)
                drawLine(browColor, Offset(cx + 7f * u, 24.5f * u), Offset(cx + 20f * u, 26f * u), 3f * u, StrokeCap.Round)
            }
        }

        // نوک نارنجی: در جشن باز و خندان
        val beakTop = 49f * u
        val upperBeak = Path().apply {
            moveTo(cx - 8f * u, beakTop)
            quadraticTo(cx, beakTop - 4f * u, cx + 8f * u, beakTop)
            quadraticTo(cx, beakTop + 7f * u, cx - 8f * u, beakTop)
            close()
        }
        drawPath(upperBeak, Forest.beak)
        if (mood == MascotMood.CELEBRATE) {
            val lowerBeak = Path().apply {
                moveTo(cx - 6f * u, beakTop + 5f * u)
                quadraticTo(cx, beakTop + 13f * u, cx + 6f * u, beakTop + 5f * u)
                quadraticTo(cx, beakTop + 8f * u, cx - 6f * u, beakTop + 5f * u)
                close()
            }
            drawPath(lowerBeak, Forest.beak.darken(0.12f))
        }

        // جرقه‌های جشن / قلب دلداری / حباب فکر
        when (mood) {
            MascotMood.CELEBRATE -> {
                drawSparkle(Offset(cx - 42f * u, 22f * u), 7f * u, Forest.gold)
                drawSparkle(Offset(cx + 42f * u, 16f * u), 8f * u, Forest.gold)
                drawSparkle(Offset(cx + 38f * u, 44f * u), 5.5f * u, Color(0xFFFF8FB3))
                drawSparkle(Offset(cx - 40f * u, 48f * u), 5f * u, Forest.leafLight)
            }
            MascotMood.ENCOURAGE -> drawHeart(Offset(cx + 40f * u, 26f * u), 8f * u, Color(0xFFFF7B93))
            MascotMood.THINKING -> {
                drawCircle(Color.White.copy(alpha = 0.9f), radius = 3.5f * u, center = Offset(cx + 31f * u, 30f * u))
                drawCircle(Color.White.copy(alpha = 0.9f), radius = 5f * u, center = Offset(cx + 38f * u, 21f * u))
                drawCircle(Color.White.copy(alpha = 0.95f), radius = 7f * u, center = Offset(cx + 44f * u, 11f * u))
            }
            MascotMood.HAPPY -> drawSparkle(Offset(cx + 41f * u, 24f * u), 5.5f * u, Forest.gold)
        }
    }
}

private fun DrawScope.drawWing(base: Offset, side: Float, raised: Boolean, u: Float, color: Color) {
    val tipX = base.x + side * (if (raised) 20f else 15f) * u
    val tipY = base.y + (if (raised) -26f else 16f) * u
    val wing = Path().apply {
        moveTo(base.x, base.y - 10f * u)
        quadraticTo(tipX, (base.y + tipY) / 2f - 6f * u, tipX, tipY)
        quadraticTo(base.x + side * 6f * u, base.y + 12f * u, base.x, base.y + 12f * u)
        close()
    }
    drawPath(wing, color)
    drawPath(wing, color.darken(0.12f), style = Stroke(width = 1.6f * u))
}

private fun DrawScope.drawSparkle(center: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y - r)
        quadraticTo(center.x, center.y, center.x + r, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + r)
        quadraticTo(center.x, center.y, center.x - r, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - r)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawHeart(center: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y + r * 0.9f)
        cubicTo(center.x - r * 1.5f, center.y - r * 0.1f, center.x - r * 0.7f, center.y - r * 1.2f, center.x, center.y - r * 0.35f)
        cubicTo(center.x + r * 0.7f, center.y - r * 1.2f, center.x + r * 1.5f, center.y - r * 0.1f, center.x, center.y + r * 0.9f)
        close()
    }
    drawPath(p, color)
}

/** قاب چوبی ماجراجویی با سطح کاغذی کرم در داخل؛ برای پنل سؤال و کارت‌های مهم. */
@Composable
fun ParchmentCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalAvanColors.current
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier
            .depthLayer(8.dp, shape)
            .background(
                Brush.verticalGradient(listOf(Forest.woodLight, Forest.wood, Forest.woodDark)),
                shape,
            )
            .border(2.dp, Forest.gold.copy(alpha = 0.55f), shape)
            .padding(7.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (c.isDark) Color(0xFF2A2118) else Forest.parchment,
                            if (c.isDark) Color(0xFF211A12) else Forest.parchmentDeep,
                        ),
                    ),
                )
                .border(1.dp, Forest.wood.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
            content = content,
        )
        // میخ‌های طلایی گوشه‌های قاب
        for (align in listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd)) {
            Box(
                Modifier
                    .align(align)
                    .padding(3.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Forest.gold.lighten(0.35f), Forest.goldDeep))),
            )
        }
    }
}

/** نوار عنوان چوبی بالای صفحه‌ها با دکمه‌ی بازگشت گرد و میخ‌های طلایی. */
@Composable
fun WoodenTitleBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .depthLayer(6.dp, shape)
            .background(
                Brush.verticalGradient(listOf(Forest.woodLight, Forest.wood, Forest.woodDark)),
                shape,
            )
            .border(2.dp, Forest.gold.copy(alpha = 0.5f), shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Forest.parchment.copy(alpha = 0.92f)),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Forest.ink)
            }
        } else {
            Spacer(Modifier.size(10.dp))
        }
        Text(
            title,
            modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Forest.parchment,
        )
        trailing()
    }
}

/** نوار پیشرفت جنگلی: شیار چوبی، پرشدگی سبز درخشان و ستاره‌ی طلایی در نوک. */
@Composable
fun ForestProgress(progress: Float, color: Color, modifier: Modifier = Modifier) {
    val p = progress.coerceIn(0f, 1f)
    Box(
        modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Brush.verticalGradient(listOf(Forest.woodDark, Forest.wood)))
            .border(1.5.dp, Forest.gold.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
            .semantics { contentDescription = "پیشرفت ${(p * 100).toInt()} درصد" },
    ) {
        if (p > 0f) {
            Box(
                Modifier
                    .fillMaxWidth(p)
                    .height(16.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(color.lighten(0.45f), color, color.darken(0.15f)),
                        ),
                    ),
            ) {
                // نقطه‌ی نورانی طلایی در نوک پیشرفت
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 3.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Forest.gold.lighten(0.4f), Forest.goldDeep))),
                )
            }
        }
    }
}

/**
 * پس‌زمینه‌ی جنگل جادویی همه‌ی صفحه‌ها: زمرد عمیق، نور طلایی، درخت‌ها و سنگ‌ها و گیاهان،
 * ذرات درخشان و گل‌هایی که با پیشرفت کودک (ستاره‌ها) بیشتر می‌شوند.
 * [growth] بین 0 تا 1 است؛ [phase] فاز مشترک انیمیشن ذرات (با کاهش انیمیشن ثابت می‌ماند).
 */
@Composable
fun ForestScene(
    growth: Float,
    phase: Float,
    modifier: Modifier = Modifier,
    dark: Boolean = true,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        // آسمان/عمق جنگل
        drawRect(
            brush = Brush.verticalGradient(
                if (dark) listOf(Forest.deep, Forest.emerald, Color(0xFF0E4A2E))
                else listOf(Color(0xFFBFE8C8), Color(0xFF8FD6A4), Color(0xFF5FB877)),
            ),
            size = size,
        )
        // هاله‌ی نور طلایی
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Forest.gold.copy(alpha = if (dark) 0.42f else 0.55f), Color.Transparent),
                center = Offset(w * 0.82f, h * 0.06f),
                radius = w * 0.55f,
            ),
            center = Offset(w * 0.82f, h * 0.06f),
            radius = w * 0.55f,
        )
        // پرتوهای نور ملایم
        for (i in 0 until 3) {
            val x = w * (0.55f + i * 0.18f)
            val ray = Path().apply {
                moveTo(x, 0f)
                lineTo(x + w * 0.07f, 0f)
                lineTo(x - w * 0.16f, h * 0.62f)
                lineTo(x - w * 0.26f, h * 0.62f)
                close()
            }
            drawPath(ray, Forest.gold.copy(alpha = if (dark) 0.05f else 0.10f))
        }
        // تپه‌های لایه‌ای
        drawHill(h * 0.78f, h * 0.70f, if (dark) Color(0xFF0E4A2E) else Color(0xFF4FA968))
        drawHill(h * 0.90f, h * 0.82f, if (dark) Color(0xFF09331F) else Color(0xFF35854F))

        // درخت‌های کناری با عمق
        val rnd = Random(23)
        for (i in 0 until 14) {
            val left = i % 2 == 0
            val x = if (left) rnd.nextFloat() * w * 0.13f + 4f else w - (rnd.nextFloat() * w * 0.13f + 4f)
            val baseY = h * (0.24f + 0.72f * (i / 14f))
            val treeH = h * (0.10f + rnd.nextFloat() * 0.07f)
            drawTree(x, baseY, treeH, dark)
        }
        // سنگ‌ها و گیاهان کف جنگل
        for (i in 0 until 7) {
            val x = rnd.nextFloat() * w
            val y = h * (0.90f + rnd.nextFloat() * 0.08f)
            val r = 12f + rnd.nextFloat() * 22f
            drawOval(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF9AA7A0), Color(0xFF5E6E66)),
                    center = Offset(x - r * 0.3f, y - r * 0.3f),
                    radius = r * 1.4f,
                ),
                topLeft = Offset(x - r, y - r * 0.55f),
                size = Size(r * 2f, r * 1.1f),
            )
        }
        for (i in 0 until 26) {
            val x = rnd.nextFloat() * w
            val y = h * (0.88f + rnd.nextFloat() * 0.11f)
            drawGrassTuft(x, y, 14f + rnd.nextFloat() * 16f, dark)
        }
        // گل‌های رشد جنگل: هرچه ستاره بیشتر، گل بیشتر
        val flowerCount = (growth.coerceIn(0f, 1f) * 22).toInt()
        val flowerColors = listOf(Color(0xFFFF8FB3), Forest.gold, Color(0xFFC4A6FF), Color(0xFFFF9E6B))
        val frnd = Random(41)
        repeat(flowerCount) { i ->
            val x = frnd.nextFloat() * w
            val y = h * (0.89f + frnd.nextFloat() * 0.10f)
            drawFlower(x, y, 7f + frnd.nextFloat() * 6f, flowerColors[i % flowerColors.size])
        }
        // ذرات درخشان طلایی
        val prnd = Random(7)
        repeat(20) { i ->
            val bx = prnd.nextFloat() * w
            val by = prnd.nextFloat() * h * 0.82f
            val r = 1.8f + prnd.nextFloat() * 3.2f
            val dx = sin((phase * 6.28f + i * 1.7f)) * 7f
            val dy = sin((phase * 6.28f + i * 2.3f)) * 9f
            val alpha = 0.25f + 0.35f * (0.5f + 0.5f * sin(phase * 6.28f + i))
            drawCircle(Forest.gold.copy(alpha = alpha), radius = r, center = Offset(bx + dx, by + dy))
        }
    }
}

private fun DrawScope.drawHill(topY: Float, dipY: Float, color: Color) {
    val w = size.width
    val h = size.height
    val hill = Path().apply {
        moveTo(0f, topY)
        cubicTo(w * 0.28f, dipY, w * 0.52f, topY + h * 0.05f, w * 0.74f, dipY + h * 0.02f)
        cubicTo(w * 0.88f, dipY - h * 0.01f, w * 0.95f, topY, w, topY - h * 0.01f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(hill, color)
}

private fun DrawScope.drawTree(x: Float, baseY: Float, treeH: Float, dark: Boolean) {
    // تنه
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Forest.woodDark, Forest.wood, Forest.woodDark)),
        topLeft = Offset(x - treeH * 0.05f, baseY - treeH * 0.34f),
        size = Size(treeH * 0.10f, treeH * 0.36f),
        cornerRadius = CornerRadius(treeH * 0.04f),
    )
    // تاج لایه‌ای
    val greens = if (dark) {
        listOf(Color(0xFF0E4A2E), Color(0xFF14663D), Color(0xFF1D854F))
    } else {
        listOf(Color(0xFF2E7D4F), Color(0xFF3D9A62), Color(0xFF57B878))
    }
    for (k in 0 until 3) {
        val layerW = treeH * (0.34f - k * 0.07f)
        val cy = baseY - treeH * (0.34f + k * 0.20f)
        val p = Path().apply {
            moveTo(x, cy - treeH * 0.30f)
            quadraticTo(x - layerW * 0.4f, cy - treeH * 0.10f, x - layerW, cy)
            quadraticTo(x, cy + treeH * 0.07f, x + layerW, cy)
            quadraticTo(x + layerW * 0.4f, cy - treeH * 0.10f, x, cy - treeH * 0.30f)
            close()
        }
        drawPath(p, greens[k].copy(alpha = 0.92f))
    }
}

private fun DrawScope.drawGrassTuft(x: Float, y: Float, height: Float, dark: Boolean) {
    val color = if (dark) Color(0xFF1D854F) else Color(0xFF2E7D4F)
    for (dx in listOf(-0.35f, 0f, 0.35f)) {
        val blade = Path().apply {
            moveTo(x + dx * height, y)
            quadraticTo(x + dx * height * 1.6f, y - height * 0.6f, x + dx * height * 2.1f, y - height)
            quadraticTo(x + dx * height * 0.8f, y - height * 0.5f, x + dx * height + height * 0.14f, y)
            close()
        }
        drawPath(blade, color.copy(alpha = 0.85f))
    }
}

private fun DrawScope.drawFlower(x: Float, y: Float, r: Float, petal: Color) {
    drawLine(Color(0xFF2E7D4F), Offset(x, y + r * 1.6f), Offset(x, y), strokeWidth = r * 0.28f, cap = StrokeCap.Round)
    for (i in 0 until 5) {
        val angle = (i * 72f - 90f) * (Math.PI / 180f)
        val px = x + (kotlin.math.cos(angle) * r * 0.85f).toFloat()
        val py = y + (kotlin.math.sin(angle) * r * 0.85f).toFloat()
        drawCircle(petal, radius = r * 0.62f, center = Offset(px, py))
    }
    drawCircle(Forest.gold, radius = r * 0.5f, center = Offset(x, y))
}

/** کارت «جنگل تو» برای خانه و گزارش: رشد جنگل با ستاره‌ها + جوجه‌ی همراه. */
@Composable
fun GrowingForestCard(totalStars: Int, modifier: Modifier = Modifier) {
    val growth = (totalStars / ProgressRules.MAX_TOTAL_STARS.toFloat()).coerceIn(0f, 1f)
    val phase = rememberSheenPhase()
    ParchmentCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvanMascot(MascotMood.HAPPY, size = 64.dp)
                Column(Modifier.padding(start = 10.dp)) {
                    val c = LocalAvanColors.current
                    Text("جنگل تو 🌳", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = c.ink)
                    Text(
                        when {
                            totalStars == 0 -> "با هر ستاره، یک گل تازه در جنگلت می‌روید."
                            growth < 0.34f -> "جنگلت دارد سبز می‌شود؛ آفرین!"
                            growth < 0.67f -> "جنگلت پر از گل شده؛ ادامه بده!"
                            else -> "جنگلت یک بهشت جادویی شده؛ فوق‌العاده‌ای!"
                        },
                        fontSize = 13.sp,
                        color = c.muted,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                ForestScene(growth = growth, phase = phase, modifier = Modifier.fillMaxSize(), dark = false)
            }
            Spacer(Modifier.height(8.dp))
            ForestProgress(growth, Forest.leaf)
        }
    }
}
