package com.zipship.app.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** An arrow pointing up and to the right ("open on GitHub"), drawn with a heavier stroke than the stock icons. */
val ArrowUpRightThick: ImageVector = ImageVector.Builder(
    name = "ArrowUpRightThick",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 3.2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(6.5f, 17.5f)
        lineTo(17f, 7f)
        moveTo(8.5f, 6.5f)
        lineTo(17.5f, 6.5f)
        lineTo(17.5f, 15.5f)
    }
}.build()
