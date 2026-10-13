plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "org.mobile.resort.requests"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    implementation(project(":core"))
}
