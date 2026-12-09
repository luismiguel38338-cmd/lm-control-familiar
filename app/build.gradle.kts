plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Google Services: genera los recursos de Firebase (google_app_id,
    // default_web_client_id, ...) a partir de app/google-services.json.
    // ⚠️ Ese archivo NO está en el repositorio: se descarga de la consola de
    // Firebase y se coloca en app/ ANTES de compilar (en CI se añade en el
    // momento de subir el proyecto). Sin él, la compilación falla a propósito:
    // no se inventan credenciales.
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.lmproduce.lmfamilycontrol"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.lmproduce.lmfamilycontrol"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    // Firma fija de LM Control Familiar: TODAS las versiones se firman con
    // la misma llave para que se instalen una sobre otra y para que el SHA-1
    // registrado en Firebase sea siempre el mismo. La llave vive en la raíz
    // del repositorio (en la copia de trabajo app-src se apunta un nivel
    // arriba, al mismo archivo).
    signingConfigs {
        create("lmfamily") {
            storeFile = file("${rootDir}/lmfamily.keystore")
            storePassword = "lmfamily2026"
            keyAlias = "lmfamily"
            keyPassword = "lmfamily2026"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("lmfamily")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("lmfamily")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    // Firebase Auth + Firestore (sin -ktx, decisión de la Fase 1).
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)

    // Credential Manager + Google ID: selector oficial de cuentas de Google.
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)
}
