package ir.avan.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * تست‌های واحد موتور ریاضی، قواعد پیشرفت، ذخیره‌سازی چند پروفایلی، قصه‌ها، قصه‌ها/راهنماها و
 * بررسی اینکه همه‌ی عددها با رقم‌های انگلیسی (0-9) نوشته شده‌اند.
 */
class EngineTest {

    private class MemoryStore : KeyValueStore {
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
    private fun assertLatin(text: String, label: String) {
        assertFalse("رقم فارسی/عربی در $label: $text", nonLatinDigits.containsMatchIn(text))
    }

    // ---------- تولید سؤال ----------

    @Test
    fun `every topic has 50 levels and every level builds the right number of unique questions`() {
        val rnd = Random(42)
        for (topic in Topic.entries) {
            for (level in 1..MathEngine.LEVELS_PER_TOPIC) {
                val qs = MathEngine.makeQuestions(topic, level, random = rnd)
                assertEquals(MathEngine.questionsForLevel(level), qs.size)
                assertEquals("سؤال تکراری", qs.size, qs.map { it.id }.distinct().size)
                assertTrue(qs.all { it.level == level && it.topic == topic })
            }
        }
        assertEquals(5, MathEngine.questionsForLevel(10))
        assertEquals(6, MathEngine.questionsForLevel(25))
        assertEquals(7, MathEngine.questionsForLevel(40))
        assertEquals(8, MathEngine.questionsForLevel(50))
    }

    @Test
    fun `addition questions are correct and positive`() {
        val rnd = Random(1)
        repeat(2000) {
            val level = rnd.nextInt(1, MathEngine.LEVELS_PER_TOPIC + 1)
            val q = MathEngine.makeQuestion(Topic.ADD, level, rnd)
            assertEquals("+", q.symbol)
            assertTrue(q.a >= 1 && q.b >= 1)
            assertEquals(q.a + q.b, q.result)
            assertTrue(q.result <= 999)
            if (q.kind == QuestionKind.MISSING) assertEquals(q.b, q.answer) else assertEquals(q.result, q.answer)
        }
    }

    @Test
    fun `subtraction never goes below zero`() {
        val rnd = Random(2)
        repeat(2000) {
            val level = rnd.nextInt(1, MathEngine.LEVELS_PER_TOPIC + 1)
            val q = MathEngine.makeQuestion(Topic.SUB, level, rnd)
            assertEquals("−", q.symbol)
            assertTrue("a=${q.a} b=${q.b}", q.b in 0..q.a)
            assertEquals(q.a - q.b, q.result)
            assertTrue(q.answer >= 0)
        }
    }

    @Test
    fun `multiplication stays inside grade three tables and is exact`() {
        val rnd = Random(3)
        repeat(2000) {
            val level = rnd.nextInt(1, MathEngine.LEVELS_PER_TOPIC + 1)
            val q = MathEngine.makeQuestion(Topic.MUL, level, rnd)
            assertEquals("×", q.symbol)
            assertEquals(q.a * q.b, q.result)
            assertTrue("محدوده‌ی ضرب: a=${q.a} b=${q.b}", q.a in 1..49 && q.b in 1..10)
            when {
                level <= 30 -> assertTrue("جدول 1 تا 10: a=${q.a} b=${q.b}", q.a in 1..10 && q.b in 1..10)
                level <= 44 -> assertTrue("دورقمی × یک‌رقمی: a=${q.a} b=${q.b}", q.a in 11..49 && q.b in 2..9)
                else -> assertTrue("ترکیبی: a=${q.a} b=${q.b}", q.a in 1..49 && q.b in 2..10)
            }
        }
    }

    @Test
    fun `missing questions ask for the hidden number`() {
        val rnd = Random(11)
        var missing = 0
        repeat(1500) {
            val topic = Topic.entries[rnd.nextInt(3)]
            val q = MathEngine.makeQuestion(topic, rnd.nextInt(5, 51), rnd)
            if (q.kind == QuestionKind.MISSING) {
                missing++
                assertTrue(q.prompt.contains("?") && q.prompt.endsWith("= ${q.result}"))
                assertEquals(q.b, q.answer)
            }
        }
        assertTrue("در 1500 سؤال باید سؤال جای خالی وجود داشته باشد", missing > 50)
    }

