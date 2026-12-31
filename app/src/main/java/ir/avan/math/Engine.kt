package ir.avan.math

import kotlin.random.Random

/** درس‌های برنامه: جمع، تفریق و ضرب. هر درس یک «راه در جنگل» با 50 مرحله دارد. */
enum class Topic(val title: String, val emoji: String, val symbol: String, val trail: String) {
    ADD("جمع", "➕", "+", "راه جنگلی جمع"),
    SUB("تفریق", "➖", "−", "راه جنگلی تفریق"),
    MUL("ضرب", "✖", "×", "راه جنگلی ضرب"),
}

enum class QuestionKind { DIRECT, MISSING, WORD }

/**
 * یک سؤال چهارگزینه‌ای. متن سؤال از روی مقادیر ساخته می‌شود تا ذخیره و بازسازی آن دقیق باشد.
 * همه‌ی عددها با رقم‌های انگلیسی (0-9) نمایش داده می‌شوند.
 */
data class Question(
    val topic: Topic,
    val level: Int,
    val kind: QuestionKind,
    val a: Int,
    val b: Int,
    val template: Int = 0,
    val nameIdx: Int = 0,
) {
    /** حاصل عملیات (جواب واقعی مسئله). */
    val result: Int
        get() = when (topic) {
            Topic.ADD -> a + b
            Topic.SUB -> a - b
            Topic.MUL -> a * b
        }

    /** عددی که بچه باید به‌عنوان گزینه‌ی درست انتخاب کند. */
    val answer: Int
        get() = if (kind == QuestionKind.MISSING) b else result

    val symbol: String get() = topic.symbol

    /** معادله‌ی کامل و درست، برای نمایش بعد از پاسخ یا در مرور. */
    val equation: String get() = "$a ${topic.symbol} $b = $result"

    val prompt: String
        get() = when (kind) {
            QuestionKind.DIRECT -> "$a ${topic.symbol} $b = ?"
            QuestionKind.MISSING -> "$a ${topic.symbol} ? = $result"
            QuestionKind.WORD -> WordProblems.text(topic, a, b, template, nameIdx)
        }

    /** شناسه‌ی یکتا برای ذخیره در فهرست اشتباه‌ها. */
    val id: String get() = "${topic.name}|$level|${kind.name}|$a|$b|$template|$nameIdx"

    /** بازسازی سؤال از شناسه‌ی ذخیره‌شده. */
    companion object {
        fun fromId(id: String): Question? {
            val p = id.split("|")
            if (p.size != 7) return null
            val topic = Topic.entries.firstOrNull { it.name == p[0] } ?: return null
            val level = p[1].toIntOrNull() ?: return null
            val kind = QuestionKind.entries.firstOrNull { it.name == p[2] } ?: return null
            val a = p[3].toIntOrNull() ?: return null
            val b = p[4].toIntOrNull() ?: return null
            val template = p[5].toIntOrNull() ?: return null
            val nameIdx = p[6].toIntOrNull() ?: return null
            return Question(topic, level, kind, a, b, template, nameIdx)
        }
    }
}

/** متن مسئله‌های کلامی (با رقم‌های انگلیسی). */
object WordProblems {
    val names = listOf("دارا", "سارا", "علی", "نیلوفر", "رضا", "مریم", "امیر", "زهرا", "حسین", "فاطمه")
    private val objects = listOf("مداد", "سیب", "بادکنک", "شکلات", "توپ", "کتاب", "گل")

    fun templateCount(topic: Topic): Int = 2

    fun text(topic: Topic, a: Int, b: Int, template: Int, nameIdx: Int): String {
        val name = names[nameIdx.mod(names.size)]
        val obj = objects[(a + b + template + nameIdx).mod(objects.size)]
        return when (topic) {
            Topic.ADD -> when (template.mod(2)) {
                0 -> "$name $a $obj داشت و $b $obj دیگر هم گرفت. حالا روی هم چند $obj دارد؟"
                else -> "در یک جعبه $a $obj و در جعبه‌ی دیگر $b $obj است. در هر دو جعبه روی هم چند $obj هست؟"
            }
            Topic.SUB -> when (template.mod(2)) {
                0 -> "$name $a $obj داشت. $b $obj را به دوستش داد. حالا چند $obj برایش مانده است؟"
                else -> "در کلاس $a $obj بود. بچه‌ها $b $obj را استفاده کردند. چند $obj باقی مانده است؟"
            }
            Topic.MUL -> when (template.mod(2)) {
                0 -> "$name $a سبد دارد و در هر سبد $b $obj است. روی هم چند $obj دارد؟"
                else -> "هر بسته $b $obj دارد. $name $a بسته خریده است. چند $obj دارد؟"
            }
        }
    }
}

/** تولید سؤال‌های ریاضی با درجه‌ی سختی متناسب با شماره‌ی مرحله (1 تا 50). */
object MathEngine {
    const val LEVELS_PER_TOPIC = 50
    const val OPTION_COUNT = 4

    /** تعداد سؤال هر مرحله: با بالا رفتن مرحله بیشتر می‌شود. */
    fun questionsForLevel(level: Int): Int = when {
        level <= 10 -> 5
        level <= 25 -> 6
        level <= 40 -> 7
        else -> 8
    }

