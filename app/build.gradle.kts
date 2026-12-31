import java.io.File
import java.net.URL
import java.util.Base64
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

// فونت وزیرمتن و تصاویر جنگل/جوجه فایل باینری‌اند و از راه پوش متنی نمی‌آیند؛
// اگر در checkout نباشند، پیش از ساخت آماده می‌شوند: فونت از انتشار رسمی
// وزیرمتن و تصاویر از نسخه‌ی متنی base64 در tools/assets-b64.
val prepareAssets = tasks.register("prepareAssets") {
    doLast {
        val fontDir = File(projectDir, "src/main/res/font")
        val regular = File(fontDir, "vazirmatn_regular.ttf")
        val bold = File(fontDir, "vazirmatn_bold.ttf")
        if (!regular.exists() || !bold.exists()) {
            val zip = File(temporaryDir, "vazirmatn.zip")
            zip.parentFile.mkdirs()
            URL(
                "https://github.com/rastikerdar/vazirmatn/releases/download/" +
                    "v33.003/vazirmatn-v33.003.zip"
            ).openStream().use { input -> zip.outputStream().use { input.copyTo(it) } }
            fontDir.mkdirs()
            ZipFile(zip).use { archive ->
                val entries = mapOf(
                    "fonts/ttf/Vazirmatn-Regular.ttf" to regular,
                    "fonts/ttf/Vazirmatn-Bold.ttf" to bold,
                )
                for ((name, target) in entries) {
                    val entry = archive.getEntry(name)
                        ?: error("font entry not found: $name")
                    archive.getInputStream(entry).use { input ->
                        target.outputStream().use { input.copyTo(it) }
                    }
                }
            }
        }
        val drawableDir = File(projectDir, "src/main/res/drawable-nodpi")
        val encodedDir = File(rootDir, "tools/assets-b64")
        drawableDir.mkdirs()
        for (name in listOf(
            "forest_bg.webp", "chick_happy.webp", "chick_celebrate.webp",
            "chick_thinking.webp", "chick_comfort.webp",
        )) {
            val target = File(drawableDir, name)
            if (!target.exists()) {
                val encoded = File(encodedDir, "$name.b64")
                check(encoded.exists()) { "encoded asset not found: $name" }
                target.writeBytes(
                    Base64.getMimeDecoder().decode(encoded.readText())
                )
            }
        }
    }
}
tasks.named("preBuild") { dependsOn(prepareAssets) }
tasks.matching {
    it.name.startsWith("merge") && it.name.endsWith("Resources") ||
        it.name.startsWith("process") && it.name.endsWith("Resources")
}.configureEach { dependsOn(prepareAssets) }
