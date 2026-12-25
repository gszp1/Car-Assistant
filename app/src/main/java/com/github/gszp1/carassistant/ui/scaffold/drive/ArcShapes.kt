package com.github.gszp1.carassistant.ui.scaffold.drive

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.github.gszp1.carassistant.ui.theme.DrivePalette

private const val ArcGradientSteps = 96

internal data class ArcCurve(val edgeFraction: Float, val controlFraction: Float)

internal val TopArcCurve = ArcCurve(edgeFraction = 0.6f, controlFraction = 1.4f)
internal val BottomArcCurve = ArcCurve(edgeFraction = 0.4f, controlFraction = -0.4f)

internal val FlatTopArcCurve = ArcCurve(edgeFraction = 0.86f, controlFraction = 1.14f)
internal val FlatBottomArcCurve = ArcCurve(edgeFraction = 0.14f, controlFraction = -0.14f)

internal fun topArcPath(size: Size, scale: Float = 1f, curve: ArcCurve = TopArcCurve) =
    Path().apply {
        val edge = size.height * curve.edgeFraction * scale
        moveTo(0f, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width, edge)
        quadraticTo(size.width / 2f, size.height * curve.controlFraction * scale, 0f, edge)
        close()
    }

internal fun bottomArcPath(size: Size, scale: Float = 1f, curve: ArcCurve = BottomArcCurve) =
    Path().apply {
        val edge = size.height * (1f - (1f - curve.edgeFraction) * scale)
        val control = size.height * (1f - (1f - curve.controlFraction) * scale)
        moveTo(0f, size.height)
        lineTo(size.width, size.height)
        lineTo(size.width, edge)
        quadraticTo(size.width / 2f, control, 0f, edge)
        close()
    }

internal fun topArcOutlinePath(size: Size, curve: ArcCurve = TopArcCurve) = Path().apply {
    val edge = size.height * curve.edgeFraction
    moveTo(size.width, edge)
    quadraticTo(size.width / 2f, size.height * curve.controlFraction, 0f, edge)
}

internal fun bottomArcOutlinePath(size: Size, curve: ArcCurve = BottomArcCurve) = Path().apply {
    val edge = size.height * curve.edgeFraction
    moveTo(size.width, edge)
    quadraticTo(size.width / 2f, size.height * curve.controlFraction, 0f, edge)
}

internal fun Modifier.arcBarBackground(
    palette: DrivePalette,
    arcPath: (Size, Float) -> Path,
) = drawWithCache {
    val layers = List(ArcGradientSteps) { step ->
        val fraction = 1f - step / (ArcGradientSteps - 1f)
        arcPath(size, fraction) to palette.barColorAt(fraction)
    }
    onDrawBehind {
        layers.forEach { (path, color) -> drawPath(path, color) }
    }
}

internal fun Modifier.arcOutline(
    color: Color,
    width: Dp,
    outline: (Size) -> Path,
) = drawWithContent {
    drawContent()
    drawPath(
        path = outline(size),
        color = color,
        style = Stroke(width = width.toPx(), cap = StrokeCap.Round)
    )
}
