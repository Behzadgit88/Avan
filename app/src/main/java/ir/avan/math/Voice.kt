package ir.avan.math

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** وضعیت موتور صوتی گوشی برای نمایش راهنما در تنظیمات. */
enum class VoiceStatus { LOADING, READY, UNAVAILABLE }

/**
 * متن‌های خواندنی دستیار صوتی: همه‌چیز به واژه‌ی فارسی روان و بدون رقم انگلیسی.
 * مثال: «پنج به‌اضافهٔ دو مساوی چه عددی می‌شود؟»
 */
object VoiceText {
    private val ONES = listOf("صفر", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه")
    private val TEENS = listOf("ده", "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده")
    private val TENS = listOf("", "", "بیست", "سی", "چهل", "پنجاه", "شصت", "هفتاد", "هشتاد", "نود")
    private val HUNDREDS = listOf("", "صد", "دویست", "سیصد", "چهارصد", "پانصد", "ششصد", "هفتصد", "هشتصد", "نهصد")

    /** عدد 0 تا 9999 را به واژه‌ی فارسی خوانا تبدیل می‌کند؛ مثال: 258 → «دویست و پنجاه و هشت». */
    fun number(n: Int): String {
        if (n < 0) return "منفی " + number(-n)
        if (n == 0) return ONES[0]
        if (n < 10) return ONES[n]
        if (n < 20) return TEENS[n - 10]
        if (n < 100) {
            val t = n / 10
            val o = n % 10
            return if (o == 0) TENS[t] else TENS[t] + " و " + ONES[o]
        }
        if (n < 1000) {
            val h = n / 100
            val rest = n % 100
            return if (rest == 0) HUNDREDS[h] else HUNDREDS[h] + " و " + number(rest)
        }
        if (n < 10000) {
            val th = n / 1000
            val rest = n % 1000
            val head = if (th == 1) "هزار" else ONES[th] + " هزار"
            return if (rest == 0) head else head + " و " + number(rest)
        }
        return n.toString().map { " " + ONES[it - '0'] + " " }.joinToString("").trim()
    }

    /** واژه‌ی فارسی هر عملگر برای خواندن روان. */
    fun operatorWord(symbol: String): String = when (symbol) {
        "+" -> "به‌اضافهٔ"
        "-", "−" -> "منهای"
        "×" -> "ضربدر"
        "÷" -> "تقسیم بر"
        else -> "با"
    }

    private val digitRun = Regex("\\d+")

    /** همه‌ی عددهای انگلیسی داخل یک جمله را به واژه‌ی فارسی تبدیل می‌کند. */
    fun digitsToWords(s: String): String = digitRun.replace(s) { m ->
        val next = s.getOrNull(m.range.last + 1)
        val glue = if (next != null && next.isLetter()) "\u200c" else ""
        number(m.value.toIntOrNull() ?: 0) + glue
    }

    /** سؤال‌ها: مستقیم، جای خالی و مسئله‌های کلامی، همه به فارسی روان. */
    fun speakableQuestion(q: Question): String = when (q.kind) {
        QuestionKind.DIRECT -> "${number(q.a)} ${operatorWord(q.topic.symbol)} ${number(q.b)} مساوی چه عددی می‌شود؟"
        QuestionKind.MISSING -> "${number(q.a)} ${operatorWord(q.topic.symbol)} چند مساوی ${number(q.result)} می‌شود؟"
        QuestionKind.WORD -> digitsToWords(q.prompt)
    }

    /** سؤال پایانی قصه‌ها. */
    fun speakableStoryQuestion(quiz: StoryQuiz, childName: String = ""): String =
        digitsToWords(quiz.promptFor(childName))

    /** بازخورد درست/غلط با نام کودک. */
    fun speakableFeedback(correct: Boolean, answer: Int, childName: String): String =
        if (correct) "آفرین ${ProgressRules.encouragementName(childName)}! جواب درست بود."
        else "اشکالی نداره ${ProgressRules.encouragementName(childName)}. با راهنما دوباره تلاش کن، حتماً پیداش می‌کنی."

    /** متن راهنمای تنظیمات بر اساس وضعیت موتور گوشی. */
    fun engineHint(status: VoiceStatus, femaleVoice: Boolean): String = when (status) {
        VoiceStatus.LOADING -> "موتور صوتی گوشی در حال آماده شدن است..."
        VoiceStatus.READY ->
            if (femaleVoice) "موتور صوتی گوشی آماده است و صدای دخترانه‌ی فارسی خوانده می‌شود."
            else "موتور صوتی گوشی فارسی را می‌خواند، ولی صدای دخترانه‌ی فارسی ندارد؛ صدای پیش‌فرض موتور استفاده می‌شود. برای صدای دخترانه می‌توانی موتور فارسی گوگل (Google Speech Services) یا موتور فارسی دارای صدای زن را نصب کنی."
        VoiceStatus.UNAVAILABLE -> "موتور صوتی گوشی فارسی را پشتیبانی نمی‌کند. برنامه کرش نمی‌کند و فقط بی‌صدا می‌ماند. برای فعال شدن صدا، موتور TTS فارسی (مثل Google Speech Services با زبان فارسی یا موتور فارسی دیگر) را در تنظیمات گوشی، بخش زبان و ورودی > خروجی متن‌به‌گفتار نصب و انتخاب کن."
    }
}

/**
 * دستیار صوتی آفلاین با موتور TextToSpeech خود اندروید.
 * اولویت با صدای دخترانه‌ی فارسی است؛ اگر موتور گوشی نداشت، بی‌صدا و بدون کرش کار می‌کند.
 */
class VoiceSpeaker(context: Context) {
    private val app: Context = context.applicationContext
    private var engine: TextToSpeech? = null
    var status: VoiceStatus by mutableStateOf(VoiceStatus.LOADING)
        private set
    var femaleVoice: Boolean by mutableStateOf(false)
        private set
    private var counter = 0
    private var pending: String? = null