    @Test
    fun `levels outside the range are clamped safely`() {
        val rnd = Random(4)
        for (level in listOf(-3, 0, 51, 999)) {
            val qs = MathEngine.makeQuestions(Topic.MUL, level, random = rnd)
            assertTrue(qs.isNotEmpty())
            assertTrue(qs.all { it.answer >= 0 })
        }
    }

    @Test
    fun `validDirect accepts only sensible values`() {
        assertTrue(MathEngine.validDirect(Topic.ADD, 1, 3, 4))
        assertTrue(MathEngine.validDirect(Topic.SUB, 1, 7, 7))
        assertFalse(MathEngine.validDirect(Topic.SUB, 1, 3, 4))
        assertFalse(MathEngine.validDirect(Topic.MUL, 30, 55, 5))
        assertFalse(MathEngine.validDirect(Topic.MUL, 30, 6, 12))
        assertTrue(MathEngine.validDirect(Topic.MUL, 30, 7, 8))
        assertTrue(MathEngine.validDirect(Topic.MUL, 40, 47, 8))
        assertFalse(MathEngine.validDirect(Topic.ADD, 1, 0, 4))
    }

    // ---------- گزینه‌ها ----------

    @Test
    fun `options contain four distinct non negative numbers including the answer`() {
        val rnd = Random(5)
        for (topic in Topic.entries) {
            for (level in 1..MathEngine.LEVELS_PER_TOPIC) {
                repeat(12) {
                    val q = MathEngine.makeQuestion(topic, level, rnd)
                    val options = MathEngine.makeOptions(q, rnd)
                    assertEquals(4, options.size)
                    assertEquals("گزینه‌ی تکراری برای ${q.prompt}", 4, options.distinct().size)
                    assertTrue(options.all { it >= 0 })
                    assertTrue("جواب در گزینه‌ها نیست: ${q.prompt}", q.answer in options)
                }
            }
        }
    }

    @Test
    fun `options for a zero answer are still valid`() {
        val q = Question(Topic.SUB, 1, QuestionKind.DIRECT, 7, 7)
        val options = MathEngine.makeOptions(q, Random(6))
        assertEquals(4, options.distinct().size)
        assertTrue(0 in options)
        assertTrue(options.all { it >= 0 })
    }

    @Test
    fun `options are deterministic for the same seed and keep the same set for other seeds`() {
        val q = Question(Topic.MUL, 5, QuestionKind.DIRECT, 3, 4)
        val a = MathEngine.makeOptions(q, Random(7))
        val b = MathEngine.makeOptions(q, Random(7))
        assertEquals(a, b)
        assertEquals(4, a.distinct().size)
        assertTrue(12 in a)
        // با دانه‌ی دیگر ممکن است گزینه‌های انحرافی فرق کنند، ولی همیشه باید ۴ گزینه‌ی یکتا و جواب درست باشند
        for (seed in listOf(99, 100, 101, 2024)) {
            val c = MathEngine.makeOptions(q, Random(seed))
            assertEquals(4, c.distinct().size)
            assertTrue(12 in c)
            assertTrue(c.all { it >= 0 })
        }
        assertEquals(a, MathEngine.makeOptions(q, Random(7)))
    }

    @Test
    fun `mixed practice only uses unlocked levels and unique questions`() {
        val rnd = Random(8)
        val unlocked = mapOf(Topic.ADD to 1, Topic.SUB to 1, Topic.MUL to 1)
        val qs = MathEngine.makeMixed(unlocked, 8, rnd)
        assertEquals(8, qs.size)
        assertEquals(8, qs.map { it.id }.distinct().size)
        assertTrue(qs.all { it.level == 1 })
        val wider = MathEngine.makeMixed(mapOf(Topic.ADD to 50, Topic.SUB to 3, Topic.MUL to 1), 30, rnd)
        assertEquals(30, wider.size)
        assertTrue(wider.all { it.level <= mapOf(Topic.ADD to 50, Topic.SUB to 3, Topic.MUL to 1).getValue(it.topic) })
    }

    // ---------- ستاره، سکه و تشویق ----------

    @Test
    fun `stars follow percentage thresholds`() {
        assertEquals(3, ProgressRules.starsFor(5, 5))
        assertEquals(3, ProgressRules.starsFor(9, 10))
        assertEquals(2, ProgressRules.starsFor(4, 5))
        assertEquals(2, ProgressRules.starsFor(7, 10))
        assertEquals(1, ProgressRules.starsFor(3, 5))
        assertEquals(1, ProgressRules.starsFor(1, 2))
        assertEquals(0, ProgressRules.starsFor(2, 5))
        assertEquals(0, ProgressRules.starsFor(0, 5))
        assertEquals(0, ProgressRules.starsFor(3, 0))
        assertEquals(0, ProgressRules.starsFor(-1, 5))
        assertEquals(3, ProgressRules.starsFor(99, 5))
    }

