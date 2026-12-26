package com.siam.siamo.presentation.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom stroke-based vector icon set designed specifically for SIAMO.
 * Avoids adding heavy external icon dependencies while maintaining a
 * unified 24dp geometric stroke language.
 */
object SiamoIcons {

    val Chats: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoChats",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 5.5f)
                horizontalLineTo(18.5f)
                curveTo(20.16f, 5.5f, 21.5f, 6.84f, 21.5f, 8.5f)
                verticalLineTo(14.5f)
                curveTo(21.5f, 16.16f, 20.16f, 17.5f, 18.5f, 17.5f)
                horizontalLineTo(10.5f)
                lineTo(6.2f, 20.3f)
                curveTo(5.7f, 20.62f, 5.05f, 20.26f, 5.05f, 19.66f)
                verticalLineTo(17.5f)
                horizontalLineTo(5.5f)
                curveTo(3.84f, 17.5f, 2.5f, 16.16f, 2.5f, 14.5f)
                verticalLineTo(8.5f)
                curveTo(2.5f, 6.84f, 3.84f, 5.5f, 5.5f, 5.5f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(8f, 10.5f)
                horizontalLineTo(16f)
                moveTo(8f, 13.7f)
                horizontalLineTo(13f)
            }
        }.build()
    }

    val Calls: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoCalls",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.6f, 4.0f)
                horizontalLineTo(9.1f)
                curveTo(9.6f, 4.0f, 10.03f, 4.34f, 10.15f, 4.82f)
                lineTo(10.85f, 7.65f)
                curveTo(10.95f, 8.05f, 10.82f, 8.47f, 10.51f, 8.74f)
                lineTo(8.95f, 10.1f)
                curveTo(10.0f, 12.2f, 11.8f, 14.0f, 13.9f, 15.05f)
                lineTo(15.26f, 13.49f)
                curveTo(15.53f, 13.18f, 15.95f, 13.05f, 16.35f, 13.15f)
                lineTo(19.18f, 13.85f)
                curveTo(19.66f, 13.97f, 20.0f, 14.4f, 20.0f, 14.9f)
                verticalLineTo(17.4f)
                curveTo(20.0f, 18.84f, 18.83f, 20.0f, 17.39f, 20.0f)
                curveTo(10.0f, 19.6f, 4.4f, 14.0f, 4.0f, 6.61f)
                curveTo(4.0f, 5.17f, 5.16f, 4.0f, 6.6f, 4.0f)
                close()
            }
        }.build()
    }

    val Status: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoStatus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Outer segmented halo ring representing brief moments
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.2f)
                arcTo(8.8f, 8.8f, 0f, false, true, 20.1f, 8.6f)
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(20.5f, 12.6f)
                arcTo(8.8f, 8.8f, 0f, false, true, 12.6f, 20.8f)
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(9.0f, 20.25f)
                arcTo(8.8f, 8.8f, 0f, false, true, 8.8f, 3.85f)
            }
            // Inner dot
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(12f, 9.6f)
                arcTo(2.4f, 2.4f, 0f, true, true, 11.99f, 9.6f)
                close()
            }
        }.build()
    }

    val Profile: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoProfile",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 11.2f)
                arcTo(3.6f, 3.6f, 0f, true, true, 12.01f, 11.2f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.2f, 19.6f)
                curveTo(5.6f, 16.0f, 8.4f, 14.0f, 12f, 14.0f)
                curveTo(15.6f, 14.0f, 18.4f, 16.0f, 18.8f, 19.6f)
            }
        }.build()
    }

    val Search: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoSearch",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 4.2f)
                arcTo(6.8f, 6.8f, 0f, true, true, 10.99f, 4.2f)
                close()
                moveTo(16.0f, 16.0f)
                lineTo(20.0f, 20.0f)
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoClose",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(7f, 7f)
                lineTo(17f, 17f)
                moveTo(17f, 7f)
                lineTo(7f, 17f)
            }
        }.build()
    }

    val Shield: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoShield",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.2f)
                lineTo(19.0f, 6.0f)
                verticalLineTo(11.3f)
                curveTo(19.0f, 15.8f, 15.9f, 19.2f, 12f, 20.8f)
                curveTo(8.1f, 19.2f, 5.0f, 15.8f, 5.0f, 11.3f)
                verticalLineTo(6.0f)
                lineTo(12f, 3.2f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.2f, 12.1f)
                lineTo(11.1f, 14.0f)
                lineTo(15.0f, 10.0f)
            }
        }.build()
    }

    val Copy: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoCopy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.0f, 9.0f)
                horizontalLineTo(18.0f)
                curveTo(19.1f, 9.0f, 20.0f, 9.9f, 20.0f, 11.0f)
                verticalLineTo(18.5f)
                curveTo(20.0f, 19.6f, 19.1f, 20.5f, 18.0f, 20.5f)
                horizontalLineTo(11.0f)
                curveTo(9.9f, 20.5f, 9.0f, 19.6f, 9.0f, 18.5f)
                verticalLineTo(9.0f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.0f, 5.5f)
                verticalLineTo(5.0f)
                curveTo(15.0f, 4.17f, 14.33f, 3.5f, 13.5f, 3.5f)
                horizontalLineTo(6.0f)
                curveTo(4.9f, 3.5f, 4.0f, 4.4f, 4.0f, 5.5f)
                verticalLineTo(13.5f)
                curveTo(4.0f, 14.33f, 4.67f, 15.0f, 5.5f, 15.0f)
                horizontalLineTo(6.0f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoCheck",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 12.6f)
                lineTo(10.0f, 17.0f)
                lineTo(18.8f, 7.2f)
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoLock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.2f, 10.6f)
                horizontalLineTo(16.8f)
                curveTo(17.9f, 10.6f, 18.8f, 11.5f, 18.8f, 12.6f)
                verticalLineTo(18.2f)
                curveTo(18.8f, 19.3f, 17.9f, 20.2f, 16.8f, 20.2f)
                horizontalLineTo(7.2f)
                curveTo(6.1f, 20.2f, 5.2f, 19.3f, 5.2f, 18.2f)
                verticalLineTo(12.6f)
                curveTo(5.2f, 11.5f, 6.1f, 10.6f, 7.2f, 10.6f)
                close()
                moveTo(8.5f, 10.6f)
                verticalLineTo(7.8f)
                curveTo(8.5f, 5.87f, 10.07f, 4.3f, 12.0f, 4.3f)
                curveTo(13.93f, 4.3f, 15.5f, 5.87f, 15.5f, 7.8f)
                verticalLineTo(10.6f)
            }
        }.build()
    }

    val Edit: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoEdit",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.8f, 19.2f)
                lineTo(8.4f, 18.3f)
                lineTo(18.2f, 8.5f)
                curveTo(18.9f, 7.8f, 18.9f, 6.6f, 18.2f, 5.9f)
                lineTo(18.1f, 5.8f)
                curveTo(17.4f, 5.1f, 16.2f, 5.1f, 15.5f, 5.8f)
                lineTo(5.7f, 15.6f)
                lineTo(4.8f, 19.2f)
                close()
            }
        }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoChevronRight",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 6.0f)
                lineTo(15.5f, 12.0f)
                lineTo(9.5f, 18.0f)
            }
        }.build()
    }

    val Back: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoBack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.0f, 5.5f)
                lineTo(8.5f, 12.0f)
                lineTo(15.0f, 18.5f)
            }
        }.build()
    }

    val Camera: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoCamera",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.0f, 8.2f)
                horizontalLineTo(7.3f)
                lineTo(8.8f, 5.8f)
                horizontalLineTo(15.2f)
                lineTo(16.7f, 8.2f)
                horizontalLineTo(20.0f)
                curveTo(20.83f, 8.2f, 21.5f, 8.87f, 21.5f, 9.7f)
                verticalLineTo(17.5f)
                curveTo(21.5f, 18.33f, 20.83f, 19.0f, 20.0f, 19.0f)
                horizontalLineTo(4.0f)
                curveTo(3.17f, 19.0f, 2.5f, 18.33f, 2.5f, 17.5f)
                verticalLineTo(9.7f)
                curveTo(2.5f, 8.87f, 3.17f, 8.2f, 4.0f, 8.2f)
                close()
                moveTo(12.0f, 10.6f)
                arcTo(3.0f, 3.0f, 0f, true, true, 11.99f, 10.6f)
                close()
            }
        }.build()
    }

    val Globe: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoGlobe",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12.0f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(3.8f, 12.0f)
                horizontalLineTo(20.2f)
                moveTo(12.0f, 3.5f)
                curveTo(14.5f, 6.2f, 15.6f, 9.1f, 15.6f, 12.0f)
                curveTo(15.6f, 14.9f, 14.5f, 17.8f, 12.0f, 20.5f)
                moveTo(12.0f, 3.5f)
                curveTo(9.5f, 6.2f, 8.4f, 9.1f, 8.4f, 12.0f)
                curveTo(8.4f, 14.9f, 9.5f, 17.8f, 12.0f, 20.5f)
            }
        }.build()
    }

    val Palette: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoPalette",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 3.5f)
                curveTo(7.3f, 3.5f, 3.5f, 7.1f, 3.5f, 11.6f)
                curveTo(3.5f, 16.0f, 7.1f, 19.6f, 11.5f, 19.6f)
                horizontalLineTo(13.2f)
                curveTo(14.3f, 19.6f, 15.1f, 18.7f, 15.1f, 17.7f)
                curveTo(15.1f, 17.2f, 14.9f, 16.8f, 14.6f, 16.4f)
                curveTo(14.3f, 16.1f, 14.1f, 15.6f, 14.1f, 15.1f)
                curveTo(14.1f, 14.1f, 14.9f, 13.3f, 16.0f, 13.3f)
                horizontalLineTo(17.9f)
                curveTo(19.4f, 13.3f, 20.6f, 12.1f, 20.6f, 10.6f)
                curveTo(20.6f, 6.6f, 16.7f, 3.5f, 12.0f, 3.5f)
                close()
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(8.0f, 11.2f); arcTo(1.1f, 1.1f, 0f, true, true, 7.99f, 11.2f); close()
                moveTo(10.8f, 7.6f); arcTo(1.1f, 1.1f, 0f, true, true, 10.79f, 7.6f); close()
                moveTo(15.0f, 8.2f); arcTo(1.1f, 1.1f, 0f, true, true, 14.99f, 8.2f); close()
            }
        }.build()
    }

    val Cloud: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoCloud",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.0f, 18.2f)
                horizontalLineTo(17.5f)
                curveTo(19.7f, 18.2f, 21.3f, 16.5f, 21.3f, 14.4f)
                curveTo(21.3f, 12.5f, 19.9f, 10.9f, 18.0f, 10.6f)
                curveTo(17.4f, 7.5f, 14.7f, 5.2f, 11.5f, 5.2f)
                curveTo(8.0f, 5.2f, 5.2f, 7.9f, 5.0f, 11.4f)
                curveTo(3.6f, 11.9f, 2.7f, 13.3f, 2.7f, 14.8f)
                curveTo(2.7f, 16.7f, 4.3f, 18.2f, 6.2f, 18.2f)
                close()
            }
        }.build()
    }

    val Storage: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoStorage",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 7.0f)
                horizontalLineTo(19.0f)
                verticalLineTo(11.0f)
                horizontalLineTo(5.0f)
                close()
                moveTo(5.0f, 13.0f)
                horizontalLineTo(19.0f)
                verticalLineTo(17.0f)
                horizontalLineTo(5.0f)
                close()
            }
        }.build()
    }

    val Help: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoHelp",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(9.7f, 9.4f)
                curveTo(9.7f, 8.1f, 10.7f, 7.2f, 12.0f, 7.2f)
                curveTo(13.3f, 7.2f, 14.3f, 8.0f, 14.3f, 9.2f)
                curveTo(14.3f, 10.4f, 13.3f, 11.0f, 12.4f, 11.6f)
                curveTo(12.1f, 11.8f, 12.0f, 12.2f, 12.0f, 12.8f)
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(12.0f, 15.8f); arcTo(1.0f, 1.0f, 0f, true, true, 11.99f, 15.8f); close()
            }
        }.build()
    }

    val Logout: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoLogout",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.0f, 4.5f)
                horizontalLineTo(6.0f)
                curveTo(5.17f, 4.5f, 4.5f, 5.17f, 4.5f, 6.0f)
                verticalLineTo(18.0f)
                curveTo(4.5f, 18.83f, 5.17f, 19.5f, 6.0f, 19.5f)
                horizontalLineTo(10.0f)
                moveTo(15.2f, 8.2f)
                lineTo(19.0f, 12.0f)
                lineTo(15.2f, 15.8f)
                moveTo(19.0f, 12.0f)
                horizontalLineTo(9.5f)
            }
        }.build()
    }

    val Trash: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoTrash",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 7.0f)
                horizontalLineTo(19.0f)
                moveTo(9.0f, 7.0f)
                verticalLineTo(5.0f)
                horizontalLineTo(15.0f)
                verticalLineTo(7.0f)
                moveTo(7.0f, 7.0f)
                lineTo(7.8f, 18.8f)
                curveTo(7.85f, 19.5f, 8.4f, 20.0f, 9.1f, 20.0f)
                horizontalLineTo(14.9f)
                curveTo(15.6f, 20.0f, 16.15f, 19.5f, 16.2f, 18.8f)
                lineTo(17.0f, 7.0f)
            }
        }.build()
    }

    val Plus: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoPlus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }.build()
    }

    val Send: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoSend",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.5f, 4.0f)
                lineTo(3.5f, 10.6f)
                lineTo(10.6f, 13.4f)
                lineTo(13.4f, 20.5f)
                lineTo(20.5f, 4.0f)
                close()
                moveTo(10.6f, 13.4f)
                lineTo(20.5f, 4.0f)
            }
        }.build()
    }

    val Attach: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoAttach",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.5f, 6.8f)
                lineTo(8.3f, 15.0f)
                curveTo(7.1f, 16.2f, 7.1f, 18.1f, 8.3f, 19.3f)
                curveTo(9.5f, 20.5f, 11.4f, 20.5f, 12.6f, 19.3f)
                lineTo(19.6f, 12.3f)
                curveTo(21.4f, 10.5f, 21.4f, 7.6f, 19.6f, 5.8f)
                curveTo(17.8f, 4.0f, 14.9f, 4.0f, 13.1f, 5.8f)
                lineTo(6.1f, 12.8f)
                curveTo(4.9f, 14.0f, 4.9f, 15.9f, 6.1f, 17.1f)
            }
        }.build()
    }

    val Smile: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoSmile",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(8.5f, 14.2f)
                curveTo(9.4f, 15.6f, 10.6f, 16.3f, 12f, 16.3f)
                curveTo(13.4f, 16.3f, 14.6f, 15.6f, 15.5f, 14.2f)
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(9.0f, 10.0f); arcTo(1.0f, 1.0f, 0f, true, true, 8.99f, 10.0f); close()
                moveTo(15.0f, 10.0f); arcTo(1.0f, 1.0f, 0f, true, true, 14.99f, 10.0f); close()
            }
        }.build()
    }

    val Reply: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoReply",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 7.0f)
                lineTo(4.5f, 12.0f)
                lineTo(9.5f, 17.0f)
                moveTo(4.5f, 12.0f)
                horizontalLineTo(14.5f)
                curveTo(17.5f, 12.0f, 19.5f, 14.0f, 19.5f, 17.0f)
                verticalLineTo(18.5f)
            }
        }.build()
    }

    val Forward: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoForward",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.5f, 7.0f)
                lineTo(19.5f, 12.0f)
                lineTo(14.5f, 17.0f)
                moveTo(19.5f, 12.0f)
                horizontalLineTo(9.5f)
                curveTo(6.5f, 12.0f, 4.5f, 14.0f, 4.5f, 17.0f)
                verticalLineTo(18.5f)
            }
        }.build()
    }

    val Mic: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoMic",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4.0f)
                curveTo(10.3f, 4.0f, 9.0f, 5.3f, 9.0f, 7.0f)
                verticalLineTo(11.5f)
                curveTo(9.0f, 13.2f, 10.3f, 14.5f, 12f, 14.5f)
                curveTo(13.7f, 14.5f, 15.0f, 13.2f, 15.0f, 11.5f)
                verticalLineTo(7.0f)
                curveTo(15.0f, 5.3f, 13.7f, 4.0f, 12f, 4.0f)
                close()
                moveTo(6.5f, 11.5f)
                curveTo(6.5f, 14.6f, 8.9f, 17.0f, 12f, 17.0f)
                curveTo(15.1f, 17.0f, 17.5f, 14.6f, 17.5f, 11.5f)
                moveTo(12f, 17.0f)
                verticalLineTo(20.0f)
                moveTo(9.0f, 20.0f)
                horizontalLineTo(15.0f)
            }
        }.build()
    }

    val File: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoFile",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.0f, 4.0f)
                horizontalLineTo(13.5f)
                lineTo(18.0f, 8.5f)
                verticalLineTo(18.5f)
                curveTo(18.0f, 19.3f, 17.3f, 20.0f, 16.5f, 20.0f)
                horizontalLineTo(7.0f)
                curveTo(6.2f, 20.0f, 5.5f, 19.3f, 5.5f, 18.5f)
                verticalLineTo(5.5f)
                curveTo(5.5f, 4.7f, 6.2f, 4.0f, 7.0f, 4.0f)
                close()
                moveTo(13.5f, 4.0f)
                verticalLineTo(8.5f)
                horizontalLineTo(18.0f)
            }
        }.build()
    }

    val Image: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoImage",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 5.5f)
                horizontalLineTo(19.0f)
                curveTo(19.8f, 5.5f, 20.5f, 6.2f, 20.5f, 7.0f)
                verticalLineTo(17.0f)
                curveTo(20.5f, 17.8f, 19.8f, 18.5f, 19.0f, 18.5f)
                horizontalLineTo(5.0f)
                curveTo(4.2f, 18.5f, 3.5f, 17.8f, 3.5f, 17.0f)
                verticalLineTo(7.0f)
                curveTo(3.5f, 6.2f, 4.2f, 5.5f, 5.0f, 5.5f)
                close()
                moveTo(4.0f, 16.5f)
                lineTo(9.0f, 11.5f)
                lineTo(13.0f, 15.5f)
                lineTo(15.5f, 13.0f)
                lineTo(20.0f, 17.0f)
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(15.2f, 9.0f); arcTo(1.2f, 1.2f, 0f, true, true, 15.19f, 9.0f); close()
            }
        }.build()
    }

    val Video: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoVideo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 7.0f)
                horizontalLineTo(14.5f)
                curveTo(15.3f, 7.0f, 16.0f, 7.7f, 16.0f, 8.5f)
                verticalLineTo(15.5f)
                curveTo(16.0f, 16.3f, 15.3f, 17.0f, 14.5f, 17.0f)
                horizontalLineTo(4.5f)
                curveTo(3.7f, 17.0f, 3.0f, 16.3f, 3.0f, 15.5f)
                verticalLineTo(8.5f)
                curveTo(3.0f, 7.7f, 3.7f, 7.0f, 4.5f, 7.0f)
                close()
                moveTo(16.0f, 10.5f)
                lineTo(20.5f, 8.0f)
                verticalLineTo(16.0f)
                lineTo(16.0f, 13.5f)
            }
        }.build()
    }

    val Clock: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoClock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(12f, 7.5f)
                verticalLineTo(12.2f)
                lineTo(15.2f, 14.0f)
            }
        }.build()
    }

    val CheckDouble: ImageVector by lazy {
        ImageVector.Builder(
            name = "SiamoCheckDouble",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.5f, 12.6f)
                lineTo(6.5f, 16.6f)
                lineTo(14.0f, 7.8f)
                moveTo(9.5f, 12.6f)
                lineTo(13.5f, 16.6f)
                lineTo(21.0f, 7.8f)
            }
        }.build()
    }
}
