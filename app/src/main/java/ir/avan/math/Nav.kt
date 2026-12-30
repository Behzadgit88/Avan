package ir.avan.math

/**
 * قواعد ناوبری نسخه‌ی 2.0.2:
 * - شروع برنامه از «خانه» وقتی پروفایل هست (وگرنه صفحه‌ی نام فقط بار اول)
 * - بعد از برگشت از پس‌زمینه دوباره از «خانه» شروع می‌شود
 * - Back به صفحه‌ی والد می‌رود؛ خروج از برنامه فقط با دو بار Back در خانه
 */
object Nav {
    const val EXIT_CONFIRM_MS = 2000L
    const val EXIT_HINT = "برای خروج دوباره بزن"

    fun initialScreen(hasProfiles: Boolean): String = if (hasProfiles) "home" else "welcome"

    /** صفحه‌ی والد هر صفحه برای دکمه‌ی Back. */
    fun parentOf(screen: String, mode: QuizMode): String = when (screen) {
        "quiz" -> if (mode == QuizMode.LEVEL) "levels" else "home"
        "lesson" -> "levels"
        "story" -> "stories"
        "stories", "levels", "profiles", "settings", "report", "welcome", "home" -> "home"
        else -> "home"
    }

    /** در این صفحه‌ها Back اول پیام می‌دهد و Back دوم (تا دو ثانیه) از برنامه خارج می‌کند. */
    fun isExitGuarded(screen: String): Boolean = screen == "home" || screen == "welcome"

    fun isExitConfirmed(lastBackAt: Long, now: Long): Boolean = lastBackAt > 0L && now - lastBackAt <= EXIT_CONFIRM_MS
}