    @Test
    fun `passing needs at least one star and beating a level needs half of answers`() {
        assertTrue(ProgressRules.isPassed(1))
        assertTrue(ProgressRules.isPassed(2))
        assertTrue(ProgressRules.isPassed(3))
        assertFalse(ProgressRules.isPassed(0))
        assertEquals(450, ProgressRules.MAX_TOTAL_STARS)
        assertEquals(450, 3 * MathEngine.LEVELS_PER_TOPIC * 3)
        assertEquals(3, ProgressRules.bestStars(1, 3))
        assertEquals(2, ProgressRules.bestStars(2, 1))
    }

    @Test
    fun `coins percent and exam rules`() {
        assertEquals(0, ProgressRules.coinsFor(0))
        assertEquals(10, ProgressRules.coinsFor(5))
        assertEquals(0, ProgressRules.coinsFor(-3))
        assertEquals(70, ProgressRules.percentOf(7, 10))
        assertEquals(0, ProgressRules.percentOf(5, 0))
        assertTrue(ProgressRules.examPassed(70))
        assertFalse(ProgressRules.examPassed(69))
    }

    @Test
    fun `name falls back to ghahreman when empty`() {
        assertEquals("قهرمان", ProgressRules.encouragementName(""))
        assertEquals("قهرمان", ProgressRules.encouragementName("   "))
        assertEquals("قهرمان", ProgressRules.encouragementName(null))
        assertEquals("سارا", ProgressRules.encouragementName("  سارا  "))
        assertTrue(ProgressRules.praise("سارا").contains("سارا"))
        assertTrue(ProgressRules.greeting("").contains("قهرمان"))
        assertTrue(ProgressRules.resultMessage("سارا", 5, 5).contains("سارا"))
        assertTrue(ProgressRules.resultMessage("سارا", 4, 5).contains("آفرین"))
        assertTrue(ProgressRules.resultMessage("سارا", 1, 5).contains("تمرین"))
    }

    @Test
    fun `speed bonus is encouraging only and never negative`() {
        assertEquals(6, ProgressRules.speedBonus(80, 10))
        assertEquals(3, ProgressRules.speedBonus(140, 10))
        assertEquals(1, ProgressRules.speedBonus(200, 10))
        assertEquals(0, ProgressRules.speedBonus(400, 10))
        assertEquals(0, ProgressRules.speedBonus(30, 0))
        assertEquals("برق‌آسا ⚡", ProgressRules.speedLabel(60, 10))
        assertEquals("با دقت 🧠", ProgressRules.speedLabel(600, 10))
    }

    // ---------- راهنما و کمک‌تصویری ----------

    @Test
    fun `every question has a helpful non blaming hint`() {
        val rnd = Random(9)
        for (topic in Topic.entries) {
            for (level in listOf(1, 10, 30, 50)) {
                val q = MathEngine.makeQuestion(topic, level, rnd)
                val hint = Hints.detailed(q)
                assertTrue(hint.isNotBlank())
                assertLatin(hint, "راهنما")
                assertTrue("راهنما نباید سرزنش کند", listOf("اشتباه", "بلد نیستی", "بد").none { hint.contains(it) })
            }
        }
    }

    @Test
    fun `visual aid rules`() {
        assertTrue(canShowAid(Question(Topic.ADD, 1, QuestionKind.DIRECT, 3, 4)))
        assertTrue(canShowAid(Question(Topic.MUL, 5, QuestionKind.DIRECT, 6, 7)))
        assertFalse(canShowAid(Question(Topic.SUB, 1, QuestionKind.WORD, 9, 4)))
        assertFalse(canShowAid(Question(Topic.SUB, 1, QuestionKind.MISSING, 9, 4)))
        assertFalse(canShowAid(Question(Topic.ADD, 40, QuestionKind.DIRECT, 650, 250)))
        assertEquals(0, starPercent(0))
        assertEquals(50, starPercent(225))
        assertEquals(100, starPercent(450))
        assertEquals(100, starPercent(9999))
    }

