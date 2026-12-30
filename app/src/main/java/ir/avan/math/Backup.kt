package ir.avan.math

import org.json.JSONObject

/**
 * پشتیبان‌گیری و بازگردانی پیشرفت به‌صورت فایل JSON ساده.
 * فایل با «انتخابگر فایل» خود اندروید (SAF) ذخیره یا باز می‌شود؛ پس به هیچ مجوز حافظه‌ای نیاز نیست.
 */
object Backup {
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

    /** بازگردانی از متن JSON؛ در صورت خرابی یا نامعتبر بودن فایل، false برمی‌گرداند و داده‌ها دست نمی‌خورند. */
    fun import(kv: KeyValueStore, json: String): Boolean {
        return try {
            val root = JSONObject(json)
            if (root.optString("app") != ProgressStore.BACKUP_APP) return false
            if (root.optInt("schema", 0) != ProgressStore.BACKUP_SCHEMA) return false
            val data = root.getJSONObject("data")
            val entries = LinkedHashMap<String, Any>()
            for (key in data.keys()) {
                when (val v = data.get(key)) {
                    is Int -> entries[key] = v
                    is Long -> entries[key] = v.toInt()
                    is String -> entries[key] = v
                    else -> return false
                }
            }
            if (entries.keys.none { it == ProgressStore.KEY_PROFILES_KEY }) return false
            kv.all().keys.toList().forEach { kv.remove(it) }
            entries.forEach { (k, v) -> if (v is Int) kv.putInt(k, v) else kv.putString(k, v as String) }
            true
        } catch (e: Exception) {
            false
        }
    }
}