    /** یک سؤال تصادفی در سطح مرحله‌ی مشخص (بدون تضمین یکتایی). */
    fun makeQuestion(topic: Topic, level: Int, random: Random = Random.Default): Question {
        val lvl = level.coerceIn(1, LEVELS_PER_TOPIC)
        val kind = chooseKind(topic, lvl, random)
        val (a, b) = pair(topic, lvl, random)
        val template = if (kind == QuestionKind.WORD) random.nextInt(WordProblems.templateCount(topic)) else 0
        val nameIdx = if (kind == QuestionKind.WORD) random.nextInt(WordProblems.names.size) else 0
        return Question(topic, lvl, kind, a, b, template, nameIdx)
    }

    /** سؤال‌های یک مرحله؛ همه یکتا هستند و هیچ‌کدام تکراری نیست. */
    fun makeQuestions(
        topic: Topic,
        level: Int,
        count: Int = questionsForLevel(level),
        random: Random = Random.Default,
    ): List<Question> {
        val out = LinkedHashMap<String, Question>()
        var guard = 0
        while (out.size < count && guard++ < count * 60) {
            val q = makeQuestion(topic, level, random)
            out.putIfAbsent(q.id, q)
        }
        // اگر به هر دلیلی به تعداد کافی سؤال یکتا نرسیدیم، بقیه را مستقیم می‌سازیم.
        while (out.size < count) {
            val q = makeQuestion(topic, level, random)
            out[q.id + "|" + out.size] = q
        }
        return out.values.toList()
    }

    fun chooseKind(topic: Topic, level: Int, random: Random): QuestionKind {
        if (level < 5) return QuestionKind.DIRECT
        val roll = random.nextInt(100)
        val wordFrom = when (topic) {
            Topic.ADD, Topic.SUB -> 9
            Topic.MUL -> 21
        }
        return when {
            level >= wordFrom && roll < 30 -> QuestionKind.WORD
            roll < 55 -> QuestionKind.MISSING
            else -> QuestionKind.DIRECT
        }
    }

    /** جفت عدد (a, b) مناسب مرحله؛ در تفریق همیشه a بزرگ‌تر یا مساوی b است. */
    fun pair(topic: Topic, level: Int, random: Random): Pair<Int, Int> {
        val lvl = level.coerceIn(1, LEVELS_PER_TOPIC)
        return when (topic) {
            Topic.ADD -> addPair(lvl, random)
            Topic.SUB -> subPair(lvl, random)
            Topic.MUL -> mulPair(lvl, random)
        }
    }

    private fun addPair(level: Int, r: Random): Pair<Int, Int> = when (level) {
        in 1..4 -> { // یک‌رقمی، حاصل تا 10
            val a = r.nextInt(1, 9)
            val b = r.nextInt(1, 10 - a)
            a to b
        }
        in 5..8 -> { // یک‌رقمی با رد شدن از 10 (حاصل 11 تا 18)
            val a = r.nextInt(2, 10)
            val b = r.nextInt(11 - a, 10)
            a to b
        }
        in 9..14 -> { // دورقمی + یک‌رقمی بدون انتقال
            val tens = r.nextInt(1, 9)
            val ones = r.nextInt(0, 9)
            val b = r.nextInt(1, 9 - ones + 1)
            (tens * 10 + ones) to b
        }
        in 15..20 -> { // دورقمی + یک‌رقمی با انتقال
            val tens = r.nextInt(1, 9)
            val ones = r.nextInt(2, 10)
            val b = r.nextInt(10 - ones, 10)
            (tens * 10 + ones) to b
        }
        in 21..26 -> { // دورقمی + دورقمی بدون انتقال
            val a1 = r.nextInt(1, 9); val a0 = r.nextInt(0, 9)
            val b1 = r.nextInt(1, 10 - a1); val b0 = r.nextInt(1, 10 - a0)
            (a1 * 10 + a0) to (b1 * 10 + b0)
        }
        in 27..32 -> { // دورقمی + دورقمی با انتقال از یکان‌ها
            val a1 = r.nextInt(1, 8); val a0 = r.nextInt(2, 10)
            val b1 = r.nextInt(1, 9); val b0 = r.nextInt(10 - a0, 10)
            (a1 * 10 + a0) to (b1 * 10 + b0)
        }
        in 33..38 -> { // سه‌رقمی + دورقمی
            val a = r.nextInt(100, 900)
            val b = r.nextInt(10, 99)
            a to b
        }
        in 39..44 -> { // سه‌رقمی + سه‌رقمی (حاصل کمتر از 1000)
            val a = r.nextInt(100, 899)
            val b = r.nextInt(100, 1000 - a)
            a to b
        }
        else -> { // جمع اعداد بزرگ‌تر
            val a = r.nextInt(100, 700)
            val b = r.nextInt(120, 300)
            a to b
        }
    }