    @Test
    fun `word picture plans match the operation`() {
        val add = wordPicturePlan(Question(Topic.ADD, 1, QuestionKind.WORD, 3, 4))
        assertEquals(listOf(3, 4), add.groups)
        assertEquals(0, add.crossedOut)
        assertEquals(7, add.total)

        val sub = wordPicturePlan(Question(Topic.SUB, 1, QuestionKind.WORD, 9, 4))
        assertEquals(listOf(9), sub.groups)
        assertEquals(4, sub.crossedOut)
        assertEquals(9, sub.total)

        val mul = wordPicturePlan(Question(Topic.MUL, 5, QuestionKind.WORD, 3, 4))
        assertEquals(listOf(4, 4, 4), mul.groups)
        assertEquals(0, mul.crossedOut)
        assertEquals(12, mul.total)
    }

    @Test
    fun `captions follow the topic`() {
        assertTrue(aidCaption(Question(Topic.ADD, 1, QuestionKind.DIRECT, 3, 4), Topic.ADD).contains("3"))
        assertTrue(aidCaption(Question(Topic.SUB, 1, QuestionKind.DIRECT, 9, 4), Topic.SUB).contains("4"))
        assertTrue(aidCaption(Question(Topic.MUL, 5, QuestionKind.DIRECT, 3, 4), Topic.MUL).contains("3"))
    }

    // ---------- مسئله‌های کلامی و قصه‌ها ----------

    private val EQUATION = Regex("""(\d+)\s*([+\-−×])\s*(\d+)\s*=\s*(\d+)""")

    @Test
    fun `word problems include the numbers and use Latin digits`() {
        for (topic in Topic.entries) {
            for (template in 0 until WordProblems.templateCount(topic)) {
                for (nameIdx in WordProblems.names.indices) {
                    val text = WordProblems.text(topic, 12, 5, template, nameIdx)
                    assertTrue(text.contains("12") && text.contains("5"))
                    assertTrue(text.endsWith("؟"))
                    assertLatin(text, "مسئله‌ی کلامی")
                    val hasName = topic == Topic.MUL || template == 0
                    if (hasName) assertTrue("نام در مسئله نیست: $text", WordProblems.names[nameIdx] in text)
                }
            }
        }
    }

    @Test
    fun `generated word questions carry matching numbers`() {
        val rnd = Random(12)
        var words = 0
        repeat(1500) {
            val q = MathEngine.makeQuestion(Topic.entries[rnd.nextInt(3)], 30, rnd)
            if (q.kind == QuestionKind.WORD) {
                words++
                assertEquals(WordProblems.text(q.topic, q.a, q.b, q.template, q.nameIdx), q.prompt)
                assertLatin(q.prompt, "سؤال کلامی")
            }
        }
        assertTrue("در 1500 سؤال باید مسئله‌ی کلامی باشد", words > 50)
    }

    @Test
    fun `twelve stories have 6 to 8 illustrated pages with numbers and a correct final question`() {
        assertEquals(12, STORIES.size)
        assertEquals(12, STORIES.map { it.id }.distinct().size)
        assertEquals((0 until 12).toList(), STORIES.map { it.id })
        for (s in STORIES) {
            assertTrue(s.title.isNotBlank())
            assertTrue("قصه‌ی ${s.title} باید 6 تا 8 صفحه داشته باشد", s.pages.size in 6..8)
            assertTrue(s.emoji.isNotBlank())
            val quiz = s.quiz
            assertEquals("جواب سؤال قصه‌ی ${s.title} با عملیاتش نمی‌خواند", quiz.computed, quiz.answer)
            assertTrue(quiz.answer >= 0)
            assertTrue(quiz.answer in quiz.options)
            assertEquals(4, quiz.options.size)
            assertEquals(4, quiz.options.distinct().size)
            assertTrue(quiz.options.all { it >= 0 })
            assertTrue(quiz.explanation.isNotBlank())
            assertLatin(s.title, "عنوان قصه")
            assertLatin(quiz.prompt, "سؤال قصه‌ی ${s.title}")
            assertLatin(quiz.explanation, "توضیح قصه‌ی ${s.title}")
            quiz.optionLabels().forEach { assertLatin(it, "گزینه‌ی قصه") }
            assertTrue(quiz.topic in Topic.entries)
            if (quiz.topic == Topic.SUB) assertTrue(quiz.a >= quiz.b)

            var equations = 0
            s.pages.forEachIndexed { i, p ->
                val where = "قصه‌ی ${s.title} صفحه‌ی $i"
                assertLatin(p.text, where)
                assertTrue("$where باید دست‌کم یک عدد داشته باشد", p.text.any { it in '0'..'9' })
                assertTrue("$where تصویرش خیلی بزرگ است", p.total in 1..48)
                assertTrue("$where تعداد خط‌خورده نامعتبر است", p.crossed in 0..p.total)
                assertTrue("$where تعداد ستون نامعتبر است", p.perRow in 1..7)
                val rows = (p.total + p.perRow - 1) / p.perRow
                assertTrue("$where تصویرش بیش از 8 ردیف دارد", rows in 1..8)
                // هر عبارت محاسبه‌ای که در متن صفحه آمده باید درست باشد.
                for (m in EQUATION.findAll(p.text)) {
                    val (a, op, b, r) = m.destructured
                    val x = a.toInt()
                    val y = b.toInt()
                    val expected = when (op) {
                        "+" -> x + y
                        "-", "−" -> x - y
                        "×" -> x * y
                        else -> error("عملگر ناشناخته: $op")
                    }
                    assertEquals("$where: ${m.value} غلط است", expected, r.toInt())
                    equations++
                }
            }
            assertTrue("قصه‌ی ${s.title} باید دست‌کم یک جمله‌ی محاسبه‌ی کامل مثل 3 × 4 = 12 داشته باشد", equations >= 1)
        }
        // هر سه عملگر باید چند قصه داشته باشند.
        for (t in Topic.entries) {
            assertTrue("درس $t باید دست‌کم 2 قصه داشته باشد", STORIES.count { it.quiz.topic == t } >= 2)
        }
    }

