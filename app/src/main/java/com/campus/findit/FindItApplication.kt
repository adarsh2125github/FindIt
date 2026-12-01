package com.campus.findit

import android.app.Application
import com.campus.findit.data.AppContainer
import com.campus.findit.data.DefaultAppContainer

class FindItApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
