package com.zipsync.app

import android.app.Application
import com.zipsync.app.build.BuildHub
import com.zipsync.app.build.BuildNotifications
import com.zipsync.app.git.GitEnvironment

class ZipSyncApp : Application() {
    override fun onCreate() {
        super.onCreate()
        GitEnvironment.prepare(filesDir)
        BuildHub.init(this)
        BuildNotifications.createChannels(this)
    }
}