    private fun subPair(level: Int, r: Random): Pair<Int, Int> = when (level) {
        in 1..4 -> { // یک‌رقمی
            val a = r.nextInt(2, 10)
            val b = r.nextInt(1, a)
            a to b
        }
        in 5..8 -> { // از 11 تا 18 منهای یک‌رقمی
            val a = r.nextInt(11, 19)
            val b = r.nextInt(1, 10)
            a to b
        }
        in 9..14 -> { // دورقمی − یک‌رقمی بدون قرض
            val tens = r.nextInt(2, 10)
            val ones = r.nextInt(1, 10)
            val b = r.nextInt(1, ones + 1)
            (tens * 10 + ones) to b
        }
        in 15..20 -> { // دورقمی − یک‌رقمی با قرض
            val tens = r.nextInt(2, 10)
            val ones = r.nextInt(0, 9)
            val b = r.nextInt(ones + 1, 10)
            (tens * 10 + ones) to b
        }
        in 21..26 -> { // دورقمی − دورقمی بدون قرض
            val a1 = r.nextInt(2, 10); val a0 = r.nextInt(0, 10)
            val b1 = r.nextInt(1, a1); val b0 = r.nextInt(0, a0 + 1)
            (a1 * 10 + a0) to (b1 * 10 + b0)
        }
        in 27..32 -> { // دورقمی − دورقمی با قرض
            val a1 = r.nextInt(2, 10); val a0 = r.nextInt(0, 9)
            val b1 = r.nextInt(1, a1)
            // اگر b0 از a0 بزرگ‌تر باشد باید از دهگان قرض گرفته شود
            val b0 = r.nextInt(a0 + 1, 10)
            val a = a1 * 10 + a0
            val b = b1 * 10 + b0
            if (a > b) a to b else a to r.nextInt(1, a)
        }
        in 33..38 -> { // سه‌رقمی − دورقمی
            val a = r.nextInt(100, 900)
            val b = r.nextInt(10, 99)
            a to b
        }
        in 39..44 -> { // سه‌رقمی − سه‌رقمی
            val a = r.nextInt(200, 990)
            val b = r.nextInt(100, a)
            a to b
        }
        else -> { // اعداد بزرگ‌تر
            val a = r.nextInt(300, 900)
            val b = r.nextInt(100, a)
            a to b
        }
    }

    private fun mulPair(level: Int, r: Random): Pair<Int, Int> = when (level) {
        in 1..4 -> { // شروع ضرب: گروه‌های 2 تا 4 تایی
            val a = r.nextInt(2, 5)
            val b = r.nextInt(2, 11)
            a to b
        }
        in 5..8 -> { // جدول 2 تا 5
            r.nextInt(2, 6) to r.nextInt(2, 11)
        }
        in 9..12 -> { // جدول 6 و 7
            r.nextInt(6, 8) to r.nextInt(2, 11)
        }
        in 13..16 -> { // جدول 8 و 9
            r.nextInt(8, 10) to r.nextInt(2, 11)
        }
        in 17..20 -> { // جدول 10 و ضرب‌های آسان
            if (r.nextBoolean()) 10 to r.nextInt(2, 11) else r.nextInt(2, 11) to 10
        }
        in 21..30 -> { // تمرین همه‌ی جدول‌ها 1 تا 10
            r.nextInt(2, 11) to r.nextInt(2, 11)
        }
        in 31..38 -> { // دورقمی × یک‌رقمی (عددهای کوچک‌تر)
            r.nextInt(11, 40) to r.nextInt(2, 6)
        }
        in 39..44 -> { // دورقمی × یک‌رقمی
            r.nextInt(11, 50) to r.nextInt(2, 10)
        }
        else -> { // ترکیبی: جدول‌ها و دورقمی × یک‌رقمی
            if (r.nextBoolean()) r.nextInt(2, 11) to r.nextInt(2, 11) else r.nextInt(11, 50) to r.nextInt(2, 10)
        }
    }

    /**
     * چهار گزینه‌ی یکتا و نامنفی که پاسخ درست حتماً یکی از آن‌هاست.
     * گزینه‌های انحرافی نزدیک به جواب انتخاب می‌شوند تا انتخاب سخت‌تر و آموزنده‌تر باشد.
     */
    fun makeOptions(question: Question, random: Random = Random.Default): List<Int> {
        val answer = question.answer
        val candidates = LinkedHashSet<Int>()
        for (delta in intArrayOf(1, -1, 2, -2, 10, -10)) {
            val v = answer + delta
            if (v >= 0 && v != answer) candidates.add(v)
        }
        when (question.topic) {
            Topic.MUL -> {
                val a = question.a
                val b = if (question.kind == QuestionKind.MISSING) question.b else question.b
                for (v in listOf(answer + a, answer - a, answer + b, answer - b)) {
                    if (v >= 0 && v != answer) candidates.add(v)
                }
            }
            else -> {
                for (v in listOf(answer + 3, answer - 3)) {
                    if (v >= 0 && v != answer) candidates.add(v)
                }
            }
        }
        val pool = candidates.filter { it != answer }.shuffled(random)
        val picked = ArrayList<Int>(OPTION_COUNT)
        picked.add(answer)
        for (v in pool) {
            if (picked.size >= OPTION_COUNT) break
            if (v !in picked) picked.add(v)
        }
        var extra = 1
        while (picked.size < OPTION_COUNT) {
            val v = answer + extra + 3
            if (v !in picked) picked.add(v)
            extra++
        }
        return picked.shuffled(random)
    }

