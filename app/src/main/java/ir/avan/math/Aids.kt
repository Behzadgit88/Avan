package ir.avan.math

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * محور اعداد برای جمع و تفریق: از عدد اول شروع می‌کنیم و به اندازه‌ی عدد دوم
 * به سمت راست (جمع) یا چپ (تفریق) می‌پریم تا به جواب برسیم.
 */
@Composable
fun NumberLineAid(question: Question, color: Color, ink: Color, modifier: Modifier = Modifier) {
    val lo = minOf(question.a, question.answer)
    val hi = maxOf(question.a, question.answer)
    val pad = if (hi - lo <= 5) 2 else 1
    val minV = (lo - pad).coerceAtLeast(0)
    val maxV = hi + pad
    val span = (maxV - minV).coerceAtLeast(1)
    val labelStep = when {
        span <= 12 -> 1
        span <= 24 -> 2
        span <= 50 -> 5
        else -> 10
    }
    val textMeasurer = rememberTextMeasurer()
    val tickStyle = TextStyle(color = ink, fontSize = 11.sp, fontFamily = VazirmatnFamily)
    val jumpStyle = TextStyle(color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = VazirmatnFamily)

    Canvas(modifier.fillMaxWidth().height(124.dp)) {
        val w = size.width
        val h = size.height
        val axisY = h * 0.74f
        val sidePad = 22.dp.toPx()
        val usable = (w - sidePad * 2).coerceAtLeast(1f)
        fun xOf(v: Int) = sidePad + usable * ((v - minV).toFloat() / span)

        val axisColor = Color(0xFF8A5A33)
        drawLine(
            axisColor,
            Offset(sidePad - 8.dp.toPx(), axisY),
            Offset(w - sidePad + 8.dp.toPx(), axisY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // درجه‌ها و عددها
        for (v in minV..maxV) {
            val x = xOf(v)
            val major = v % labelStep == 0
            val tick = if (major) 6.dp.toPx() else 3.dp.toPx()
            drawLine(axisColor, Offset(x, axisY - tick), Offset(x, axisY + tick), strokeWidth = 1.5.dp.toPx())
            if (major) {
                val layout = textMeasurer.measure(v.toString(), tickStyle)
                drawText(layout, topLeft = Offset(x - layout.size.width / 2f, axisY + 9.dp.toPx()))
            }
        }

        val x0 = xOf(question.a)
        val x1 = xOf(question.answer)
        val endY = axisY - 4.dp.toPx()

        if (x0 != x1) {
            val topY = h * 0.24f
            val midX = (x0 + x1) / 2f
            val path = Path().apply {
                moveTo(x0, endY)
                quadraticTo(midX, topY, x1, endY)
            }
            drawPath(path, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

            // نوک فلش در نقطه‌ی پایان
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

            // برچسب پرش: «+ 4» یا «− 3»
            val jumpLayout = textMeasurer.measure("${question.symbol} ${question.b}", jumpStyle)
            drawText(
                jumpLayout,
                topLeft = Offset(midX - jumpLayout.size.width / 2f, topY * 0.15f),
            )
        } else {
            // وقتی عدد دوم صفر است، پرشی نداریم؛ فقط یک حلقه‌ی کوچک دور نقطه می‌کشیم.
            drawCircle(color, radius = 11.dp.toPx(), center = Offset(x0, axisY), style = Stroke(2.5.dp.toPx()))
        }

        // مقصد درخشان طلایی + نقطه‌ی شروع و پایان
        drawCircle(
            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                listOf(Forest.gold.copy(alpha = 0.65f), Color.Transparent),
                center = Offset(x1, axisY),
                radius = 24.dp.toPx(),
            ),
            radius = 24.dp.toPx(),
            center = Offset(x1, axisY),
        )
        drawCircle(color, radius = 5.dp.toPx(), center = Offset(x0, axisY))
        drawCircle(Color.White, radius = 6.5.dp.toPx(), center = Offset(x1, axisY))
        drawCircle(color, radius = 6.5.dp.toPx(), center = Offset(x1, axisY), style = Stroke(2.5.dp.toPx()))
    }
}

/**
 * کمک‌تصویری ضرب: «a گروه b‌تایی». هر گروه یک ردیف رنگی است که داخلش b نقطه چیده شده.
 */
@Composable
fun MulGroupsAid(question: Question, color: Color, modifier: Modifier = Modifier) {
    val groups = question.a.coerceIn(1, 10)
    val perGroup = question.b.coerceIn(1, 10)
    val rowsHeight = if (groups <= 4) 128.dp else 156.dp

    Canvas(modifier.fillMaxWidth().height(rowsHeight)) {
        val gap = 5.dp.toPx()
        val rowH = ((size.height - gap * (groups - 1)) / groups).coerceAtLeast(4.dp.toPx())
        val maxCellW = 30.dp.toPx()
        val boxPad = 5.dp.toPx()
        val cellW = minOf(maxCellW, (size.width - boxPad * 2) / perGroup)
        val totalW = cellW * perGroup
        val startX = (size.width - totalW) / 2f
        val dotR = minOf(rowH, cellW) * 0.30f

        for (g in 0 until groups) {
            val top = g * (rowH + gap)
            drawRoundRect(
                color = Color(0xFF8A5A33).copy(alpha = 0.28f),
                topLeft = Offset(startX - boxPad, top),
                size = Size(totalW + boxPad * 2, rowH),
                cornerRadius = CornerRadius(8.dp.toPx()),
            )
            for (i in 0 until perGroup) {
                val cx = startX + (i + 0.5f) * cellW
                val cy = top + rowH / 2f
                drawCircle(color = color, radius = dotR, center = Offset(cx, cy))
            }
        }
    }
}

/** توضیح کوتاه کنار کمک‌تصویری. */
fun aidCaption(question: Question, topic: Topic): String = when (topic) {
    Topic.ADD -> "از ${question.a} شروع کن و ${question.b} تا برو جلو"
    Topic.SUB -> "از ${question.a} شروع کن و ${question.b} تا برو عقب"
    Topic.MUL -> "${question.a} گروه ${question.b}تایی؛ همه را با هم بشمار"
}

/** آیا برای این سؤال کمک‌تصویری (محور اعداد یا گروه‌های ضرب) قابل نمایش است؟ */
fun canShowAid(question: Question): Boolean = when {
    question.kind != QuestionKind.DIRECT -> false
    question.topic == Topic.MUL -> question.a <= 10 && question.b <= 10
    else -> question.a <= 100 && question.result <= 100
}

/** درصد پیشرفت ستاره‌ها برای صفحه‌ی گزارش. */
fun starPercent(totalStars: Int): Int =
    ((totalStars.coerceIn(0, ProgressRules.MAX_TOTAL_STARS) * 100f) / ProgressRules.MAX_TOTAL_STARS).toInt()
