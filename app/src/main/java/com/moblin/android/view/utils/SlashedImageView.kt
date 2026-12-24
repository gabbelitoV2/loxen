package com.moblin.android.view.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.platform.SystemImage
import com.moblin.android.platform.swiftui.formPalette
import kotlin.math.min

private class SlashShape {
    fun path(width: Float, height: Float): Path {
        val side = min(width, height) * 0.85f
        val path = Path()
        path.moveTo(width / 2f - side / 2f, height / 2f - side / 2f)
        path.lineTo(width / 2f + side / 2f, height / 2f + side / 2f)
        return path
    }
}

@Composable
fun SlashedImageView(systemName: String, modifier: Modifier = Modifier) {
    val slashShape = SlashShape()
    val foreground = formPalette().label
    Box(
        modifier = modifier
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                val slash = slashShape.path(size.width, size.height)
                drawPath(
                    path = slash,
                    color = Color.Black,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    blendMode = BlendMode.Clear,
                )
                drawPath(
                    path = slash,
                    color = foreground,
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
                )
            },
    ) {
        SystemImage(name = systemName, fontSize = 17.sp, tint = foreground)
    }
}
