package ir.avan.math

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot

/**
 * باغ ضرب: آرایه‌ای از سیب‌ها که ردیف‌به‌ردیف چیده می‌شوند؛
 * هر ردیف یک گروه [cols]‌تایی است و با [rowsShown] ردیف‌های ساخته‌شده نمایش داده می‌شود.
 */
@Composable
fun GardenArray(
    rows: Int,
    cols: Int,
    color: Color,
    modifier: Modifier = Modifier,
    rowsShown: Int = rows,
    ink: Color = Color(0xFF24324A),
) {
    val r = rows.coerceIn(1, 10)
    val c = cols.coerceIn(1, 10)
    val shown = rowsShown.coerceIn(0, r)
    val progress by animateFloatAsState(shown.toFloat(), tween(380), label = "gardenRows")
    val height = (r * 34 + 14).coerceAtLeast(56).dp

    Canvas(modifier.fillMaxWidth().height(height)) {
        val gap = 6.dp.toPx()
        val rowH = ((size.height - gap * (r - 1)) / r).coerceAtLeast(8.dp.toPx())
        val cellW = minOf(34.dp.toPx(), (size.width - 12.dp.toPx()) / c)
        val totalW = cellW * c
        val startX = (size.width - totalW) / 2f
        val fruitR = minOf(rowH, cellW) * 0.30f

        for (g in 0 until r) {
            val reveal = (progress - g).coerceIn(0f, 1f)
            if (reveal <= 0f) continue
            val top = g * (rowH + gap)
            // ردیف خاک باغ با لبه‌ی چوبی
            drawRoundRect(
                color = Color(0xFF8A5A33).copy(alpha = 0.30f * reveal),
                topLeft = Offset(startX - 6.dp.toPx(), top),
                size = Size(totalW + 12.dp.toPx(), rowH),
                cornerRadius = CornerRadius(10.dp.toPx()),
            )
            for (i in 0 until c) {
                val appear = (reveal * c - i).coerceIn(0f, 1f)
                if (appear <= 0f) continue
                val cx = startX + (i + 0.5f) * cellW
                val cy = top + rowH * 0.54f
                drawApple(Offset(cx, cy), fruitR * (0.6f + 0.4f * appear), color.copy(alpha = appear))
            }
        }
    }
}

/** یک سیب کارتونی کوچک: بدنه‌ی گرد، برگ سبز و برق کوچک. */
fun DrawScope.drawApple(center: Offset, radius: Float, color: Color) {
    drawCircle(color, radius = radius, center = center)
    drawCircle(Color.White.copy(alpha = 0.35f), radius = radius * 0.28f, center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f))
    val stemTop = Offset(center.x, center.y - radius * 1.12f)
    drawLine(Color(0xFF7A5230), Offset(center.x, center.y - radius * 0.85f), stemTop, strokeWidth = radius * 0.16f, cap = StrokeCap.Round)
    val leaf = Path().apply {
        moveTo(stemTop.x, stemTop.y)
        quadraticTo(stemTop.x + radius * 0.85f, stemTop.y - radius * 0.55f, stemTop.x + radius * 0.95f, stemTop.y + radius * 0.12f)
        quadraticTo(stemTop.x + radius * 0.4f, stemTop.y + radius * 0.2f, stemTop.x, stemTop.y)
        close()
    }
    drawPath(leaf, Color(0xFF3FA65B))
}

/**
 * محور اعداد متحرک: بچه با دکمه‌ها نشانگر را قدم‌به‌قدم (به اندازه‌ی عدد دوم)
 * روی محور جلو یا عقب می‌برد و پرش را با چشم می‌بیند. وقتی به جواب رسید، پیام تشویق نشان داده می‌شود.
 */
