package com.vartis.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vartis.app.ui.theme.VartisBorder
import com.vartis.app.ui.theme.VartisElevated
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisTextPrimary

/**
 * The Vartis mark: a source point with two signal arcs radiating from it —
 * "we're listening to the source for you".
 */
@Composable
fun VartisMark(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Box(
        modifier = modifier
            .size(size)
            .background(VartisElevated, RoundedCornerShape(size * 0.3f))
            .border(1.dp, VartisBorder, RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val origin = Offset(w * 0.36f, w * 0.64f)
            val stroke = w * 0.075f
            drawCircle(VartisEmerald, radius = w * 0.085f, center = origin)
            listOf(0.25f to 1f, 0.42f to 0.5f).forEach { (r, alpha) ->
                val radius = w * r
                drawArc(
                    color = VartisEmerald.copy(alpha = alpha),
                    startAngle = -90f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(origin.x - radius, origin.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
    }
}

@Composable
fun VartisWordmark(modifier: Modifier = Modifier, markSize: Dp = 30.dp) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        VartisMark(size = markSize)
        Text(
            text = "Vartis",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp),
            color = VartisTextPrimary,
        )
    }
}
