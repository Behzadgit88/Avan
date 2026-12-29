package ir.avan.math

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("avan_progress", Context.MODE_PRIVATE)
        setContent { AvanApp(prefs) }
    }
}

private val Ink = Color(0xFF24324A)
private val Blue = Color(0xFF4778D0)
private val Mint = Color(0xFFE7F6F1)
private val Cream = Color(0xFFFFF8E9)
private val Orange = Color(0xFFFFB45B)
private val Purple = Color(0xFF8067C8)

private enum class Topic(val title: String, val emoji: String, val color: Color) {
    ADD("جمع", "➕", Blue), SUB("تفریق", "➖", Purple), MUL("ضرب", "✖️", Color(0xFF159B83))
}
private data class Question(val a: Int, val b: Int, val answer: Int, val symbol: String)

@Composable
fun AvanApp(prefs: android.content.SharedPreferences) {
    var screen by remember { mutableStateOf("home") }
    var topic by remember { mutableStateOf(Topic.ADD) }
    var level by remember { mutableIntStateOf(1) }
    var coins by remember { mutableIntStateOf(prefs.getInt("coins", 0)) }
    var completed by remember { mutableIntStateOf(prefs.getInt("completed", 0)) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf(makeQuestions(Topic.ADD, 1)) }
    var storyIndex by remember { mutableIntStateOf(0) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Color(0xFFF5F7FC))) {
        CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize(), color = Color(0xFFF5F7FC)) {
                when (screen) {
                    "home" -> HomeScreen(coins, completed,
                        onTopic = { topic = it; screen = "levels" },
                        onStories = { screen = "stories" })
                    "levels" -> LevelsScreen(topic, onBack = { screen = "home" }, onStart = {
                        level = it; questions = makeQuestions(topic, it); questionIndex = 0
                        correct = 0; selected = null; screen = "quiz"
                    })
                    "quiz" -> QuizScreen(topic, level, questions, questionIndex, correct, selected,
                        onChoose = { selected = it },
                        onNext = {
                            val q = questions[questionIndex]
                            val gotIt = selected == q.answer
                            val newCorrect = correct + if (gotIt) 1 else 0
                            if (questionIndex == questions.lastIndex) {
                                val earned = newCorrect * 2
                                coins += earned
                                completed += 1
                                prefs.edit().putInt("coins", coins).putInt("completed", completed).apply()
                                correct = newCorrect
                                screen = "result"
                            } else {
                                correct = newCorrect
                                questionIndex++
                                selected = null
                            }
                        }, onBack = { screen = "levels" })
                    "result" -> ResultScreen(correct, coins, onAgain = {
                        questions = makeQuestions(topic, level); questionIndex = 0
                        correct = 0; selected = null; screen = "quiz"
                    }, onHome = { screen = "home" })
                    "stories" -> StoriesScreen(storyIndex, onBack = { screen = "home" },
                        onStory = { storyIndex = it })
                    else -> HomeScreen(coins, completed, onTopic = { topic = it; screen = "levels" },
                        onStories = { screen = "stories" })
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(coins: Int, completed: Int, onTopic: (Topic) -> Unit, onStories: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("سلام قهرمان! 🌟", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("به دنیای ریاضی آوان خوش اومدی", color = Color.Gray, fontSize = 16.sp)
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("سکه‌های من", "🪙 $coins", Modifier.weight(1f))
                StatCard("تمرین‌ها", "🏅 $completed", Modifier.weight(1f))
            }
        }
        item {
            Text("امروز چی یاد بگیریم؟", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        items(Topic.values().size) { i ->
            val t = Topic.values()[i]
            Card(Modifier.fillMaxWidth().clickable { onTopic(t) }, shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(t.emoji, fontSize = 34.sp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("تمرین و بازی مرحله‌ای", color = Color.Gray)
                    }
                    Text("شروع ←", color = t.color, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth().clickable { onStories() }, shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Cream)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = Orange, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("قصه‌های ریاضی", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("ریاضی را با داستان یاد بگیر")
                    }
                }
            }
        }
        item { Text("آوان؛ یادگیری با بازی و شادی 💚", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Color.Gray) }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Mint)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Color.Gray, fontSize = 13.sp)
            Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
    }
}

@Composable
private fun LevelsScreen(topic: Topic, onBack: () -> Unit, onStart: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BackHeader("${topic.emoji} تمرین ${topic.title}", onBack)
        Text("یک مرحله انتخاب کن", fontSize = 18.sp, color = Ink)
        (1..5).forEach { n ->
            Card(Modifier.fillMaxWidth().clickable { onStart(n) }, shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("مرحله $n", Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(if (n < 3) "آسان" else if (n < 5) "متوسط" else "چالشی", color = topic.color)
                    Text("  ▶", color = topic.color)
                }
            }
        }
    }
}

