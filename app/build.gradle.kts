plugins {
    alias(libs.plugins.android.application)

    // Plugin de conexão com Firebase
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.cuidavida"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.cuidavida"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Firebase: gerenciamento das versões das bibliotecas
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    // Firebase Authentication: cadastro e login
    implementation("com.google.firebase:firebase-auth")
    // Firebase Firestore: banco de dados para armazenar os medicamentos
    implementation("com.google.firebase:firebase-firestore")
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}