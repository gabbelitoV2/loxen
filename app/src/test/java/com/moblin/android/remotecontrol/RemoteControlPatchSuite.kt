package com.moblin.android.remotecontrol

import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.core.uuidString
import com.moblin.android.various.settings.SettingsChat
import com.moblin.android.various.settings.SettingsChatNickname
import com.moblin.android.various.settings.SettingsMacrosAction
import com.moblin.android.various.settings.SettingsMacrosActionFunction
import com.moblin.android.various.settings.SettingsMacrosMacro
import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsStream
import com.moblin.android.various.settings.SettingsVideoEffect
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetType
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlinx.serialization.serializer
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val widgetId = "3F2B8C1E-5A4D-4E7F-9B6A-1C2D3E4F5A6B"

private fun json(text: String): RemoteControlJsonValue =
    codableJson.decodeFromString(RemoteControlJsonValue.Serializer, text)

private inline fun <reified T> encoded(value: T): String =
    codableJson.encodeToString(serializer<T>(), value)

@RunWith(RobolectricTestRunner::class)
class RemoteControlPatchSuite {
    data class MergeCase(
        val testDescription: String,
        val value: String,
        val patch: String,
        val merged: String,
    )

    data class RejectedMergeCase(
        val testDescription: String,
        val value: String,
        val patch: String,
    )

    data class WidgetCase(
        val testDescription: String,
        val patch: String,
    )

    @Test
    fun patchIsMerged() {
        val cases = listOf(
            MergeCase("empty patch", """{"a":1,"b":"x"}""", "{}", """{"a":1,"b":"x"}"""),
            MergeCase("top level member", """{"a":1,"b":"x"}""", """{"b":"y"}""", """{"a":1,"b":"y"}"""),
            MergeCase(
                "enum case",
                """{"a":{"best":{}},"b":1}""",
                """{"a":{"hundredMeters":{}}}""",
                """{"a":{"hundredMeters":{}},"b":1}""",
            ),
            MergeCase("same enum case", """{"a":{"best":{}}}""", """{"a":{"best":{}}}""", """{"a":{"best":{}}}"""),
            MergeCase(
                "nested member",
                """{"text":{"fontSize":30,"width":300},"enabled":true}""",
                """{"text":{"fontSize":40}}""",
                """{"text":{"fontSize":40,"width":300},"enabled":true}""",
            ),
            MergeCase("member the value does not have", """{"a":1}""", """{"b":{"c":2}}""", """{"a":1,"b":{"c":2}}"""),
            MergeCase("null member gets a value", """{"a":null}""", """{"a":{"b":1}}""", """{"a":{"b":1}}"""),
            MergeCase("null member stays null", """{"a":null}""", """{"a":null}""", """{"a":null}"""),
            MergeCase("number is cleared", """{"a":1,"b":2}""", """{"a":null}""", """{"a":null,"b":2}"""),
            MergeCase("object is cleared", """{"a":{"b":1}}""", """{"a":null}""", """{"a":null}"""),
            MergeCase(
                "array element member is cleared",
                """{"a":[{"id":"1","b":1,"c":2}]}""",
                """{"a":[{"id":"1","b":null}]}""",
                """{"a":[{"id":"1","b":null,"c":2}]}""",
            ),
            MergeCase("array of numbers is replaced", """{"a":[1,2,3]}""", """{"a":[4]}""", """{"a":[4]}"""),
            MergeCase(
                "array of objects without id is replaced",
                """{"a":[{"b":1,"c":2}]}""",
                """{"a":[{"b":3}]}""",
                """{"a":[{"b":3}]}""",
            ),
            MergeCase(
                "array element is merged by id",
                """{"a":[{"id":"1","b":1,"c":2},{"id":"2","b":3,"c":4}]}""",
                """{"a":[{"id":"1"},{"id":"2","c":5}]}""",
                """{"a":[{"id":"1","b":1,"c":2},{"id":"2","b":3,"c":5}]}""",
            ),
            MergeCase(
                "array element without id is merged by type",
                """{"a":[{"type":"x","b":1,"c":2},{"type":"y","b":3,"c":4}]}""",
                """{"a":[{"type":"y","c":5},{"type":"x"}]}""",
                """{"a":[{"type":"y","b":3,"c":5},{"type":"x","b":1,"c":2}]}""",
            ),
            MergeCase(
                "array elements are reordered",
                """{"a":[{"id":"1","b":1},{"id":"2","b":3}]}""",
                """{"a":[{"id":"2"},{"id":"1"}]}""",
                """{"a":[{"id":"2","b":3},{"id":"1","b":1}]}""",
            ),
            MergeCase(
                "array element with unknown id is created",
                """{"a":[{"id":"1","b":1}]}""",
                """{"a":[{"id":"1"},{"id":"2","b":3}]}""",
                """{"a":[{"id":"1","b":1},{"id":"2","b":3}]}""",
            ),
            MergeCase(
                "array element left out is deleted",
                """{"a":[{"id":"1","b":1},{"id":"2","b":3}]}""",
                """{"a":[{"id":"2"}]}""",
                """{"a":[{"id":"2","b":3}]}""",
            ),
            MergeCase("all array elements are deleted", """{"a":[{"id":"1","b":1}]}""", """{"a":[]}""", """{"a":[]}"""),
            MergeCase(
                "empty array gets elements",
                """{"a":[]}""",
                """{"a":[{"id":"1","b":1}]}""",
                """{"a":[{"id":"1","b":1}]}""",
            ),
            MergeCase(
                "nested array element is merged by id",
                """{"a":[{"id":"1","b":[{"id":"2","c":1,"d":2}]}]}""",
                """{"a":[{"id":"1","b":[{"id":"2","d":3}]}]}""",
                """{"a":[{"id":"1","b":[{"id":"2","c":1,"d":3}]}]}""",
            ),
        )
        for (mergeCase in cases) {
            assertEquals(
                json(mergeCase.merged),
                remoteControlMergePatch(json(mergeCase.value), json(mergeCase.patch)),
            )
        }
    }

