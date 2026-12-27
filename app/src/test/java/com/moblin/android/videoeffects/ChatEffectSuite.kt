package com.moblin.android.videoeffects

import com.moblin.android.platform.coregraphics.CGRect
import com.moblin.android.platform.coregraphics.CGSize
import com.moblin.android.various.settings.SettingsAlignment
import com.moblin.android.various.settings.SettingsWidgetLayout
import org.junit.Test
import kotlin.test.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

data class ChatEffectRectCase(val alignment: SettingsAlignment, val rect: CGRect) {
    val testDescription: String
        get() = alignment.rawValue
}

@RunWith(RobolectricTestRunner::class)
class ChatEffectSuite {
    private val streamSize = CGSize(width = 1920.0, height = 1080.0)
    private val chatSize = CGSize(width = 384.0, height = 100.0)

    private fun layout(alignment: SettingsAlignment): SettingsWidgetLayout {
        var layout = SettingsWidgetLayout()
        layout = layout.copy(
            x = 10.0,
            y = 20.0,
            width = 20.0,
            height = 50.0,
            alignment = alignment,
        )
        return layout
    }

    @Test
    fun chatIsAtBottomOfBox() {
        val cases = listOf(
            ChatEffectRectCase(SettingsAlignment.topLeft, CGRect(x = 192.0, y = 656.0, width = 384.0, height = 100.0)),
            ChatEffectRectCase(SettingsAlignment.topRight, CGRect(x = 1344.0, y = 656.0, width = 384.0, height = 100.0)),
            ChatEffectRectCase(SettingsAlignment.center, CGRect(x = 960.0, y = 926.0, width = 384.0, height = 100.0)),
            ChatEffectRectCase(SettingsAlignment.bottomLeft, CGRect(x = 192.0, y = 764.0, width = 384.0, height = 100.0)),
        )
        for (testCase in cases) {
            val box = chatEffectBox(layout(testCase.alignment), streamSize)
            assertEquals(testCase.rect, chatEffectRect(box, chatSize))
        }
    }
}
