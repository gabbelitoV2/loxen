package com.moblin.android.remotecontrol

import com.moblin.android.platform.codable.codableJson
import com.moblin.android.various.model.updateMacro
import com.moblin.android.various.model.updateMacroAction
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsAutoSceneSwitcher
import com.moblin.android.various.settings.SettingsDjiDevice
import com.moblin.android.various.settings.SettingsGimbalPreset
import com.moblin.android.various.settings.SettingsMacros
import com.moblin.android.various.settings.SettingsMacrosAction
import com.moblin.android.various.settings.SettingsMacrosActionFunction
import com.moblin.android.various.settings.SettingsMacrosActionIfComparison
import com.moblin.android.various.settings.SettingsMacrosEvent
import com.moblin.android.various.settings.SettingsMacrosMacro
import com.moblin.android.various.settings.SettingsMacrosMacroRepeatMode
import com.moblin.android.various.settings.SettingsQuickButtonType
import com.moblin.android.various.settings.SettingsReaction
import com.moblin.android.various.settings.SettingsScene
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private val sceneId = UUID.randomUUID()
private val deletedSceneId = UUID.randomUUID()
private val switcherId = UUID.randomUUID()
private val presetId = UUID.randomUUID()
private val djiDeviceId = UUID.randomUUID()

private fun modified(
    macros: SettingsMacros,
    edit: (SettingsMacros) -> Unit = {},
): List<SettingsMacrosMacro> {
    val copy = codableJson.decodeFromString(
        SettingsMacros.serializer(),
        codableJson.encodeToString(SettingsMacros.serializer(), macros),
    )
    edit(copy)
    return copy.macros
}

private fun encoded(value: SettingsMacrosMacro): String =
    codableJson.encodeToString(SettingsMacrosMacro.serializer(), value)

private fun encoded(value: SettingsMacrosAction): String =
    codableJson.encodeToString(SettingsMacrosAction.serializer(), value)

private fun macro(
    name: String,
    actions: MutableList<SettingsMacrosAction> = mutableListOf(),
): SettingsMacrosMacro {
    val macro = SettingsMacrosMacro()
    macro.name = name
    macro.actions = actions
    return macro
}

private fun action(function: SettingsMacrosActionFunction): SettingsMacrosAction {
    val action = SettingsMacrosAction()
    action.function = function
    return action
}

private fun <T : Enum<T>> enumByName(entries: List<T>, name: String): T =
    entries.first { it.name.replace("_", "").equals(name, ignoreCase = true) }

@RunWith(RobolectricTestRunner::class)
class RemoteControlMacrosValidationSuite {
    class Fixture {
        val database = Database()

        init {
            val scene = SettingsScene(name = "Main")
            scene.id = sceneId
            database.scenes = mutableListOf(scene)
            val switcher = SettingsAutoSceneSwitcher()
            switcher.id = switcherId
            database.autoSceneSwitchers.switchers = mutableListOf(switcher)
            val preset = SettingsGimbalPreset()
            preset.id = presetId
            database.gimbal.presets = mutableListOf(preset)
            val device = SettingsDjiDevice()
            device.id = djiDeviceId
            database.djiDevices.devices = mutableListOf(device)
            val dangling = action(SettingsMacrosActionFunction.SCENE)
            dangling.sceneId = deletedSceneId
            dangling.sceneIds = setOf(deletedSceneId)
            dangling.delay = 0.0
            database.macros.macros = mutableListOf(
                macro("Intro", mutableListOf(dangling, action(SettingsMacrosActionFunction.DELAY))),
                macro("Loop"),
            )
        }
    }

    data class MacrosCase(
        val testDescription: String,
        val index: Int = 0,
        val edit: (SettingsMacros) -> Unit,
    )

    @Test
    fun echoIsAccepted() {
        val fixture = Fixture()
        val macros = modified(fixture.database.macros)
        assertTrue(isValidRemoteControlMacroUpdate(fixture.database, macros[0], macros))
    }