    /** آیا این اعداد برای یک سؤال مستقیم در سطح مرحله‌ی داده‌شده معتبرند؟ (تفریق منفی نه، ضرب در محدوده‌ی جدول) */
    fun validDirect(topic: Topic, level: Int, a: Int, b: Int): Boolean {
        if (a < 1 || b < 1) return false
        return when (topic) {
            Topic.ADD -> a + b <= 999
            Topic.SUB -> a - b >= 0 && a <= 999
            // ضرب: هم جدول‌های 1 تا 10 و هم دورقمی × یک‌رقمی (مثل 36 × 5) در برنامه‌ی پایه‌ی سوم هست
            Topic.MUL -> (a <= 10 && b <= 10) || (a in 11..49 && b in 1..9)
        }
    }

    /**
     * سؤال‌های یک مرحله به‌همراه سؤال‌های مرور فاصله‌دار.
     * سؤال‌های مرور در انتهای فهرست نیستند؛ بین سؤال‌های تازه پخش می‌شوند تا طبیعی باشد.
     */
    fun makeLevelQuestions(
        topic: Topic,
        level: Int,
        review: List<Question>,
        random: Random = Random.Default,
    ): List<Question> {
        val fresh = makeQuestions(topic, level, questionsForLevel(level), random).toMutableList()
        val result = ArrayList<Question>(fresh.size + review.size)
        val merged = ArrayList<Question>()
        merged.addAll(fresh)
        for (q in review) {
            val pos = if (merged.size <= 2) merged.size else random.nextInt(1, merged.size)
            merged.add(pos.coerceAtMost(merged.size), q)
        }
        result.addAll(merged.distinctBy { it.id })
        return result
    }

    /** چند سؤال ترکیبی از درس‌ها و مرحله‌های بازشده (برای تمرین تصادفی و آزمون). */
    fun makeMixed(
        unlocked: Map<Topic, Int>,
        count: Int,
        random: Random = Random.Default,
    ): List<Question> {
        val available = Topic.entries.filter { (unlocked[it] ?: 1) >= 1 }
        val out = LinkedHashMap<String, Question>()
        var guard = 0
        while (out.size < count && guard++ < count * 80) {
            val topic = available[random.nextInt(available.size)]
            val maxLevel = (unlocked[topic] ?: 1).coerceIn(1, LEVELS_PER_TOPIC)
            val level = random.nextInt(1, maxLevel + 1)
            val q = makeQuestion(topic, level, random)
            out.putIfAbsent(q.id, q)
        }
        var i = 0
        while (out.size < count) {
            val topic = available[i % available.size]
            val maxLevel = (unlocked[topic] ?: 1).coerceIn(1, LEVELS_PER_TOPIC)
            val q = makeQuestion(topic, random.nextInt(1, maxLevel + 1), random)
            out[q.id + "#" + i] = q
            i++
        }
        return out.values.toList().shuffled(random)
    }
}

/** راهنمای دوستانه‌ی هر سؤال؛ وقتی بچه اشتباه می‌کند بدون سرزنش راه درست را نشان می‌دهد. */
object Hints {
    fun forQuestion(q: Question): String = when (q.topic) {
        Topic.ADD -> "از ${q.a} شروع کن و ${q.b} تا جلو برو؛ یا اول تا 10 کامل کن."
        Topic.SUB -> "از ${q.a} شروع کن و ${q.b} تا عقب بیا؛ یا اول تا 10 برگرد."
        Topic.MUL -> "${q.a} گروه ${q.b}تایی یعنی ${q.a} بار ${q.b} را با هم جمع کنی؛ می‌توانی ردیف‌های باغ را بشماری."
    }

    /** با توجه به نوع سؤال (جای خالی) راهنما را دقیق‌تر می‌کند. */
    fun detailed(q: Question): String = when (q.kind) {
                QuestionKind.MISSING -> when (q.topic) {
            Topic.ADD -> "از ${q.a} تا ${q.result} چند قدم جلو می‌رویم؟ همان عدد جای خالی است."
            Topic.SUB -> "از ${q.a} تا ${q.result} چند قدم عقب می‌آییم؟ همان عدد جای خالی است."
            Topic.MUL -> "${q.a} گروه چندتایی می‌شود ${q.result}؟ با شمردن دسته‌ها پیدایش کن."
        }
        QuestionKind.WORD -> "اول عددهای مسئله را پیدا کن: ${q.a} و ${q.b}. بعد ببین جمع لازم است، تفریق یا ضرب. ${forQuestion(q)}"
        QuestionKind.DIRECT -> forQuestion(q)
    }
}

/** قواعد ستاره، سکه، قبولی و آزمون. */
object ProgressRules {
    const val STARS_PER_LEVEL = 3
    const val MAX_TOTAL_STARS = 3 * MathEngine.LEVELS_PER_TOPIC * STARS_PER_LEVEL // 450
    const val COINS_PER_CORRECT = 2
    const val EXAM_QUESTIONS = 10
    const val RANDOM_QUESTIONS = 8
    const val STORY_REWARD_COINS = 5
    const val PASS_PERCENT = 70
    const val DEFAULT_NAME = "قهرمان"

