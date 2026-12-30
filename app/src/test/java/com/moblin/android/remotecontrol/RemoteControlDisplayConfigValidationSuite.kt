package com.moblin.android.remotecontrol

import com.moblin.android.common.various.RgbColor
import com.moblin.android.platform.codable.codableJson
import com.moblin.android.various.settings.SettingsDisplay
import com.moblin.android.various.settings.SettingsExternalDisplayContent
import com.moblin.android.various.settings.SettingsNetworkInterfaceName
import com.moblin.android.various.settings.SettingsQuickButton
import com.moblin.android.various.settings.SettingsQuickButtonType
import com.moblin.android.various.settings.SettingsZoomAndSceneButtonsLayout
import com.moblin.android.view.controlbar.controlBarPages
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun json(text: String): RemoteControlJsonValue =
    codableJson.decodeFromString(RemoteControlJsonValue.Serializer, text)

private fun copy(display: SettingsDisplay): SettingsDisplay =
    codableJson.decodeFromString(
        SettingsDisplay.serializer(),
        codableJson.encodeToString(SettingsDisplay.serializer(), display),
    )

private fun networkInterfaceName(interfaceName: String, name: String): SettingsNetworkInterfaceName {
    val networkInterfaceName = SettingsNetworkInterfaceName()
    networkInterfaceName.interfaceName = interfaceName
    networkInterfaceName.name = name
    return networkInterfaceName
}

private fun makeButton(type: SettingsQuickButtonType, isOn: Boolean = false): SettingsQuickButton =
    SettingsQuickButton(type = type, imageOn = "", isOn = isOn)

private fun makeDisplay(): SettingsDisplay {
    val display = SettingsDisplay()
    display.buttons = mutableListOf(
        makeButton(SettingsQuickButtonType.torch, isOn = true),
        makeButton(SettingsQuickButtonType.mute),
    )
    display.networkInterfaceNames = mutableListOf(
        networkInterfaceName("en5", "Modem"),
        networkInterfaceName("en6", ""),
    )
    return display
}

private fun isValid(edit: (SettingsDisplay) -> Unit): Boolean {
    val display = makeDisplay()
    val new = copy(display)
    edit(new)
    return isValidRemoteControlDisplayUpdate(display = display, new = new)
}

@RunWith(RobolectricTestRunner::class)
class RemoteControlDisplayConfigValidationSuite {
    @Test
    fun unchangedIsValid() {
        assertTrue(isValid { })
    }

    @Test
    fun togglesAndPickers() {
        assertTrue(isValid { it.vibrate = true })
        assertTrue(isValid { it.show.chat = false })
        assertTrue(isValid { it.quickButtons.bigButtons.value = true })
        assertTrue(isValid { it.externalDisplayContent = SettingsExternalDisplayContent.mirror })
        assertTrue(isValid { it.zoomAndSceneButtonsLayout = SettingsZoomAndSceneButtonsLayout.vertical })
    }

    @Test
    fun portraitVideoOffsetInRange() {
        assertTrue(isValid { it.portraitVideoOffsetFromTop = 1.0 })
        assertFalse(isValid { it.portraitVideoOffsetFromTop = 1.1 })
        assertFalse(isValid { it.portraitVideoOffsetFromTop = -0.1 })
    }

    @Test
    fun buttonsAreKept() {
        assertTrue(isValid { it.buttons.reverse() })
        assertFalse(isValid { it.buttons.removeAt(it.buttons.lastIndex) })
        assertFalse(isValid { it.buttons.add(makeButton(SettingsQuickButtonType.record)) })
        assertFalse(isValid { it.buttons[1] = it.buttons[0] })
        assertFalse(isValid { it.buttons[1].type = SettingsQuickButtonType.record })
    }

    @Test
    fun buttonPage() {
        assertTrue(isValid { it.buttons[0].page.value = controlBarPages })
        assertFalse(isValid { it.buttons[0].page.value = 0 })
        assertFalse(isValid { it.buttons[0].page.value = controlBarPages + 1 })
    }

    @Test
    fun buttonEnabled() {
        assertTrue(isValid { it.buttons[1].enabled.value = false })
        assertFalse(isValid { it.buttons[0].enabled.value = false })
    }

    @Test
    fun buttonColor() {
        assertTrue(isValid { it.buttons[0].backgroundColor = RgbColor(red = 1, green = 2, blue = 3) })
    }

    @Test
    fun networkInterfaceNames() {
        assertTrue(isValid { it.networkInterfaceNames[1].name = "Ethernet" })
        assertTrue(isValid { it.networkInterfaceNames.removeAt(0) })
        assertTrue(isValid { it.networkInterfaceNames.reverse() })
        assertFalse(isValid { it.networkInterfaceNames.add(networkInterfaceName("en7", "")) })
        assertFalse(isValid { it.networkInterfaceNames[1].interfaceName = "en7" })
        assertFalse(isValid { it.networkInterfaceNames[1] = it.networkInterfaceNames[0] })
    }

    @Test
    fun patchKeepsTheRest() {
        val display = makeDisplay()
        display.vibrate = true
        val patch = json("""{"show":{"chat":false},"buttons":[{"type":"Mute","page":3},{"type":"Torch"}]}""")
        val patched = assertNotNull(remoteControlPatched(display, patch))
        assertTrue(patched.vibrate)
        assertFalse(patched.show.chat)
        assertTrue(patched.show.viewers)
        assertEquals(
            listOf(SettingsQuickButtonType.mute, SettingsQuickButtonType.torch),
            patched.buttons.map { it.type },
        )
        assertEquals(listOf(3, 1), patched.buttons.map { it.page.value })
        assertTrue(isValidRemoteControlDisplayUpdate(display = display, new = patched))
    }

    @Test
    fun patchWithoutEveryButtonIsInvalid() {
        val display = makeDisplay()
        val patch = json("""{"buttons":[{"type":"Mute","page":3}]}""")
        val patched = assertNotNull(remoteControlPatched(display, patch))
        assertFalse(isValidRemoteControlDisplayUpdate(display = display, new = patched))
    }

    @Test
    fun patchWithUnknownButtonTypeIsRejected() {
        val patch = json("""{"buttons":[{"type":"Torch"},{"type":"Mutte"}]}""")
        assertNull(remoteControlPatched(makeDisplay(), patch))
    }

    @Test
    fun requestsDecode() {
        fun decoded(text: String): RemoteControlRequest = RemoteControlRequest.fromJson(text)
        assertEquals(RemoteControlRequest.GetDisplay, decoded("""{"getDisplay":{}}"""))
        val update = decoded("""{"updateDisplay":{"display":{"vibrate":true}}}""")
            as RemoteControlRequest.UpdateDisplay
        assertTrue(update.display.vibrate)
        assertTrue(update.display.lowBitrateWarning)
        val patch = decoded("""{"patchDisplay":{"patch":{"vibrate":true}}}""") as RemoteControlRequest.PatchDisplay
        assertEquals(json("""{"vibrate":true}"""), patch.patch)
    }
}