    @Test
    fun invalidChangeIsRefused() {
        val cases = listOf(
            MacrosCase("Empty name") { it.macros[0].name = "" },
            MacrosCase("Name of another macro", index = 1) { it.macros[1].name = "Intro" },
            MacrosCase("New macro with the name of another", index = 2) {
                it.macros = it.macros + macro("Loop")
            },
            MacrosCase("Repeat count zero") { it.macros[0].repeatCount = 0 },
            MacrosCase("Repeat count too big") { it.macros[0].repeatCount = 1_000_001 },
            MacrosCase("Two actions with the same id") {
                it.macros[0].actions[1].id = it.macros[0].actions[0].id
            },
            MacrosCase("Zoom too small") { it.macros[0].actions[1].zoomX = 0.4f },
            MacrosCase("Zoom not finite") { it.macros[0].actions[1].zoomX = Float.POSITIVE_INFINITY },
            MacrosCase("Delay too short") { it.macros[0].actions[1].delay = 0.5 },
            MacrosCase("Delay too long") { it.macros[0].actions[1].delay = 61.0 },
            MacrosCase("New action with delay too long", index = 1) {
                val delay = action(SettingsMacrosActionFunction.DELAY)
                delay.delay = 61.0
                it.macros[1].actions = it.macros[1].actions + delay
            },
            MacrosCase("No actions to run") { it.macros[0].actions[1].ifRunCount = 0 },
            MacrosCase("Too many actions to run") { it.macros[0].actions[1].ifRunCount = 11 },
            MacrosCase("Unknown scene") { it.macros[0].actions[1].sceneId = deletedSceneId },
            MacrosCase("Unknown event scene") { it.macros[0].actions[1].eventSceneId = UUID.randomUUID() },
            MacrosCase("Unknown scene enabled") { it.macros[0].actions[1].sceneIds = setOf(UUID.randomUUID()) },
            MacrosCase("Unknown auto scene switcher") {
                it.macros[0].actions[1].autoSceneSwitcherId = UUID.randomUUID()
            },
            MacrosCase("Unknown gimbal preset") { it.macros[0].actions[1].gimbalPresetId = UUID.randomUUID() },
            MacrosCase("Unknown sound") { it.macros[0].actions[1].soundId = UUID.randomUUID() },
            MacrosCase("Unknown macro") { it.macros[0].actions[1].macroId = UUID.randomUUID() },
            MacrosCase("Unknown DJI device") { it.macros[0].actions[1].djiDevices = setOf(UUID.randomUUID()) },
            MacrosCase("Button that is not a filter") {
                it.macros[0].actions[1].filters = setOf(enumByName(SettingsQuickButtonType.entries, "torch"))
            },
        )
        for (testCase in cases) {
            val fixture = Fixture()
            val macros = modified(fixture.database.macros, testCase.edit)
            assertFalse(
                isValidRemoteControlMacroUpdate(fixture.database, macros[testCase.index], macros),
                testCase.testDescription,
            )
        }
    }

    @Test
    fun validChangeIsAccepted() {
        val cases = listOf(
            MacrosCase("Renamed") { it.macros[0].name = "Outro" },
            MacrosCase("New macro", index = 2) {
                it.macros = it.macros + macro("My macro")
            },
            MacrosCase("Repeat count at the limits") { it.macros[0].repeatCount = 1_000_000 },
            MacrosCase("Zoom at the lower limit") { it.macros[0].actions[1].zoomX = 0.5f },
            MacrosCase("Delay at the limits") { it.macros[0].actions[1].delay = 60.0 },
            MacrosCase("Actions to run at the upper limit") { it.macros[0].actions[1].ifRunCount = 10 },
            MacrosCase("Kept unknown scene and delay out of range") {
                it.macros[0].actions[0].function = SettingsMacrosActionFunction.DELAY
            },
            MacrosCase("Unknown scene enabled kept while another is added") {
                it.macros[0].actions[0].sceneIds = it.macros[0].actions[0].sceneIds + sceneId
            },
            MacrosCase("Scene") { it.macros[0].actions[1].sceneId = sceneId },
            MacrosCase("No scene") { it.macros[0].actions[0].sceneId = null },
            MacrosCase("Auto scene switcher") { it.macros[0].actions[1].autoSceneSwitcherId = switcherId },
            MacrosCase("Gimbal preset") { it.macros[0].actions[1].gimbalPresetId = presetId },
            MacrosCase("DJI device") { it.macros[0].actions[1].djiDevices = setOf(djiDeviceId) },
            MacrosCase("Filters") {
                it.macros[0].actions[1].filters = setOf(
                    enumByName(SettingsQuickButtonType.entries, "movie"),
                    enumByName(SettingsQuickButtonType.entries, "poll"),
                )
            },
            MacrosCase("Itself") { it.macros[0].actions[1].macroId = it.macros[0].id },
            MacrosCase("Another macro") { it.macros[0].actions[1].macroId = it.macros[1].id },
            MacrosCase("Negative minimum amount") { it.macros[0].actions[1].eventMinimumAmount = -1 },
            MacrosCase("Action moved") { it.macros[0].actions = it.macros[0].actions.reversed() },
        )
        for (testCase in cases) {
            val fixture = Fixture()
            val macros = modified(fixture.database.macros, testCase.edit)
            assertTrue(
                isValidRemoteControlMacroUpdate(fixture.database, macros[testCase.index], macros),
                testCase.testDescription,
            )
        }
    }

