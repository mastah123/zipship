package com.zipship.app.data

import android.content.Context

class AppStore(context: Context) {
    private val prefs = context.getSharedPreferences("zipship", Context.MODE_PRIVATE)

    var setupDone: Boolean
        get() = prefs.getBoolean(KEY_SETUP, false)
        set(value) = prefs.edit().putBoolean(KEY_SETUP, value).apply()

    var downloadOnMobile: Boolean
        get() = prefs.getBoolean(KEY_MOBILE, false)
        set(value) = prefs.edit().putBoolean(KEY_MOBILE, value).apply()

    var lockEnabled: Boolean
        get() = prefs.getBoolean(KEY_LOCK, false)
        set(value) = prefs.edit().putBoolean(KEY_LOCK, value).apply()

    fun loadLibrary(): ProjectLibrary {
        val text = prefs.getString(KEY_LIBRARY, null) ?: return ProjectLibrary()
        return runCatching { LibraryCodec.decode(text) }.getOrElse {
            // Keep the unreadable data so it is not silently overwritten.
            prefs.edit().putString("$KEY_LIBRARY.corrupt", text).apply()
            ProjectLibrary()
        }
    }

    fun saveLibrary(library: ProjectLibrary) {
        prefs.edit().putString(KEY_LIBRARY, LibraryCodec.encode(library)).apply()
    }

    private companion object {
        const val KEY_LIBRARY = "library"
        const val KEY_SETUP = "setupDone"
        const val KEY_MOBILE = "downloadOnMobile"
        const val KEY_LOCK = "lockEnabled"
    }
}