    /** 3 ستاره: دست‌کم 90٪ درست، 2 ستاره: 70٪، 1 ستاره: 50٪، کمتر: بدون ستاره. */
    fun starsFor(correct: Int, total: Int): Int {
        if (total <= 0 || correct <= 0) return 0
        val c = correct.coerceAtMost(total)
        return when {
            c * 100 >= total * 90 -> 3
            c * 100 >= total * 70 -> 2
            c * 100 >= total * 50 -> 1
            else -> 0
        }
    }

    /** شرط عبور از مرحله و باز شدن مرحله‌ی بعد: کسب دست‌کم یک ستاره (نیمی از جواب‌ها درست). */
    fun isPassed(stars: Int): Boolean = stars >= 1

    fun bestStars(old: Int, new: Int): Int = maxOf(old, new)

    fun coinsFor(correct: Int): Int = correct.coerceAtLeast(0) * COINS_PER_CORRECT

    fun percentOf(correct: Int, total: Int): Int = if (total <= 0) 0 else (correct * 100f / total).toInt()

    fun examPassed(percent: Int): Boolean = percent >= PASS_PERCENT

    fun encouragementName(entered: String?): String {
        val clean = entered?.trim().orEmpty().take(20)
        return clean.ifBlank { DEFAULT_NAME }
    }

    /** امتیاز سرعت در حالت زمان‌دار (فقط تشویق؛ هیچ جریمه‌ای ندارد). */
    fun speedBonus(totalSeconds: Int, questions: Int): Int {
        if (questions <= 0) return 0
        val avg = totalSeconds.toFloat() / questions
        return when {
            avg <= 8f -> 6
            avg <= 14f -> 3
            avg <= 20f -> 1
            else -> 0
        }
    }

    fun speedLabel(totalSeconds: Int, questions: Int): String = when (speedBonus(totalSeconds, questions)) {
        6 -> "برق‌آسا ⚡"
        3 -> "سریع 🚀"
        1 -> "خوب 👏"
        else -> "با دقت 🧠"
    }

    fun greeting(entered: String?): String = "سلام ${encouragementName(entered)}!"
    fun praise(entered: String?): String = "آفرین، ${encouragementName(entered)}!"
    fun resultMessage(entered: String?, correct: Int, total: Int): String = when {
        correct >= total -> "آفرین ${encouragementName(entered)}! همه‌ی جواب‌ها درست بود 🎉"
        isPassed(starsFor(correct, total)) -> "آفرین ${encouragementName(entered)}! مرحله را گذراندی 🎉"
        else -> "خوب بود ${encouragementName(entered)}! کمی بیشتر تمرین کن تا مرحله باز شود 💪"
    }
}

/** حالت نمایش برنامه: روشن، تیره یا مطابق تنظیم گوشی. */
enum class ThemeMode(val key: String, val label: String, val hint: String) {
    SYSTEM("system", "مطابق گوشی", "مثل بقیه‌ی برنامه‌های گوشی‌ات"),
    LIGHT("light", "روشن", "شاد و پرنور"),
    DARK("dark", "تیره", "راحت برای چشم در شب");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

/** پالت رنگی برنامه؛ هر پالت در حالت روشن و تیره رنگ‌های خودش را دارد. */
enum class ThemePalette(val key: String, val label: String, val emoji: String) {
    BLUE("blue", "آبی آسمانی", "💙"),
    PINK("pink", "صورتی توت‌فرنگی", "💗"),
    GREEN("green", "سبز نعنایی", "💚");

    companion object {
        fun fromKey(key: String?): ThemePalette = entries.firstOrNull { it.key == key } ?: BLUE
    }
}

/** لایه‌ی ذخیره‌سازی ساده (Key-Value) تا بدون اندروید هم بتوان تستش کرد. */
interface KeyValueStore {
    fun getInt(key: String, default: Int): Int
    fun putInt(key: String, value: Int)
    fun getString(key: String, default: String?): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
    fun all(): Map<String, Any?>

    /**
     * جایگزینی اتمیک همه‌ی داده‌ها (برای بازگردانی پشتیبان): یا همه‌ی ورودی‌ها نوشته
     * می‌شوند یا هیچ‌کدام. خروجی false یعنی نوشتن انجام نشد و داده‌ی قبلی سالم است.
     */
    fun replaceAll(entries: Map<String, Any>): Boolean {
        all().keys.toList().forEach { remove(it) }
        entries.forEach { (k, v) ->
            when (v) {
                is Int -> putInt(k, v)
                is String -> putString(k, v)
                else -> return false
            }
        }
        return true
    }
}

/** پیشنهاد آواتارها برای پروفایل کودک. */
val AVATARS = listOf("🦸", "🦸‍♀️", "🦊", "🐯", "🐼", "🦄", "🐰", "🐨", "🦁", "🐸", "🐥", "🐙")

/**
 * ذخیره‌ی همه‌ی اطلاعات در حافظه‌ی گوشی: چند پروفایل کودک با پیشرفت جدا،
 * ستاره و رکورد هر مرحله، فهرست اشتباه‌ها، قصه‌های تمام‌شده، آزمون و تم.
 *
 * ساختار کلیدها: «p<شماره>» برای هر پروفایل (مثل p1/name یا p1/stars_ADD_3) و
 * کلیدهای عمومی مثل «profiles»، «active»، «theme_mode» و «theme_palette».
 */
class ProgressStore(private val kv: KeyValueStore) {

