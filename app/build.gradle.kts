plugins {
    id("com.android.application")
}

android {
    namespace = "com.indianbrains.seermaithamizh"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.indianbrains.seermaithamizh"
        minSdk = 24
        targetSdk = 36
        versionCode = 6
        versionName = "v1.3"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    buildFeatures {
        viewBinding = true
    }

    // Enable deprecation warnings for Java source code
    tasks.withType<JavaCompile> {
        options.compilerArgs.add("-Xlint:deprecation")
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.navigation:navigation-fragment:2.9.4")
    implementation("androidx.navigation:navigation-ui:2.9.4")
    implementation("com.github.blennerSilva:AwesomeDialog:2.0.6")
    implementation(project(mapOf("path" to ":richeditor")))
    implementation("androidx.emoji2:emoji2-emojipicker:1.6.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
}
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}