    init {
        engine = TextToSpeech(app) { code ->
            if (code == TextToSpeech.SUCCESS) configure() else status = VoiceStatus.UNAVAILABLE
        }
    }

    private fun configure() {
        val t = engine ?: return
        val locale = Locale("fa", "IR")
        val avail = runCatching { t.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (avail < TextToSpeech.LANG_AVAILABLE) {
            status = VoiceStatus.UNAVAILABLE
            return
        }
        runCatching { t.language = locale }
        pickVoice(t)?.let { v -> runCatching { t.voice = v } }
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {}
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {}
            override fun onError(utteranceId: String?, errorCode: Int) {}
        })
        status = VoiceStatus.READY
        pending?.let { txt -> pending = null; speakNow(txt) }
    }

    /** انتخاب صدای زنانه‌ی فارسی اگر موتور گوشی داشته باشد. */
    private fun pickVoice(t: TextToSpeech): Voice? {
        val all = runCatching { t.voices }.getOrNull()?.toList() ?: return null
        val persian = all.filter { it.locale != null && it.locale.language.equals("fa", ignoreCase = true) }
        if (persian.isEmpty()) return null
        val hints = listOf("female", "woman", "sara", "sahar", "nazanin", "maryam", "mahsa", "dilara", "farsi female", "fateme", "zahra", "laleh", "parisa", "ariana")
        val female = persian.filter { v -> hints.any { v.name.lowercase().contains(it) } }
        val best = female.maxByOrNull { it.quality }
        if (best != null) {
            femaleVoice = true
            return best
        }
        return persian.maxByOrNull { it.quality }
    }

    /** خواندن متن؛ اگر موتور هنوز آماده نیست، آخرین متن نگه داشته می‌شود. */
    fun speak(text: String, interrupt: Boolean = true) {
        if (text.isBlank()) return
        when (status) {
            VoiceStatus.READY -> speakNow(text, interrupt)
            VoiceStatus.LOADING -> pending = text
            VoiceStatus.UNAVAILABLE -> {}
        }
    }

    private fun speakNow(text: String, interrupt: Boolean = true) {
        val t = engine ?: return
        val mode = if (interrupt) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        runCatching { t.speak(text, mode, null, "avan-voice-${counter++}") }
    }

    fun stop() {
        pending = null
        runCatching { engine?.stop() }
    }

    /** آزادسازی موتور وقتی برنامه بسته می‌شود. */
    fun shutdown() {
        pending = null
        runCatching { engine?.stop(); engine?.shutdown() }
        engine = null
    }
}
