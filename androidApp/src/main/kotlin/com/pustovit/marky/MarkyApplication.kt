package com.pustovit.marky

import android.app.Application
import org.koin.android.ext.koin.androidContext

class MarkyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@MarkyApplication)
        }
    }
}