@Composable
private fun QuizScreen(topic: Topic, level: Int, questions: List<Question>, index: Int, correct: Int,
                       selected: Int?, onChoose: (Int) -> Unit, onNext: () -> Unit, onBack: () -> Unit) {
    val q = questions[index]
    val options = remember(q) { (listOf(q.answer) + List(3) {
        (q.answer + Random.nextInt(-8, 9)).coerceAtLeast(0)
    }).distinct().let { (it + (0..30).filterNot { x -> x in it }.shuffled().take(4)).take(4).shuffled() } }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        BackHeader("مرحله $level از ${topic.title}", onBack)
        LinearProgressIndicator(progress = { (index + 1) / questions.size.toFloat() }, modifier = Modifier.fillMaxWidth())
        Text("سؤال ${index + 1} از ${questions.size}", color = Color.Gray)
        Card(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text("جواب درست را انتخاب کن", color = Color.Gray, fontSize = 17.sp)
                Spacer(Modifier.height(28.dp))
                Text("${q.a}  ${q.symbol}  ${q.b}  =  ؟", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Spacer(Modifier.height(30.dp))
                options.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { value ->
                            val isSelected = selected == value
                            Button(onClick = { onChoose(value) }, modifier = Modifier.weight(1f).height(58.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) topic.color else Color(0xFFEAF0FA),
                                    contentColor = if (isSelected) Color.White else Ink),
                                shape = RoundedCornerShape(15.dp)) {
                                Text(value.toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Button(onClick = onNext, enabled = selected != null, modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)) {
            Text(if (index == questions.lastIndex) "پایان تمرین" else "سؤال بعدی", fontSize = 18.sp)
        }
        Text("پاسخ‌های درست تا اینجا: $correct", color = Color.Gray)
    }
}

@Composable
private fun ResultScreen(correct: Int, coins: Int, onAgain: () -> Unit, onHome: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.EmojiEvents, null, tint = Orange, modifier = Modifier.size(90.dp))
        Text("آفرین قهرمان! 🎉", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text("از ۵ سؤال، $correct پاسخ درست داشتی.", fontSize = 18.sp, color = Color.Gray)
        Text("🪙 سکه‌های تو: $coins", fontSize = 20.sp, color = Blue, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAgain, modifier = Modifier.fillMaxWidth()) { Text("دوباره تمرین کن") }
        OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("بازگشت به خانه") }
    }
}

private val stories = listOf(
    "مغازه‌ی میوه‌فروشی" to "آوان ۳ سبد دارد. در هر سبد ۴ سیب است. روی هم چند سیب داریم؟ با ضرب ۳ × ۴ می‌توانیم سریع بشماریم: ۱۲ سیب!",
    "اردوی مدرسه" to "در اتوبوس ۱۸ دانش‌آموز بودند. ۵ نفر پیاده شدند. چند نفر باقی ماندند؟ ۱۸ منهای ۵ می‌شود ۱۳ نفر.",
    "مدادهای رنگی" to "آوان ۷ مداد داشت و دوستش ۶ مداد به او داد. حالا چند مداد دارد؟ ۷ به‌علاوه ۶ می‌شود ۱۳.",
    "باغ گل‌ها" to "در ۵ ردیف، در هر ردیف ۲ گل کاشته‌ایم. چند گل داریم؟ ۵ ضربدر ۲ برابر ۱۰ گل است.",
    "شیرینی‌های جشن" to "۲۰ شیرینی را بین ۴ دوست به‌طور مساوی تقسیم می‌کنیم. به هر نفر ۵ شیرینی می‌رسد. تقسیم، راهی برای پخش برابر است!"
)

@Composable
private fun StoriesScreen(index: Int, onBack: () -> Unit, onStory: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BackHeader("قصه‌های ریاضی 📚", onBack)
        stories.forEachIndexed { i, story ->
            Card(Modifier.fillMaxWidth().clickable { onStory(i) }, shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (i == index) Cream else Color.White)) {
                Text("${i + 1}. ${story.first}", Modifier.padding(16.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text(stories[index].first, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(8.dp))
                Text(stories[index].second, fontSize = 17.sp, lineHeight = 28.sp, color = Ink)
            }
        }
    }
}

@Composable
private fun BackHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت") }
        Text(title, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

private fun makeQuestions(topic: Topic, level: Int): List<Question> {
    return List(5) {
        when (topic) {
            Topic.ADD -> {
                val a = Random.nextInt(1, 20 * level + 10)
                val b = Random.nextInt(1, 20 * level + 10)
                Question(a, b, a + b, "+")
            }
            Topic.SUB -> {
                val a = Random.nextInt(5, 30 * level + 10)
                val b = Random.nextInt(0, a + 1)
                Question(a, b, a - b, "−")
            }
            Topic.MUL -> {
                val a = Random.nextInt(1, (level + 2).coerceAtMost(10) + 1)
                val b = Random.nextInt(1, 11)
                Question(a, b, a * b, "×")
            }
        }
    }
}
