import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
}

val localProps = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        load(FileInputStream(localFile))
    }
}

fun getApiKey(): String? {
    // priority: local.properties > environment variable
    return (localProps.getProperty("AI_API_KEY") ?: System.getenv("AI_API_KEY"))
}

android {
    namespace = "com.example.foodaichat"
    compileSdk = 36

    // Enable generation of BuildConfig fields (needed for BuildConfig.AI_API_KEY)
    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.example.foodaichat"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Inject AI API key into BuildConfig safely (empty string if not provided)
        val aiKey = getApiKey() ?: ""
        buildConfigField("String", "AI_API_KEY", "\"$aiKey\"")

        // Inject API URL (allow overriding via local.properties or environment variable)
        val apiUrl = (localProps.getProperty("API_URL") ?: System.getenv("API_URL") ?: "https://api.groq.com/openai/v1/chat/completions")
        buildConfigField("String", "API_URL", "\"$apiUrl\"")

        // Inject AI model name (useful for switching providers: default -> llama3-8b-8192)
        val aiModel = (localProps.getProperty("AI_MODEL") ?: System.getenv("AI_MODEL") ?: "llama3-8b-8192")
        buildConfigField("String", "AI_MODEL", "\"$aiModel\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Room (persistence)
    implementation("androidx.room:room-runtime:2.5.2")
    implementation("androidx.room:room-ktx:2.5.2")
    annotationProcessor("androidx.room:room-compiler:2.5.2")

    // Markdown rendering for AI responses
    implementation("io.noties.markwon:core:4.6.2")
    implementation("io.noties.markwon:ext-tables:4.6.2")

    testImplementation(libs.junit)
    testImplementation("androidx.room:room-testing:2.5.2")
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}