package ir.avan.math

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------- خوش‌آمد / ساخت اولین پروفایل

@Composable
fun WelcomeScreen(onContinue: (String, String) -> Unit) {
    val c = LocalAvanColors.current
    var name by rememberSaveable { mutableStateOf("") }
    var avatar by rememberSaveable { mutableStateOf(AVATARS.first()) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AvanMascot(MascotMood.CELEBRATE, size = 150.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            "به قهرمان ریاضی خوش اومدی!",
            fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = c.ink, textAlign = TextAlign.Center,
        )
        Text(
            "اینجا با بازی، جمع و تفریق و ضرب یاد می‌گیری.",
            color = c.muted, fontSize = 16.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        AvanCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("پروفایل کوچولوی ما", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    "اسمت رو می‌نویسم تا توی تشویق‌ها صدات کنم. می‌تونی شکلکت رو هم انتخاب کنی.",
                    color = c.muted, fontSize = 14.sp, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 20) name = it },
                    singleLine = true,
                    label = { Text("اسم من") },
                    placeholder = { Text("مثلاً سارا") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
                Spacer(Modifier.height(12.dp))
                AvatarPicker(selected = avatar) { avatar = it }
            }
        }
        Spacer(Modifier.height(18.dp))
        PrimaryButton("شروع یادگیری 🚀", Modifier.fillMaxWidth()) { onContinue(name, avatar) }
        TextButton(onClick = { onContinue("", avatar) }) {
            Text("بدون اسم ادامه بده", color = c.muted)
        }
    }
}

// ---------------------------------------------------------------- انتخاب پروفایل

