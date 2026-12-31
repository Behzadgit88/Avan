package ir.avan.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** تست‌های نسخه‌ی 2.0.2: دوجهته‌ی ریاضی، دستیار صوتی، ناوبری و رفع باگ ذخیره‌ی پیشرفت. */
class Vocal200Test {

    private class Mem : KeyValueStore {
        val ints = mutableMapOf<String, Int>()
        val strings = mutableMapOf<String, String>()
        override fun getInt(key: String, default: Int): Int = ints[key] ?: default
        override fun putInt(key: String, value: Int) { ints[key] = value }
        override fun getString(key: String, default: String?): String? = strings[key] ?: default
        override fun putString(key: String, value: String) { strings[key] = value }
        override fun remove(key: String) { ints.remove(key); strings.remove(key) }
        override fun all(): Map<String, Any?> = ints + strings
    }

    private val nonLatinDigits = Regex("[\\u06F0-\\u06F9\\u0660-\\u0669]")

    // ---------- Bidi ----------

    @Test
    fun `ltr wraps in isolate markers`() {
        assertEquals("\u20665 + 2 = 7\u2069", Bidi.ltr("5 + 2 = 7"))
    }

    @Test
    fun `fixMath isolates only math spans inside persian text`() {
        val out = Bidi.fixMath("جمع کن: 5 + 2 = 7 و بعد ادامه بده")
        assertTrue(out.contains("\u20665 + 2 = 7\u2069"))
        assertTrue(out.startsWith("جمع کن: "))
        assertTrue(out.endsWith(" و بعد ادامه بده"))
    }

    @Test
    fun `fixMath leaves plain persian text untouched`() {
        val plain = "سارا چند سیب دارد؟"
        assertEquals(plain, Bidi.fixMath(plain))
    }

    @Test
    fun `missing and equation render question mark in place`() {
        assertTrue(Bidi.missing("5", "+", "7").contains("\u20665  +  ؟  =  7\u2069"))
        assertTrue(Bidi.equation("2", "×", "3", "6").contains("\u20662  ×  3  =  6\u2069"))
    }

    // ---------- VoiceText ----------

    @Test
    fun `numbers become fluent persian words`() {
        assertEquals("صفر", VoiceText.number(0))
        assertEquals("هفت", VoiceText.number(7))
        assertEquals("سیزده", VoiceText.number(13))
        assertEquals("بیست و یک", VoiceText.number(21))
        assertEquals("صد", VoiceText.number(100))
        assertEquals("دویست و پنجاه و هشت", VoiceText.number(258))
        assertEquals("هزار", VoiceText.number(1000))
        assertEquals("دو هزار", VoiceText.number(2000))
        assertEquals("نه هزار و نهصد و نود و نه", VoiceText.number(9999))
    }

    @Test
    fun `digits in word problems are spelled out`() {
        val s = VoiceText.digitsToWords("سارا 5 مداد داشت و 2 مداد دیگر گرفت.")
        assertEquals("سارا پنج مداد داشت و دو مداد دیگر گرفت.", s)
        assertFalse(nonLatinDigits.containsMatchIn(s))
    }

    @Test
    fun `operators are read in persian`() {
        assertEquals("به‌اضافهٔ", VoiceText.operatorWord("+"))
        assertEquals("منهای", VoiceText.operatorWord("-"))
        assertEquals("ضربدر", VoiceText.operatorWord("×"))
    }

    @Test
    fun `speakable questions cover direct missing and word kinds`() {
        val direct = Question(Topic.ADD, 1, QuestionKind.DIRECT, 5, 2)
        assertTrue(VoiceText.speakableQuestion(direct).contains("پنج به‌اضافهٔ دو"))
        assertTrue(VoiceText.speakableQuestion(direct).endsWith("مساوی چه عددی می‌شود؟"))

        val missing = Question(Topic.ADD, 1, QuestionKind.MISSING, 4, 5)
        val m = VoiceText.speakableQuestion(missing)
        assertTrue(m.contains("چهار به‌اضافهٔ چند"))
        assertFalse(m.any { it.isDigit() })

        val word = Question(Topic.MUL, 3, QuestionKind.WORD, 3, 4, template = 0)
        val w = VoiceText.speakableQuestion(word)
        assertFalse("رقم در سؤال کلامی: $w", w.any { it.isDigit() })
        assertTrue(w.endsWith("؟"))
    }

    @Test
    fun `spoken questions never contain bare digits for a wide sample`() {
        val rnd = Random(5)
        for (t in Topic.entries) {
            repeat(40) {
                val q = MathEngine.makeQuestion(t, 1 + it % 50, rnd)
                val spoken = VoiceText.speakableQuestion(q)
                assertFalse("رقم در: $spoken", spoken.any { it.isDigit() })
                assertTrue(spoken.isNotBlank())
            }
        }
    }

