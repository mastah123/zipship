package com.zipship.app.install

object VersionCompare {
    /** True when the installed version is the same as, or newer than, the APK's. */
    fun sameOrNewer(installed: Long?, archive: Long?): Boolean =
        installed != null && archive != null && installed >= archive
}