@Composable
fun ProfilesScreen(
    profiles: List<Triple<Int, String, String>>, // (id, name, avatar)
    activeId: Int,
    onPick: (Int) -> Unit,
    onCreate: (String, String) -> Unit,
    onDelete: (Int) -> Unit,
    onBack: (() -> Unit)?,
    starsOf: (Int) -> Int,
    coinsOf: (Int) -> Int,
) {
    val c = LocalAvanColors.current
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Int?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BackHeader(if (onBack == null) "کی بازی می‌کنه؟ 🎮" else "پروفایل‌های کودکان 👧👦", onBack)
        Text(
            if (onBack == null) "پروفایل خودت را انتخاب کن یا یکی جدید بساز. هر کودک پیشرفت، ستاره‌ها و سکه‌های خودش را دارد."
            else "هر کودک پیشرفت جدا دارد. با زدن روی هر کارت، بازی به همان پروفایل منتقل می‌شود.",
            color = c.muted, fontSize = 14.sp,
        )
        profiles.forEach { (id, name, avatar) ->
            val active = id == activeId
            AvanCard(
                Modifier.fillMaxWidth()
                    .semantics {
                        contentDescription = "پروفایل ${ProgressRules.encouragementName(name)}"
                        role = Role.Button
                        this.selected = active
                    }
                    .clickable { onPick(id) },
                color = if (active) c.soft else c.surface,
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(c.primary.copy(alpha = 0.25f), c.purple.copy(alpha = 0.25f)))),
                        contentAlignment = Alignment.Center,
                    ) { Text(avatar, fontSize = 30.sp) }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(
                            ProgressRules.encouragementName(name),
                            fontSize = 19.sp, fontWeight = FontWeight.Bold, color = c.ink,
                        )
                        Text(
                            "⭐ ${starsOf(id)} ستاره • 🪙 ${coinsOf(id)} سکه" + if (active) " • همین حالا بازی می‌کنه" else "",
                            fontSize = 13.sp, color = c.muted,
                        )
                    }
                    if (active) {
                        Icon(Icons.Default.Check, contentDescription = "پروفایل فعال", tint = c.primary)
                    }
                    IconButton(
                        onClick = { deleting = id },
                        modifier = Modifier.semantics {
                            contentDescription = "حذف پروفایل ${ProgressRules.encouragementName(name)}"
                        },
                    ) {
                        Text("🗑", fontSize = 18.sp)
                    }
                }
            }
        }
        SecondaryButton("➕ پروفایل کودک جدید", Modifier.fillMaxWidth()) { adding = true }
        if (onBack == null && profiles.isNotEmpty()) {
            TextButton(onClick = { onPick(activeId) }, modifier = Modifier.fillMaxWidth()) {
                Text("ادامه با ${ProgressRules.encouragementName(profiles.firstOrNull { it.first == activeId }?.second)} ←", color = c.primary, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (adding) {
        ProfileDialog(
            title = "پروفایل جدید",
            initialName = "",
            initialAvatar = AVATARS[1],
            confirmLabel = "بساز",
            onDismiss = { adding = false },
            onConfirm = { n, a -> adding = false; onCreate(n, a) },
        )
    }
    deleting?.let { id ->
        val target = profiles.firstOrNull { it.first == id }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = c.surface,
            title = { Text("حذف پروفایل؟", color = c.ink, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "همه‌ی ستاره‌ها، سکه‌ها و پیشرفت «${ProgressRules.encouragementName(target?.second)}» پاک می‌شود. مطمئنی؟",
                    color = c.muted,
                )
            },
            confirmButton = {
                TextButton(onClick = { onDelete(id); deleting = null }) {
                    Text("بله، حذف کن", color = c.wrong, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("نه", color = c.muted) } },
        )
    }
}

// ---------------------------------------------------------------- صفحه‌ی خانه

@Composable
fun HomeScreen(
    childName: String,
    avatar: String,
    coins: Int,
    completed: Int,
    totalStars: Int,
    wrongCount: Int,
    examUnlocked: Boolean,
    examBest: Int,
    onTopic: (Topic) -> Unit,
    onRandom: () -> Unit,
    onExam: () -> Unit,
    onWrongReview: () -> Unit,
    onStories: () -> Unit,
    onReport: () -> Unit,
    onSettings: () -> Unit,
    onProfiles: () -> Unit,
) {
    val c = LocalAvanColors.current
    LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape)
                        .semantics {
                            contentDescription = "پروفایل‌ها"
                            role = Role.Button
                        }
                        .clickable { onProfiles() }
                        .background(Brush.radialGradient(listOf(Forest.parchment, c.surfaceAlt)))
                        .border(2.dp, Forest.gold.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text(avatar, fontSize = 26.sp) }
                AvanMascot(MascotMood.HAPPY, size = 56.dp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text("${ProgressRules.greeting(childName)} 🌟", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = c.ink)
                    Text("قهرمان ریاضی | ریاضی پایه سوم", color = c.muted, fontSize = 13.sp)
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Default.Palette, contentDescription = "تنظیمات و تم", tint = c.primary)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("سکه‌های من", "🪙 $coins", Modifier.weight(1f), tint = c.orange)
                StatCard("تمرین‌ها", "🏅 $completed", Modifier.weight(1f), tint = c.primary)
                StatCard("ستاره‌ها", "⭐ $totalStars", Modifier.weight(1f), tint = c.gold)
            }
        }

        item { GrowingForestCard(totalStars = totalStars) }
        item { Text("راه‌های جنگلی 🗺️", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = c.ink) }
        items(3) { i ->
            val t = Topic.entries[i]
            val tc = c.topicColorOf(t)
            AvanCard(
                Modifier.fillMaxWidth()
                    .semantics {
                        contentDescription = "${t.trail}. 50 مرحله‌ی بازی در جنگل"
                        role = Role.Button
                    }
                    .clickable { onTopic(t) },
                color = tc.copy(alpha = if (c.isDark) 0.22f else 0.11f),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(52.dp).clip(CircleShape).background(tc.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center,
                    ) { Text(t.emoji, fontSize = 28.sp) }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(t.trail, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = c.ink)
                        Text("50 مرحله‌ی بازی در جنگل", color = c.muted, fontSize = 13.sp)
                    }
                    Text("برو ←", color = tc, fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Text("بیشتر تمرین کن 🏋️", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = c.ink) }
        item {
            FeatureRow("🎲", "تمرین تصادفی", "چند سؤال از همه‌ی درس‌ها", c.orange, onClick = onRandom)
        }
        item {
            FeatureRow(
                "📝", "آزمون قهرمانی",
                if (examUnlocked) (if (examBest > 0) "بهترین رکورد: $examBest٪ • ${ProgressRules.EXAM_QUESTIONS} سؤال" else "${ProgressRules.EXAM_QUESTIONS} سؤال از همه‌ی درس‌ها")
                else "بعد از گذراندن اولین مرحله باز می‌شود",
                c.purple, enabled = examUnlocked, onClick = onExam,
            )
        }
        item {
            FeatureRow(
                "🔁", "تمرین دوباره",
                if (wrongCount > 0) "$wrongCount سؤال را دوباره تمرین کن" else "سؤالی برای مرور نداری؛ آفرین!",
                c.wrong, enabled = wrongCount > 0, onClick = onWrongReview,
            )
        }

        item { Text("بیشتر یاد بگیر 📚", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = c.ink) }
        item {
            FeatureRow("📖", "قصه‌های ریاضی", "${STORIES.size} قصه‌ی تصویری با سؤال پایانی", c.orange, onClick = onStories)
        }
        item {
            FeatureRow("📊", "گزارش من", "ستاره‌ها و پیشرفت هر درس", c.primary, onClick = onReport)
        }
        item {
            Text(
                "قهرمان ریاضی؛ یادگیری با بازی و شادی 💚",
                Modifier.fillMaxWidth().padding(top = 6.dp),
                textAlign = TextAlign.Center, color = c.muted, fontSize = 13.sp,
            )
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier, tint: Color? = null) {
    val c = LocalAvanColors.current
    val bg = tint?.copy(alpha = if (c.isDark) 0.24f else 0.15f) ?: c.soft
    AvanCard(modifier, color = bg) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp)) {
            Text(title, color = c.muted, fontSize = 12.sp, maxLines = 1)
            Text(value, color = c.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
        }
    }
}

