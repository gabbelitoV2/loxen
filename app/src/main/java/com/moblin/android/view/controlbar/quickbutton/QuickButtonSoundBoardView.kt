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
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Label
import com.moblin.android.platform.swiftui.NavigationLink
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.various.model.Model
import com.moblin.android.various.settings.SettingsAlertsMediaGallery
import com.moblin.android.various.settings.SettingsAlertsMediaGalleryItem
import com.moblin.android.LocalModel
import com.moblin.android.various.model.playSoundBoardSound
import com.moblin.android.view.settings.scenes.widgets.widget.alerts.SoundGalleryView
import com.moblin.android.view.controlbar.boardGrid
import com.moblin.android.view.utils.ShortcutSectionView

private fun bundledSoundImage(name: String): String = when (name) {
    "Notification 2" -> "SoundNotification2"
    "Boing" -> "SoundBoing"
    "Cash register" -> "SoundCashRegister"
    "Dingaling" -> "SoundDingaling"
    "Level up" -> "SoundLevelUp"
    "Notification" -> "SoundNotification"
    "SFX magic" -> "SoundSfxMagic"
    "Whoosh" -> "SoundWhoosh"
    "Coin dropping" -> "SoundCoinDropping"
    "Fart" -> "SoundFart"
    "Fart 2" -> "SoundFart2"
    "Bad chili fart" -> "SoundBadChiliFart"
    "Perfect fart" -> "SoundPerfectFart"
    else -> "SoundCustom"
}

@Composable
private fun SoundView(model: Model = LocalModel.current, sound: SettingsAlertsMediaGalleryItem, image: String) {
    BoardButtonView(image = image, title = sound.name) {
        model.playSoundBoardSound(soundId = sound.id)
    }
}

@Composable
fun QuickButtonSoundBoardView(model: Model = LocalModel.current, gallery: SettingsAlertsMediaGallery) {
    Form(title = "Sound board") {
        Section {
            val sounds = gallery.bundledSounds.map { it to bundledSoundImage(name = it.name) } +
                gallery.customSounds.map { it to "SoundCustom" }
            Column(
                modifier = Modifier.fillMaxWidth().boardGrid(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sounds.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEach { (sound, image) ->
                            Box(modifier = Modifier.weight(1f)) {
                                key(sound.id) {
                                    SoundView(model = model, sound = sound, image = image)
                                }
                            }
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        ShortcutSectionView {
            NavigationLink(destination = {
                SoundGalleryView(gallery = gallery, onDeleted = {})
            }) {
                Label("My sounds", systemImage = "speaker.wave.2")
            }
        }
    }
}