    @Test
    fun `lessons exist for all levels and examples are valid`() {
        for (topic in Topic.entries) {
            assertEquals(50, Lessons.bands(topic).last().upTo)
            for (level in 1..MathEngine.LEVELS_PER_TOPIC) {
                val lesson = Lessons.forLevel(topic, level)
                assertTrue(lesson.title.isNotBlank() && lesson.body.isNotBlank() && lesson.tip.isNotBlank())
                assertLatin(lesson.title, "درس"); assertLatin(lesson.body, "درس"); assertLatin(lesson.tip, "درس")
                val ex = Lessons.example(topic, level)
                assertTrue("مثال نامعتبر: $topic $level ${ex.a},${ex.b}", MathEngine.validDirect(topic, level, ex.a, ex.b))
                assertEquals(ex.result, ex.answer)
            }
        }
        // مرحله‌ی خارج از محدوده هم نباید خطا بدهد
        assertTrue(Lessons.forLevel(Topic.ADD, 0).title.isNotBlank())
        assertTrue(Lessons.forLevel(Topic.ADD, 999).title.isNotBlank())
    }

    // ---------- ذخیره‌ی پیشرفت ----------

    @Test
    fun `recording an exercise adds coins and keeps best stars`() {
        val store = ProgressStore(MemoryStore()).apply { createProfile("سارا") }
        assertEquals(1, store.recordExercise(Topic.ADD, 1, 3, 5))
        assertEquals(1, store.stars(Topic.ADD, 1))
        assertEquals(6, store.coins)
        assertEquals(1, store.completed)

        val second = store.recordExercise(Topic.ADD, 1, 1, 5)
        assertEquals(0, second)
        assertEquals("بهترین ستاره نباید کم شود", 1, store.stars(Topic.ADD, 1))
        assertEquals("بهترین نتیجه نباید کم شود", 3, store.bestCorrect(Topic.ADD, 1))
        assertEquals(2, store.attempts(Topic.ADD, 1))
        assertEquals(8, store.coins)
        assertEquals(2, store.completed)

        store.recordExercise(Topic.ADD, 1, 5, 5)
        assertEquals(3, store.stars(Topic.ADD, 1))
        assertEquals(5, store.bestCorrect(Topic.ADD, 1))
        assertEquals(18, store.coins)
    }

    @Test
    fun `stars are tracked separately per topic and level`() {
        val store = ProgressStore(MemoryStore()).apply { createProfile("سارا") }
        store.recordExercise(Topic.ADD, 1, 5, 5)
        store.recordExercise(Topic.SUB, 2, 4, 5)
        store.recordExercise(Topic.MUL, 5, 3, 5)
        assertEquals(3, store.totalStars(Topic.ADD))
        assertEquals(2, store.totalStars(Topic.SUB))
        assertEquals(1, store.totalStars(Topic.MUL))
        assertEquals(6, store.totalStars())
        assertEquals(0, store.stars(Topic.ADD, 2))
        assertEquals(0, store.stars(Topic.MUL, 4))
    }