// ---------------------------------------------------------------- قصه‌ها (فهرست)

@Composable
fun StoriesListScreen(done: Set<Int>, onBack: () -> Unit, onOpen: (Int) -> Unit) {
    val c = LocalAvanColors.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BackHeader("قصه‌های ریاضی 📚", onBack)
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvanMascot(MascotMood.THINKING, size = 72.dp)
            Text(
                "قصه‌ها را برایت می‌خوانم؛ گوش کن و جواب سؤال آخر را پیدا کن.",
                color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
        Text("هر قصه چند صفحه دارد و آخرش یک سؤال کوچک. قصه‌ای که کامل کنی ${ProgressRules.STORY_REWARD_COINS} سکه جایزه می‌گیری.", color = c.muted, fontSize = 14.sp)
        STORIES.forEach { s ->
            val isDone = s.id in done
            AvanCard(
                Modifier.fillMaxWidth()
                    .semantics {
                        contentDescription = "قصه‌ی ${s.title}" + if (isDone) ". کامل شده" else ""
                        role = Role.Button
                    }
                    .clickable { onOpen(s.id) },
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(s.emoji, fontSize = 32.sp)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("${s.id + 1}. ${s.title}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink)
                        Text("${s.pages.size} صفحه • سؤال پایان قصه", color = c.muted, fontSize = 13.sp)
                    }
                    if (isDone) Text("✅", fontSize = 20.sp) else Text("‹", fontSize = 22.sp, color = c.muted)
                }
            }
        }
    }
}


// ---------------------------------------------------------------- گزارش من

