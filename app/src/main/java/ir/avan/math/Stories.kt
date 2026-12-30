package ir.avan.math

/** سؤال آخر هر قصه: یک مسئله‌ی چهارگزینه‌ای که جوابش با همان اعداد قصه سنجیده می‌شود. */
data class StoryQuiz(
    val prompt: String,
    val topic: Topic,
    val a: Int,
    val b: Int,
    val answer: Int,
    val options: List<Int>,
    val explanation: String,
) {
    /** جواب درست بر اساس عملیات ریاضی؛ تست‌ها درستی آن را با [answer] مقایسه می‌کنند. */
    val computed: Int
        get() = when (topic) {
            Topic.ADD -> a + b
            Topic.SUB -> a - b
            Topic.MUL -> a * b
        }
}


/**
 * نام کودک در متن‌های قصه ثابت نیست: در داده با «{نام}» نوشته می‌شود و هنگام
 * نمایش و خواندن با صدا، نام پروفایل فعال جایش را می‌گیرد. اگر نامی ثبت نشده
 * باشد، «قهرمان» استفاده می‌شود.
 */
fun renderChildName(template: String, childName: String?): String =
    template.replace("{نام}", ProgressRules.encouragementName(childName))

fun StoryPage.textFor(childName: String?): String = renderChildName(text, childName)
fun StoryQuiz.promptFor(childName: String?): String = renderChildName(prompt, childName)
fun StoryQuiz.explanationFor(childName: String?): String = renderChildName(explanation, childName)

/** جنس تصویر هر صفحه؛ تصویر برداری همه‌ی صفحه‌ها از همین شکل‌ها ساخته می‌شود. */
enum class ArtKind { APPLE, BUS, PENCIL, FLOWER, COOKIE, FISH, BOOK, KITE, CANDY, BALLOON, STAR, ORANGE }

/**
 * یک صفحه‌ی قصه: متن + تصویر برداری.
 * تصویر [total] شکل از جنس [art] را نشان می‌دهد که [crossed] تای اولشان خط‌خورده است؛
 * [perRow] تعداد شکل در هر ردیف است.
 */
data class StoryPage(
    val text: String,
    val art: ArtKind,
    val total: Int,
    val crossed: Int = 0,
    val perRow: Int = 5,
)

/** یک قصه‌ی ریاضی: چند صفحه‌ی تصویری + یک سؤال تعاملی در پایان. */
data class Story(
    val id: Int,
    val title: String,
    val emoji: String,
    val pages: List<StoryPage>,
    val quiz: StoryQuiz,
)

private fun page(text: String, art: ArtKind, total: Int, crossed: Int = 0, perRow: Int = 5) =
    StoryPage(text, art, total, crossed, perRow)

/**
 * دوازده قصه‌ی ریاضی پایه‌ی سوم؛ هر قصه 7 صفحه‌ی تصویری دارد و همه‌ی عددها با رقم‌های انگلیسی نوشته شده‌اند.
 * هر صفحه دست‌کم یک عدد دارد و در هر قصه دست‌کم یک جمله‌ی محاسبه‌ی کامل (مثل 3 × 4 = 12) آمده است.
 */
