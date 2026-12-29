package ir.avan.math

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * بررسی سبک نسخه‌ی جدید از GitHub Releases.
 * فقط وقتی خود کاربر دکمه‌ی «بررسی نسخه‌ی جدید» را بزند اجرا می‌شود، به کتابخانه‌ی اضافه‌ای نیاز ندارد
 * و هیچ‌چیز را خودکار دانلود یا نصب نمی‌کند. اگر اینترنت نباشد، فقط پیام دوستانه نشان می‌دهد.
 */
object UpdateChecker {
    const val LATEST_URL = "https://api.github.com/repos/Behzadgit88/Avan/releases/latest"

    /** مقایسه‌ی ساده‌ی نسخه‌ها: true اگر [remote] جدیدتر از [current] باشد. */
    fun isNewer(remote: String, current: String): Boolean {
        fun parts(v: String): List<Int> = v.trim().removePrefix("v").substringBefore("-")
            .split(".").map { it.toIntOrNull() ?: 0 }
        val r = parts(remote)
        val c = parts(current)
        for (i in 0 until maxOf(r.size, c.size)) {
            val rv = r.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        return false
    }

    /** خروجی: (نسخه‌ی جدید، لینک) یا null. */
    fun fetchLatest(): Pair<String, String>? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(LATEST_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "GhahremanRiazi")
            }
            if (conn.responseCode != 200) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").ifBlank { return null }
            val url = json.optString("html_url").ifBlank { return null }
            tag to url
        } catch (e: Exception) {
            null
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    /** پیام نهایی برای نمایش در تنظیمات. */
    fun messageFor(current: String, latest: Pair<String, String>?): String = when {
        latest == null -> "الان نتوانستم به‌روزرسانی را بررسی کنم. اتصال اینترنت را چک کن و بعد دوباره امتحان کن. برنامه بدون اینترنت هم کامل کار می‌کند."
        isNewer(latest.first, current) ->
            "نسخه‌ی جدید ${latest.first} آماده است! 🎉 نسخه‌ی تو $current است. برای دریافت، این صفحه را در مرورگر باز کن (فایل APK را خودت دانلود و نصب می‌کنی):\n${latest.second}"
        else -> "برنامه‌ی تو به‌روز است ✅ (نسخه‌ی $current تازه‌ترین نسخه است)"
    }
}
