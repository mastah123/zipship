package com.zipship.app.install

import android.content.Context

/** Tells whether the app inside a downloaded APK is already installed. */
object ApkStatus {
    fun installed(context: Context, paths: List<String>): Boolean = paths.any { installed(context, it) }

    @Suppress("DEPRECATION")
    private fun installed(context: Context, path: String): Boolean {
        val manager = context.packageManager
        val archive = runCatching { manager.getPackageArchiveInfo(path, 0) }.getOrNull() ?: return false
        val installed = runCatching { manager.getPackageInfo(archive.packageName, 0) }.getOrNull()
        return VersionCompare.sameOrNewer(installed?.longVersionCode, archive.longVersionCode)
    }
}
