package com.zipship.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.zipship.app.share.IntentReader
import com.zipship.app.ui.AppRoot
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.theme.ZipShipTheme

class MainActivity : ComponentActivity() {
    private val model: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val replayed = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (savedInstanceState == null && !replayed) handle(intent)
        setContent { ZipShipTheme { AppRoot(model) } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        val request = IntentReader.read(intent) ?: return
        val uri = request.zip
        if (uri != null) model.receive(uri, request.projectId) else request.projectId?.let(model::openProject)
    }
}
