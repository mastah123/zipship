package com.zipship.app.ui.importzip

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.zipship.app.share.IncomingZip
import com.zipship.app.share.IncomingZips
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Holds a received zip until a project takes it. */
class IncomingController(private val context: Context, private val scope: CoroutineScope) {
    var pending by mutableStateOf<IncomingZip?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private var job: Job? = null

    init {
        IncomingZips.clearAll(context)
    }

    fun clearError() {
        error = null
    }

    fun receive(uri: Uri, onReady: (IncomingZip) -> Unit) {
        discard()
        loading = true
        job = scope.launch {
            try {
                val zip = withContext(Dispatchers.IO) { IncomingZips.copy(context, uri) }
                pending = zip
                loading = false
                onReady(zip)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Couldn't read the zip."
                loading = false
            }
        }
    }

    fun taken(zip: IncomingZip) {
        if (pending == zip) pending = null
    }

    fun discard() {
        job?.cancel()
        pending?.file?.delete()
        pending = null
        loading = false
        error = null
    }
}
