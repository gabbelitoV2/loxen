package com.moblin.android.view.controlbar.quickbutton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.view.controlbar.boardGrid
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
        modifier = Modifier.fillMaxWidth().boardGrid(),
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
                            BoardButtonView(image = reactionImageName(reaction), title = reaction.toString()) {
                                model.triggerReaction(reaction)
                            }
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