    @Test
    fun `levels unlock one by one only after passing`() {
        val store = ProgressStore(MemoryStore()).apply { createProfile("سارا") }
        for (t in Topic.entries) assertEquals(1, store.unlockedLevel(t))
        store.recordExercise(Topic.ADD, 1, 2, 5) // بدون ستاره
        assertEquals(1, store.unlockedLevel(Topic.ADD))
        store.recordExercise(Topic.ADD, 1, 3, 5) // یک ستاره
        assertEquals(2, store.unlockedLevel(Topic.ADD))
        assertEquals(1, store.unlockedLevel(Topic.SUB))
        store.recordExercise(Topic.ADD, 2, 5, 5)
        assertEquals(3, store.unlockedLevel(Topic.ADD))
        assertEquals(2, store.passedLevels(Topic.ADD))
        assertEquals(0, store.passedLevels(Topic.SUB))
    }

    @Test
    fun `profiles keep progress and coins separate`() {
        val kv = MemoryStore()
        val store = ProgressStore(kv)
        assertFalse(store.hasProfiles)
        assertEquals("", store.childName)

        val a = store.createProfile("سارا", "🦊")
        store.recordExercise(Topic.ADD, 1, 5, 5)
        store.recordWrong(Question(Topic.ADD, 1, QuestionKind.DIRECT, 2, 3))
        assertEquals("سارا", store.childName)
        assertEquals("🦊", store.avatar)
        assertEquals(10, store.coins)

        val b = store.createProfile("علی", "🐯")
        assertNotEquals(a, b)
        assertEquals(b, store.activeId)
        assertEquals("علی", store.childName)
        assertEquals(0, store.coins)
        assertEquals(0, store.totalStars())
        assertEquals(0, store.wrongCount)

        store.recordExercise(Topic.MUL, 3, 4, 5)
        assertEquals(8, store.coins)
        assertEquals(2, store.totalStars())

        store.activate(a)
        assertEquals("سارا", store.childName)
        assertEquals(10, store.coins)
        assertEquals(3, store.totalStars())
        assertEquals(1, store.wrongCount)
        assertEquals("🦊", store.avatarOf(a))
        assertEquals("علی", store.nameOf(b))
        assertEquals(8, store.coinsOf(b))
        assertEquals(listOf(a, b), store.profileIds)

        store.renameProfile("سارا کوچولو", "🦄")
        assertEquals("سارا کوچولو", store.childName)
        assertEquals("🦄", store.avatar)

        store.deleteProfile(a)
        assertEquals(listOf(b), store.profileIds)
        assertEquals(b, store.activeId)
        assertEquals(8, store.coins)
    }

    @Test
    fun `wrong list stores unique questions and can resolve them`() {
        val store = ProgressStore(MemoryStore()).apply { createProfile("سارا") }
        val q1 = Question(Topic.SUB, 4, QuestionKind.DIRECT, 15, 7)
        val q2 = Question(Topic.MUL, 9, QuestionKind.MISSING, 6, 8)
        store.recordWrong(q1)
        store.recordWrong(q1)
        store.recordWrong(q2)
        assertEquals(2, store.wrongCount)
        assertEquals(listOf(q1, q2), store.wrongQuestions())

        store.resolveWrong(q1)
        assertEquals(listOf(q2), store.wrongQuestions())
        store.clearWrong()
        assertEquals(0, store.wrongCount)
    }

    @Test
    fun `question ids round trip through the wrong list storage`() {
        val q = Question(Topic.MUL, 12, QuestionKind.WORD, 7, 8, template = 1, nameIdx = 5)
        val back = Question.fromId(q.id)
        assertEquals(q, back)
        assertEquals(q.prompt, back?.prompt)
        assertEquals(null, Question.fromId("bad|id"))
        assertEquals(null, Question.fromId("NOPE|1|DIRECT|1|1|0|0"))
    }

