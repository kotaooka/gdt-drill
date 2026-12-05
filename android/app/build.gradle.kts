import java.util.Properties

plugins {
    id("com.android.application")
}

val ksProps = Properties().also { p ->
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { p.load(it) }
}
fun conf(env: String, key: String): String? = System.getenv(env) ?: ksProps.getProperty(key)
val ksFile: String? = conf("KEYSTORE_FILE", "storeFile")

android {
    namespace = "app.gdtdrill"
    compileSdk = 34

    defaultConfig {
        applicationId = "app.gdtdrill"
        minSdk = 26
        targetSdk = 34
        versionCode = (System.getenv("VERSION_CODE") ?: "1").toInt()
        versionName = System.getenv("VERSION_NAME") ?: "0.6.7"
    }

    signingConfigs {
        if (ksFile != null) create("shared") {
            storeFile = file(ksFile!!)
            storePassword = conf("KEYSTORE_PASSWORD", "storePassword")
            keyAlias = conf("KEY_ALIAS", "keyAlias") ?: "gdt"
            keyPassword = conf("KEY_PASSWORD", "keyPassword")
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfigs.findByName("shared")?.let { signingConfig = it }
        }
    }

    sourceSets {
        getByName("main") {
            assets.srcDir("../../docs")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("androidx.webkit:webkit:1.11.0")
}
