package org.mobile.resort

import android.app.Application
import org.mobile.resort.core.network.ApiClientFactory

class ResortApplication : Application() {
    val container by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        ApiClientFactory.configure(BuildConfig.API_BASE_URL)
    }
}
