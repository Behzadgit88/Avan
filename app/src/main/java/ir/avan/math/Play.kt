package ir.avan.math

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.random.Random

// ---------------------------------------------------------------- راه جنگلی: انتخاب مرحله

private val TRAIL_OFFSETS = listOf(0, 42, 84, 62, 24, 6)

@Composable
fun LevelsScreen(
    topic: Topic,
    unlocked: Int,
    starsOf: (Int) -> Int,
    passedCount: Int,
    onBack: () -> Unit,
    onStart: (Int) -> Unit,
) {
    val c = LocalAvanColors.current
    val tc = c.topicColorOf(topic)
    var lockedHint by remember { mutableStateOf<Int?>(null) }

    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column {
                BackHeader("${topic.emoji} ${topic.trail}", onBack)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvanMascot(MascotMood.HAPPY, size = 72.dp)
                    Text(
                        "جوجه‌ی همراهت کنارت است؛ راه جنگلی را مرحله‌به‌مرحله جلو برو!",
                        color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
                Text(
                    "مرحله‌ی $unlocked از ${MathEngine.LEVELS_PER_TOPIC} باز است • $passedCount مرحله گذرانده‌شده",
                    color = c.muted, fontSize = 14.sp,
                )
                Spacer(Modifier.height(8.dp))
                SimpleProgress(passedCount / MathEngine.LEVELS_PER_TOPIC.toFloat(), tc)
                Spacer(Modifier.height(6.dp))
                Text(
                    "با گذراندن هر مرحله (دست‌کم یک ستاره)، مرحله‌ی بعدی روی راه جنگلی باز می‌شود.",
                    color = c.muted, fontSize = 13.sp,
                )
            }
        }
        items(MathEngine.LEVELS_PER_TOPIC) { idx ->
            val n = idx + 1
            val isUnlocked = n <= unlocked
            val stars = starsOf(n)
            val offset = TRAIL_OFFSETS[idx % TRAIL_OFFSETS.size]
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(start = offset.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(68.dp)
                            .depthLayer(if (isUnlocked) 8.dp else 3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                if (isUnlocked) Brush.radialGradient(
                                    listOf(Color.White.copy(alpha = 0.75f), tc.lighten(0.22f), tc, tc.darken(0.12f)),
                                    center = Offset(68f * 0.34f, 68f * 0.28f),
                                    radius = 120f,
                                ) else Brush.linearGradient(listOf(c.surfaceAlt, c.surfaceAlt.darken(0.08f))),
                            )
                            .glassWash(CircleShape, rememberSheenPhase())
                            .border(3.dp, if (isUnlocked) Forest.gold else c.fadedStar, CircleShape)
                            .semantics {
                                contentDescription = when {
                                    !isUnlocked -> "مرحله $n قفل است. اول مرحله‌ی ${n - 1} را تمام کن"
                                    stars > 0 -> "مرحله $n، $stars ستاره گرفته‌ای"
                                    else -> "مرحله $n، آماده‌ی بازی"
                                }
                                role = Role.Button
                            }
                            .clickable {
                                if (isUnlocked) onStart(n) else lockedHint = n
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (isUnlocked) "$n" else "🔒",
                            color = if (isUnlocked) Color.White else c.muted,
                            fontSize = if (isUnlocked) 26.sp else 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            when {
                                !isUnlocked -> "مرحله $n"
                                stars == 3 -> "مرحله $n • فوق‌العاده!"
                                stars > 0 -> "مرحله $n"
                                else -> "مرحله $n • آماده‌ی بازی"
                            },
                            color = if (isUnlocked) c.ink else c.muted,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        )
                        if (isUnlocked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StarsRow(stars, size = 18.dp)
                                if (stars > 0) Text(" 🌸", fontSize = 15.sp)
                                if (n == unlocked && stars == 0) {
                                    AvanMascot(MascotMood.HAPPY, size = 40.dp)
                                }
                            }
                        } else {
                            Text(
                                "اول مرحله‌ی ${n - 1} را تمام کن",
                                color = c.muted, fontSize = 12.sp,
                            )
                        }
                    }
                }
                if (idx < MathEngine.LEVELS_PER_TOPIC - 1) {
                    Text(
                        "•  •  •",
                        Modifier.fillMaxWidth().padding(start = (offset + 28).dp),
                        color = c.fadedStar, fontSize = 14.sp,
                    )
                }
            }
        }
    }

    } // end Box
    lockedHint?.let { n ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { lockedHint = null },
            containerColor = c.surface,
            title = { Text("این مرحله هنوز بسته است 🔒", color = c.ink, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "برای باز شدن مرحله $n باید اول مرحله ${n - 1} را با دست‌کم یک ستاره تمام کنی. نگران نباش، دوباره امتحان کردن همیشه آزاد است!",
                    color = c.muted,
                )
            },
            confirmButton = {
                TextButton(onClick = { lockedHint = null }) { Text("باشه", color = c.primary, fontWeight = FontWeight.Bold) }
            },
        )
    }
}

