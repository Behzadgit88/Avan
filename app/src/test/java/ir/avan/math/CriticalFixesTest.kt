package ir.avan.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** تست‌های اصلاح‌های بحرانی نسخه 2.1.0: بکاپ امن، جداسازی پروفایل‌ها و لو نرفتن جواب. */
class CriticalFixesTest {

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

    private fun validBackupData(): MutableMap<String, Any?> = mutableMapOf(
        "profiles" to "1,2",
        "active" to 1,
        "p1/name" to "سارا",
        "p1/avatar" to "🦊",
        "p1/coins" to 120,
        "p1/stars_ADD_1" to 3,
        "p1/unlocked_ADD" to 2,
        "p2/name" to "علی",
        "theme_mode" to "dark",
        "voice_on" to 1,
    )

    @Test
    fun `valid backup passes validation`() {
        val out = Backup.validate(validBackupData())
        assertNotNull(out)
        assertEquals(120, out!!["p1/coins"])
        assertEquals(2, out["p1/unlocked_ADD"])
    }

    @Test
    fun `backup with wrong types is rejected`() {
        // همان سناریوی کرش‌لوپ: active رشته و profiles عدد
        assertNull(Backup.validate(validBackupData().apply { this["active"] = "x" }))
        assertNull(Backup.validate(validBackupData().apply { this["profiles"] = 5 }))
        assertNull(Backup.validate(validBackupData().apply { this["p1/coins"] = "زیاد" }))
        assertNull(Backup.validate(validBackupData().apply { this["p1/name"] = 42 }))
    }

    @Test
    fun `backup with out of range or unknown keys is rejected`() {
        assertNull(Backup.validate(validBackupData().apply { this["p1/stars_ADD_1"] = 999 }))
        assertNull(Backup.validate(validBackupData().apply { this["p1/coins"] = -5 }))
        assertNull(Backup.validate(validBackupData().apply { this["p1/unlocked_ADD"] = 99 }))
        assertNull(Backup.validate(validBackupData().apply { this["evil"] = 1 }))
        assertNull(Backup.validate(validBackupData().apply { this["p9/coins"] = 10 }))
        assertNull(Backup.validate(validBackupData().apply { this["active"] = 7 }))
        assertNull(Backup.validate(validBackupData().apply { this["theme_mode"] = "rainbow" }))
        assertNull(Backup.validate(validBackupData().apply { this["p1/name"] = "x".repeat(500) }))
        assertNull(Backup.validate(validBackupData().apply { this["p1/wrong"] = "not|a|question" }))
    }

    @Test
    fun `legacy global unlocked key migrates to active profile in backup`() {
        val data = validBackupData().apply {
            remove("p1/unlocked_ADD")
            this["unlocked_ADD"] = 7
            this["active"] = 2
        }
        val out = Backup.validate(data)
        assertNotNull(out)
        assertEquals(7, out!!["p2/unlocked_ADD"])
        assertFalse(out.containsKey("unlocked_ADD"))
    }

    @Test
    fun `invalid import leaves existing data untouched`() {
        val kv = Mem()
        val store = ProgressStore(kv)
        store.createProfile("سارا")
        store.recordExercise(Topic.ADD, 1, 5, 5)
        val before = kv.all().toMap()

        val corrupt = """{"app":"ghahreman-riazi","schema":1,"data":{"profiles":5,"active":"x"}}"""
        assertFalse(Backup.import(kv, corrupt))
        assertEquals(before, kv.all().toMap())

        assertFalse(Backup.import(kv, "not json at all"))
        assertEquals(before, kv.all().toMap())

        assertFalse(Backup.import(kv, "x".repeat(Backup.MAX_BACKUP_CHARS + 1)))
        assertEquals(before, kv.all().toMap())
    }

    @Test
    fun `export then import round trips progress`() {
        val source = Mem()
        val store = ProgressStore(source)
        store.createProfile("سارا", "🦊")
        store.recordExercise(Topic.ADD, 1, 5, 5)
        store.createProfile("علی", "🐯")
        val json = Backup.export(source)

        val target = Mem()
        assertTrue(Backup.import(target, json))
        val restored = ProgressStore(target)
        assertEquals(listOf(1, 2), restored.profileIds)
        assertEquals("علی", restored.childName)
        restored.activate(1)
        assertEquals("سارا", restored.childName)
        assertEquals(3, restored.stars(Topic.ADD, 1))
        assertEquals(2, restored.unlockedLevel(Topic.ADD))
    }

    @Test
    fun `unlocked stages are separate per profile`() {
        val kv = Mem()
        val store = ProgressStore(kv)
        val a = store.createProfile("سارا")
        store.recordExercise(Topic.ADD, 1, 5, 5)
        store.recordExercise(Topic.ADD, 2, 5, 5)
        assertEquals(3, store.unlockedLevel(Topic.ADD))

        val b = store.createProfile("علی")
        // کودک دوم نباید مرحله‌های کودک اول را باز ببیند
        assertEquals(1, store.unlockedLevel(Topic.ADD))
        assertEquals(1, store.unlockedLevel(Topic.MUL))

        store.recordExercise(Topic.ADD, 1, 5, 5)
        assertEquals(2, store.unlockedLevel(Topic.ADD))

        store.activate(a)
        assertEquals(3, store.unlockedLevel(Topic.ADD))
        store.activate(b)
        assertEquals(2, store.unlockedLevel(Topic.ADD))

        // حذف پروفایل، کلیدهای بازشده‌ی همان پروفایل را هم پاک می‌کند
        store.deleteProfile(b)
        assertFalse(kv.all().keys.any { it.startsWith("p$b/") })
    }

    @Test
    fun `legacy global unlocked migrates to active profile on startup`() {
        val kv = Mem()
        kv.putString("profiles", "1,2")
        kv.putInt("active", 2)
        kv.putString("p1/name", "سارا")
        kv.putString("p2/name", "علی")
        kv.putInt("unlocked_ADD", 9)
        kv.putInt("unlocked_MUL", 4)

        val store = ProgressStore(kv)
        assertEquals(9, store.unlockedLevel(Topic.ADD))
        assertEquals(4, store.unlockedLevel(Topic.MUL))
        assertFalse(kv.all().containsKey("unlocked_ADD"))

        store.activate(1)
        assertEquals(1, store.unlockedLevel(Topic.ADD))
    }

    @Test
    fun `story options shuffle and keep the correct answer`() {
        for (story in STORIES) {
            val quiz = story.quiz
            val positions = (1..40).map { seed ->
                val shuffled = quiz.shuffledOptions(Random(seed))
                assertEquals(quiz.options.toSet(), shuffled.toSet())
                shuffled.indexOf(quiz.answer)
            }.toSet()
            // جواب نباید همیشه در یک جای ثابت (گزینه‌ی اول) باشد
            assertTrue("قصه ${story.id}", positions.size > 1)
        }
    }
}