@Composable
fun ReportScreen(
    childName: String,
    avatar: String,
    coins: Int,
    completed: Int,
    totalStars: Int,
    wrongCount: Int,
    examBest: Int,
    examAttempts: Int,
    dataVersion: Int,
    starsOf: (Topic, Int) -> Int,
    bestOf: (Topic, Int) -> Int,
    attemptsOf: (Topic, Int) -> Int,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
) {
    val c = LocalAvanColors.current
    @Suppress("UNUSED_EXPRESSION")
    dataVersion
    val percent = starPercent(totalStars)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BackHeader("گزارش من 📊", onBack)
        GrowingForestCard(totalStars = totalStars)

        AvanCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(avatar, fontSize = 34.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            ProgressRules.encouragementName(childName),
                            fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = c.ink,
                        )
                        Text(
                            if (childName.isBlank()) "هنوز اسمی ثبت نشده" else "قهرمان ریاضی 🦸",
                            color = c.muted, fontSize = 14.sp,
                        )
                    }
                    TextButton(onClick = onEditProfile) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp), tint = c.primary)
                        Spacer(Modifier.width(4.dp))
                        Text("ویرایش", color = c.primary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("سکه‌ها", "🪙 $coins", Modifier.weight(1f), tint = c.orange)
                    StatCard("تمرین‌ها", "🏅 $completed", Modifier.weight(1f), tint = c.primary)
                    StatCard("ستاره‌ها", "⭐ $totalStars/${ProgressRules.MAX_TOTAL_STARS}", Modifier.weight(1f), tint = c.gold)
                }
                Text("پیشرفت کلی", color = c.muted, fontSize = 13.sp)
                SimpleProgress(percent / 100f, c.primary)
                Text("$percent٪ از ستاره‌های قهرمانی را جمع کرده‌ای!", color = c.ink, fontSize = 14.sp)
            }
        }

        AvanCard(Modifier.fillMaxWidth(), elevation = 1) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("آزمون و مرور", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink)
                Text("بهترین رکورد آزمون: ${if (examAttempts > 0) "$examBest٪" else "هنوز آزمون نداده‌ای"}", color = c.muted, fontSize = 14.sp)
                Text("سؤال‌های منتظر تمرین دوباره: $wrongCount", color = c.muted, fontSize = 14.sp)
            }
        }

        Topic.entries.forEach { t ->
            val tc = c.topicColorOf(t)
            val topicStars = (1..MathEngine.LEVELS_PER_TOPIC).sumOf { starsOf(t, it) }
            val passed = (1..MathEngine.LEVELS_PER_TOPIC).count { ProgressRules.isPassed(starsOf(t, it)) }
            AvanCard(Modifier.fillMaxWidth(), elevation = 1) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${t.emoji} ${t.title}",
                            fontSize = 19.sp, fontWeight = FontWeight.Bold, color = c.ink, modifier = Modifier.weight(1f),
                        )
                        Text("⭐ $topicStars از ${3 * MathEngine.LEVELS_PER_TOPIC}", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Text("مرحله‌های گذرانده‌شده: $passed از ${MathEngine.LEVELS_PER_TOPIC}", color = c.muted, fontSize = 13.sp)
                    SimpleProgress(passed / MathEngine.LEVELS_PER_TOPIC.toFloat(), tc)
                    val list = (1..MathEngine.LEVELS_PER_TOPIC).filter { attemptsOf(t, it) > 0 }
                    if (list.isEmpty()) {
                        Text("هنوز این درس را شروع نکرده‌ای.", color = c.muted, fontSize = 13.sp)
                    } else {
                        list.chunked(5).forEach { row ->
                            row.forEach { l ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("مرحله $l", Modifier.width(72.dp), color = tc, fontSize = 14.sp)
                                    StarsRow(starsOf(t, l), size = 16.dp)
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        "بهترین ${bestOf(t, l)}/${MathEngine.questionsForLevel(l)} • ${attemptsOf(t, l)} بار",
                                        color = c.muted, fontSize = 12.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Text(
            "با تمرین بیشتر، ستاره‌های بیشتری جمع می‌کنی 🌟",
            Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = c.muted, fontSize = 14.sp,
        )
    }
}

// ---------------------------------------------------------------- تنظیمات (تم، صدا، زمان‌دار، پشتیبان، به‌روزرسانی)

@Composable
fun SettingsScreen(
    mode: ThemeMode,
    palette: ThemePalette,
    soundOn: Boolean,
    timedOn: Boolean,
    voiceOn: Boolean = true,
    voiceStatus: VoiceStatus = VoiceStatus.LOADING,
    voiceFemale: Boolean = false,
    reduceMotion: Boolean = false,
    versionName: String,
    updateStatus: String,
    onMode: (ThemeMode) -> Unit,
    onPalette: (ThemePalette) -> Unit,
    onSound: (Boolean) -> Unit,
    onTimed: (Boolean) -> Unit,
    onVoice: (Boolean) -> Unit = {},
    onInstallVoice: () -> Unit = {},
    onVoiceSettings: () -> Unit = {},
    onTestVoice: () -> Unit = {},
    onMotion: (Boolean) -> Unit = {},
    onProfiles: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onCheckUpdate: () -> Unit,
    onBack: () -> Unit,
) {
    val c = LocalAvanColors.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BackHeader("تنظیمات ⚙️", onBack)
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvanMascot(MascotMood.HAPPY, size = 64.dp)
            Text(
                "اینجا جنگل خودت را به سلیقه‌ی خودت درمی‌آوری.",
                color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 10.dp),
            )
        }

        Text("تم و رنگ 🎨", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink)
        ThemeMode.entries.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { m ->
                    val selected = m == mode
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) c.primary else c.surface)
                            .border(2.dp, if (selected) Forest.gold else c.surfaceAlt, RoundedCornerShape(16.dp))
                            .semantics {
                                contentDescription = "حالت نمایش ${m.label}"
                                role = Role.RadioButton
                                this.selected = selected
                            }
                            .clickable { onMode(m) }
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val icon = when (m) {
                            ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                            ThemeMode.LIGHT -> Icons.Default.WbSunny
                            ThemeMode.DARK -> Icons.Default.DarkMode
                        }
                        Icon(icon, null, tint = if (selected) c.onPrimary else c.primary, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            m.label,
                            color = if (selected) c.onPrimary else c.ink,
                            fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center,
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Text("الان: ${mode.label} — ${mode.hint}", color = c.muted, fontSize = 13.sp)

        ThemePalette.entries.forEach { p ->
            val selected = p == palette
            val swatches = p.previewColors()
            AvanCard(
                Modifier.fillMaxWidth()
                    .semantics {
                        contentDescription = "پالت رنگی ${p.label}"
                        role = Role.RadioButton
                        this.selected = selected
                    }
                    .clickable { onPalette(p) },
                elevation = if (selected) 3 else 1,
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(swatches[0]),
                        contentAlignment = Alignment.Center,
                    ) { Text(p.emoji, fontSize = 20.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.ink)
                        Spacer(Modifier.height(5.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            swatches.forEach { col -> Box(Modifier.size(16.dp).clip(CircleShape).background(col)) }
                        }
                    }
                    if (selected) Icon(Icons.Default.Check, "انتخاب‌شده", tint = c.primary)
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("صدا و تمرین 🎧", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink)
        AvanCard(Modifier.fillMaxWidth(), elevation = 1) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingToggle("دستیار صوتی (صدای دخترانه)", "سؤال‌ها، مسئله‌های داستانی و قصه‌ها خودکار خوانده می‌شوند؛ دکمه‌ی 🔊 برای تکرار صدا هم در هر صفحه هست.", voiceOn, onVoice)
                Text(VoiceText.engineHint(voiceStatus, voiceFemale), color = c.muted, fontSize = 12.sp)
                if (voiceStatus == VoiceStatus.NEEDS_INSTALL || voiceStatus == VoiceStatus.UNAVAILABLE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryButton("نصب صدای فارسی", Modifier.weight(1f), color = c.primary) { onInstallVoice() }
                        SecondaryButton("تنظیمات صدای گوشی", Modifier.weight(1f)) { onVoiceSettings() }
                    }
                }
                SecondaryButton("🔊 آزمایش صدا", Modifier.fillMaxWidth()) { onTestVoice() }
                SettingToggle("کاهش انیمیشن‌ها", "درخشش‌ها و ذرات متحرک کمتر می‌شوند تا برنامه آرام‌تر و سبک‌تر باشد.", reduceMotion, onMotion)
                SettingToggle("صدای تشویق و بازخورد", "اگر گوشی بی‌صدا باشد، فقط لرزش انجام می‌شود.", soundOn, onSound)
                SettingToggle("حالت زمان‌دار (اختیاری)", "فقط در مرحله‌هایی که قبلاً تمرین کرده‌ای، زمان‌سنج آرام نشان داده می‌شود و سرعت امتیاز دارد. هیچ اجباری نیست.", timedOn, onTimed)
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("کودکان و پشتیبان 👨‍👩‍👧‍👦", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink)
        AvanCard(Modifier.fillMaxWidth(), elevation = 1) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton("مدیریت پروفایل‌های کودکان", Modifier.fillMaxWidth()) { onProfiles() }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("پشتیبان‌گیری", Modifier.weight(1f), color = c.primary) { onExport() }
                    SecondaryButton("بازگردانی", Modifier.weight(1f)) { onImport() }
                }
                Text(
                    "پشتیبان یک فایل JSON کوچک است که با انتخابگر فایل خود اندروید ذخیره می‌شود؛ برای انتقال به گوشی جدید همان فایل را بازگردانی کن.",
                    color = c.muted, fontSize = 12.sp,
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("به‌روزرسانی برنامه 🔄", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink)
        AvanCard(Modifier.fillMaxWidth(), elevation = 1) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("نسخه‌ی فعلی: $versionName", color = c.ink, fontSize = 14.sp)
                SecondaryButton("بررسی نسخه‌ی جدید", Modifier.fillMaxWidth()) { onCheckUpdate() }
                if (updateStatus.isNotBlank()) {
                    Text(updateStatus, color = c.muted, fontSize = 13.sp, lineHeight = 20.sp)
                }
                Text(
                    "برنامه کاملاً آفلاین کار می‌کند؛ بررسی به‌روزرسانی فقط وقتی خودت دکمه را بزنی و اینترنت باشد انجام می‌شود و هیچ چیزی خودکار نصب نمی‌شود.",
                    color = c.muted, fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun SettingToggle(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = LocalAvanColors.current
    Row(
        Modifier.fillMaxWidth()
            .semantics {
                contentDescription = title
                role = Role.Switch
                stateDescription = if (checked) "روشن" else "خاموش"
            }
            .clickable { onChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = c.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = c.muted, fontSize = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .width(52.dp).height(30.dp).clip(RoundedCornerShape(16.dp))
                .background(if (checked) c.correct else c.surfaceAlt)
                .border(1.dp, if (checked) c.correct else c.fadedStar, RoundedCornerShape(16.dp))
                .padding(horizontal = 3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.size(24.dp).clip(CircleShape).background(Color.White))
        }
    }
}

// ---------------------------------------------------------------- ویرایش پروفایل فعلی

@Composable
fun EditProfileDialog(
    initialName: String,
    initialAvatar: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    ProfileDialog(
        title = "ویرایش پروفایل",
        initialName = initialName,
        initialAvatar = initialAvatar,
        confirmLabel = "ذخیره",
        onDismiss = onDismiss,
        onConfirm = onSave,
    )
}

// ---------------------------------------------------------------- دکمه‌ی کوچک برای کارت‌ها

@Composable
fun SmallChip(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp),
    ) { Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
}
