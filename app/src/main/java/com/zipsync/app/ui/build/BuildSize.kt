package com.zipsync.app.ui.build

import com.zipsync.app.build.BuildRecord
import com.zipsync.app.model.ByteSize
import java.io.File

/**
 * The size to show for a build, or null when it is not known.
 * A downloaded APK shows its real size; before that GitHub's size for the zipped artifact is shown with "about".
 */
fun BuildRecord.sizeLabel(): String? {
    val onPhone = apks.sumOf { File(it).length() }
    return when {
        onPhone > 0 -> ByteSize.format(onPhone)
        sizeBytes > 0 -> "about ${ByteSize.format(sizeBytes)}"
        else -> null
    }
}