    @Test
    fun `review questions pull from earlier levels and mistakes`() {
        val store = ProgressStore(MemoryStore()).apply { createProfile("سارا") }
        assertTrue(store.reviewQuestions(Topic.ADD, 1, Random(1)).isEmpty())
        assertTrue(store.reviewQuestions(Topic.ADD, 2, Random(1)).isEmpty())

        val wrongSub = Question(Topic.SUB, 3, QuestionKind.DIRECT, 14, 6)
        store.recordWrong(wrongSub)
        val review = store.reviewQuestions(Topic.SUB, 7, Random(2))
        assertTrue(review.isNotEmpty())
        assertTrue("اشتباه‌های قبلی باید در مرور بیایند", wrongSub in review)
        assertTrue(review.all { it.topic == Topic.SUB && it.level < 7 })
        assertEquals(review.size, review.map { it.id }.distinct().size)

        // سؤال‌های مرور نباید از درس دیگر بیایند
        assertTrue(store.reviewQuestions(Topic.ADD, 7, Random(3)).all { it.topic == Topic.ADD })

        // با حل کردن اشتباه از فهرست حذف می‌شود
        store.markReviewed(wrongSub, correct = true, rewardCoins = 2)
        assertEquals(0, store.wrongCount)
        assertEquals(2, store.coins)
    }

    @Test
    fun `level questions merge spaced review without duplicates`() {
        val rnd = Random(13)
        val review = listOf(Question(Topic.ADD, 1, QuestionKind.DIRECT, 2, 3), Question(Topic.ADD, 2, QuestionKind.DIRECT, 5, 4))
        val merged = MathEngine.makeLevelQuestions(Topic.ADD, 10, review, rnd)
        assertEquals(5 + review.size, merged.size)
        assertEquals(merged.size, merged.map { it.id }.distinct().size)
        assertTrue(merged.containsAll(review))
    }

    @Test
    fun `practice and story rewards`() {
        val store = ProgressStore(MemoryStore()).apply { createProfile("سارا") }
        assertEquals(6, store.recordPractice(3))
        assertEquals(6, store.coins)
        assertEquals(1, store.completed)

        assertTrue(store.markStoryDone(2))
        assertEquals(11, store.coins)
        assertFalse("جایزه‌ی یک قصه دوباره داده نمی‌شود", store.markStoryDone(2))
        assertEquals(11, store.coins)
        assertEquals(setOf(2), store.storiesDone())
        assertTrue(store.markStoryDone(0))
        assertEquals(setOf(0, 2), store.storiesDone())
        assertEquals(16, store.coins)
    }

    @Test
    fun `exam unlocks after a passed level and records best score`() {
        val store = ProgressStore(MemoryStore()).apply { createProfile("سارا") }
        assertFalse(store.examUnlocked)
        assertEquals(0, store.examBest)

        store.recordExercise(Topic.ADD, 1, 3, 5)
        assertTrue(store.examUnlocked)

        val first = store.recordExam(8, 10)
        assertEquals(80, first.percent)
        assertTrue(first.passed)
        assertTrue(first.newBest)
        assertTrue(first.medal)
        assertEquals(32, first.coins) // ۸ درست × ۲ سکه × ۲ جایزه‌ی قبولی
        assertEquals(80, store.examBest)
        assertEquals(1, store.examAttempts)
        assertEquals(1, store.examMedals)

        val worse = store.recordExam(5, 10)
        assertEquals(50, worse.percent)
        assertFalse(worse.passed)
        assertFalse(worse.newBest)
        assertEquals(10, worse.coins)
        assertEquals(80, store.examBest)
        assertEquals(2, store.examAttempts)
        assertEquals(1, store.examMedals)
    }

    @Test
    fun `sound and timed settings default off-safe and can be toggled`() {
        val kv = MemoryStore()
        val store = ProgressStore(kv)
        assertTrue("صدا به‌صورت پیش‌فرض روشن است", store.soundEnabled)
        assertFalse("حالت زمان‌دار پیش‌فرض خاموش است", store.timedMode)
        store.saveSoundEnabled(false)
        store.saveTimedMode(true)
        val again = ProgressStore(kv)
        assertFalse(again.soundEnabled)
        assertTrue(again.timedMode)
        // این تنظیمات عمومی‌اند و با عوض شدن پروفایل از بین نمی‌روند
        again.createProfile("سارا")
        assertFalse(again.soundEnabled)
        assertTrue(again.timedMode)
    }

    @Test
    fun `theme defaults to follow system with blue palette`() {
        val store = ProgressStore(MemoryStore())
        assertEquals(ThemeMode.SYSTEM, store.themeMode)
        assertEquals(ThemePalette.BLUE, store.themePalette)
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("neon"))
        assertEquals(ThemePalette.BLUE, ThemePalette.fromKey(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey(null))
    }

