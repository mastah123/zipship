package com.zipship.app.ui.settings

import com.zipship.app.ui.common.LoadingBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import com.zipship.app.model.TokenExpiry
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.zipship.app.ui.AppViewModel
import com.zipship.app.ui.common.ConfirmDialog
import com.zipship.app.ui.common.SectionCard

@Composable
fun TokenCard(model: AppViewModel) {
    val tokens = model.tokens
    // Deliberately not saveable, so the token is never written to saved instance state.
    var input by remember { mutableStateOf("") }
    var confirmRemove by remember { mutableStateOf(false) }

    SectionCard("GitHub token") {
        Text(
            if (tokens.saved) "✓ Saved and encrypted on this phone."
            else "A fine-grained token lets ZipShip push to your repositories and read builds.",
        )
        if (tokens.saved) {
            val expiresAt = tokens.expiresAt
            val now = System.currentTimeMillis()
            if (expiresAt == 0L) {
                Text("No expiry date reported.")
            } else {
                Text(
                    TokenExpiry.describe(expiresAt, now),
                    color = if (TokenExpiry.isSoon(expiresAt, now)) MaterialTheme.colorScheme.error else Color.Unspecified,
                )
            }
        }
        TokenGuide(saved = tokens.saved)
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text(if (tokens.saved) "Replace token" else "Token") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth(),
        )
        if (tokens.busy) LoadingBar("Checking token…")
        tokens.message?.let { Text(it) }
        tokens.identity?.let { Text("Commits are made as ${it.name} <${it.email}>") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { tokens.save(input); input = "" }, enabled = !tokens.busy && input.isNotBlank()) {
                Text("Check and save")
            }
            if (tokens.saved) {
                TextButton(onClick = model::checkSavedToken, enabled = !tokens.busy) { Text("Test") }
                TextButton(onClick = { confirmRemove = true }, enabled = !tokens.busy) { Text("Remove") }
            }
        }
    }

    if (confirmRemove) {
        ConfirmDialog(
            title = "Remove token?",
            text = "Private repositories will be unavailable until you add a token again.",
            action = "Remove",
            onConfirm = { tokens.remove(); confirmRemove = false },
            onDismiss = { confirmRemove = false },
        )
    }
}
