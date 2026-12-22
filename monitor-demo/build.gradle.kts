plugins {
    id("com.android.application")
    kotlin("android")
}
android {
    namespace = "dev.nadeemaslam.monitordemo"
    compileSdk = 36
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    defaultConfig {
        minSdk = 26
        targetSdk = 36
    }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
    implementation(project(":handoff"))
}
