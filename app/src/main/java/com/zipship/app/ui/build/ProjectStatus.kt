package com.zipship.app.ui.build

import androidx.compose.ui.graphics.Color
import com.zipship.app.build.BuildRecord
import com.zipship.app.build.BuildState

enum class ProjectStatus(val color: Color, val description: String) {
    BUILDING(Color(0xFF3B82F6), "building"),
    FAILED(Color(0xFFD64545), "build failed"),
    UNCOMMITTED(Color(0xFFE0A100), "uncommitted changes"),
    PASSED(Color(0xFF2E9E44), "build passed");

    companion object {
        fun of(record: BuildRecord?, uncommitted: Boolean): ProjectStatus? = when {
            record?.state?.active == true -> BUILDING
            record?.state == BuildState.FAILED -> FAILED
            uncommitted -> UNCOMMITTED
            record?.state == BuildState.PASSED -> PASSED
            else -> null
        }
    }
}