    init {
        migrateLegacyUnlocked()
    }

    /**
     * انتقال کلید قدیمی سراسری «unlocked_<درس>» (نسخه‌های پیش از 2.1.0) به پروفایل فعال،
     * تا مرحله‌های بازشده از این پس برای هر کودک جدا باشد و پیشرفت قبلی هم از دست نرود.
     */
    private fun migrateLegacyUnlocked() {
        val ids = profileIds
        if (ids.isEmpty()) return
        val target = activeId
        for (topic in Topic.entries) {
            val legacyKey = KEY_UNLOCKED_PREFIX + topic.name
            val legacy = kv.getInt(legacyKey, -1)
            if (legacy > 0) {
                val key = "p$target/" + legacyKey
                if (legacy > kv.getInt(key, 1)) {
                    kv.putInt(key, legacy.coerceIn(1, MathEngine.LEVELS_PER_TOPIC))
                }
                kv.remove(legacyKey)
            }
        }
    }

    // ------------------------------------------------------------ پروفایل‌ها

    val profileIds: List<Int>
        get() = kv.getString(KEY_PROFILES_KEY, null)
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?: emptyList()

    val hasProfiles: Boolean get() = profileIds.isNotEmpty()

    /** پروفایل فعال؛ اگر هنوز پروفایلی ساخته نشده باشد null است. */
    var activeId: Int
        get() {
            val stored = kv.getInt(KEY_ACTIVE, 0)
            val ids = profileIds
            return if (stored in ids) stored else (ids.firstOrNull() ?: 0)
        }
        set(value) {
            if (value in profileIds) kv.putInt(KEY_ACTIVE, value)
        }

    private val prefix: String get() = "p$activeId/"

    fun createProfile(name: String, avatar: String = AVATARS.first()): Int {
        val ids = profileIds
        val newId = (ids.maxOrNull() ?: 0) + 1
        kv.putString(KEY_PROFILES_KEY, (ids + newId).joinToString(","))
        kv.putInt(KEY_ACTIVE, newId)
        kv.putString("p$newId/name", name.trim().take(20))
        kv.putString("p$newId/avatar", avatar)
        return newId
    }

    fun deleteProfile(id: Int) {
        val ids = profileIds.filter { it != id }
        kv.putString(KEY_PROFILES_KEY, ids.joinToString(","))
        val keys = kv.all().keys.filter { it.startsWith("p$id/") }
        keys.forEach { kv.remove(it) }
        val active = kv.getInt(KEY_ACTIVE, 0)
        if (active == id) kv.putInt(KEY_ACTIVE, ids.firstOrNull() ?: 0)
    }

    fun activate(id: Int) {
        if (id in profileIds) kv.putInt(KEY_ACTIVE, id)
    }

    fun nameOf(id: Int): String = kv.getString("p$id/name", "") ?: ""
    fun avatarOf(id: Int): String = kv.getString("p$id/avatar", AVATARS.first()) ?: AVATARS.first()
    fun coinsOf(id: Int): Int = kv.getInt("p$id/coins", 0)
    fun starsOf(id: Int): Int = Topic.entries.sumOf { t -> (1..MathEngine.LEVELS_PER_TOPIC).sumOf { l -> kv.getInt("p$id/stars_${t.name}_$l", 0) } }

    fun renameProfile(name: String, avatar: String? = null) {
        kv.putString("${prefix}name", name.trim().take(20))
        if (avatar != null) kv.putString("${prefix}avatar", avatar)
    }

    val childName: String get() = kv.getString("${prefix}name", "") ?: ""
    val avatar: String get() = kv.getString("${prefix}avatar", AVATARS.first()) ?: AVATARS.first()
    val coins: Int get() = kv.getInt("${prefix}coins", 0)
    val completed: Int get() = kv.getInt("${prefix}completed", 0)

    // ------------------------------------------------------------ تم

    val themeMode: ThemeMode get() = ThemeMode.fromKey(kv.getString(KEY_THEME_MODE, null))
    val themePalette: ThemePalette get() = ThemePalette.fromKey(kv.getString(KEY_THEME_PALETTE, null))
    fun saveThemeMode(mode: ThemeMode) = kv.putString(KEY_THEME_MODE, mode.key)
    fun saveThemePalette(palette: ThemePalette) = kv.putString(KEY_THEME_PALETTE, palette.key)

    // ------------------------------------------------------------ پیشرفت مرحله‌ها

    fun stars(topic: Topic, level: Int): Int = kv.getInt("${prefix}stars_${topic.name}_$level", 0)
    fun bestCorrect(topic: Topic, level: Int): Int = kv.getInt("${prefix}best_${topic.name}_$level", 0)
    fun attempts(topic: Topic, level: Int): Int = kv.getInt("${prefix}attempts_${topic.name}_$level", 0)

