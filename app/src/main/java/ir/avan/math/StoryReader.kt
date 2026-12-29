package ir.avan.math

import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
) {
    val c = LocalAvanColors.current
    val accent = c.topicColorOf(story.quiz.topic)
    val totalPages = story.pages.size
    // تصویر برداری هر صفحه از همان عددهای قصه ساخته می‌شود تا با متن هم‌خوان باشد.
    val pictureQuestion = remember(story.id, page) {
        val q = story.quiz
        val a = when (page) {
            0 -> q.a
            else -> q.a
        }
        Question(q.topic, 1, QuestionKind.WORD, a, q.b, template = 0, nameIdx = 0)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BackHeader(story.title, onBack)

        if (page < totalPages) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("صفحه ${page + 1} از $totalPages", color = c.muted, fontSize = 14.sp, modifier = Modifier.weight(1f))
                SmallChip("📖 قصه‌ی تصویری", accent)
            }
            SimpleProgress((page + 1) / totalPages.toFloat(), accent)

            AvanCard(Modifier.fillMaxWidth(), color = c.soft) {
                Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    WordPicture(pictureQuestion, accent, c.ink)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        when (story.quiz.topic) {
                            Topic.ADD -> "${story.quiz.a} تا + ${story.quiz.b} تا"
                            Topic.SUB -> "${story.quiz.a} تا که ${story.quiz.b} تایش کم می‌شود"
                            Topic.MUL -> "${story.quiz.a} دسته‌ی ${story.quiz.b}تایی"
                        },
                        color = c.muted, fontSize = 12.sp,
                    )
                }
            }

            AvanCard(Modifier.fillMaxWidth()) {
                Text(
                    story.pages[page],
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
            AvanCard(Modifier.fillMaxWidth(), color = c.soft) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("سؤال پایان قصه", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(quiz.prompt, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    WordPicture(pictureQuestion, accent, c.ink)
                }
            }
            quiz.options.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { v ->
                        val isPick = picked == v
                        val reveal = picked != null && v == quiz.answer
                        val wrongPick = isPick && !correct
                        val bg = when {
                            reveal -> c.correct
                            wrongPick -> c.wrongBg
                            else -> c.surfaceAlt
                        }
                        val fg = when {
                            reveal -> Color.White
                            wrongPick -> c.wrong
                            else -> c.ink
                        }
                        Button(
                            onClick = { if (picked == null) onPick(v) },
                            enabled = picked == null,
                            modifier = Modifier.weight(1f).height(58.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = bg, contentColor = fg,
                                disabledContainerColor = bg, disabledContentColor = fg,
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
                        Text(
                            if (done) "🎉 آفرین! جواب درست بود و قصه کامل شد." else "🎉 آفرین! جواب درست بود.",
                            color = c.correct, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(quiz.explanation, color = c.ink, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 26.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("جایزه‌ی قصه: ${ProgressRules.STORY_REWARD_COINS} سکه 🪙", color = c.primary, fontSize = 13.sp)
                    }
                }
                else -> AvanCard(Modifier.fillMaxWidth(), color = c.wrongBg) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("اشکالی نداره! یک بار دیگه امتحان کن 💪", color = c.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("💡 ${quiz.explanation.substringBefore("=").ifBlank { "با دقت عددهای قصه را نگاه کن." }}", color = c.ink, fontSize = 13.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        SecondaryButton("دوباره امتحان کن", Modifier.fillMaxWidth()) { onRetry() }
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