    @Test
    fun `theme choice is saved and read back per store`() {
        val kv = MemoryStore()
        val store = ProgressStore(kv)
        store.createProfile("سارا")
        for (mode in ThemeMode.entries) {
            store.saveThemeMode(mode)
            assertEquals(mode, ProgressStore(kv).themeMode)
        }
        for (palette in ThemePalette.entries) {
            store.saveThemePalette(palette)
            assertEquals(palette, ProgressStore(kv).themePalette)
        }
        assertEquals(0, store.coins)
        assertEquals("سارا", store.childName)
    }

    @Test
    fun `theme keys are distinct and stable`() {
        assertEquals(3, ThemeMode.entries.map { it.key }.distinct().size)
        assertEquals(3, ThemePalette.entries.map { it.key }.distinct().size)
        assertEquals("system", ThemeMode.SYSTEM.key)
        assertEquals("blue", ThemePalette.BLUE.key)
        assertEquals(listOf("system", "light", "dark"), ThemeMode.entries.map { it.key })
        assertEquals(listOf("blue", "pink", "green"), ThemePalette.entries.map { it.key })
    }

    @Test
    fun `avatars list is not empty and names are short`() {
        assertTrue(AVATARS.size >= 6)
        assertEquals(AVATARS.size, AVATARS.distinct().size)
        val store = ProgressStore(MemoryStore()).apply { createProfile("  " + "x".repeat(40) + "  ") }
        assertTrue(store.childName.length <= 20)
        assertTrue(AVATARS.first() == store.avatar)
    }

    // ---------- به‌روزرسانی ----------

    @Test
    fun `version comparison handles v prefix and different lengths`() {
        assertTrue(UpdateChecker.isNewer("v2.1.0", "2.0.0"))
        assertTrue(UpdateChecker.isNewer("2.0.1", "2.0.0"))
        assertTrue(UpdateChecker.isNewer("2.10.0", "2.9.9"))
        assertTrue(UpdateChecker.isNewer("3.0", "2.9.9"))
        assertFalse(UpdateChecker.isNewer("v2.0.0", "2.0.0"))
        assertFalse(UpdateChecker.isNewer("2.0.0", "2.0.1"))
        assertFalse(UpdateChecker.isNewer("1.9.9", "2.0.0"))
    }

    @Test
    fun `update messages are friendly and offline safe`() {
        val offline = UpdateChecker.messageFor("2.0.0", null)
        assertTrue(offline.contains("بدون اینترنت"))
        assertLatin(offline, "پیام به‌روزرسانی")
        val newer = UpdateChecker.messageFor("2.0.0", "v2.1.0" to "https://github.com/Behzadgit88/Avan/releases/latest")
        assertTrue(newer.contains("2.1.0") && newer.contains("https://github.com/Behzadgit88/Avan/releases/latest"))
        assertLatin(newer, "پیام به‌روزرسانی")
        val same = UpdateChecker.messageFor("2.0.0", "v2.0.0" to "https://github.com/Behzadgit88/Avan/releases/latest")
        assertTrue(same.contains("به‌روز"))
    }

    // ---------- رقم‌های انگلیسی در همه‌ی متن‌ها ----------

    @Test
    fun `generated prompts and hints only use Latin digits`() {
        val rnd = Random(14)
        for (topic in Topic.entries) {
            for (level in 1..MathEngine.LEVELS_PER_TOPIC) {
                repeat(4) {
                    val q = MathEngine.makeQuestion(topic, level, rnd)
                    assertLatin(q.prompt, "متن سؤال")
                    assertLatin(q.equation, "معادله")
                    assertLatin(Hints.detailed(q), "راهنما")
                    MathEngine.makeOptions(q, rnd).forEach { opt -> assertLatin(opt.toString(), "گزینه") }
                }
            }
        }
    }

    @Test
    fun `no Persian or Arabic digits anywhere in app source strings`() {
        val root = java.io.File("src/main/java/ir/avan/math")
        assertTrue("پوشه‌ی سورس پیدا نشد: ${root.absolutePath}", root.isDirectory)
        val pattern = nonLatinDigits
        val offenders = mutableListOf<String>()
        root.listFiles { f -> f.name.endsWith(".kt") }?.forEach { f ->
            f.readLines().forEachIndexed { i, line ->
                if (pattern.containsMatchIn(line)) offenders.add("${f.name}:${i + 1}: ${line.trim().take(80)}")
            }
        }
        assertTrue("رقم فارسی/عربی پیدا شد:\n" + offenders.joinToString("\n"), offenders.isEmpty())
    }
}
