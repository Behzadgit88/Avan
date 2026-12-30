package ir.avan.math

/**
 * ابزار دوجهته (Bidi) برای متن‌های فارسی + ریاضی.
 * عبارت‌های ریاضی مثل «5 + 2 = ؟» همیشه باید چپ‌به‌راست دیده شوند،
 * حتی وقتی داخل متن فارسی هستند. رشته‌های خام داده‌ها (موتور/قصه‌ها/درس‌ها)
 * دست نمی‌خورند؛ فقط موقع نمایش، هر عبارت ریاضی داخل نشانگرهای LRI..PDI پیچیده می‌شود.
 */
object Bidi {
    private const val LRI = '\u2066'
    private const val PDI = '\u2069'

    /** یک عبارت را همیشه چپ‌به‌راست نگه می‌دارد. */
    fun ltr(s: String): String = "$LRI$s$PDI"

    /** هر عبارت ریاضی (عدد/علامت‌سؤال + عملگر + عدد/علامت‌سؤال ... = عدد/علامت‌سؤال) را پیدا می‌کند. */
    private val mathSpan = Regex("[؟?\\d]+\\s*[+\\-−×÷]\\s*[؟?\\d]+(?:\\s*[+\\-−×÷]\\s*[؟?\\d]+)*\\s*=\\s*[؟?\\d]+")

    /** همه‌ی عبارت‌های ریاضی داخل یک متن را چپ‌به‌راست می‌پیچد. */
    fun fixMath(s: String): String {
        if (!mathSpan.containsMatchIn(s)) return s
        return mathSpan.replace(s) { ltr(it.value) }
    }

    /** معادله‌ی آماده برای نمایش چپ‌به‌راست: «a عملگر b = نتیجه». */
    fun equation(a: String, symbol: String, b: String, result: String): String = ltr("$a  $symbol  $b  =  $result")

    /** معادله‌ی «جای علامت سؤال»: «a عملگر ؟ = نتیجه». */
    fun missing(a: String, symbol: String, result: String): String = ltr("$a  $symbol  ؟  =  $result")
}