val STORIES: List<Story> = listOf(
    Story(
        id = 0,
        title = "سبدهای سیب",
        emoji = "🍎",
        pages = listOf(
            page("{نام} صبح زود به مغازه‌ی میوه‌فروشی رفت. روی پیشخوان 3 سبد بزرگ سیب گذاشته بودند.", ArtKind.APPLE, 3, perRow = 3),
            page("در هر سبد 4 سیب قرمز و خوشمزه بود. {نام} خواست بداند روی هم چند سیب وجود دارد.", ArtKind.APPLE, 4, perRow = 4),
            page("{نام} اولین سبد را خالی کرد و سیب‌ها را یکی‌یکی شمرد: 1، 2، 3، 4.", ArtKind.APPLE, 4, perRow = 4),
            page("اگر بخواهیم همه را یکی‌یکی بشماریم وقت زیادی می‌گیرد. {نام} یادش آمد که می‌تواند از ضرب استفاده کند: 3 × 4.", ArtKind.APPLE, 12, perRow = 4),
            page("3 × 4 = 12. پس روی پیشخوان 12 سیب بود.", ArtKind.APPLE, 12, perRow = 4),
            page("{نام} 3 سیب را برای مامان و خودش کنار گذاشت: 12 − 3 = 9. پس 9 سیب در سبدها ماند.", ArtKind.APPLE, 12, crossed = 3, perRow = 4),
            page("{نام} با خوشحالی به مامان گفت: در هر سبد 4 سیب بود و 3 سبد داشتیم، پس 12 سیب داشتیم!", ArtKind.APPLE, 12, perRow = 4),
        ),
        quiz = StoryQuiz(
            prompt = "در این سه سبد روی هم چند سیب بود؟",
            topic = Topic.MUL, a = 3, b = 4, answer = 12,
            options = listOf(12, 10, 9, 7),
            explanation = "در هر سبد 4 سیب است و 3 سبد داریم: 3 × 4 = 12",
        ),
    ),
    Story(
        id = 1,
        title = "اتوبوس مدرسه",
        emoji = "🚌",
        pages = listOf(
            page("صبح زود، 18 دانش‌آموز سوار اتوبوس مدرسه شدند. {نام} هم یکی از آن‌ها بود.", ArtKind.BUS, 18, perRow = 6),
            page("اتوبوس اول در ایستگاه خیابان گل ایستاد. در این ایستگاه 5 دانش‌آموز پیاده شدند.", ArtKind.BUS, 18, crossed = 5, perRow = 6),
            page("{نام} با خودش گفت: «برای اینکه بفهمم چند نفر مانده‌اند باید تفریق کنم: 18 − 5.»", ArtKind.BUS, 18, crossed = 5, perRow = 6),
            page("18 − 5 = 13. پس 13 دانش‌آموز در اتوبوس مانده بودند.", ArtKind.BUS, 13, perRow = 5),
            page("اتوبوس دوباره راه افتاد. در ایستگاه بعدی 2 دانش‌آموز دیگر پیاده شدند.", ArtKind.BUS, 13, crossed = 2, perRow = 5),
            page("13 − 2 = 11. حالا 11 دانش‌آموز در اتوبوس بودند.", ArtKind.BUS, 11, perRow = 6),
            page("اتوبوس با 11 دانش‌آموز به مدرسه رسید و {نام} اول از همه پیاده شد.", ArtKind.BUS, 11, perRow = 6),
        ),
        quiz = StoryQuiz(
            prompt = "چند دانش‌آموز در اتوبوس باقی ماندند؟",
            topic = Topic.SUB, a = 18, b = 5, answer = 13,
            options = listOf(13, 12, 14, 11),
            explanation = "از 18 نفر، 5 نفر پیاده شدند: 18 − 5 = 13",
        ),
    ),
    Story(
        id = 2,
        title = "مدادهای رنگی",
        emoji = "✏️",
        pages = listOf(
            page("{نام} یک جعبه مداد رنگی داشت که در آن 7 مداد بود.", ArtKind.PENCIL, 7, perRow = 4),
            page("نیلوفر، دوست {نام}، 6 مداد رنگی دیگر به او هدیه داد.", ArtKind.PENCIL, 6, perRow = 3),
            page("{نام} مدادها را کنار هم گذاشت و برای شمردن آن‌ها نوشت: 7 + 6.", ArtKind.PENCIL, 13, perRow = 5),
            page("7 + 6 = 13. حالا {نام} 13 مداد رنگی دارد.", ArtKind.PENCIL, 13, perRow = 5),
            page("{نام} 2 مداد را به خواهرش داد تا با هم نقاشی بکشند.", ArtKind.PENCIL, 13, crossed = 2, perRow = 5),
            page("13 − 2 = 11. پس 11 مداد رنگی برای {نام} مانده است.", ArtKind.PENCIL, 11, perRow = 4),
            page("{نام} با 11 مدادش یک نقاشی قشنگ کشید و از همه‌ی مدادهایش مراقبت کرد.", ArtKind.PENCIL, 11, perRow = 4),
        ),
        quiz = StoryQuiz(
            prompt = "{نام} حالا چند مداد رنگی دارد؟",
            topic = Topic.ADD, a = 7, b = 6, answer = 13,
            options = listOf(13, 12, 14, 15),
            explanation = "7 مداد داشت و 6 مداد دیگر گرفت: 7 + 6 = 13",
        ),
    ),
    Story(
        id = 3,
        title = "باغچه‌ی گل",
        emoji = "🌷",
        pages = listOf(
            page("{نام} و پدرش تصمیم گرفتند در حیاط گل بکارند. آن‌ها 5 ردیف درست کردند.", ArtKind.FLOWER, 5, perRow = 5),
            page("در هر ردیف 3 گل شمعدانی کاشتند.", ArtKind.FLOWER, 3, perRow = 3),
            page("برای شمردن همه‌ی گل‌ها، {نام} نوشت: 5 × 3.", ArtKind.FLOWER, 15, perRow = 5),
            page("5 × 3 = 15. در حیاط 15 گل شمعدانی زیبا روییده است.", ArtKind.FLOWER, 15, perRow = 5),
            page("بعدازظهر 4 گل دیگر هم شکفتند. {نام} با خودش گفت: 15 + 4 = 19.", ArtKind.FLOWER, 19, perRow = 5),
            page("حالا در باغچه 19 گل داریم؛ 15 گل شمعدانی و 4 گل دیگر.", ArtKind.FLOWER, 19, perRow = 5),
            page("{نام} هر روز ساعت 7 صبح به باغچه می‌رود و 19 گل را آب می‌دهد.", ArtKind.FLOWER, 19, perRow = 5),
        ),
        quiz = StoryQuiz(
            prompt = "در باغچه چند گل شمعدانی کاشته شده است؟",
            topic = Topic.MUL, a = 5, b = 3, answer = 15,
            options = listOf(15, 8, 10, 12),
            explanation = "5 ردیف داریم و در هر ردیف 3 گل: 5 × 3 = 15",
        ),
    ),
    Story(
        id = 4,
        title = "شیرینی‌های جشن",
        emoji = "🍪",
        pages = listOf(
            page("برای جشن مدرسه، مادر {نام} 20 شیرینی پخته بود.", ArtKind.COOKIE, 20, perRow = 5),
            page("آن‌ها 8 شیرینی را در ظرف بزرگ گذاشتند و بقیه را در جعبه چیدند.", ArtKind.COOKIE, 20, crossed = 8, perRow = 5),
            page("{نام} پرسید: «در جعبه چند شیرینی است؟» برای پیدا کردن جواب باید تفریق کند: 20 − 8.", ArtKind.COOKIE, 20, crossed = 8, perRow = 5),
            page("20 − 8 = 12. پس در جعبه 12 شیرینی بود.", ArtKind.COOKIE, 12, perRow = 4),
            page("در راه مدرسه 3 شیرینی از جعبه خورده شد.", ArtKind.COOKIE, 12, crossed = 3, perRow = 4),
            page("12 − 3 = 9. حالا 9 شیرینی در جعبه مانده است.", ArtKind.COOKIE, 9, perRow = 5),
            page("جشن با 9 شیرینی خوشمزه و کلی خنده شروع شد!", ArtKind.COOKIE, 9, perRow = 5),
        ),
        quiz = StoryQuiz(
            prompt = "در جعبه چند شیرینی قرار گرفت؟",
            topic = Topic.SUB, a = 20, b = 8, answer = 12,
            options = listOf(12, 11, 13, 10),
            explanation = "از 20 شیرینی، 8 تا در ظرف بود: 20 − 8 = 12",
        ),
    ),
    Story(
        id = 5,
        title = "ماهی‌های قرمز",
        emoji = "🐟",
        pages = listOf(
            page("{نام} در تنگ آب، 9 ماهی قرمز کوچک داشت.", ArtKind.FISH, 9, perRow = 5),
            page("عمویش 8 ماهی قرمز دیگر آورد و در تنگ گذاشت.", ArtKind.FISH, 8, perRow = 4),
            page("برای اینکه بداند حالا چند ماهی دارد، نوشت: 9 + 8.", ArtKind.FISH, 17, perRow = 6),
            page("9 + 8 = 17. پس در تنگ 17 ماهی قرمز شنا می‌کند.", ArtKind.FISH, 17, perRow = 6),
            page("{نام} 4 ماهی را به دوستش هدیه داد.", ArtKind.FISH, 17, crossed = 4, perRow = 6),
            page("17 − 4 = 13. حالا 13 ماهی در تنگ مانده است.", ArtKind.FISH, 13, perRow = 5),
            page("{نام} هر روز صبح به 13 ماهی کوچکش غذا می‌دهد.", ArtKind.FISH, 13, perRow = 5),
        ),
        quiz = StoryQuiz(
            prompt = "{نام} بعد از هدیه‌ی عمویش چند ماهی داشت؟",
            topic = Topic.ADD, a = 9, b = 8, answer = 17,
            options = listOf(17, 16, 18, 15),
            explanation = "9 ماهی داشت و 8 ماهی دیگر آمد: 9 + 8 = 17",
        ),
    ),
    Story(
        id = 6,
        title = "کتاب‌های قفسه",
        emoji = "📚",
        pages = listOf(
            page("در قفسه‌ی کلاس، 15 کتاب داستان بود.", ArtKind.BOOK, 15, perRow = 5),
            page("معلم 9 کتاب تازه‌ی علمی به کلاس آورد.", ArtKind.BOOK, 9, perRow = 5),
            page("روی هم چند کتاب شد؟ {نام} نوشت: 15 + 9.", ArtKind.BOOK, 24, perRow = 6),
            page("15 + 9 = 24. حالا در قفسه 24 کتاب است.", ArtKind.BOOK, 24, perRow = 6),
            page("در زنگ مطالعه 6 کتاب بین دانش‌آموزان تقسیم شد.", ArtKind.BOOK, 24, crossed = 6, perRow = 6),
            page("24 − 6 = 18. پس در قفسه 18 کتاب مانده است.", ArtKind.BOOK, 18, perRow = 6),
            page("{نام} 18 کتاب را مرتب در قفسه چید و یک کتاب هم برای خودش برداشت.", ArtKind.BOOK, 18, perRow = 6),
        ),
        quiz = StoryQuiz(
            prompt = "بعد از آوردن کتاب‌های تازه، در قفسه چند کتاب شد؟",
            topic = Topic.ADD, a = 15, b = 9, answer = 24,
            options = listOf(24, 23, 25, 22),
            explanation = "15 کتاب بود و 9 کتاب آمد: 15 + 9 = 24",
        ),
    ),
    Story(
        id = 7,
        title = "بادبادک‌های جشن",
        emoji = "🪁",
        pages = listOf(
            page("در جشن مدرسه 6 غرفه‌ی بازی برپا بود.", ArtKind.KITE, 6, perRow = 3),
            page("در هر غرفه 7 بادبادک قشنگ می‌فروختند.", ArtKind.KITE, 7, perRow = 4),
            page("{نام} برای فهمیدن تعداد بادبادک‌ها نوشت: 6 × 7.", ArtKind.KITE, 42, perRow = 7),
            page("6 × 7 = 42. پس در جشن 42 بادبادک بود.", ArtKind.KITE, 42, perRow = 7),
            page("در بین روز 12 بادبادک فروخته شد.", ArtKind.KITE, 42, crossed = 12, perRow = 7),
            page("42 − 12 = 30. حالا 30 بادبادک باقی مانده است.", ArtKind.KITE, 30, perRow = 6),
            page("{نام} با 1 بادبادک قرمز بازی کرد و از جشن لذت برد.", ArtKind.KITE, 1, perRow = 1),
        ),
        quiz = StoryQuiz(
            prompt = "در 6 غرفه روی هم چند بادبادک می‌فروختند؟",
            topic = Topic.MUL, a = 6, b = 7, answer = 42,
            options = listOf(42, 36, 40, 13),
            explanation = "6 غرفه داریم و در هر غرفه 7 بادبادک: 6 × 7 = 42",
        ),
    ),
    Story(
        id = 8,
        title = "آب‌نبات‌های دکه",
        emoji = "🍬",
        pages = listOf(
            page("در دکه‌ی مدرسه، 6 شیشه‌ی آب‌نبات بود.", ArtKind.CANDY, 6, perRow = 3),
            page("در هر شیشه 5 آب‌نبات رنگارنگ بود.", ArtKind.CANDY, 5, perRow = 5),
            page("{نام} حساب کرد: 6 × 5.", ArtKind.CANDY, 30, perRow = 6),
            page("6 × 5 = 30. پس در دکه 30 آب‌نبات بود.", ArtKind.CANDY, 30, perRow = 6),
            page("{نام} و دوستانش 9 آب‌نبات خریدند.", ArtKind.CANDY, 30, crossed = 9, perRow = 6),
            page("30 − 9 = 21. پس در دکه 21 آب‌نبات مانده است.", ArtKind.CANDY, 21, perRow = 7),
            page("{نام} 21 آب‌نبات باقی‌مانده را شمرد و به دکه‌دار گفت.", ArtKind.CANDY, 21, perRow = 7),
        ),
        quiz = StoryQuiz(
            prompt = "در 6 شیشه روی هم چند آب‌نبات بود؟",
            topic = Topic.MUL, a = 6, b = 5, answer = 30,
            options = listOf(30, 25, 35, 11),
            explanation = "در هر شیشه 5 آب‌نبات است و 6 شیشه داریم: 6 × 5 = 30",
        ),
    ),
    Story(
        id = 9,
        title = "بادکنک‌های رنگی",
        emoji = "🎈",
        pages = listOf(
            page("برای جشن، {نام} و دوستانش 7 بسته بادکنک خریدند.", ArtKind.BALLOON, 7, perRow = 4),
            page("در هر بسته 4 بادکنک رنگی بود.", ArtKind.BALLOON, 4, perRow = 4),
            page("چند بادکنک خریدند؟ {نام} نوشت: 7 × 4.", ArtKind.BALLOON, 28, perRow = 7),
            page("7 × 4 = 28. پس 28 بادکنک داشتند.", ArtKind.BALLOON, 28, perRow = 7),
            page("در باد، 6 بادکنک ترکید: 28 − 6 = 22.", ArtKind.BALLOON, 28, crossed = 6, perRow = 7),
            page("28 − 6 = 22. پس 22 بادکنک سالم مانده بود.", ArtKind.BALLOON, 22, perRow = 6),
            page("{نام} 22 بادکنک را به کلاس آورد و همه با هم جشن گرفتند.", ArtKind.BALLOON, 22, perRow = 6),
        ),
        quiz = StoryQuiz(
            prompt = "بعد از ترکیدن 6 بادکنک، چند بادکنک سالم ماند؟",
            topic = Topic.SUB, a = 28, b = 6, answer = 22,
            options = listOf(22, 24, 21, 20),
            explanation = "28 بادکنک بود و 6 تا ترکید: 28 − 6 = 22",
        ),
    ),
    Story(
        id = 10,
        title = "شب پرستاره",
        emoji = "🌟",
        pages = listOf(
            page("{نام} شب روی پشت‌بام رفت و 13 ستاره‌ی درخشان شمرد.", ArtKind.STAR, 13, perRow = 5),
            page("کمی بعد 8 ستاره‌ی دیگر هم از پشت ابر پیدا شد.", ArtKind.STAR, 8, perRow = 4),
            page("{نام} برای شمردن همه‌ی ستاره‌ها نوشت: 13 + 8.", ArtKind.STAR, 21, perRow = 7),
            page("13 + 8 = 21. پس آن شب 21 ستاره دیده بود.", ArtKind.STAR, 21, perRow = 7),
            page("{نام} آرزو کرد که 5 ستاره‌ی دیگر هم ببیند: 21 + 5 = 26.", ArtKind.STAR, 26, perRow = 7),
            page("21 + 5 = 26. حالا 26 ستاره در آسمان بود.", ArtKind.STAR, 26, perRow = 7),
            page("{نام} با خوشحالی به مامان گفت: امشب 26 ستاره شمردم!", ArtKind.STAR, 26, perRow = 7),
        ),
        quiz = StoryQuiz(
            prompt = "{نام} اول 13 ستاره و بعد 8 ستاره‌ی دیگر شمرد. روی هم چند ستاره دید؟",
            topic = Topic.ADD, a = 13, b = 8, answer = 21,
            options = listOf(21, 20, 22, 19),
            explanation = "13 ستاره بود و 8 ستاره اضافه شد: 13 + 8 = 21",
        ),
    ),
    Story(
        id = 11,
        title = "پرتقال‌های بازار",
        emoji = "🍊",
        pages = listOf(
            page("{نام} با پدرش به بازار میوه رفت. در جعبه‌ی اول 25 پرتقال بود.", ArtKind.ORANGE, 25, perRow = 5),
            page("مشتری اول 9 پرتقال خرید.", ArtKind.ORANGE, 25, crossed = 9, perRow = 5),
            page("{نام} برای شمردن پرتقال‌های باقی‌مانده نوشت: 25 − 9.", ArtKind.ORANGE, 25, crossed = 9, perRow = 5),
            page("25 − 9 = 16. پس 16 پرتقال در جعبه مانده بود.", ArtKind.ORANGE, 16, perRow = 4),
            page("بعد مشتری بعدی 7 پرتقال دیگر خرید.", ArtKind.ORANGE, 16, crossed = 7, perRow = 4),
            page("16 − 7 = 9. حالا 9 پرتقال در جعبه است.", ArtKind.ORANGE, 9, perRow = 5),
            page("پدر گفت: «آفرین {نام}! با تفریق حساب 9 پرتقال باقی‌مانده را سریع پیدا کردی.»", ArtKind.ORANGE, 9, perRow = 5),
        ),
        quiz = StoryQuiz(
            prompt = "بعد از فروش 9 پرتقال، چند پرتقال در جعبه ماند؟",
            topic = Topic.SUB, a = 25, b = 9, answer = 16,
            options = listOf(16, 15, 17, 14),
            explanation = "از 25 پرتقال، 9 تا فروخته شد: 25 − 9 = 16",
        ),
    ),
)