    @Test
    fun existingActionsAreUpdatedInPlace() {
        val fixture = Fixture()
        val intro = fixture.database.macros.macros[0]
        val delay = intro.actions[1]
        val new = modified(fixture.database.macros) {
            it.macros[0].name = "Outro"
            it.macros[0].repeatMode = enumByName(SettingsMacrosMacroRepeatMode.entries, "forever")
            it.macros[0].runAtAppStart = true
            it.macros[0].actions[1].delay = 10.0
            it.macros[0].actions = it.macros[0].actions + action(SettingsMacrosActionFunction.SNAPSHOT)
        }
        updateMacro(intro, new[0])
        assertSame(delay, intro.actions[1])
        assertEquals(encoded(new[0]), encoded(intro))
    }

    @Test
    fun everyActionFieldIsUpdated() {
        val action = SettingsMacrosAction()
        val new = SettingsMacrosAction()
        new.id = action.id
        new.function = SettingsMacrosActionFunction.WAIT_FOR_EVENT
        new.sceneId = UUID.randomUUID()
        new.sceneIds = setOf(UUID.randomUUID())
        new.autoSceneSwitcherId = UUID.randomUUID()
        new.zoomX = 2f
        new.gimbalPresetId = UUID.randomUUID()
        new.chatMessage = "Hi"
        new.notificationMessage = "Hello"
        new.soundId = UUID.randomUUID()
        new.delay = 7.0
        new.macroId = UUID.randomUUID()
        new.djiDevices = setOf(UUID.randomUUID())
        new.filters = setOf(enumByName(SettingsQuickButtonType.entries, "movie"))
        new.record = false
        new.mute = false
        new.torch = false
        new.reaction = SettingsReaction.POOP
        new.ifValue = "{city}"
        new.ifComparison = SettingsMacrosActionIfComparison.CONTAINS
        new.ifOtherValue = "Stockholm"
        new.ifRunCount = 3
        new.event = SettingsMacrosEvent.KICK_RAID
        new.eventMinimumAmount = 5
        new.eventText = "Reward"
        new.eventSceneId = UUID.randomUUID()
        updateMacroAction(action, new)
        assertEquals(encoded(new), encoded(action))
    }

    data class OrderCase(
        val testDescription: String,
        val ids: (List<UUID>) -> List<UUID>,
    )

    @Test
    fun orderIsAccepted() {
        val cases = listOf(
            OrderCase("Same order") { it },
            OrderCase("Reversed") { it.reversed() },
        )
        for (testCase in cases) {
            val macros = Fixture().database.macros.macros
            assertTrue(
                isValidRemoteControlMacrosOrder(macros, testCase.ids(macros.map { it.id })),
                testCase.testDescription,
            )
        }
    }

    @Test
    fun orderIsRefused() {
        val cases = listOf(
            OrderCase("Macro left out") { listOf(it[0]) },
            OrderCase("Unknown macro") { it + UUID.randomUUID() },
            OrderCase("Unknown macro instead of another") { listOf(it[0], UUID.randomUUID()) },
            OrderCase("Same macro twice") { listOf(it[0], it[0]) },
            OrderCase("No macros") { emptyList() },
        )
        for (testCase in cases) {
            val macros = Fixture().database.macros.macros
            assertFalse(
                isValidRemoteControlMacrosOrder(macros, testCase.ids(macros.map { it.id })),
                testCase.testDescription,
            )
        }
    }
}