    /** مرحله‌های بازشده‌ی یک درس: مرحله‌ی 1 همیشه باز است؛ مرحله‌ی n+1 بعد از گذراندن n باز می‌شود. */
    fun unlockedLevel(topic: Topic): Int {
        var unlocked = 1
        while (unlocked < MathEngine.LEVELS_PER_TOPIC && ProgressRules.isPassed(stars(topic, unlocked))) unlocked++
        // کلید صریح بازشده‌ها (رفع باگ نسخه‌ی 2.0.2): حتی اگر ستاره‌ها بعداً پاک یا کم شوند،
        // مرحله‌ی بازشده دیگر قفل نمی‌شود؛ بیشترین مقدار بین پیوسته و ذخیره‌شده انتخاب می‌شود.
        val stored = kv.getInt("${prefix}" + KEY_UNLOCKED_PREFIX + topic.name, 1)
        return maxOf(unlocked, stored).coerceIn(1, MathEngine.LEVELS_PER_TOPIC)
    }

    /** ثبت باز شدن مرحله‌های بعدی؛ بلافاصله در حافظه‌ی گوشی ذخیره می‌شود (commit همگام). */
    fun persistUnlocked(topic: Topic, level: Int) {
        val next = (level + 1).coerceAtMost(MathEngine.LEVELS_PER_TOPIC)
        val key = "${prefix}" + KEY_UNLOCKED_PREFIX + topic.name
        val current = kv.getInt(key, 1)
        if (next > current) kv.putInt(key, next)
    }

    fun unlockedMap(): Map<Topic, Int> = Topic.entries.associateWith { unlockedLevel(it) }

    fun totalStars(topic: Topic? = null): Int =
        (topic?.let { listOf(it) } ?: Topic.entries).sumOf { t ->
            (1..MathEngine.LEVELS_PER_TOPIC).sumOf { stars(t, it) }
        }

    fun totalAttempts(topic: Topic? = null): Int =
        (topic?.let { listOf(it) } ?: Topic.entries).sumOf { t ->
            (1..MathEngine.LEVELS_PER_TOPIC).sumOf { attempts(t, it) }
        }

    fun passedLevels(topic: Topic): Int = (1..MathEngine.LEVELS_PER_TOPIC).count { ProgressRules.isPassed(stars(topic, it)) }

    /** ثبت نتیجه‌ی یک مرحله و برگرداندن ستاره‌های این دور. */
    fun recordExercise(topic: Topic, level: Int, correct: Int, total: Int): Int {
        val c = correct.coerceIn(0, total)
        val earned = ProgressRules.starsFor(c, total)
        kv.putInt("${prefix}stars_${topic.name}_$level", ProgressRules.bestStars(stars(topic, level), earned))
        kv.putInt("${prefix}best_${topic.name}_$level", maxOf(bestCorrect(topic, level), c))
        kv.putInt("${prefix}attempts_${topic.name}_$level", attempts(topic, level) + 1)
        if (ProgressRules.isPassed(stars(topic, level))) persistUnlocked(topic, level)
        addCoins(ProgressRules.coinsFor(c))
        kv.putInt("${prefix}completed", completed + 1)
        return earned
    }

    fun addCoins(n: Int) {
        if (n > 0) kv.putInt("${prefix}coins", coins + n)
    }

    /** ثبت یک تمرین آزاد (تمرین تصادفی یا تمرین دوباره): سکه به ازای جواب درست و یک تمرین بیشتر. */
    fun recordPractice(correct: Int): Int {
        val reward = ProgressRules.coinsFor(correct)
        addCoins(reward)
        kv.putInt("${prefix}completed", completed + 1)
        return reward
    }

    // ------------------------------------------------------------ فهرست اشتباه‌ها

    /** سؤال‌هایی که بچه در آن‌ها اشتباه کرده (برای «تمرین دوباره»). */
    fun wrongQuestions(): List<Question> =
        (kv.getString("${prefix}wrong", "") ?: "")
            .split("\n")
            .mapNotNull { if (it.isBlank()) null else Question.fromId(it) }

    val wrongCount: Int get() = wrongQuestions().size

    /** افزودن یک سؤال اشتباه؛ اگر از قبل باشد تکرار نمی‌شود. */
    fun recordWrong(q: Question) {
        val list = wrongQuestions().map { it.id }
        if (q.id in list) return
        val newList = list + q.id
        kv.putString("${prefix}wrong", newList.joinToString("\n"))
    }

    /** حذف سؤال از فهرست بعد از اینکه بچه در «تمرین دوباره» درست جوابش را داد. */
    fun resolveWrong(q: Question) {
        val newList = wrongQuestions().filter { it.id != q.id }.map { it.id }
        kv.putString("${prefix}wrong", newList.joinToString("\n"))
    }

    fun clearWrong() {
        kv.putString("${prefix}wrong", "")
    }

    // ------------------------------------------------------------ آزمون

    val examBest: Int get() = kv.getInt("${prefix}exam_best", 0)
    val examAttempts: Int get() = kv.getInt("${prefix}exam_attempts", 0)
    val examMedals: Int get() = kv.getInt("${prefix}medals", 0)

    /** آزمون بعد از گذراندن دست‌کم یک مرحله باز می‌شود. */
    val examUnlocked: Boolean get() = Topic.entries.any { t -> passedLevels(t) >= 1 }

    data class ExamOutcome(val correct: Int, val total: Int, val percent: Int, val passed: Boolean, val coins: Int, val newBest: Boolean, val medal: Boolean)