    @Test
    fun `feedback speech praises correct and encourages after wrong`() {
        val ok = VoiceText.speakableFeedback(true, 7, "آوا")
        assertTrue(ok.contains("آفرین"))
        assertTrue(ok.contains("جواب درست بود"))
        val no = VoiceText.speakableFeedback(false, 9, "آوا")
        assertTrue(no.contains("دوباره تلاش کن"))
        // بازخورد صوتی نباید جواب درست را پیش از تلاش دوباره لو بدهد
        assertFalse(no.contains("نه"))
        assertFalse(no.any { it.isDigit() })
    }

    @Test
    fun `story question speech has no digits`() {
        val q = STORIES.first().quiz
        val s = VoiceText.speakableStoryQuestion(q)
        assertFalse("رقم در: $s", s.any { it.isDigit() })
    }

    // ---------- Nav ----------

    @Test
    fun `start screen is home when profiles exist and welcome on first run`() {
        assertEquals("home", Nav.initialScreen(true))
        assertEquals("welcome", Nav.initialScreen(false))
    }

    @Test
    fun `back goes to parent screen`() {
        assertEquals("levels", Nav.parentOf("quiz", QuizMode.LEVEL))
        assertEquals("home", Nav.parentOf("quiz", QuizMode.RANDOM))
        assertEquals("levels", Nav.parentOf("lesson", QuizMode.LEVEL))
        assertEquals("stories", Nav.parentOf("story", QuizMode.LEVEL))
        assertEquals("home", Nav.parentOf("stories", QuizMode.LEVEL))
        assertEquals("home", Nav.parentOf("settings", QuizMode.LEVEL))
    }

    @Test
    fun `double back exits only within two seconds on home`() {
        assertTrue(Nav.isExitGuarded("home"))
        assertTrue(Nav.isExitGuarded("welcome"))
        assertFalse(Nav.isExitGuarded("levels"))
        assertFalse(Nav.isExitConfirmed(0L, 1000L))
        assertTrue(Nav.isExitConfirmed(1000L, 1500L))
        assertTrue(Nav.isExitConfirmed(1000L, 3000L))
        assertFalse(Nav.isExitConfirmed(1000L, 3001L))
    }

    @Test
    fun `exit hint is the agreed persian message`() {
        assertEquals("برای خروج دوباره بزن", Nav.EXIT_HINT)
    }

    // ---------- Progress persistence fix ----------

    @Test
    fun `passing a level keeps the next level unlocked even if stars are later lost`() {
        val kv = Mem()
        val store = ProgressStore(kv)
        store.createProfile("آوا")
        assertEquals(1, store.unlockedLevel(Topic.ADD))

        store.recordExercise(Topic.ADD, 1, 5, 5)
        assertEquals(2, store.unlockedLevel(Topic.ADD))
        assertEquals(2, kv.getInt("p1/unlocked_ADD", 1))

        // شبیه‌سازی پاک شدن ستاره‌ها: قفل نباید برگردد
        kv.putInt("p1/stars_ADD_1", 0)
        assertEquals("مرحله‌ی بازشده نباید دوباره قفل شود", 2, store.unlockedLevel(Topic.ADD))
    }

    @Test
    fun `failing a level does not unlock the next one`() {
        val kv = Mem()
        val store = ProgressStore(kv)
        store.createProfile("آوا")
        store.recordExercise(Topic.ADD, 1, 1, 8)
        assertEquals(1, store.unlockedLevel(Topic.ADD))
    }

    @Test
    fun `every passed level advances unlock chain`() {
        val kv = Mem()
        val store = ProgressStore(kv)
        store.createProfile("آوا")
        for (l in 1..45) store.recordExercise(Topic.MUL, l, 5, 5)
        assertEquals(46, store.unlockedLevel(Topic.MUL))
        assertEquals(46, kv.getInt("p1/unlocked_MUL", 1))
    }

    @Test
    fun `voice and motion settings default on voice and off motion and persist`() {
        val kv = Mem()
        val store = ProgressStore(kv)
        assertTrue(store.voiceEnabled)
        assertFalse(store.reduceMotion)
        store.saveVoiceEnabled(false)
        store.saveReduceMotion(true)
        assertFalse(store.voiceEnabled)
        assertTrue(store.reduceMotion)
        assertEquals("voice_on", ProgressStore.KEY_VOICE)
    }

    @Test
    fun `locale choice prefers fa-IR then fa then installable missing data`() {
        // ثابت‌های TextToSpeech: آماده 0 و بالاتر، داده نیست -1، پشتیبانی نمی‌شود -2
        assertEquals(0, VoiceText.localeChoice(1, 0))
        assertEquals(1, VoiceText.localeChoice(-2, 0))
        assertEquals(1, VoiceText.localeChoice(-1, 0))
        assertEquals(-1, VoiceText.localeChoice(-1, -2))
        assertEquals(-1, VoiceText.localeChoice(-2, -1))
        assertEquals(-2, VoiceText.localeChoice(-2, -2))
        assertTrue(VoiceText.engineHint(VoiceStatus.NEEDS_INSTALL, false).contains("نصب"))
        assertTrue(VoiceText.engineHint(VoiceStatus.UNAVAILABLE, false).contains("تنظیمات صدای گوشی"))
    }
}
