package ir.avan.math

import android.content.Context
import android.widget.Toast
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Lifecycle
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.Box
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuizResult(
    val mode: QuizMode,
    val correct: Int,
    val total: Int,
    val stars: Int,
    val coinsEarned: Int,
    val bonus: Int,
    val bonusLabel: String,
    val newBest: Boolean,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // همان فایل ذخیره‌ی نسخه‌های قبلی تا سکه‌ها و تمرین‌های قبلی از بین نروند.
        val prefs = getSharedPreferences("avan_progress", Context.MODE_PRIVATE)
        setContent { GhahremanRiaziApp(prefs) }
    }
}

@Composable
fun GhahremanRiaziApp(prefs: android.content.SharedPreferences) {
    val context = LocalContext.current
    val kv = remember(prefs) { SharedPrefsStore(prefs) }
    val store = remember(prefs) { ProgressStore(kv) }
    val feedback = rememberAnswerFeedback { store.soundEnabled }
    val scope = rememberCoroutineScope()

    var dataVersion by remember { mutableIntStateOf(0) }
    var settingsVersion by remember { mutableIntStateOf(0) }
    fun refresh() { dataVersion++ }

    // ---------------- تنظیمات
    val themeMode = remember(settingsVersion) { store.themeMode }
    val themePalette = remember(settingsVersion) { store.themePalette }
    val dark = resolveDark(themeMode)
    val colors = remember(themePalette, dark) { avanColors(themePalette, dark) }
    val soundOn = remember(settingsVersion) { store.soundEnabled }
    val timedOn = remember(settingsVersion) { store.timedMode }
    val voiceOn = remember(settingsVersion) { store.voiceEnabled }
    val reduceMotion = remember(settingsVersion) { store.reduceMotion }
    // دستیار صوتی آفلاین (TextToSpeech خود اندروید) + وضعیتش برای نمایش در تنظیمات
    val voice = remember(context) { VoiceSpeaker(context) }
    var lastBackAt by remember { mutableLongStateOf(0L) }

    // ---------------- ناوبری
    var screen by remember { mutableStateOf(Nav.initialScreen(store.hasProfiles)) }
    var topic by remember { mutableStateOf(Topic.ADD) }
    var level by remember { mutableIntStateOf(1) }
    var mode by remember { mutableStateOf(QuizMode.LEVEL) }
    var questions by remember { mutableStateOf<List<Question>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var retried by remember { mutableStateOf(false) }
    var correctFirst by remember { mutableIntStateOf(0) }
    var timedActive by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<QuizResult?>(null) }
    var storyId by remember { mutableIntStateOf(0) }
    var storyPage by remember { mutableIntStateOf(0) }
    var storyPicked by remember { mutableStateOf<Int?>(null) }
    var storyDone by remember { mutableStateOf(false) }
    var startedOnce by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf("") }
    var backupMessage by remember { mutableStateOf("") }

    fun resetQuizState() {
        index = 0
        selected = null
        retried = false
        correctFirst = 0
        elapsed = 0
    }

    fun startLevel(t: Topic, l: Int) {
        topic = t
        level = l
        mode = QuizMode.LEVEL
        screen = "lesson"
    }

    fun beginLevelQuiz() {
        val review = store.reviewQuestions(topic, level)
        questions = MathEngine.makeLevelQuestions(topic, level, review)
        timedActive = timedOn && store.attempts(topic, level) > 0
        resetQuizState()
        screen = "quiz"
    }

    fun startRandom() {
        mode = QuizMode.RANDOM
        questions = MathEngine.makeMixed(store.unlockedMap(), ProgressRules.RANDOM_QUESTIONS)
        timedActive = timedOn
        resetQuizState()
        screen = "quiz"
    }

    fun startExam() {
        mode = QuizMode.EXAM
        questions = MathEngine.makeMixed(store.unlockedMap(), ProgressRules.EXAM_QUESTIONS)
        timedActive = false
        resetQuizState()
        screen = "quiz"
    }

    fun startWrongReview() {
        val list = store.wrongQuestions().take(12)
        if (list.isEmpty()) return
        mode = QuizMode.WRONG
        questions = list
        timedActive = false
        resetQuizState()
        screen = "quiz"
    }

    fun onChoose(value: Int) {
        if (selected != null) return
        selected = value
        val q = questions[index]
        if (value == q.answer) feedback.onCorrect() else feedback.onWrong()
    }

    fun finishQuiz(totalCorrect: Int) {
        val total = questions.size
        val earned: Int
        var stars = 0
        var bonus = 0
        var newBest = false
        when (mode) {
            QuizMode.LEVEL -> {
                earned = ProgressRules.coinsFor(totalCorrect)
                stars = store.recordExercise(topic, level, totalCorrect, total)
            }
            QuizMode.EXAM -> {
                val outcome = store.recordExam(totalCorrect, total)
                earned = outcome.coins
                newBest = outcome.newBest
            }
            QuizMode.RANDOM, QuizMode.WRONG -> {
                earned = store.recordPractice(totalCorrect)
            }
        }
        if (timedActive && total > 0) {
            bonus = ProgressRules.speedBonus(elapsed, total)
            if (bonus > 0) store.addCoins(bonus)
        }
        feedback.onFinish()
        result = QuizResult(
            mode = mode,
            correct = totalCorrect,
            total = total,
            stars = stars,
            coinsEarned = earned,
            bonus = bonus,
            bonusLabel = ProgressRules.speedLabel(elapsed, total),
            newBest = newBest,
        )
        refresh()
        screen = "result"
    }

    fun onNext() {
        val q = questions[index]
        val firstTry = selected == q.answer && !retried
        val totalCorrect = correctFirst + if (firstTry) 1 else 0
        correctFirst = totalCorrect
        when (mode) {
            QuizMode.WRONG -> if (selected == q.answer) store.resolveWrong(q)
            else -> if (selected == q.answer) store.resolveWrong(q) else store.recordWrong(q)
        }
        if (index == questions.lastIndex) {
            finishQuiz(totalCorrect)
        } else {
            index++
            selected = null
            retried = false
        }
    }

    // دکمه‌ی Back اندروید: بازگشت به صفحه‌ی والد؛ خروج فقط با دو بار Back در خانه
    BackHandler {
        if (Nav.isExitGuarded(screen)) {
            val now = System.currentTimeMillis()
            if (Nav.isExitConfirmed(lastBackAt, now)) {
                (context as? android.app.Activity)?.finish()
            } else {
                lastBackAt = now
                voice.stop()
                Toast.makeText(context, Nav.EXIT_HINT, Toast.LENGTH_SHORT).show()
            }
        } else {
            voice.stop()
            screen = Nav.parentOf(screen, mode)
        }
    }

    // چرخه‌ی عمر: خروج موتور صدا را آزاد می‌کند؛ برگشت از پس‌زمینه دوباره از «خانه» شروع می‌شود
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, store) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> voice.stop()
                Lifecycle.Event.ON_START -> {
                    lastBackAt = 0L
                    // فقط شروع سرد به خانه می‌رود؛ برگشت از پس‌زمینه (انتخابگر فایل، تماس،
                    // خاموش‌روشن شدن صفحه) وضعیت کوئیز و پیام بکاپ را از بین نمی‌برد.
                    if (!startedOnce) {
                        startedOnce = true
                        screen = Nav.initialScreen(store.hasProfiles)
                    }
                    dataVersion++
                    // اگر صدای فارسی تازه نصب شده، موتور صوتی دوباره تلاش کند.
                    voice.retry()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            voice.shutdown()
        }
    }

    // زمان‌سنج آرام حالت زمان‌دار
    LaunchedEffect(screen, timedActive) {
        if (screen == "quiz" && timedActive) {
            while (true) {
                delay(1000)
                elapsed++
            }
        }
    }

    // پشتیبان‌گیری با انتخابگر فایل خود اندروید (بدون مجوز حافظه)
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(Backup.export(kv).toByteArray(Charsets.UTF_8))
                        } ?: error("no stream")
                    }.isSuccess
                }
                backupMessage = if (ok) "پشتیبان با موفقیت ذخیره شد ✅"
                else "ذخیره‌ی پشتیبان انجام نشد. دوباره امتحان کن."
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                // خواندن محدود و خارج از ترد اصلی: فایل بزرگ‌تر از سقف، بدون خواندن کامل رد می‌شود.
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val limit = Backup.MAX_BACKUP_CHARS + 1
                            val buffer = ByteArray(limit)
                            var total = 0
                            while (total < limit) {
                                val read = input.read(buffer, total, limit - total)
                                if (read < 0) break
                                total += read
                            }
                            if (total >= limit) null else String(buffer, 0, total, Charsets.UTF_8)
                        }
                    }.getOrNull()
                }
                val imported = text != null && withContext(Dispatchers.IO) { Backup.import(kv, text) }
                backupMessage = when {
                    text == null -> "خواندن فایل ممکن نشد یا فایل بیش از حد بزرگ بود. دوباره امتحان کن."
                    imported -> {
                        refresh(); settingsVersion++
                        "پشتیبان بازگردانی شد ✅ پیشرفت‌ها برگشتند."
                    }
                    else -> "این فایل پشتیبان قهرمان ریاضی نبود یا سالم نبود."
                }
            }
        }
    }

    MaterialTheme(colorScheme = colors.toColorScheme(), typography = avanTypography()) {
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Rtl,
            LocalAvanColors provides colors,
            LocalReduceMotion provides reduceMotion,
        ) {
            ProvideSheenPhase {
            Box(Modifier.fillMaxSize()) {
              // جنگل جادویی پشت همه‌ی صفحه‌ها؛ گل‌هایش با ستاره‌های کودک بیشتر می‌شوند.
              val growth = remember(dataVersion) {
                  (store.totalStars() / ProgressRules.MAX_TOTAL_STARS.toFloat()).coerceIn(0f, 1f)
              }
              ForestScene(
                  growth = growth,
                  phase = rememberSheenPhase(),
                  modifier = Modifier.fillMaxSize(),
                  dark = dark,
              )
              // لایه‌ی عمق سه‌بعدی: کارت‌ها و دکمه‌ها با حرکت انگشت کمی تیلت می‌گیرند (بدون تغییر در منطق صفحه‌ها)
              Tilt3D(Modifier.fillMaxSize()) {
                val activeId = remember(dataVersion, screen) { store.activeId }
                val profiles = remember(dataVersion, screen) {
                    store.profileIds.map { Triple(it, store.nameOf(it), store.avatarOf(it)) }
                }

                when (screen) {
                    "welcome" -> WelcomeScreen(onContinue = { name, avatar ->
                        store.createProfile(ProgressRules.encouragementName(name), avatar)
                        refresh()
                        screen = "home"
                    })

                    "profiles" -> ProfilesScreen(
                        profiles = profiles,
                        activeId = activeId,
                        onPick = { id ->
                            store.activate(id)
                            refresh()
                            screen = "home"
                        },
                        onCreate = { n, a ->
                            store.createProfile(ProgressRules.encouragementName(n), a)
                            refresh()
                            screen = "home"
                        },
                        onDelete = { id ->
                            store.deleteProfile(id)
                            refresh()
                            if (!store.hasProfiles) screen = "welcome"
                        },
                        onBack = if (store.hasProfiles) ({ screen = "home" }) else null,
                        starsOf = { id -> store.starsOf(id) },
                        coinsOf = { id -> store.coinsOf(id) },
                    )

                    "home" -> {
                        val name = remember(dataVersion) { store.childName }
                        HomeScreen(
                            childName = name,
                            avatar = remember(dataVersion) { store.avatar },
                            coins = remember(dataVersion) { store.coins },
                            completed = remember(dataVersion) { store.completed },
                            totalStars = remember(dataVersion) { store.totalStars() },
                            wrongCount = remember(dataVersion) { store.wrongCount },
                            examUnlocked = remember(dataVersion) { store.examUnlocked },
                            examBest = remember(dataVersion) { store.examBest },
                            onTopic = { t -> startLevel(t, 1); screen = "levels" },
                            onRandom = { startRandom() },
                            onExam = { startExam() },
                            onWrongReview = { startWrongReview() },
                            onStories = { screen = "stories" },
                            onReport = { screen = "report" },
                            onSettings = { screen = "settings" },
                            onProfiles = { screen = "profiles" },
                        )
                    }

                    "levels" -> LevelsScreen(
                        topic = topic,
                        unlocked = remember(dataVersion, topic) { store.unlockedLevel(topic) },
                        starsOf = { l -> store.stars(topic, l) },
                        passedCount = remember(dataVersion, topic) { store.passedLevels(topic) },
                        onBack = { screen = "home" },
                        onStart = { l -> startLevel(topic, l) },
                    )

                    "lesson" -> LessonScreen(
                        topic = topic,
                        level = level,
                        onBack = { screen = "levels" },
                        onStart = { beginLevelQuiz() },
                    )

                    "quiz" -> {
                        if (questions.isNotEmpty()) {
                            val childName = remember(dataVersion) { store.childName }
                            QuizScreen(
                                mode = mode,
                                topic = topic,
                                level = level,
                                questions = questions,
                                index = index,
                                selected = selected,
                                correctSoFar = correctFirst,
                                childName = childName,
                                feedback = feedback,
                                timed = timedActive,
                                elapsedSec = elapsed,
                                onChoose = { onChoose(it) },
                                onRetry = {
                                    selected = null
                                    retried = true
                                },
                                onNext = { onNext() },
                                onBack = {
                                    voice.stop()
                                    screen = Nav.parentOf("quiz", mode)
                                },
                                voiceOn = voiceOn,
                                voice = voice,
                            )
                        }
                    }

                    "result" -> {
                        val r = result
                        if (r != null) {
                            ResultScreen(
                                correct = r.correct,
                                total = r.total,
                                stars = r.stars,
                                coins = remember(dataVersion) { store.coins },
                                coinsEarned = r.coinsEarned,
                                childName = remember(dataVersion) { store.childName },
                                mode = r.mode,
                                bonusCoins = r.bonus,
                                bonusLabel = r.bonusLabel,
                                newBest = r.newBest,
                                onAgain = {
                                    when (r.mode) {
                                        QuizMode.LEVEL -> beginLevelQuiz()
                                        QuizMode.RANDOM -> startRandom()
                                        QuizMode.EXAM -> startExam()
                                        QuizMode.WRONG -> {
                                            val list = store.wrongQuestions().take(12)
                                            if (list.isEmpty()) screen = "home" else {
                                                questions = list; resetQuizState(); screen = "quiz"
                                            }
                                        }
                                    }
                                },
                                onHome = { screen = "home" },
                            )
                        }
                    }

                    "stories" -> StoriesListScreen(
                        done = remember(dataVersion) { store.storiesDone() },
                        onBack = { screen = "home" },
                        onOpen = { id ->
                            storyId = id; storyPage = 0; storyPicked = null; storyDone = false; screen = "story"
                        },
                    )

                    "story" -> StoryReaderScreen(
                        story = STORIES[storyId],
                        page = storyPage,
                        picked = storyPicked,
                        done = storyDone,
                        onPage = { storyPage = it },
                        onPick = { value ->
                            if (storyPicked == null) {
                                storyPicked = value
                                val quiz = STORIES[storyId].quiz
                                if (value == quiz.answer) {
                                    feedback.onCorrect()
                                    val first = store.markStoryDone(storyId)
                                    storyDone = true
                                    refresh()
                                    if (first) { /* جایزه در markStoryDone داده شد */ }
                                } else {
                                    feedback.onWrong()
                                }
                            }
                        },
                        onRetry = { storyPicked = null },
                        onBack = { voice.stop(); screen = "stories" },
                        onHome = { voice.stop(); screen = "home" },
                        voiceOn = voiceOn,
                        voice = voice,
                        childName = remember(dataVersion) { store.childName },
                    )

                    "report" -> {
                        var editing by remember { mutableStateOf(false) }
                        ReportScreen(
                            childName = remember(dataVersion) { store.childName },
                            avatar = remember(dataVersion) { store.avatar },
                            coins = remember(dataVersion) { store.coins },
                            completed = remember(dataVersion) { store.completed },
                            totalStars = remember(dataVersion) { store.totalStars() },
                            wrongCount = remember(dataVersion) { store.wrongCount },
                            examBest = remember(dataVersion) { store.examBest },
                            examAttempts = remember(dataVersion) { store.examAttempts },
                            dataVersion = dataVersion,
                            starsOf = { t, l -> store.stars(t, l) },
                            bestOf = { t, l -> store.bestCorrect(t, l) },
                            attemptsOf = { t, l -> store.attempts(t, l) },
                            onBack = { screen = "home" },
                            onEditProfile = { editing = true },
                        )
                        if (editing) {
                            EditProfileDialog(
                                initialName = store.childName,
                                initialAvatar = store.avatar,
                                onDismiss = { editing = false },
                                onSave = { n, a ->
                                    store.renameProfile(n, a)
                                    refresh()
                                    editing = false
                                },
                            )
                        }
                    }

                    "settings" -> SettingsScreen(
                        mode = themeMode,
                        palette = themePalette,
                        soundOn = soundOn,
                        timedOn = timedOn,
                        voiceOn = voiceOn,
                        voiceStatus = voice.status,
                        voiceFemale = voice.femaleVoice,
                        reduceMotion = reduceMotion,
                        versionName = BuildConfig.VERSION_NAME,
                        updateStatus = updateStatus,
                        onMode = { store.saveThemeMode(it); settingsVersion++ },
                        onPalette = { store.saveThemePalette(it); settingsVersion++ },
                        onSound = { store.saveSoundEnabled(it); settingsVersion++ },
                        onTimed = { store.saveTimedMode(it); settingsVersion++ },
                        onVoice = {
                            store.saveVoiceEnabled(it)
                            if (!it) voice.stop()
                            settingsVersion++
                        },
                        onInstallVoice = {
                            if (!voice.installVoiceData() && !voice.openVoiceSettings()) {
                                Toast.makeText(context, "صفحه‌ی نصب صدا باز نشد؛ از تنظیمات گوشی، بخش زبان و ورودی، صدای فارسی را نصب کن.", Toast.LENGTH_LONG).show()
                            }
                        },
                        onVoiceSettings = {
                            if (!voice.openVoiceSettings()) {
                                Toast.makeText(context, "تنظیمات صدای گوشی باز نشد.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onTestVoice = {
                            voice.retry()
                            voice.speak("سلام! صدای قهرمان ریاضی آماده است.", interrupt = true)
                        },
                        onMotion = { store.saveReduceMotion(it); settingsVersion++ },
                        onProfiles = { screen = "profiles" },
                        onExport = {
                            backupMessage = ""
                            runCatching { exportLauncher.launch("ghahreman-riazi-backup.json") }
                                .onFailure { backupMessage = "انتخابگر فایل باز نشد." }
                        },
                        onImport = {
                            backupMessage = ""
                            runCatching { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
                                .onFailure { backupMessage = "انتخابگر فایل باز نشد." }
                        },
                        onCheckUpdate = {
                            updateStatus = "در حال بررسی..."
                            scope.launch {
                                val current = BuildConfig.VERSION_NAME
                                val latest = withContext(Dispatchers.IO) { UpdateChecker.fetchLatest() }
                                updateStatus = UpdateChecker.messageFor(current, latest)
                                if (latest != null && UpdateChecker.isNewer(latest.first, current)) {
                                    runCatching {
                                        context.startActivity(
                                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(latest.second))
                                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                                        )
                                    }
                                }
                            }
                        },
                        onBack = { screen = "home" },
                    )
                }

                // پیام‌های کوتاه پشتیبان‌گیری در پایین صفحه‌ی تنظیمات
                if (screen == "settings" && backupMessage.isNotBlank()) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = androidx.compose.ui.Alignment.BottomCenter,
                    ) {
                        Surface(color = colors.ink, shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                            androidx.compose.material3.Text(
                                backupMessage, color = colors.surface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
              }
            }
            }
        }
    }
}