    @Test
    fun patchIsRejected() {
        val cases = listOf(
            RejectedMergeCase("string for a number", """{"a":1}""", """{"a":"big"}"""),
            RejectedMergeCase("number for a bool", """{"a":true}""", """{"a":1}"""),
            RejectedMergeCase("number for an object", """{"a":{"b":1}}""", """{"a":1}"""),
            RejectedMergeCase("object for an array", """{"a":[1]}""", """{"a":{"b":1}}"""),
            RejectedMergeCase("nested string for a number", """{"a":{"b":1}}""", """{"a":{"b":"big"}}"""),
            RejectedMergeCase("array instead of an object", """{"a":1}""", "[1]"),
            RejectedMergeCase(
                "array element without id",
                """{"a":[{"id":"1","b":1}]}""",
                """{"a":[{"b":2}]}""",
            ),
            RejectedMergeCase(
                "array element with type but without id",
                """{"a":[{"id":"1","type":"x"}]}""",
                """{"a":[{"id":"1"},{"type":"y"}]}""",
            ),
            RejectedMergeCase(
                "array element without type",
                """{"a":[{"type":"x","b":1}]}""",
                """{"a":[{"b":2}]}""",
            ),
            RejectedMergeCase(
                "array element that is not an object",
                """{"a":[{"id":"1","b":1}]}""",
                """{"a":[1]}""",
            ),
            RejectedMergeCase(
                "same array element twice",
                """{"a":[{"id":"1","b":1}]}""",
                """{"a":[{"id":"1"},{"id":"1"}]}""",
            ),
            RejectedMergeCase(
                "string for a number in an array element",
                """{"a":[{"id":"1","b":1}]}""",
                """{"a":[{"id":"1","b":"big"}]}""",
            ),
        )
        for (mergeCase in cases) {
            assertNull(remoteControlMergePatch(json(mergeCase.value), json(mergeCase.patch)))
        }
    }

    @Test
    fun emptyPatchKeepsWidget() {
        for (type in SettingsWidgetType.entries) {
            val widget = SettingsWidget(name = "Widget")
            widget.type = type
            val patched = assertNotNull(remoteControlPatched(widget, json("{}")))
            assertEquals(encoded(widget), encoded(patched))
        }
    }

    @Test
    fun nestedWidgetMemberIsPatched() {
        val widget = SettingsWidget(name = "Widget")
        widget.text.formatString = "Hello"
        val patched = assertNotNull(remoteControlPatched(widget, json("""{"text":{"fontSize":40}}""")))
        assertEquals(40, patched.text.fontSize)
        assertEquals("Hello", patched.text.formatString)
        assertEquals(widget.id, patched.id)
    }

    @Test
    fun widgetSecretIsKept() {
        val widget = SettingsWidget(name = "Widget")
        widget.type = SettingsWidgetType.alerts
        widget.alerts.ai.apiKey = "secret"
        val patched = assertNotNull(remoteControlPatched(widget, json("""{"name":"Other"}""")))
        assertEquals("Other", patched.name)
        assertEquals("secret", patched.alerts.ai.apiKey)
    }

