package com.moblin.android.view.controlbar.quickbutton

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.AssetImage
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsReaction
import com.moblin.android.view.utils.FeatureVideosSectionView
import com.moblin.android.LocalModel
import com.moblin.android.various.FeatureVideo
import com.moblin.android.various.model.triggerReaction

private val appleReactions: Set<SettingsReaction> = setOf(
    SettingsReaction.FIREWORKS,
    SettingsReaction.BALLOONS,
    SettingsReaction.HEARTS,
    SettingsReaction.CONFETTI,
    SettingsReaction.LASERS,
    SettingsReaction.RAIN,
)

private fun isAppleReaction(reaction: SettingsReaction): Boolean = reaction in appleReactions

private fun reactionImageName(reaction: SettingsReaction): String =
    ""

@Composable
private fun ReactionsGridView(model: Model = LocalModel.current, reactions: List<SettingsReaction>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        reactions.chunked(3).forEach { rowReactions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                rowReactions.forEach { reaction ->
                    key(reaction) {
                        Box(modifier = Modifier.weight(1f)) {
                            ReactionCell(model = model, reaction = reaction)
                        }
                    }
                }
                repeat(3 - rowReactions.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ReactionCell(model: Model = LocalModel.current, reaction: SettingsReaction) {
    val palette = formPalette()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x3D767680))
            .clickable(interactionSource = interactionSource, indication = null) {
                model.triggerReaction(reaction)
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .alpha(if (pressed) 0.2f else 1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AssetImage(
                name = reactionImageName(reaction),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                contentScale = ContentScale.Fit,
            )
            ShrinkText(
                text = reaction.toString(),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = palette.accent,
                maxLines = 1,
                minimumScaleFactor = 0.7f,
            )
        }
    }
}

@Composable
private fun ShrinkText(
    text: String,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    color: Color,
    maxLines: Int,
    minimumScaleFactor: Float,
) {
    var currentFontSize by remember(text) { mutableStateOf(fontSize) }
    val minimumFontSize = fontSize * minimumScaleFactor
    val lineHeightRatio = if (fontSize.value > 0f) lineHeight.value / fontSize.value else 1f
    Text(
        text = text,
        color = color,
        fontSize = currentFontSize,
        lineHeight = (currentFontSize.value * lineHeightRatio).sp,
        maxLines = maxLines,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
        onTextLayout = { layoutResult ->
            if (layoutResult.hasVisualOverflow && currentFontSize > minimumFontSize) {
                currentFontSize = (currentFontSize.value - 0.5f).coerceAtLeast(minimumFontSize.value).sp
            }
        },
    )
}

@Composable
fun QuickButtonReactionsView(model: Model = LocalModel.current) {
    Form(title = localized("Reactions")) {
        Section(
            header = localized("Apple"),
            footer = localized("Only works with the front camera."),
        ) {
            ReactionsGridView(
                model = model,
                reactions = SettingsReaction.entries.filter { isAppleReaction(it) },
            )
        }
        Section(
            header = localized("Moblin"),
            footer = localized("Only works on faces in video sources with face effects enabled."),
        ) {
            ReactionsGridView(
                model = model,
                reactions = SettingsReaction.entries.filter { !isAppleReaction(it) },
            )
        }
        FeatureVideosSectionView(videos = listOf(FeatureVideo.reactions))
    }
}
