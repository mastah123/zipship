package com.zipship.app.ui.build

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.zipship.app.install.ApkStatus
import com.zipship.app.install.ApkVersion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** True while the app inside one of these APKs is installed. Checked again when you return to ZipShip. */
@Composable
fun rememberInstalled(paths: List<String>): Boolean {
    val context = LocalContext.current
    var checks by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { checks++ }
    val installed by produceState(false, paths, checks) {
        value = paths.isNotEmpty() && withContext(Dispatchers.IO) { ApkStatus.installed(context, paths) }
    }
    return installed
}

/** The installed version of an app, or null when it is not installed. Checked again when you return to ZipShip. */
@Composable
fun rememberInstalledVersion(packageName: String?): ApkVersion? {
    val context = LocalContext.current
    var checks by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { checks++ }
    val version by produceState<ApkVersion?>(null, packageName, checks) {
        value = if (packageName == null) null else withContext(Dispatchers.IO) { ApkStatus.installedVersion(context, packageName) }
    }
    return version
}