@Composable
fun NumberLinePlay(
    question: Question,
    color: Color,
    ink: Color,
    position: Int,
    onPositionChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isAdd = question.topic == Topic.ADD
    val start = question.a
    val target = question.result
    val lo = minOf(start, target, position)
    val hi = maxOf(start, target, position)
    val pad = if (hi - lo <= 6) 2 else 1
    val minV = (lo - pad).coerceAtLeast(0)
    val maxV = hi + pad
    val span = (maxV - minV).coerceAtLeast(1)
    val labelStep = when {
        span <= 14 -> 1
        span <= 28 -> 2
        span <= 60 -> 5
        else -> 10
    }
    val textMeasurer = rememberTextMeasurer()
    val tickStyle = TextStyle(color = ink, fontSize = 11.sp, fontFamily = VazirmatnFamily)
    val markerStyle = TextStyle(color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = VazirmatnFamily)
    val animatedPos by animateFloatAsState(position.toFloat(), tween(260), label = "markerPos")

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().height(112.dp)) {
            val w = size.width
            val h = size.height
            val axisY = h * 0.72f
            val sidePad = 20.dp.toPx()
            val usable = (w - sidePad * 2).coerceAtLeast(1f)
            fun xOf(v: Float) = sidePad + usable * ((v - minV) / span)

            val axisColor = Color(0xFF8A5A33)
            drawLine(
                axisColor, Offset(sidePad - 6.dp.toPx(), axisY), Offset(w - sidePad + 6.dp.toPx(), axisY),
                strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round,
            )
            for (v in minV..maxV) {
                val x = xOf(v.toFloat())
                val major = v % labelStep == 0
                val tick = if (major) 6.dp.toPx() else 3.dp.toPx()
                drawLine(axisColor, Offset(x, axisY - tick), Offset(x, axisY + tick), strokeWidth = 1.5.dp.toPx())
                if (major) {
                    val layout = textMeasurer.measure(v.toString(), tickStyle)
                    drawText(layout, topLeft = Offset(x - layout.size.width / 2f, axisY + 8.dp.toPx()))
                }
            }

            // کمان‌های پرش انجام‌شده از عدد اول تا جای فعلی نشانگر
            if (position != start) {
                val x0 = xOf(start.toFloat())
                val x1 = xOf(animatedPos)
                val topY = h * 0.22f
                val midX = (x0 + x1) / 2f
                val arc = Path().apply {
                    moveTo(x0, axisY - 4.dp.toPx())
                    quadraticTo(midX, topY, x1, axisY - 4.dp.toPx())
                }
                drawPath(arc, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                arrowHead(color, x0, x1, topY, axisY - 4.dp.toPx())
            }

            // مقصد با هاله‌ی طلایی درخشان مشخص است
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    listOf(Forest.gold.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(xOf(target.toFloat()), axisY),
                    radius = 22.dp.toPx(),
                ),
                radius = 22.dp.toPx(),
                center = Offset(xOf(target.toFloat()), axisY),
            )
            drawCircle(Forest.goldDeep, radius = 5.dp.toPx(), center = Offset(xOf(target.toFloat()), axisY))
            // جای شروع و جای نشانگر
            drawCircle(color, radius = 4.dp.toPx(), center = Offset(xOf(start.toFloat()), axisY))
            val mx = xOf(animatedPos)
            val my = axisY
            drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset(mx, my))
            drawCircle(color, radius = 9.dp.toPx(), center = Offset(mx, my), style = Stroke(3.dp.toPx()))
            drawCircle(color, radius = 4.5.dp.toPx(), center = Offset(mx, my))
            val label = textMeasurer.measure(animatedPos.toInt().toString(), markerStyle)
            drawText(label, topLeft = Offset(mx - label.size.width / 2f, my - 30.dp.toPx()))
        }

        val arrived = position == target
        val step = if (isAdd) 1 else -1
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!arrived) {
                val stepText = if (isAdd) "یک قدم جلو (${question.a + 0} → ${question.a + 1})" else "یک قدم عقب"
                Button(
                    onClick = { onPositionChange((position + step).coerceIn(minOf(start, target), maxOf(start, target))) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
                ) {
                    Text(if (isAdd) "＋ یک قدم جلو" else "− یک قدم عقب", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                val canJump = position == start
                if (canJump) {
                    Button(
                        onClick = { onPositionChange(target) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.15f), contentColor = color),
                    ) {
                        Text(if (isAdd) "پرش کامل ${question.b} تایی" else "پرش کامل ${question.b} تایی", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
        Text(
            when {
                arrived && position == start -> "نشانگر روی ${question.a} است. عدد ${question.b} را ${if (isAdd) "اضافه" else "کم"} کن."
                arrived -> "🎯 نشانگر روی جواب ${target} ایستاد! حالا همان را به‌عنوان جواب انتخاب کن."
                isAdd -> "الان روی ${position} هستی. تا ${target} چند قدم جلو مانده؟"
                else -> "الان روی ${position} هستی. تا ${target} چند قدم عقب مانده؟"
            },
            color = if (arrived) color else ink,
            fontSize = 13.sp,
            fontWeight = if (arrived) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/** نوک فلش کمان پرش (از x0 به سمت x1). */
private fun DrawScope.arrowHead(color: Color, x0: Float, x1: Float, topY: Float, endY: Float) {
    val midX = (x0 + x1) / 2f
    val vx = x1 - midX
    val vy = endY - topY
    val len = hypot(vx.toDouble(), vy.toDouble()).toFloat().coerceAtLeast(0.001f)
    val ux = vx / len
    val uy = vy / len
    val headLen = 10.dp.toPx()
    val headWide = 5.dp.toPx()
    val bx = x1 - ux * headLen
    val by = endY - uy * headLen
    val px = -uy
    val py = ux
    val head = Path().apply {
        moveTo(x1, endY)
        lineTo(bx + px * headWide, by + py * headWide)
        lineTo(bx - px * headWide, by - py * headWide)
        close()
    }
    drawPath(head, color)
}

/**
 * برنامه‌ی تصویر سؤال کلامی: هر گروه چند آیتم دارد و چندتای آخرش «کم‌شده» است.
 * جمع: دو گروه [a, b]؛ تفریق: یک گروه [a] که b تای آخرش خط خورده؛ ضرب: a گروه bتایی.
 */
data class WordPicturePlan(val groups: List<Int>, val crossedOut: Int, val total: Int)

fun wordPicturePlan(q: Question): WordPicturePlan = when (q.topic) {
    Topic.ADD -> WordPicturePlan(listOf(q.a, q.b), 0, q.a + q.b)
    Topic.SUB -> WordPicturePlan(listOf(q.a), q.b, q.a)
    Topic.MUL -> {
        val groups = List(q.a.coerceAtMost(10)) { q.b }
        WordPicturePlan(groups, 0, groups.sum())
    }
}

/**
 * تصویر برداری سؤال کلامی: برای جمع دو دسته‌ی سیب/گل (دسته‌ی دوم با رنگ دیگر)،
 * برای تفریق یک دسته که چندتای آخرش کم‌رنگ و خط‌خورده است، و برای ضرب ردیف‌های مساوی.
 */
@Composable
fun WordPicture(
    question: Question,
    color: Color,
    ink: Color,
    modifier: Modifier = Modifier,
    maxRowsDrawn: Int = 6,
) {
    val plan = wordPicturePlan(question)
    val maxPerRow = 12
    val rows = plan.groups.chunked(maxRowsDrawn).flatMap { chunk ->
        // هر گروه بلند به چند ردیف شکسته می‌شود تا در عرض صفحه جا شود
        chunk.flatMap { size -> List((size + maxPerRow - 1) / maxPerRow) { i -> minOf(maxPerRow, size - i * maxPerRow) } }
    }
    val rowCount = rows.size.coerceAtLeast(1)
    val height = (rowCount * 30 + 16).dp
    val crossed = plan.crossedOut
    val total = plan.total
    val fruitColor = color
    val secondColor = Color(0xFFF2994A)

    Canvas(modifier.fillMaxWidth().height(height)) {
        val gap = 5.dp.toPx()
        val rowH = ((size.height - 10.dp.toPx() - gap * (rowCount - 1)) / rowCount).coerceAtLeast(10.dp.toPx())
        // جای هر آیتم بر اساس ردیف‌های شکسته‌شده
        var globalIndex = 0
        val nothing = 0
        var rowIdx = 0
        val flat = ArrayList<Pair<Int, Int>>() // (row, indexInRow) با طول ردیف
        val rowSizes = ArrayList<Int>()
        for (r in rows) {
            rowSizes.add(r)
        }
        for (g in plan.groups) {
            var left = g
            while (left > 0) {
                val take = minOf(maxPerRow, left)
                flat.add(rowIdx to take)
                rowIdx++
                left -= take
            }
        }
        // رندر ردیف‌به‌ردیف: شماره‌ی کل آیتم‌ها برای تشخیص خط‌خورده‌ها
        rowIdx = 0
        for ((row, count) in flat) {
            val cellW = minOf(26.dp.toPx(), (size.width - 16.dp.toPx()) / count)
            val totalW = cellW * count
            val startX = (size.width - totalW) / 2f
            val cy = 5.dp.toPx() + row * (rowH + gap) + rowH / 2f
            val radius = minOf(rowH, cellW) * 0.32f
            for (i in 0 until count) {
                val idx = globalIndex + i
                val isCrossed = idx >= total - crossed
                val cx = startX + (i + 0.5f) * cellW
                val c = if (plan.groups.size == 2 && idx >= plan.groups[0]) secondColor else fruitColor
                val alpha = if (isCrossed) 0.25f else 1f
                drawApple(Offset(cx, cy), radius, c.copy(alpha = alpha))
                if (isCrossed) {
                    val k = radius * 0.8f
                    drawLine(
                        Color(0xFFD9534F).copy(alpha = 0.8f), Offset(cx - k, cy - k), Offset(cx + k, cy + k),
                        strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round,
                    )
                    drawLine(
                        Color(0xFFD9534F).copy(alpha = 0.8f), Offset(cx - k, cy + k), Offset(cx + k, cy - k),
                        strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round,
                    )
                }
            }
            globalIndex += count
        }
    }
}
