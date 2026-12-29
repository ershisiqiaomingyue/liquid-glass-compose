package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp 1.5dp outline icon set matching the Liquid Glass gallery shots and Ark's 5 tabs.
 * Zero external icon-pack bloat.
 */
object GlassIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()
    }

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.65f,
        pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathData,
        )
    }

    private fun ImageVector.Builder.fillPath(
        pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ) {
        path(fill = SolidColor(Color.Black), pathBuilder = pathData)
    }

    val Play: ImageVector by lazy {
        icon("Play") {
            strokePath(1.6f) {
                moveTo(7.5f, 5.2f)
                lineTo(18.5f, 12f)
                lineTo(7.5f, 18.8f)
                close()
            }
        }
    }

    val ArrowLeft: ImageVector by lazy {
        icon("ArrowLeft") {
            strokePath {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            }
        }
    }

    val ArrowRight: ImageVector by lazy {
        icon("ArrowRight") {
            strokePath {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
                moveTo(13f, 6f)
                lineTo(19f, 12f)
                lineTo(13f, 18f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        icon("ChevronDown") {
            strokePath {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight") {
            strokePath {
                moveTo(9f, 6f)
                lineTo(15f, 12f)
                lineTo(9f, 18f)
            }
        }
    }

    val Archive: ImageVector by lazy {
        icon("Archive") {
            strokePath {
                moveTo(4f, 5f)
                lineTo(20f, 5f)
                lineTo(20f, 9f)
                lineTo(4f, 9f)
                close()
                moveTo(5.5f, 9f)
                lineTo(5.5f, 18.5f)
                quadTo(5.5f, 19.5f, 6.5f, 19.5f)
                lineTo(17.5f, 19.5f)
                quadTo(18.5f, 19.5f, 18.5f, 18.5f)
                lineTo(18.5f, 9f)
                moveTo(10f, 13f)
                lineTo(14f, 13f)
            }
        }
    }

    val Flag: ImageVector by lazy {
        icon("Flag") {
            strokePath {
                moveTo(6f, 20f)
                lineTo(6f, 4.5f)
                lineTo(18f, 4.5f)
                lineTo(15f, 9f)
                lineTo(18f, 13.5f)
                lineTo(6f, 13.5f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        icon("Clock") {
            strokePath {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, true, -0.01f, 0f)
                moveTo(12f, 7.5f)
                lineTo(12f, 12f)
                lineTo(15.2f, 14f)
            }
        }
    }

    val AlarmClock: ImageVector by lazy {
        icon("AlarmClock") {
            strokePath {
                moveTo(12f, 5.5f)
                arcToRelative(7.5f, 7.5f, 0f, true, true, -0.01f, 0f)
                moveTo(12f, 9f)
                lineTo(12f, 13f)
                lineTo(14.6f, 14.5f)
                moveTo(4.5f, 5f)
                lineTo(7f, 3f)
                moveTo(19.5f, 5f)
                lineTo(17f, 3f)
                moveTo(6.5f, 19.5f)
                lineTo(5f, 21f)
                moveTo(17.5f, 19.5f)
                lineTo(19f, 21f)
            }
        }
    }

    val MoreHorizontal: ImageVector by lazy {
        icon("MoreHorizontal") {
            fillPath {
                moveTo(6f, 12f)
                arcToRelative(1.4f, 1.4f, 0f, true, true, -0.01f, 0f)
                moveTo(12f, 12f)
                arcToRelative(1.4f, 1.4f, 0f, true, true, -0.01f, 0f)
                moveTo(18f, 12f)
                arcToRelative(1.4f, 1.4f, 0f, true, true, -0.01f, 0f)
            }
        }
    }

    val Search: ImageVector by lazy {
        icon("Search") {
            strokePath {
                moveTo(11f, 4.5f)
                arcToRelative(6.5f, 6.5f, 0f, true, true, -0.01f, 0f)
                moveTo(16f, 16f)
                lineTo(20f, 20f)
            }
        }
    }

    val Mail: ImageVector by lazy {
        icon("Mail") {
            strokePath {
                moveTo(4f, 6.5f)
                lineTo(20f, 6.5f)
                quadTo(21f, 6.5f, 21f, 7.5f)
                lineTo(21f, 16.5f)
                quadTo(21f, 17.5f, 20f, 17.5f)
                lineTo(4f, 17.5f)
                quadTo(3f, 17.5f, 3f, 16.5f)
                lineTo(3f, 7.5f)
                quadTo(3f, 6.5f, 4f, 6.5f)
                close()
                moveTo(3.5f, 7.5f)
                lineTo(12f, 13f)
                lineTo(20.5f, 7.5f)
            }
        }
    }

    val Check: ImageVector by lazy {
        icon("Check") {
            strokePath(2.4f) {
                moveTo(5f, 12.5f)
                lineTo(9.8f, 17.2f)
                lineTo(19f, 7.2f)
            }
        }
    }

    val Close: ImageVector by lazy {
        icon("Close") {
            strokePath(1.9f) {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            }
        }
    }

    val Sun: ImageVector by lazy {
        icon("Sun") {
            strokePath(1.5f) {
                moveTo(12f, 8.2f)
                arcToRelative(3.8f, 3.8f, 0f, true, true, -0.01f, 0f)
                moveTo(12f, 2.5f); lineTo(12f, 4.5f)
                moveTo(12f, 19.5f); lineTo(12f, 21.5f)
                moveTo(2.5f, 12f); lineTo(4.5f, 12f)
                moveTo(19.5f, 12f); lineTo(21.5f, 12f)
                moveTo(5.3f, 5.3f); lineTo(6.7f, 6.7f)
                moveTo(17.3f, 17.3f); lineTo(18.7f, 18.7f)
                moveTo(18.7f, 5.3f); lineTo(17.3f, 6.7f)
                moveTo(6.7f, 17.3f); lineTo(5.3f, 18.7f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        icon("Moon") {
            strokePath(1.5f) {
                moveTo(18.8f, 14.5f)
                arcToRelative(7.2f, 7.2f, 0f, true, true, -9.3f, -9.3f)
                arcToRelative(5.6f, 5.6f, 0f, false, false, 9.3f, 9.3f)
                close()
            }
        }
    }

    val Cloud: ImageVector by lazy {
        icon("Cloud") {
            fillPath {
                moveTo(7.2f, 18f)
                lineTo(17.2f, 18f)
                arcToRelative(3.8f, 3.8f, 0f, false, false, 0.3f, -7.58f)
                arcToRelative(5.2f, 5.2f, 0f, false, false, -9.9f, -1.2f)
                arcToRelative(4.4f, 4.4f, 0f, false, false, -0.4f, 8.78f)
                close()
            }
        }
    }

    val StopSquare: ImageVector by lazy {
        icon("StopSquare") {
            fillPath {
                moveTo(7.2f, 6f)
                lineTo(16.8f, 6f)
                quadTo(18f, 6f, 18f, 7.2f)
                lineTo(18f, 16.8f)
                quadTo(18f, 18f, 16.8f, 18f)
                lineTo(7.2f, 18f)
                quadTo(6f, 18f, 6f, 16.8f)
                lineTo(6f, 7.2f)
                quadTo(6f, 6f, 7.2f, 6f)
                close()
            }
        }
    }

    val NavigationArrow: ImageVector by lazy {
        icon("NavigationArrow") {
            fillPath {
                moveTo(4f, 11.2f)
                lineTo(19.5f, 4.5f)
                lineTo(12.8f, 20f)
                lineTo(11.3f, 12.7f)
                close()
            }
        }
    }

    val Chat: ImageVector by lazy {
        icon("Chat") {
            strokePath {
                moveTo(5f, 5.5f)
                lineTo(19f, 5.5f)
                quadTo(20.5f, 5.5f, 20.5f, 7f)
                lineTo(20.5f, 15.5f)
                quadTo(20.5f, 17f, 19f, 17f)
                lineTo(9.5f, 17f)
                lineTo(5f, 20f)
                lineTo(5f, 17f)
                quadTo(3.5f, 17f, 3.5f, 15.5f)
                lineTo(3.5f, 7f)
                quadTo(3.5f, 5.5f, 5f, 5.5f)
                close()
            }
        }
    }

    val Inbox: ImageVector by lazy {
        icon("Inbox") {
            strokePath {
                moveTo(5.5f, 5f)
                lineTo(18.5f, 5f)
                lineTo(20.5f, 13f)
                lineTo(20.5f, 18f)
                quadTo(20.5f, 19.5f, 19f, 19.5f)
                lineTo(5f, 19.5f)
                quadTo(3.5f, 19.5f, 3.5f, 18f)
                lineTo(3.5f, 13f)
                close()
                moveTo(3.5f, 13f)
                lineTo(8.5f, 13f)
                lineTo(10f, 15.5f)
                lineTo(14f, 15.5f)
                lineTo(15.5f, 13f)
                lineTo(20.5f, 13f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        icon("Sparkles") {
            strokePath {
                moveTo(12f, 3f)
                quadTo(12f, 10.5f, 19.5f, 12f)
                quadTo(12f, 13.5f, 12f, 21f)
                quadTo(12f, 13.5f, 4.5f, 12f)
                quadTo(12f, 10.5f, 12f, 3f)
                close()
            }
        }
    }

    val Media: ImageVector by lazy {
        icon("Media") {
            strokePath {
                moveTo(4f, 5.5f)
                lineTo(20f, 5.5f)
                quadTo(21f, 5.5f, 21f, 6.5f)
                lineTo(21f, 17.5f)
                quadTo(21f, 18.5f, 20f, 18.5f)
                lineTo(4f, 18.5f)
                quadTo(3f, 18.5f, 3f, 17.5f)
                lineTo(3f, 6.5f)
                quadTo(3f, 5.5f, 4f, 5.5f)
                close()
                moveTo(10f, 9.2f)
                lineTo(15.4f, 12f)
                lineTo(10f, 14.8f)
                close()
            }
        }
    }

    val Compass: ImageVector by lazy {
        icon("Compass") {
            strokePath {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, true, -0.01f, 0f)
                moveTo(15.8f, 8.2f)
                lineTo(13.6f, 13.6f)
                lineTo(8.2f, 15.8f)
                lineTo(10.4f, 10.4f)
                close()
            }
        }
    }

    val Plus: ImageVector by lazy {
        icon("Plus") {
            strokePath {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        icon("Trash") {
            strokePath {
                moveTo(4.5f, 7f)
                lineTo(19.5f, 7f)
                moveTo(9f, 7f)
                lineTo(9.5f, 4.5f)
                lineTo(14.5f, 4.5f)
                lineTo(15f, 7f)
                moveTo(6.5f, 7f)
                lineTo(7.5f, 19.5f)
                lineTo(16.5f, 19.5f)
                lineTo(17.5f, 7f)
            }
        }
    }
}
