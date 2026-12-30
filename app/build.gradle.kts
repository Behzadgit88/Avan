import java.io.File
import java.net.URL
import java.security.MessageDigest
import java.util.zip.ZipFile

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// نسخه را می‌توان هنگام ساخت (مثلاً از روی تگ v2.1.0 در GitHub Actions) با متغیرهای محیطی تعیین کرد.
val appVersionName: String = System.getenv("AVAN_VERSION_NAME")?.takeIf { it.isNotBlank() } ?: "2.1.0"
val appVersionCode: Int = System.getenv("AVAN_VERSION_CODE")?.toIntOrNull() ?: 20100

val releaseKeystore: File? = System.getenv("ANDROID_KEYSTORE_PATH")
    ?.takeIf { it.isNotBlank() }
    ?.let { File(it) }
    ?.takeIf { it.exists() }
val hasReleaseKeystore = releaseKeystore != null

android {
    namespace = "ir.avan.math"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "ir.avan.math"
        minSdk = 23
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = releaseKeystore
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            // بهینه‌سازی نسخه‌ی انتشار: حذف کد بی‌استفاده (R8) و فشرده‌سازی منابع
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // اگر کیستور انتشار در دسترس نبود (مثلاً بیلد محلی)، با کلید debug امضا می‌شود تا APK قابل نصب بماند.
            signingConfig = if (hasReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    testImplementation("junit:junit:4.13.2")
    // پیاده‌سازی واقعی org.json برای تست واحد بازگردانی پشتیبان (در android.jar فقط stub است)
    testImplementation("org.json:json:20240303")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

// فونت وزیرمتن (مجوز OFL) معمولاً همراه مخزن است؛ اگر فایل‌های باینری‌اش در
// checkout نباشند (مثلاً پوش از راهی که فایل باینری نمی‌پذیرد)، از انتشار رسمی
// v33.003 گرفته و با SHA-256 بررسی می‌شوند تا ساخت در CI متوقف نشود.
val vazirmatnDir = layout.projectDirectory.dir("src/main/res/font")
val fetchVazirmatnFonts by tasks.registering {
    val regular = vazirmatnDir.file("vazirmatn_regular.ttf").asFile
    val bold = vazirmatnDir.file("vazirmatn_bold.ttf").asFile
    onlyIf { !regular.exists() || !bold.exists() }
    doLast {
        fun sha256(file: File): String =
            MessageDigest.getInstance("SHA-256").digest(file.readBytes())
                .joinToString("") { "%02x".format(it) }
        val zip = File(temporaryDir, "vazirmatn-v33.003.zip")
        zip.parentFile.mkdirs()
        URL(
            "https://github.com/rastikerdar/vazirmatn/releases/download/" +
                "v33.003/vazirmatn-v33.003.zip"
        ).openStream().use { input -> zip.outputStream().use { input.copyTo(it) } }
        check(
            sha256(zip) ==
                "0a9afd41967e6f57096a56a181a23f81a2b999b62f1f2a4e4b26736580854fdb"
        ) { "SHA-256 بسته‌ی وزیرمتن با مقدار مورد انتظار یکی نیست" }
        val expected = mapOf(
            "fonts/ttf/Vazirmatn-Regular.ttf" to
                (regular to "b69fd4c680b8f3f225feabcc655a2c585d97627b8f5f5c0f9985e894069f3a56"),
            "fonts/ttf/Vazirmatn-Bold.ttf" to
                (bold to "f635fdbea28f265de395ba83b4b1570dcf2f58d13c65469e61903b1c2d2ae723"),
        )
        ZipFile(zip).use { archive ->
            for ((entryName, target) in expected) {
                val (file, hash) = target
                val entry = archive.getEntry(entryName)
                    ?: error("فایل $entryName در بسته‌ی وزیرمتن پیدا نشد")
                file.parentFile.mkdirs()
                archive.getInputStream(entry).use { input ->
                    file.outputStream().use { input.copyTo(it) }
                }
                check(sha256(file) == hash) { "SHA-256 فایل ${file.name} درست نیست" }
            }
        }
    }
}
tasks.named("preBuild") { dependsOn(fetchVazirmatnFonts) }