/** نام فارسی هر جنس تصویر برای زیرنویس تصویر قصه. */
val ArtKind.label: String
    get() = when (this) {
        ArtKind.APPLE -> "سیب"
        ArtKind.BUS -> "اتوبوس"
        ArtKind.PENCIL -> "مداد"
        ArtKind.FLOWER -> "گل"
        ArtKind.COOKIE -> "شیرینی"
        ArtKind.FISH -> "ماهی"
        ArtKind.BOOK -> "کتاب"
        ArtKind.KITE -> "بادبادک"
        ArtKind.CANDY -> "آب‌نبات"
        ArtKind.BALLOON -> "بادکنک"
        ArtKind.STAR -> "ستاره"
        ArtKind.ORANGE -> "پرتقال"
    }

/** گزینه‌های سؤال هر قصه به‌صورت رشته‌ی مرتب‌شده (برای دکمه‌ها). */
fun StoryQuiz.optionLabels(): List<String> = options.map { it.toString() }

/**
 * گزینه‌های سؤال قصه با ترتیب تصادفی برای نمایش؛ در داده‌ی قصه‌ها جواب درست همیشه
 * گزینه‌ی اول است و نباید همان ترتیب به کودک نشان داده شود.
 */
fun StoryQuiz.shuffledOptions(random: kotlin.random.Random = kotlin.random.Random.Default): List<Int> =
    options.shuffled(random)
