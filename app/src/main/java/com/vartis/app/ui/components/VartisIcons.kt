package com.vartis.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Vartis' own outline icon set: 24dp grid, 1.75 stroke, round caps/joins.
 * Drawn from path data so the app needs no icon-library dependency and
 * every icon shares one consistent weight. Tint is applied by `Icon`.
 */
object VartisIcons {
    val Menu by lazy { icon("M4 7h16", "M4 12h16", "M4 17h10") }
    val Home by lazy {
        icon(
            "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8",
            "M3 10a2 2 0 0 1 .709-1.528l7-5.999a2 2 0 0 1 2.582 0l7 5.999A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
        )
    }
    val Eye by lazy {
        icon(
            "M2.062 12.348a1 1 0 0 1 0-.696 10.75 10.75 0 0 1 19.876 0 1 1 0 0 1 0 .696 10.75 10.75 0 0 1-19.876 0",
            "M9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0",
        )
    }
    val Bell by lazy {
        icon(
            "M10.268 21a2 2 0 0 0 3.464 0",
            "M3.262 15.326A1 1 0 0 0 4 17h16a1 1 0 0 0 .74-1.673C19.41 13.956 18 12.499 18 8A6 6 0 0 0 6 8c0 4.499-1.411 5.956-2.738 7.326",
        )
    }
    val Settings by lazy { icon("M20 7h-9", "M14 17H4", "M4 7a3 3 0 1 0 6 0a3 3 0 1 0-6 0", "M14 17a3 3 0 1 0 6 0a3 3 0 1 0-6 0") }
    val Info by lazy { icon("M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0", "M12 16v-4", "M12 8h.01") }
    val Plus by lazy { icon("M5 12h14", "M12 5v14") }
    val ArrowLeft by lazy { icon("M12 19l-7-7 7-7", "M19 12H5") }
    val ArrowRight by lazy { icon("M5 12h14", "M12 5l7 7-7 7") }
    val ArrowUp by lazy { icon("M12 19V5", "M5 12l7-7 7 7") }
    val ChevronRight by lazy { icon("M9 18l6-6-6-6") }
    val ChevronDown by lazy { icon("M6 9l6 6 6-6") }
    val Check by lazy { icon("M20 6L9 17l-5-5") }
    val CheckCheck by lazy { icon("M18 6L7 17l-5-5", "M22 10l-7.5 7.5L13 16") }
    val CheckCircle by lazy { icon("M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0", "M9 12l2 2 4-4") }
    val Close by lazy { icon("M18 6L6 18", "M6 6l12 12") }
    val Pause by lazy { icon("M9 5v14", "M15 5v14") }
    val Play by lazy { icon("M7 4.5v15l12-7.5z") }
    val Trash by lazy {
        icon(
            "M3 6h18",
            "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6",
            "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2",
            "M10 11v6", "M14 11v6",
        )
    }
    val ExternalLink by lazy {
        icon("M15 3h6v6", "M10 14L21 3", "M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6")
    }
    val Clock by lazy { icon("M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0", "M12 6v6l4 2") }
    val ShieldCheck by lazy {
        icon(
            "M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z",
            "M9 12l2 2 4-4",
        )
    }
    val Alert by lazy {
        icon("M21.73 18l-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3", "M12 9v4", "M12 17h.01")
    }
    val Sparkle by lazy {
        icon("M12 3l1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9z", "M19 3v4", "M21 5h-4", "M5 18v3", "M6.5 19.5h-3")
    }
    val Sort by lazy { icon("M21 16l-4 4-4-4", "M17 20V4", "M3 8l4-4 4 4", "M7 4v16") }
    val Globe by lazy {
        icon("M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0", "M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20", "M2 12h20")
    }
    val Calendar by lazy {
        icon("M8 2v4", "M16 2v4", "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z", "M3 10h18")
    }
    val Pencil by lazy {
        icon(
            "M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z",
            "M15 5l4 4",
        )
    }
    val User by lazy { icon("M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2", "M8 7a4 4 0 1 0 8 0a4 4 0 1 0-8 0") }
    val Refresh by lazy {
        icon(
            "M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8", "M21 3v5h-5",
            "M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16", "M8 16H3v5",
        )
    }
    val Inbox by lazy {
        icon(
            "M22 12h-6l-2 3h-4l-2-3H2",
            "M5.45 5.11L2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z",
        )
    }
    val Landmark by lazy { icon("M3 22h18", "M6 18v-7", "M10 18v-7", "M14 18v-7", "M18 18v-7", "M12 2l8 5H4z") }
    val Moon by lazy { icon("M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9z") }
    val FileText by lazy {
        icon("M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7z", "M14 2v4a2 2 0 0 0 2 2h4", "M16 13H8", "M16 17H8", "M10 9H8")
    }
    val Activity by lazy { icon("M22 12h-4l-3 9L9 3l-3 9H2") }
    val Link by lazy {
        icon(
            "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71",
            "M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71",
        )
    }
    val Radar by lazy {
        icon(
            "M19.07 4.93A10 10 0 0 0 6.99 3.34", "M4 6h.01", "M2.29 9.62A10 10 0 1 0 21.31 8.35",
            "M16.24 7.76A6 6 0 1 0 8.23 16.67", "M12 18h.01", "M17.99 11.66A6 6 0 0 1 15.77 16.67",
            "M10 12a2 2 0 1 0 4 0a2 2 0 1 0-4 0", "M13.41 10.59l5.66-5.66",
        )
    }
    val Search by lazy { icon("M3 11a8 8 0 1 0 16 0a8 8 0 1 0-16 0", "M21 21l-4.3-4.3") }
}

private fun icon(vararg paths: String, strokeWidth: Float = 1.75f): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        paths.forEach { d ->
            addPath(
                pathData = addPathNodes(d),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
