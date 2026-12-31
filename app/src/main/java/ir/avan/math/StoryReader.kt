package ir.avan.math

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** خواننده‌ی قصه: صفحه‌به‌صفحه با تصویر برداری، و در پایان یک سؤال چهارگزینه‌ای با بازخورد ملایم. */
@Composable
fun StoryReaderScreen(
    story: Story,
    page: Int,
    picked: Int?,
    done: Boolean,
    onPage: (Int) -> Unit,
    onPick: (Int) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    voiceOn: Boolean = false,
    voice: VoiceSpeaker? = null,
    childName: String = "",
) {
    val c = LocalAvanColors.current
    val accent = c.topicColorOf(story.quiz.topic)
    val totalPages = story.pages.size
    // تصویر سؤال پایانی از همان عددهای سؤال ساخته می‌شود تا با متنش هم‌خوان باشد.
    val quizArt = remember(story.id) {
        val q = story.quiz
        val art = story.pages.last().art
        val perRow = when {
            q.a > 30 -> 7
            q.a > 20 -> 6
            q.a > 12 -> 5
            else -> 4
        }
        if (q.topic == Topic.SUB) StoryPage("", art, q.a, crossed = q.b, perRow = perRow)
        else StoryPage("", art, q.answer, perRow = perRow)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // متن خواندنی این صفحه برای دستیار صوتی
        val spokenPage = if (page < totalPages) VoiceText.digitsToWords(story.pages[page].textFor(childName))
            else VoiceText.speakableStoryQuestion(story.quiz, childName)
        LaunchedEffect(page, voiceOn) {
            if (voiceOn && voice != null) voice.speak(spokenPage) else voice?.stop()
        }
        BackHeader(
            story.title, onBack,
            trailing = {
                TextButton(
                    onClick = { voice?.speak(spokenPage, interrupt = true) },
                    modifier = Modifier.semantics { contentDescription = "خواندن قصه با صدا" },
                ) { Text("🔊", fontSize = 24.sp) }
            },
        )

        if (page < totalPages) {
            val p = story.pages[page]
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("صفحه ${page + 1} از $totalPages", color = c.muted, fontSize = 14.sp, modifier = Modifier.weight(1f))
                SmallChip("📖 قصه‌ی تصویری", accent)
            }
            SimpleProgress((page + 1) / totalPages.toFloat(), accent)

            AvanCard(Modifier.fillMaxWidth(), color = c.surface) {
                Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    StoryArt(p, accent)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (p.crossed > 0) "${p.total - p.crossed} تا از ${p.total} ${p.art.label} (${p.crossed} تا خط خورده)"
                        else "${p.total} ${p.art.label}",
                        color = c.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                AvanMascot(MascotMood.HAPPY, size = 64.dp)
                Text(
                    "قصه را برایت می‌خوانم؛ تو هم با چشم دنبال کن.",
                    color = c.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
            ParchmentCard(Modifier.fillMaxWidth()) {
                Text(
                    Bidi.fixMath(p.textFor(childName)),
                    Modifier.padding(18.dp),
                    fontSize = 19.sp, lineHeight = 34.sp, color = c.ink,
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (page > 0) {
                    SecondaryButton("صفحه‌ی قبل", Modifier.weight(1f)) { onPage(page - 1) }
                }
                PrimaryButton(
                    if (page == totalPages - 1) "برو به سؤال قصه 🎯" else "صفحه‌ی بعد",
                    Modifier.weight(1f), color = accent,
                ) { onPage(page + 1) }
            }
        } else {
            val quiz = story.quiz
            val correct = picked == quiz.answer
            ParchmentCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AvanMascot(MascotMood.THINKING, size = 76.dp)
                    Text("سؤال پایان قصه", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(Bidi.fixMath(quiz.promptFor(childName)), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    StoryArt(quizArt, accent)
                }
            }
            // ترتیب گزینه‌ها هر بار تازه به‌هم می‌ریزد (در داده جواب همیشه اول است).
            var storyAttempt by remember(story.id) { mutableIntStateOf(0) }
            val shownOptions = remember(story.id, storyAttempt) { quiz.shuffledOptions() }
            shownOptions.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { v ->
                        val isPick = picked == v
                        val reveal = picked != null && correct && v == quiz.answer
                        val wrongPick = isPick && !correct
                        val bg = when {
                            reveal -> Color(0xFF1DB954)
                            wrongPick -> Color(0xFFE8833A)
                            else -> Forest.leaf
                        }
                        Button(
                            onClick = { if (picked == null) onPick(v) },
                            enabled = picked == null,
                            modifier = Modifier.weight(1f).height(64.dp)
                                .semantics {
                                    contentDescription = when {
                                        reveal -> "گزینه‌ی $v، درست"
                                        wrongPick -> "گزینه‌ی $v، انتخاب تو درست نبود"
                                        else -> "گزینه‌ی $v"
                                    }
                                    role = Role.Button
                                }
                                .background(
                                    Brush.verticalGradient(listOf(bg.lighten(0.32f), bg, bg.darken(0.14f))),
                                    RoundedCornerShape(18.dp),
                                )
                                .border(
                                    2.5.dp,
                                    Brush.verticalGradient(listOf(Forest.gold, Forest.woodDark)),
                                    RoundedCornerShape(18.dp),
                                ),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent, contentColor = Color.White,
                                disabledContainerColor = Color.Transparent, disabledContentColor = Color.White,
                            ),
                        ) {
                            Text(
                                (if (reveal) "✓ " else if (wrongPick) "✗ " else "") + v.toString(),
                                fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            when {
                picked == null -> Text("جواب درست را انتخاب کن", color = c.muted, fontSize = 14.sp)
                correct -> AvanCard(Modifier.fillMaxWidth(), color = c.correctBg) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AvanMascot(MascotMood.CELEBRATE, size = 84.dp)
                        Text(
                            if (done) "🎉 آفرین! جواب درست بود و قصه کامل شد." else "🎉 آفرین! جواب درست بود.",
                            color = c.correct, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(Bidi.fixMath(quiz.explanationFor(childName)), color = c.ink, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 26.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("جایزه‌ی قصه: ${ProgressRules.STORY_REWARD_COINS} سکه 🪙", color = c.primary, fontSize = 13.sp)
                    }
                }
                else -> AvanCard(Modifier.fillMaxWidth(), color = c.wrongBg) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AvanMascot(MascotMood.ENCOURAGE, size = 84.dp)
                        Text("اشکالی نداره! یک بار دیگه امتحان کن 💪", color = c.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("💡 ${Bidi.fixMath(quiz.explanationFor(childName).substringBefore("=").trim()).ifBlank { "با دقت عددهای قصه را نگاه کن." }}", color = c.ink, fontSize = 13.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        SecondaryButton("دوباره امتحان کن", Modifier.fillMaxWidth()) { storyAttempt++; onRetry() }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton("قصه‌ها", Modifier.weight(1f)) { onBack() }
                PrimaryButton("بازگشت به خانه", Modifier.weight(1f), color = accent) { onHome() }
            }
        }
    }
}
