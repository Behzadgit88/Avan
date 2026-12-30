package ir.avan.math

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
 * پس‌زمینه و جوجه تصویر واقعی پرجزئیات‌اند و ذرات و گل‌ها با Canvas روی آن‌ها می‌نشینند؛ همه‌چیز آفلاین داخل اپ است.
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
    val image = when (mood) {
        MascotMood.HAPPY -> R.drawable.chick_happy
        MascotMood.CELEBRATE -> R.drawable.chick_celebrate
        MascotMood.ENCOURAGE -> R.drawable.chick_comfort
        MascotMood.THINKING -> R.drawable.chick_thinking
    }
    // پرش و کج‌شدن ملایم با فاز مشترک؛ با «کاهش انیمیشن‌ها» کاملاً ثابت است.
    val phase = rememberSheenPhase()
    val bounce = if (LocalReduceMotion.current) 0f else sin(phase * 6.283f) * size.value * 0.035f
    val tilt = if (LocalReduceMotion.current) 0f else sin(phase * 6.283f + 0.8f) * 2.2f
    Image(
        painter = painterResource(image),
        contentDescription = label,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = -bounce
                rotationZ = tilt
            }
            .semantics { contentDescription = label },
    )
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
    Box(modifier) {
        // تصویر واقعی جنگل پرجزئیات؛ در حالت روشن کمی روشن‌تر دیده می‌شود.
        Image(
            painter = painterResource(R.drawable.forest_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = if (dark) 1f else 0.82f,
        )
        // پوشش سبز تیره‌ی ملایم برای خوانایی متن روی تصویر
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Forest.deep.copy(alpha = if (dark) 0.38f else 0.10f),
                            Color.Transparent,
                            Forest.deep.copy(alpha = if (dark) 0.45f else 0.16f),
                        ),
                    ),
                ),
        )
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val rnd = Random(23)
            // گیاهان کف جنگل روی تصویر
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
