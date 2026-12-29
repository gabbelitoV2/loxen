package com.moblin.android.view.controlbar.quickbutton

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.platform.swiftui.AssetImage
import com.moblin.android.platform.swiftui.formPalette

private const val boardButtonCornerRadius = 16.0

@Composable
fun BoardButtonView(image: String, title: String, action: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var fontSize by remember(title) { mutableStateOf(12.sp) }
    val shape = RoundedCornerShape(boardButtonCornerRadius.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = interactionSource, indication = null) { action() }
            .alpha(if (pressed) 0.2f else 1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.5f)
                .clip(shape)
                .background(if (isSystemInDarkTheme()) Color(0xFF2C2C2E) else Color(0xFFE5E5EA))
                .border(1.dp, formPalette().label.copy(alpha = 0.25f), shape),
            contentAlignment = Alignment.Center,
        ) {
            AssetImage(
                name = image,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
        Text(
            text = title,
            color = formPalette().label,
            fontSize = fontSize,
            maxLines = 1,
            softWrap = false,
            onTextLayout = { result ->
                if (result.hasVisualOverflow) {
                    fontSize = (fontSize.value * 0.9f).coerceAtLeast(12f * 0.7f).sp
                }
            },
        )
    }
}
