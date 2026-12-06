package com.zipship.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.zipship.app.data.TokenVault
import com.zipship.app.git.ErrorText
import com.zipship.app.github.GitHubApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TokenController(private val vault: TokenVault, private val scope: CoroutineScope) {
    var saved by mutableStateOf(vault.hasToken())
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    /** Saves the token only after GitHub accepts it. */
    fun save(token: String) {
        val clean = token.trim()
        if (clean.isEmpty()) {
            message = "Paste a token first."
            return
        }
        scope.launch { verify(clean, store = true) }
    }

    suspend fun check() {
        val token = vault.load() ?: return
        verify(token, store = false)
    }

    fun remove() {
        vault.clear()
        saved = false
        message = "Token removed."
    }

    private suspend fun verify(token: String, store: Boolean) {
        if (busy) return
        busy = true
        message = null
        try {
            val info = withContext(Dispatchers.IO) { GitHubApi(token).tokenInfo() }
            if (store) {
                vault.save(token)
                saved = true
            }
            val expiry = info.expires?.let { "Expires: $it" } ?: "GitHub reported no expiry date."
            message = "Token works for ${info.login}. $expiry"
        } catch (e: Exception) {
            message = ErrorText.describe(e, token)
        } finally {
            busy = false
        }
    }
}
