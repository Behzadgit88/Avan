package ir.avan.math

import org.json.JSONObject

/**
 * پشتیبان‌گیری و بازگردانی پیشرفت به‌صورت فایل JSON ساده.
 * فایل با «انتخابگر فایل» خود اندروید (SAF) ذخیره یا باز می‌شود؛ پس به هیچ مجوز حافظه‌ای نیاز نیست.
 *
 * بازگردانی امن است: فایل پیش از هر تغییری کامل اعتبارسنجی می‌شود (سقف حجم، فهرست سفید
 * کلیدها، نوع و بازه‌ی هر مقدار) و نوشتن نهایی با یک تراکنش اتمیک انجام می‌شود؛
 * فایل خراب یا دست‌کاری‌شده داده‌ی فعلی را دست نمی‌زند.
 */
object Backup {
    /** سقف حجم فایل پشتیبان (نویسه)؛ پیشرفت واقعی چند کیلوبایت بیشتر نیست. */
    const val MAX_BACKUP_CHARS = 1_000_000

    private const val MAX_ENTRIES = 5_000
    private const val MAX_PROFILES = 20

    fun export(kv: KeyValueStore, nowMillis: Long = System.currentTimeMillis()): String {
        val root = JSONObject()
        root.put("app", ProgressStore.BACKUP_APP)
        root.put("schema", ProgressStore.BACKUP_SCHEMA)
        root.put("exportedAt", nowMillis)
        val data = JSONObject()
        kv.all().forEach { (k, v) ->
            when (v) {
                is Int -> data.put(k, v)
                is Long -> data.put(k, v.toInt())
                is Boolean -> data.put(k, if (v) 1 else 0)
                is String -> data.put(k, v)
            }
        }
        root.put("data", data)
        return root.toString()
    }