    @Test
    fun widgetEffectIsPatchedById() {
        val widget = SettingsWidget(name = "Widget")
        val first = SettingsVideoEffect()
        val second = SettingsVideoEffect()
        second.enabled = true
        widget.effects = mutableListOf(first, second)
        val patch = """{"effects":[{"id":"${second.id.uuidString}","enabled":false},{"id":"${first.id.uuidString}"}]}"""
        val patched = assertNotNull(remoteControlPatched(widget, json(patch)))
        assertEquals(listOf(second.id, first.id), patched.effects.map { it.id })
        assertFalse(patched.effects[0].enabled)
    }

    @Test
    fun widgetPatchIsRejected() {
        val cases = listOf(
            WidgetCase("unknown member", """{"title":"Other"}"""),
            WidgetCase("unknown nested member", """{"text":{"size":40}}"""),
            WidgetCase("string for a number", """{"text":{"fontSize":"big"}}"""),
            WidgetCase("fraction for an integer", """{"text":{"fontSize":40.5}}"""),
            WidgetCase("unknown type", """{"type":"Hologram"}"""),
            WidgetCase("member of another widget type", """{"browser":{"url":"https://example.com"}}"""),
            WidgetCase("null for a string", """{"name":null}"""),
            WidgetCase("null for a number", """{"text":{"fontSize":null}}"""),
            WidgetCase("null for an object", """{"text":null}"""),
            WidgetCase("null for an array", """{"effects":null}"""),
            WidgetCase("not an object", """"Other""""),
        )
        for (widgetCase in cases) {
            assertNull(remoteControlPatched(SettingsWidget(name = "Widget"), json(widgetCase.patch)))
        }
    }

    @Test
    fun patchWidgetRequestDecodes() {
        val request = RemoteControlRequest.fromJson(
            """{"patchWidget":{"id":"${widgetId}","patch":{"text":{"fontSize":40}},"secrets":false}}""",
        )
        when (request) {
            is RemoteControlRequest.PatchWidget -> {
                assertEquals(widgetId, request.id.uuidString)
                assertEquals(json("""{"text":{"fontSize":40}}"""), request.patch)
                assertFalse(request.secrets)
            }
            else -> fail("Not patchWidget")
        }
    }

    @Test
    fun emptyPatchKeepsScene() {
        val scene = SettingsScene(name = "Scene")
        scene.widgets = mutableListOf(SettingsSceneWidget(widgetId = UUID.randomUUID()))
        val patched = assertNotNull(remoteControlPatched(scene, json("{}")))
        assertEquals(encoded(scene), encoded(patched))
    }

    @Test
    fun sceneWidgetIsPatchedById() {
        val scene = SettingsScene(name = "Scene")
        val first = SettingsSceneWidget(widgetId = UUID.randomUUID())
        val second = SettingsSceneWidget(widgetId = UUID.randomUUID())
        second.layout = second.layout.copy(y = 20.0)
        scene.widgets = mutableListOf(first, second)
        val patch = """{"widgets":[{"id":"${first.id.uuidString}"},{"id":"${second.id.uuidString}","x":10}]}"""
        val patched = assertNotNull(remoteControlPatched(scene, json(patch)))
        assertEquals(listOf(first.id, second.id), patched.widgets.map { it.id })
        assertEquals(second.widgetId, patched.widgets[1].widgetId)
        assertEquals(10.0, patched.widgets[1].layout.x)
        assertEquals(20.0, patched.widgets[1].layout.y)
    }

    @Test
    fun patchSceneRequestDecodes() {
        val request = RemoteControlRequest.fromJson(
            """{"patchScene":{"id":"${widgetId}","patch":{"name":"Other"}}}""",
        )
        when (request) {
            is RemoteControlRequest.PatchScene -> {
                assertEquals(widgetId, request.id.uuidString)
                assertEquals(json("""{"name":"Other"}"""), request.patch)
            }
            else -> fail("Not patchScene")
        }
    }

    @Test
    fun emptyPatchKeepsStream() {
        val stream = SettingsStream(name = "Stream")
        val patched = assertNotNull(remoteControlPatched(stream, json("{}")))
        assertEquals(encoded(stream), encoded(patched))
    }

    @Test
    fun nestedStreamMemberIsPatched() {
        val stream = SettingsStream(name = "Stream")
        stream.url = "srt://example.com:5000"
        stream.srt.overheadBandwidth = 30
        val patched = assertNotNull(remoteControlPatched(stream, json("""{"srt":{"latency":2500}}""")))
        assertEquals(2500, patched.srt.latency)
        assertEquals(30, patched.srt.overheadBandwidth)
        assertEquals("srt://example.com:5000", patched.url)
    }

    @Test
    fun patchStreamRequestDecodes() {
        val request = RemoteControlRequest.fromJson(
            """{"patchStream":{"id":"${widgetId}","patch":{"name":"Other"},"secrets":true}}""",
        )
        when (request) {
            is RemoteControlRequest.PatchStream -> {
                assertEquals(widgetId, request.id.uuidString)
                assertEquals(json("""{"name":"Other"}"""), request.patch)
                assertTrue(request.secrets)
            }
            else -> fail("Not patchStream")
        }
    }

    @Test
    fun emptyPatchKeepsChat() {
        val chat = SettingsChat()
        val patched = assertNotNull(remoteControlPatched(chat, json("{}")))
        assertEquals(encoded(chat), encoded(patched))
    }

    @Test
    fun chatNicknameIsPatchedById() {
        val chat = SettingsChat()
        val nickname = SettingsChatNickname()
        nickname.user = "user"
        nickname.nickname = "Old"
        chat.nicknames.nicknames = mutableListOf(nickname)
        val patch = """{"fontSize":25.5,"nicknames":{"nicknames":[{"id":"${nickname.id.uuidString}","nickname":"New"}]}}"""
        val patched = assertNotNull(remoteControlPatched(chat, json(patch)))
        assertEquals(25.5f, patched.fontSize)
        assertEquals(listOf("user"), patched.nicknames.nicknames.map { it.user })
        assertEquals(listOf("New"), patched.nicknames.nicknames.map { it.nickname })
    }

    @Test
    fun patchChatRequestDecodes() {
        val request = RemoteControlRequest.fromJson(
            """{"patchChat":{"patch":{"name":"Other"},"secrets":false}}""",
        )
        when (request) {
            is RemoteControlRequest.PatchChat -> {
                assertEquals(json("""{"name":"Other"}"""), request.patch)
                assertFalse(request.secrets)
            }
            else -> fail("Not patchChat")
        }
    }

    @Test
    fun emptyPatchKeepsMacro() {
        val macro = SettingsMacrosMacro()
        macro.actions = mutableListOf(SettingsMacrosAction())
        val patched = assertNotNull(remoteControlPatched(macro, json("{}")))
        assertEquals(encoded(macro), encoded(patched))
    }

    @Test
    fun macroActionIsPatchedById() {
        val macro = SettingsMacrosMacro()
        val first = SettingsMacrosAction()
        first.function = SettingsMacrosActionFunction.DELAY
        val second = SettingsMacrosAction()
        second.function = SettingsMacrosActionFunction.DELAY
        second.chatMessage = "Hi"
        macro.actions = mutableListOf(first, second)
        val patch = """{"actions":[{"id":"${first.id.uuidString}"},{"id":"${second.id.uuidString}","delay":10}]}"""
        val patched = assertNotNull(remoteControlPatched(macro, json(patch)))
        assertEquals(listOf(first.id, second.id), patched.actions.map { it.id })
        assertEquals(10.0, patched.actions[1].delay)
        assertEquals("Hi", patched.actions[1].chatMessage)
    }

    @Test
    fun macroActionOptionalMemberIsCleared() {
        val macro = SettingsMacrosMacro()
        val action = SettingsMacrosAction()
        action.function = SettingsMacrosActionFunction.DELAY
        action.sceneId = UUID.randomUUID()
        action.chatMessage = "Hi"
        macro.actions = mutableListOf(action)
        val patch = """{"actions":[{"id":"${action.id.uuidString}","sceneId":null}]}"""
        val patched = assertNotNull(remoteControlPatched(macro, json(patch)))
        assertNull(patched.actions[0].sceneId)
        assertEquals(SettingsMacrosActionFunction.DELAY, patched.actions[0].function)
        assertEquals("Hi", patched.actions[0].chatMessage)
    }

    @Test
    fun chatOptionalMemberIsCleared() {
        val chat = SettingsChat()
        chat.textToSpeechDefaultLanguage = "en"
        val patch = """{"textToSpeechDefaultLanguage":null}"""
        val patched = assertNotNull(remoteControlPatched(chat, json(patch)))
        assertNull(patched.textToSpeechDefaultLanguage)
    }

    @Test
    fun patchMacroRequestDecodes() {
        val request = RemoteControlRequest.fromJson(
            """{"patchMacro":{"id":"${widgetId}","patch":{"name":"Other"}}}""",
        )
        when (request) {
            is RemoteControlRequest.PatchMacro -> {
                assertEquals(widgetId, request.id.uuidString)
                assertEquals(json("""{"name":"Other"}"""), request.patch)
            }
            else -> fail("Not patchMacro")
        }
    }
}
