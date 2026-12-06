package com.zipship.app

import android.app.Application
import com.zipship.app.git.GitEnvironment

class ZipShipApp : Application() {
    override fun onCreate() {
        super.onCreate()
        GitEnvironment.prepare(filesDir)
    }
}