    /**
     * بازگردانی از متن JSON؛ در صورت خرابی یا نامعتبر بودن فایل، false برمی‌گرداند
     * و داده‌های فعلی کاملاً دست‌نخورده می‌مانند.
     */
    fun import(kv: KeyValueStore, json: String): Boolean {
        if (json.length > MAX_BACKUP_CHARS) return false
        return try {
            val root = JSONObject(json)
            if (root.opt("app") != ProgressStore.BACKUP_APP) return false
            val schema = root.opt("schema")
            val schemaOk = (schema is Int && schema == ProgressStore.BACKUP_SCHEMA) ||
                (schema is Long && schema == ProgressStore.BACKUP_SCHEMA.toLong())
            if (!schemaOk) return false
            val data = root.opt("data") as? JSONObject ?: return false
            if (data.length() > MAX_ENTRIES) return false
            val raw = LinkedHashMap<String, Any?>()
            for (key in data.keys()) raw[key] = data.get(key)
            val entries = validate(raw) ?: return false
            kv.replaceAll(entries)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * اعتبارسنجی خالص داده‌ی پشتیبان (بدون اندروید، قابل تست واحد):
     * فقط کلیدهای شناخته‌شده با نوع و بازه‌ی درست پذیرفته می‌شوند و کلید قدیمی
     * سراسری «unlocked_» به پروفایل فعال منتقل می‌شود. خروجی null یعنی فایل نامعتبر است.
     */
    fun validate(raw: Map<String, Any?>): Map<String, Any>? {
        if (raw.size > MAX_ENTRIES) return null

        val profilesRaw = raw[ProgressStore.KEY_PROFILES_KEY] as? String ?: return null
        val profileIds = profilesRaw.split(",").map { it.trim().toIntOrNull() ?: return null }
        if (profileIds.isEmpty() || profileIds.size > MAX_PROFILES) return null
        if (profileIds.any { it !in 1..9999 } || profileIds.distinct().size != profileIds.size) return null

        val out = LinkedHashMap<String, Any>()
        out[ProgressStore.KEY_PROFILES_KEY] = profileIds.joinToString(",")

        val active = when (val a = raw[ProgressStore.KEY_ACTIVE]) {
            null -> profileIds.first()
            is Int -> a
            is Long -> if (a in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) a.toInt() else return null
            else -> return null
        }
        if (active !in profileIds) return null
        out[ProgressStore.KEY_ACTIVE] = active

        for ((key, value) in raw) {
            if (key == ProgressStore.KEY_PROFILES_KEY || key == ProgressStore.KEY_ACTIVE) continue
            val normalized = normalizeEntry(key, value, profileIds) ?: return null
            val targetKey = if (key.startsWith(ProgressStore.KEY_UNLOCKED_PREFIX)) {
                "p$active/$key"
            } else {
                key
            }
            val existing = out[targetKey]
            out[targetKey] = if (existing is Int && normalized is Int) maxOf(existing, normalized) else normalized
        }
        return out
    }

    /** یک ورودی را با فهرست سفید کلیدها چک و به نوع نهایی (Int یا String) تبدیل می‌کند. */
    private fun normalizeEntry(key: String, value: Any?, profileIds: List<Int>): Any? {
        fun intIn(range: IntRange): Int? = when (value) {
            is Int -> value.takeIf { it in range }
            is Long -> value.takeIf { it in range.first.toLong()..range.last.toLong() }?.toInt()
            else -> null
        }

        fun stringUpTo(maxLen: Int): String? = (value as? String)?.takeIf { it.length <= maxLen }

        when (key) {
            ProgressStore.KEY_THEME_MODE ->
                return stringUpTo(16)?.takeIf { v -> ThemeMode.entries.any { it.key == v } }
            ProgressStore.KEY_THEME_PALETTE ->
                return stringUpTo(16)?.takeIf { v -> ThemePalette.entries.any { it.key == v } }
            ProgressStore.KEY_VOICE, ProgressStore.KEY_MOTION,
            ProgressStore.KEY_SOUND, ProgressStore.KEY_TIMED,
            -> return intIn(0..1)
        }

        // کلید قدیمی سراسری مرحله‌های بازشده (پیش از پروفایلی شدن)
        if (key.startsWith(ProgressStore.KEY_UNLOCKED_PREFIX)) {
            val topic = key.removePrefix(ProgressStore.KEY_UNLOCKED_PREFIX)
            if (Topic.entries.none { it.name == topic }) return null
            return intIn(1..MathEngine.LEVELS_PER_TOPIC)
        }

        val match = PROFILE_KEY.matchEntire(key) ?: return null
        val id = match.groupValues[1].toIntOrNull() ?: return null
        if (id !in profileIds) return null
        val field = match.groupValues[2]
        return when {
            field == "name" -> stringUpTo(20)
            field == "avatar" -> stringUpTo(16)?.takeIf { it.isNotBlank() }
            field == "coins" || field == "completed" -> intIn(0..1_000_000)
            field == "exam_best" -> intIn(0..100)
            field == "exam_attempts" || field == "medals" -> intIn(0..100_000)
            field == "wrong" -> stringUpTo(20_000)?.takeIf { s ->
                val lines = s.split("\n").filter { it.isNotBlank() }
                lines.size <= 500 && lines.all { Question.fromId(it) != null }
            }
            field == "stories" -> stringUpTo(200)?.takeIf { s ->
                s.isBlank() || s.split(",").all { part ->
                    val n = part.trim().toIntOrNull()
                    n != null && n in 0 until STORIES.size
                }
            }
            field.startsWith("unlocked_") -> {
                val topic = field.removePrefix("unlocked_")
                if (Topic.entries.none { it.name == topic }) null
                else intIn(1..MathEngine.LEVELS_PER_TOPIC)
            }
            else -> {
                val levelMatch = LEVEL_KEY.matchEntire(field) ?: return null
                val kind = levelMatch.groupValues[1]
                val topic = levelMatch.groupValues[2]
                val level = levelMatch.groupValues[3].toIntOrNull() ?: return null
                if (Topic.entries.none { it.name == topic }) return null
                if (level !in 1..MathEngine.LEVELS_PER_TOPIC) return null
                when (kind) {
                    "stars" -> intIn(0..ProgressRules.STARS_PER_LEVEL)
                    "best" -> intIn(0..50)
                    "attempts" -> intIn(0..100_000)
                    else -> null
                }
            }
        }
    }

    private val PROFILE_KEY = Regex("""p(\d{1,4})/(.+)""")
    private val LEVEL_KEY = Regex("""(stars|best|attempts)_([A-Z]+)_(\d{1,2})""")
}