// ---------------------------------------------------------------- آموزش کوتاه ابتدای مرحله

@Composable
fun LessonScreen(
    topic: Topic,
    level: Int,
    onBack: () -> Unit,
    onStart: () -> Unit,
) {
    val c = LocalAvanColors.current
    val tc = c.topicColorOf(topic)
    val lesson = remember(topic, level) { Lessons.forLevel(topic, level) }
    val example = remember(topic, level) { Lessons.example(topic, level) }
    var showArray by remember(topic, level) { mutableIntStateOf(0) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BackHeader("مرحله $level • ${topic.title}", onBack)
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvanMascot(MascotMood.THINKING, size = 76.dp)
            Text(
                "اول راه را نشانت می‌دهم، بعد با هم تمرین می‌کنیم.",
                color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
        ParchmentCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("آموزش کوتاه", color = tc, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(lesson.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
                Text(lesson.body, fontSize = 16.sp, lineHeight = 28.sp, color = c.ink)
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.cream).padding(12.dp)) {
                    Text("💡 ${lesson.tip}", fontSize = 14.sp, color = c.ink, lineHeight = 24.sp)
                }
            }
        }
        AvanCard(Modifier.fillMaxWidth(), color = c.soft) {
            Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("مثال تصویری", color = tc, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Text(example.prompt, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = c.ink)
                Spacer(Modifier.height(6.dp))
                when (topic) {
                    Topic.MUL -> {
                        Text("${example.a} دسته‌ی ${example.b}تایی", color = c.muted, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        GardenArray(rows = example.a, cols = example.b, color = tc, rowsShown = showArray, ink = c.ink)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { if (showArray < example.a) showArray++ }) {
                                Text("+ یک دسته اضافه کن", color = tc, fontWeight = FontWeight.Bold)
                            }
                            if (showArray > 0) TextButton(onClick = { showArray = example.a }) {
                                Text("نمایش همه", color = c.muted)
                            }
                        }
                        if (showArray > 0) {
                            Text(
                                "الان $showArray دسته داریم: $showArray × ${example.b} = ${showArray * example.b}",
                                color = c.ink, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Topic.ADD, Topic.SUB -> {
                        val lo = minOf(example.a, example.result)
                        val hi = maxOf(example.a, example.result)
                        if (hi - lo <= 40) {
                            NumberLineAid(example, tc, c.ink)
                        } else {
                            Text(
                                "از ${example.a} شروع کن و ${example.b} تا ${if (topic == Topic.ADD) "جلو" else "عقب"} برو.",
                                color = c.ink, fontSize = 16.sp, textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("جواب: ${example.equation}", color = c.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
        PrimaryButton("شروع تمرین مرحله $level 🚀", Modifier.fillMaxWidth(), color = tc) { onStart() }
    }
}

// ---------------------------------------------------------------- تمرین (مرحله، تمرین تصادفی، آزمون، تمرین دوباره)

enum class QuizMode(val title: String) {
    LEVEL("مرحله"),
    RANDOM("تمرین تصادفی"),
    EXAM("آزمون قهرمانی"),
    WRONG("تمرین دوباره"),
}

@Composable
fun QuizScreen(
    mode: QuizMode,
    topic: Topic,
    level: Int,
    questions: List<Question>,
    index: Int,
    selected: Int?,
    correctSoFar: Int,
    childName: String,
    feedback: AnswerFeedback,
    timed: Boolean,
    elapsedSec: Int,
    onChoose: (Int) -> Unit,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    voiceOn: Boolean = false,
    voice: VoiceSpeaker? = null,
) {
    val c = LocalAvanColors.current
    val tc = if (mode == QuizMode.LEVEL) c.topicColorOf(topic) else c.primary
    val q = questions[index]
    val spokenQuestion = remember(q) { VoiceText.speakableQuestion(q) }
    // ترتیب گزینه‌ها در هر دور تازه به‌هم می‌ریزد تا جای جواب از روی سؤال قابل حدس نباشد.
    val optionsNonce = remember(questions) { System.nanoTime() }
    val options = remember(q, optionsNonce) {
        MathEngine.makeOptions(q, kotlin.random.Random(q.id.hashCode().toLong() xor optionsNonce))
    }
    val answered = selected != null
    val wasCorrect = selected == q.answer
    // وقتی جواب اول اشتباه بوده و بچه «دوباره امتحان کن» را زده
    val retrying = answered && !wasCorrect
    val wrongFirst = remember(index, questions) { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val bounce = remember { Animatable(1f) }

    // صدای دستیار: خواندن خودکار هر سؤال با صدای دخترانه (اگر در تنظیمات روشن باشد)
    LaunchedEffect(q, voiceOn) {
        if (voiceOn && voice != null) voice.speak(spokenQuestion) else voice?.stop()
    }
    // بازخورد صوتی بعد از انتخاب جواب
    LaunchedEffect(selected, q) {
        if (selected != null && voiceOn && voice != null) {
            voice.speak(VoiceText.speakableFeedback(selected == q.answer, q.answer, childName))
        }
    }

    // انیمیشن‌های واکنش: لرزش ملایم برای غلط، جهش کوچک برای درست
    val reduceMotion = LocalReduceMotion.current
    LaunchedEffect(selected) {
        if (selected == null) return@LaunchedEffect
        if (reduceMotion) {
            if (selected != q.answer) wrongFirst.value = true
            return@LaunchedEffect
        }
        if (selected == q.answer) {
            if (!wrongFirst.value) {
                bounce.snapTo(0.86f)
                bounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium))
            }
        } else {
            wrongFirst.value = true
            shake.snapTo(0f)
            launch {
                val seq = listOf(-10f, 10f, -7f, 7f, -3f, 3f, 0f)
                for (v in seq) {
                    shake.animateTo(v, tween(48))
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BackHeader(
            when (mode) {
                QuizMode.LEVEL -> "مرحله $level • ${topic.title}"
                QuizMode.EXAM -> "آزمون قهرمانی"
                QuizMode.RANDOM -> "تمرین تصادفی"
                QuizMode.WRONG -> "تمرین دوباره"
            },
            onBack,
            trailing = {
                TextButton(
                    onClick = { voice?.speak(spokenQuestion, interrupt = true) },
                    modifier = Modifier.semantics { contentDescription = "خواندن سؤال با صدا" },
                ) {
                    Text("🔊", fontSize = 24.sp)
                }
            },
        )
        ForestProgress(
            progress = (index + 1) / questions.size.toFloat(),
            color = Forest.leaf,
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("سؤال ${index + 1} از ${questions.size}", color = c.muted, fontSize = 14.sp, modifier = Modifier.weight(1f))
            if (timed) {
                val avg = if (index >= 0) elapsedSec else 0
                SmallChip("⏱ $avg ثانیه", c.primary)
            }
        }

        ParchmentCard(Modifier.fillMaxWidth().weight(1f)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                when (q.kind) {
                    QuestionKind.DIRECT, QuestionKind.MISSING -> {
                        Text(
                            if (q.kind == QuestionKind.MISSING) "عدد جای علامت سؤال را پیدا کن"
                            else "جواب درست را انتخاب کن",
                            color = c.muted, fontSize = 15.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (q.kind == QuestionKind.MISSING) Bidi.missing(q.a.toString(), q.symbol, q.result.toString())
                            else Bidi.equation(q.a.toString(), q.symbol, q.b.toString(), "؟"),
                            fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = c.ink,
                        )
                        Spacer(Modifier.height(10.dp))
                        VisualAid(q, tc, c.ink)
                    }
                    QuestionKind.WORD -> {
                        Text("مسئله‌ی داستانی", color = tc, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        WordPicture(q, tc, c.ink)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            Bidi.fixMath(q.prompt),
                            fontSize = 19.sp, lineHeight = 32.sp, color = c.ink, textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }

                Spacer(Modifier.height(10.dp))

                options.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { value ->
                            val isThis = value == selected
                            // جواب درست فقط وقتی نشان داده می‌شود که کودک خودش آن را انتخاب کرده باشد؛
                            // پیش از «دوباره امتحان کن» و در آزمون، جواب لو نمی‌رود.
                            val showCorrect = answered && wasCorrect && value == q.answer
                            val showWrongPick = isThis && value != q.answer
                            OptionButton(
                                value = value,
                                answered = answered,
                                isCorrectShown = showCorrect,
                                isWrongPick = showWrongPick,
                                topicColor = tc,
                                onClick = { if (!answered) onChoose(value) },
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (showWrongPick) Modifier.layout { measurable, constraints ->
                                            val placeable = measurable.measure(constraints)
                                            layout(placeable.width + 20, placeable.height) {
                                                placeable.placeRelative(shake.value.dp.roundToPx(), 0)
                                            }
                                        } else Modifier,
                                    )
                                    .then(
                                        if (showCorrect && answered) Modifier.scale(
                                            animateFloatAsState(if (wasCorrect) 1f else 1.06f, tween(220)).value,
                                        ) else Modifier,
                                    ),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // پیام بازخورد: تشویق برای درست، دلداری + راهنما برای غلط
                AnimatedVisibility(visible = answered, enter = fadeIn() + scaleIn(initialScale = 0.88f)) {
                    val bg = if (wasCorrect) c.correctBg else c.wrongBg
                    val fg = if (wasCorrect) c.correct else c.ink
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(bg)
                            .border(2.dp, if (wasCorrect) Forest.gold else Forest.wood.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AvanMascot(
                            mood = if (wasCorrect) MascotMood.CELEBRATE else MascotMood.ENCOURAGE,
                            size = 84.dp,
                        )
                        if (wasCorrect) {
                            Text(
                                "🎉 ${ProgressRules.praise(childName)} +${ProgressRules.COINS_PER_CORRECT} سکه",
                                color = fg, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center,
                            )
                        } else if (mode == QuizMode.EXAM) {
                            // در آزمون بازخورد تا پایان عقب می‌افتد تا سنجش واقعی باشد.
                            Text(
                                "جوابت ثبت شد ${ProgressRules.encouragementName(childName)}! ادامه بده 💪",
                                color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(6.dp))
                            PrimaryButton(
                                if (index == questions.lastIndex) "پایان آزمون" else "برو سؤال بعد",
                                Modifier.fillMaxWidth(), color = tc,
                            ) { onNext() }
                        } else {
                            Text(
                                "اشکالی نداره ${ProgressRules.encouragementName(childName)}! با راهنما دوباره امتحان کن.",
                                color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "💡 ${Bidi.fixMath(Hints.detailed(q))}",
                                color = c.ink, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 22.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SecondaryButton("دوباره امتحان کن", Modifier.weight(1f)) { onRetry() }
                                PrimaryButton("برو سؤال بعد", Modifier.weight(1f), color = tc) { onNext() }
                            }
                        }
                    }
                }
            }
        }

        // ذرات جشن روی گزینه‌ی درست
        if (answered && wasCorrect) SparkleOverlay(stars = 8 + ((index * 3) % 5), color = tc)

        if (answered && wasCorrect) {
            PrimaryButton(
                if (index == questions.lastIndex) "پایان تمرین" else "سؤال بعدی",
                Modifier.fillMaxWidth(), color = tc,
            ) { onNext() }
            Text("پاسخ‌های درست تا اینجا: $correctSoFar", color = c.muted, fontSize = 13.sp)
        } else if (!answered) {
            Box(Modifier.fillMaxWidth().height(54.dp))
        }
        if (answered && !wasCorrect && retrying) {
            Text("جوابت را دوباره انتخاب کن؛ این بار با راهنما 💪", color = c.muted, fontSize = 13.sp)
        }
    }
}

/** گزینه‌ی پاسخ: بعد از جواب درست سبز می‌شود، گزینه‌ی غلط کم‌رنگ و خط‌خورده، و جواب درست بعد از اشتباه سبز نشان داده می‌شود. */
@Composable
private fun OptionButton(
    value: Int,
    answered: Boolean,
    isCorrectShown: Boolean,
    isWrongPick: Boolean,
    topicColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAvanColors.current
    val face = when {
        isCorrectShown -> Color(0xFF1DB954)
        isWrongPick -> Color(0xFFE8833A)
        else -> Forest.leaf
    }
    val content = Color.White
    val phase = rememberSheenPhase()
    val mark = when {
        isCorrectShown -> "✓ "
        isWrongPick -> "✗ "
        else -> ""
    }
    // عمق گزینه‌ها: گزینه‌ی درستِ نشان‌داده‌شده کمی برجسته‌تر (سایه‌ی بیشتر) و بقیه کم‌عمق‌تر؛ هنگام فشردن هم کمی فرو می‌روند.
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)
    val depth = when {
        isCorrectShown -> 10.dp
        isWrongPick -> 1.dp
        else -> 5.dp
    }
    Button(
        onClick = onClick,
        enabled = !answered,
        interactionSource = interaction,
        modifier = modifier
            .height(68.dp)
            .semantics {
                contentDescription = when {
                    isCorrectShown -> "گزینه‌ی $value، درست"
                    isWrongPick -> "گزینه‌ی $value، انتخاب تو درست نبود"
                    else -> "گزینه‌ی $value"
                }
                role = Role.Button
            }
            .press3D(interaction, elevation = depth + 2.dp, pressedElevation = 1.dp, shape = shape)
            .background(Brush.verticalGradient(listOf(face.lighten(0.34f), face.lighten(0.08f), face.darken(0.12f))), shape)
            .glassWash(shape, phase)
            .border(
                if (isCorrectShown) 3.5.dp else 2.5.dp,
                Brush.verticalGradient(listOf(Forest.gold, Forest.woodDark)),
                shape,
            ),
        shape = shape,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp, disabledElevation = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = content,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = content,
        ),
        contentPadding = PaddingValues(4.dp),
    ) {
        Text(mark + value.toString(), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** کمک‌تصویری مناسب هر سؤال: باغ ضرب برای ضرب، محور اعداد متحرک برای جمع و تفریق‌های کوچک. */
@Composable
private fun VisualAid(q: Question, color: Color, ink: Color) {
    // رنگ فلش‌ها ثابت و آموزشی است: جمع سبز (جلو)، تفریق بنفش (عقب)، ضرب نارنجی طلایی.
    val aidColor = when (q.topic) {
        Topic.ADD -> Color(0xFF1E9E57)
        Topic.SUB -> Color(0xFF6D5BD0)
        Topic.MUL -> Color(0xFFF08A1C)
    }
    when {
        q.topic == Topic.MUL && q.a <= 10 && q.b <= 10 -> GardenPlay(q, aidColor, ink)
        q.topic == Topic.ADD || q.topic == Topic.SUB -> {
            val span = maxOf(q.a, q.result) - minOf(q.a, q.result)
            if (q.kind == QuestionKind.DIRECT && q.a <= 100 && span <= 20) NumberLinePlayHolder(q, aidColor, ink)
        }
    }
}

/** محور اعداد متحرک داخل تمرین: نشانگر جداگانه برای هر سؤال نگه داشته می‌شود. */
@Composable
private fun NumberLinePlayHolder(q: Question, color: Color, ink: Color) {
    var pos by remember(q.id) { mutableIntStateOf(q.a) }
    NumberLinePlay(
        question = q,
        color = color,
        ink = ink,
        position = pos,
        onPositionChange = { pos = it },
        modifier = Modifier,
    )
}

/**
 * باغ ضرب تعاملی داخل تمرین: بچه با دکمه‌ی «یک دسته اضافه کن» ردیف‌های سیب را می‌چیند
 * و هم‌زمان ضرب را به‌صورت آرایه‌ای می‌بیند.
 */
@Composable
private fun GardenPlay(q: Question, color: Color, ink: Color) {
    val c = LocalAvanColors.current
    var shown by remember(q.id) { mutableIntStateOf(0) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${q.a} دسته‌ی ${q.b}تایی", color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        GardenArray(rows = q.a, cols = q.b, color = color, rowsShown = shown, ink = ink)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { if (shown < q.a) shown++ }) {
                Text("+ یک دسته", color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            TextButton(onClick = { shown = q.a }) {
                Text("شمارش همه", color = c.muted, fontSize = 14.sp)
            }
        }
        Text(
            when {
                shown == 0 -> "با دکمه، دسته‌ها را یکی‌یکی اضافه کن"
                else -> "$shown دسته × ${q.b} = ${shown * q.b}" +
                    if (shown > 1) "  یعنی  " + List(shown) { q.b.toString() }.joinToString(" + ") else ""
            },
            color = c.muted, fontSize = 13.sp,
        )
    }
}

/** ذرات جشن: چند ستاره/دایره‌ی رنگی که با انیمیشن از مرکز به بیرون می‌پاشند. */
@Composable
fun SparkleOverlay(stars: Int, color: Color, modifier: Modifier = Modifier) {
    if (LocalReduceMotion.current) return
    val t = remember { Animatable(0f) }
    LaunchedEffect(stars) {
        t.snapTo(0f)
        t.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    val gold = Color(0xFFFFC93C)
    val accent = Color(0xFFFF7BA8)
    Canvas(modifier.fillMaxWidth().height(26.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val p = t.value
        if (p <= 0f || p >= 1f) return@Canvas
        val maxR = size.width * 0.42f
        for (i in 0 until stars) {
            val angle = (-90f + (i - (stars - 1) / 2f) * (120f / stars)) * (Math.PI / 180f)
            val r = maxR * (0.35f + 0.65f * p)
            val x = cx + (kotlin.math.cos(angle) * r).toFloat()
            val y = cy + (kotlin.math.sin(angle) * r * 0.55f).toFloat() + 10.dp.toPx()
            val radius = (6.dp.toPx() * (1f - p * 0.6f))
            val col = when (i % 3) { 0 -> gold; 1 -> accent; else -> color }
            drawCircle(col.copy(alpha = 1f - p * 0.7f), radius = radius, center = Offset(x, y))
        }
    }
}

// ---------------------------------------------------------------- نتیجه‌ی تمرین

@Composable
fun ResultScreen(
    correct: Int,
    total: Int,
    stars: Int,
    coins: Int,
    coinsEarned: Int,
    childName: String,
    mode: QuizMode,
    bonusCoins: Int,
    bonusLabel: String,
    newBest: Boolean,
    onAgain: () -> Unit,
    onHome: () -> Unit,
) {
    val c = LocalAvanColors.current
    val reduceMotion = LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "trophy")
    val animatedTrophyScale by infinite.animateFloat(
        initialValue = 1f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "trophyScale",
    )
    val trophyScale = if (reduceMotion) 1f else animatedTrophyScale
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val starScale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.2f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "starPop",
    )
    val passed = ProgressRules.isPassed(stars)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            AvanMascot(
                mood = if (passed || mode == QuizMode.EXAM && ProgressRules.examPassed(ProgressRules.percentOf(correct, total))) {
                    MascotMood.CELEBRATE
                } else {
                    MascotMood.ENCOURAGE
                },
                size = 150.dp,
                modifier = Modifier.scale(trophyScale),
            )
            Text(if (passed) "🏆" else "💪", fontSize = 34.sp, modifier = Modifier.align(Alignment.BottomEnd))
        }
        if (passed) SparkleOverlay(stars = 12, color = Forest.gold)
        Text(
            if (mode == QuizMode.EXAM) {
                if (ProgressRules.examPassed(ProgressRules.percentOf(correct, total))) "آفرین ${ProgressRules.encouragementName(childName)}! در آزمون قبول شدی 🎉"
                else "خوب بود ${ProgressRules.encouragementName(childName)}! یک بار دیگر امتحان کن 💪"
            } else ProgressRules.resultMessage(childName, correct, total),
            fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = c.ink, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        if (mode != QuizMode.EXAM) {
            Row(Modifier.scale(starScale)) { StarsRow(stars, size = 46.dp) }
            Text(
                when {
                    stars == 3 -> "عالی! سه ستاره گرفتی 🎉"
                    stars > 0 -> "$stars ستاره گرفتی؛ برای سه ستاره باید تقریباً همه‌ی جواب‌ها درست باشد!"
                    else -> "برای گرفتن ستاره باید دست‌کم نیمی از جواب‌ها درست باشد. دوباره تلاش کن!"
                },
                color = c.muted, fontSize = 14.sp, textAlign = TextAlign.Center,
            )
        } else {
            Text("${ProgressRules.percentOf(correct, total)}٪", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = c.primary)
            if (newBest) SmallChip("رکورد جدید! 🎉", c.correct)
        }
        Spacer(Modifier.height(10.dp))
        Text("از $total سؤال، $correct پاسخ درست", fontSize = 18.sp, color = c.ink)
        Text(
            "🪙 $coinsEarned سکه گرفتی" + (if (bonusCoins > 0) " + $bonusCoins جایزه‌ی سرعت ($bonusLabel)" else ""),
            fontSize = 17.sp, color = c.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
        )
        Text("سکه‌های تو: $coins", fontSize = 16.sp, color = c.muted)
        Spacer(Modifier.height(20.dp))
        PrimaryButton("دوباره تمرین کن", Modifier.fillMaxWidth()) { onAgain() }
        Spacer(Modifier.height(8.dp))
        SecondaryButton("بازگشت به خانه", Modifier.fillMaxWidth()) { onHome() }
    }
}