    fun recordExam(correct: Int, total: Int): ExamOutcome {
        val c = correct.coerceIn(0, total)
        val percent = ProgressRules.percentOf(c, total)
        val passed = ProgressRules.examPassed(percent)
        val newBest = percent > examBest
        if (newBest) kv.putInt("${prefix}exam_best", percent)
        kv.putInt("${prefix}exam_attempts", examAttempts + 1)
        val coins = ProgressRules.coinsFor(c) * (if (passed) 2 else 1)
        addCoins(coins)
        kv.putInt("${prefix}completed", completed + 1)
        if (passed) kv.putInt("${prefix}medals", examMedals + 1)
        return ExamOutcome(c, total, percent, passed, coins, newBest, passed)
    }

    // ------------------------------------------------------------ قصه‌ها

    fun storiesDone(): Set<Int> =
        (kv.getString("${prefix}stories", "") ?: "").split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    /** ثبت تمام شدن یک قصه؛ اگر اولین بار باشد جایزه‌ی سکه را می‌دهد. */
    fun markStoryDone(index: Int): Boolean {
        val done = storiesDone()
        if (index in done) return false
        kv.putString("${prefix}stories", (done + index).joinToString(","))
        addCoins(ProgressRules.STORY_REWARD_COINS)
        return true
    }

    // ------------------------------------------------------------ تنظیمات (عمومی برای همه‌ی پروفایل‌ها)

    /** دستیار صوتی (خواندن سؤال‌ها با صدای دخترانه) روشن است؟ پیش‌فرض: بله */
    val voiceEnabled: Boolean get() = kv.getInt(KEY_VOICE, 1) == 1
    fun saveVoiceEnabled(on: Boolean) = kv.putInt(KEY_VOICE, if (on) 1 else 0)

    /** کاهش انیمیشن‌ها (درخشش و ذرات متحرک) برای گوشی‌های ضعیف‌تر یا آرامش بیشتر. پیش‌فرض: خاموش */
    val reduceMotion: Boolean get() = kv.getInt(KEY_MOTION, 0) == 1
    fun saveReduceMotion(on: Boolean) = kv.putInt(KEY_MOTION, if (on) 1 else 0)

    /** صدای تشویق روشن است؟ پیش‌فرض: بله */
    val soundEnabled: Boolean get() = kv.getInt(KEY_SOUND, 1) == 1
    fun saveSoundEnabled(on: Boolean) = kv.putInt(KEY_SOUND, if (on) 1 else 0)

    /** حالت زمان‌دار اختیاری (فقط برای مرحله‌هایی که قبلاً تمرین شده‌اند). پیش‌فرض: خاموش */
    val timedMode: Boolean get() = kv.getInt(KEY_TIMED, 0) == 1
    fun saveTimedMode(on: Boolean) = kv.putInt(KEY_TIMED, if (on) 1 else 0)

    /**
     * مرور فاصله‌دار: تا دو سؤال از مراحل قبلی همین درس برای مرور به مرحله‌ی فعلی اضافه می‌شود.
     * اولویت با سؤال‌هایی است که بچه در آن‌ها اشتباه کرده؛ اگر کم بود، یک سؤال از چند مرحله قبل‌تر.
     */
    fun reviewQuestions(topic: Topic, level: Int, random: Random = Random.Default): List<Question> {
        if (level <= 2) return emptyList()
        val maxReview = if (level >= 20) 2 else 1
        val fromWrong = wrongQuestions().filter { it.topic == topic && it.level < level }.shuffled(random)
        val out = LinkedHashSet<String>()
        val picked = ArrayList<Question>()
        for (q in fromWrong) {
            if (picked.size >= maxReview) break
            if (out.add(q.id)) picked.add(q)
        }
        if (picked.size < maxReview) {
            val older = (maxOf(1, level - 6) until level).toList()
            repeat(4) {
                if (picked.size >= maxReview) return@repeat
                val l = older[random.nextInt(older.size)]
                val a = random.nextInt(1, 10)
                val b = random.nextInt(1, 10)
                val q = Question(topic, l, QuestionKind.DIRECT, a, b)
                // فقط سؤال‌هایی که در محدوده‌ی همان مرحله‌ی قدیمی معتبرند
                val probe = MathEngine.validDirect(topic, l, a, b)
                if (probe && out.add(q.id)) picked.add(q)
            }
        }
        return picked
    }

    /** حذف یک سؤال از فهرست اشتباه‌ها وقتی در مرور درست جواب داده شد. */
    fun markReviewed(q: Question, correct: Boolean, rewardCoins: Int = 0) {
        if (correct) resolveWrong(q)
        if (rewardCoins > 0) addCoins(rewardCoins)
    }

    companion object {
        const val KEY_SOUND = "sound_on"
        const val KEY_TIMED = "timed_mode"
        const val KEY_VOICE = "voice_on"
        const val KEY_MOTION = "reduce_motion"
        const val KEY_UNLOCKED_PREFIX = "unlocked_"
        const val KEY_PROFILES_KEY = "profiles"
        const val KEY_ACTIVE = "active"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_THEME_PALETTE = "theme_palette"
        const val BACKUP_APP = "ghahreman-riazi"
        const val BACKUP_SCHEMA = 1
    }
}
