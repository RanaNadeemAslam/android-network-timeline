plugins {
    id("com.android.library")
    kotlin("android")
}
android {
    namespace = "dev.nadeemaslam.handoff"
    compileSdk = 36
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    defaultConfig {
        minSdk = 26
    }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
}
