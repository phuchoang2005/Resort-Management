plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "org.mobile.resort.core"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26
    }
}
