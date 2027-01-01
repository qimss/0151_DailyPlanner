package com.example.dailyplanner.view.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import com.example.dailyplanner.R

@Composable
fun AnimatedTimeLogo(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_anim")

    val minuteAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "minute_hand"
    )

    val sparkleScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_scale"
    )

    val indigoColor = colorResource(R.color.logo_indigo)
    val blueColor = colorResource(R.color.logo_blue)

    Canvas(modifier = modifier.size(dimensionResource(R.dimen.logo_size))) {
        val scale = size.minDimension / 240f
        val cx = 108f * scale
        val cy = 134f * scale
        val centerPt = Offset(cx, cy)

        drawCircle(
            color = indigoColor,
            radius = 68f * scale,
            center = centerPt,
            style = Stroke(width = 14f * scale)
        )

        val tickWidth = 9f * scale
        drawLine(indigoColor, Offset(cx, 82f * scale), Offset(cx, 92f * scale), tickWidth, StrokeCap.Round)
        drawLine(indigoColor, Offset(cx, 176f * scale), Offset(cx, 186f * scale), tickWidth, StrokeCap.Round)
        drawLine(indigoColor, Offset(56f * scale, cy), Offset(66f * scale, cy), tickWidth, StrokeCap.Round)
        drawLine(indigoColor, Offset(150f * scale, cy), Offset(160f * scale, cy), tickWidth, StrokeCap.Round)

        drawLine(
            color = indigoColor,
            start = centerPt,
            end = Offset(82f * scale, 114f * scale),
            strokeWidth = 11f * scale,
            cap = StrokeCap.Round
        )

        rotate(degrees = minuteAngle, pivot = centerPt) {
            drawLine(
                color = indigoColor,
                start = centerPt,
                end = Offset(cx, cy - 42f * scale),
                strokeWidth = 10f * scale,
                cap = StrokeCap.Round
            )
        }

        drawCircle(color = indigoColor, radius = 10f * scale, center = centerPt)

        val arcRadius = 92f * scale
        drawArc(
            color = blueColor,
            startAngle = -90f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(cx - arcRadius, cy - arcRadius),
            size = Size(arcRadius * 2, arcRadius * 2),
            style = Stroke(width = 15f * scale, cap = StrokeCap.Round)
        )

        val sx = 192f * scale
        val sy = 50f * scale
        val r = 24f * scale * sparkleScale
        val inner = 3f * scale * sparkleScale
        val sparklePath = Path().apply {
            moveTo(sx, sy - r)
            quadraticTo(sx + inner, sy - inner, sx + r, sy)
            quadraticTo(sx + inner, sy + inner, sx, sy + r)
            quadraticTo(sx - inner, sy + inner, sx - r, sy)
            quadraticTo(sx - inner, sy - inner, sx, sy - r)
            close()
        }
        drawPath(path = sparklePath, color = blueColor)
    }
}