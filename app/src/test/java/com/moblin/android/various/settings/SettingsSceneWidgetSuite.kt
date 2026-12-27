package com.moblin.android.various.settings

import com.moblin.android.areEqual
import com.moblin.android.platform.codable.codableJson
import java.util.UUID
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsSceneWidgetSuite {
    private fun decode(json: String): SettingsSceneWidget =
        codableJson.decodeFromString(SettingsSceneWidget.serializer(), json)

    @Test
    fun oldCenteredWidgetGetsZeroCenterOffset() {
        val sceneWidget = decode("""{"x": 10, "y": 20, "alignment": "Center"}""")
        assertEquals(0.0, sceneWidget.layout.x)
        assertEquals(0.0, sceneWidget.layout.y)
    }

    @Test
    fun oldHorizontallyCenteredWidgetKeepsVerticalOffset() {
        val sceneWidget = decode("""{"x": 10, "y": 20, "alignment": "TopCenter"}""")
        assertEquals(0.0, sceneWidget.layout.x)
        assertEquals(20.0, sceneWidget.layout.y)
    }

    @Test
    fun oldCornerWidgetKeepsOffsets() {
        val sceneWidget = decode("""{"x": 10, "y": 20, "alignment": "BottomRight"}""")
        assertEquals(10.0, sceneWidget.layout.x)
        assertEquals(20.0, sceneWidget.layout.y)
    }

    @Test
    fun centerOffsetSurvivesRoundTrip() {
        val sceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())
        sceneWidget.layout = sceneWidget.layout.copy(x = 10.0, y = 20.0, alignment = SettingsAlignment.center)
        val encoded = codableJson.encodeToString(SettingsSceneWidget.serializer(), sceneWidget)
        val decoded = codableJson.decodeFromString(SettingsSceneWidget.serializer(), encoded)
        assertEquals(10.0, decoded.layout.x)
        assertEquals(20.0, decoded.layout.y)
    }

    @Test
    fun oldCenteredReplayGetsZeroCenterOffset() {
        val json = """{"x": 10, "y": 20, "alignment": "Center"}"""
        val replay = codableJson.decodeFromString(SettingsStreamReplay.serializer(), json)
        assertEquals(0.0, replay.layout.x)
        assertEquals(0.0, replay.layout.y)
    }

    @Test
    fun oldWidgetIsNotCropped() {
        val sceneWidget = decode("""{"x": 10, "y": 20, "alignment": "TopLeft"}""")
        assertTrue(sceneWidget.layout.crop.isFull())
    }

    @Test
    fun cropSurvivesRoundTrip() {
        val sceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())
        sceneWidget.layout = sceneWidget.layout.copy(
            crop = SettingsWidgetLayoutCrop(x = 0.1, y = 0.2, width = 0.3, height = 0.4),
        )
        val encoded = codableJson.encodeToString(SettingsSceneWidget.serializer(), sceneWidget)
        val decoded = codableJson.decodeFromString(SettingsSceneWidget.serializer(), encoded)
        assertEquals(
            SettingsWidgetLayoutCrop(x = 0.1, y = 0.2, width = 0.3, height = 0.4),
            decoded.layout.crop,
        )
    }

    @Test
    fun cloneKeepsCrop() {
        val sceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())
        sceneWidget.layout = sceneWidget.layout.copy(
            crop = SettingsWidgetLayoutCrop(x = 0.1, y = 0.2, width = 0.3, height = 0.4),
        )
        assertEquals(sceneWidget.layout.crop, sceneWidget.clone().layout.crop)
    }

    class ShapeCropFixture(type: SettingsWidgetType = SettingsWidgetType.image) {
        val database = Database()
        val widget = SettingsWidget(name = "Widget")
        val effect = SettingsVideoEffect()
        val firstScene = SettingsScene(name = "First")
        val secondScene = SettingsScene(name = "Second")

        init {
            widget.type = type
            effect.type = SettingsVideoEffectType.shape
            effect.shape.cropEnabled = true
            effect.shape.cropX = 0.1
            effect.shape.cropY = 0.2
            effect.shape.cropWidth = 0.3
            effect.shape.cropHeight = 0.4
            widget.effects = mutableListOf(effect)
            firstScene.widgets = mutableListOf(SettingsSceneWidget(widgetId = widget.id))
            secondScene.widgets = mutableListOf(
                SettingsSceneWidget(widgetId = UUID.randomUUID()),
                SettingsSceneWidget(widgetId = widget.id),
            )
            database.widgets = mutableListOf(widget)
            database.scenes = mutableListOf(firstScene, secondScene)
        }
    }

    @Test
    fun shapeEffectCropMigratesToLayoutInEveryScene() {
        val fixture = ShapeCropFixture()
        fixture.database.migrateShapeEffectCropsToLayouts()
        val crop = SettingsWidgetLayoutCrop(x = 0.1, y = 0.2, width = 0.3, height = 0.4)
        assertEquals(crop, fixture.firstScene.widgets[0].layout.crop)
        assertEquals(crop, fixture.secondScene.widgets[1].layout.crop)
    }

    @Test
    fun shapeEffectCropMigrationLeavesOtherWidgetsUncropped() {
        val fixture = ShapeCropFixture()
        fixture.database.migrateShapeEffectCropsToLayouts()
        assertTrue(fixture.secondScene.widgets[0].layout.crop.isFull())
    }

    @Test
    fun shapeEffectCropIsDisabledAfterMigration() {
        val fixture = ShapeCropFixture()
        fixture.database.migrateShapeEffectCropsToLayouts()
        assertTrue(!fixture.effect.shape.cropEnabled)
    }

    @Test
    fun disabledShapeEffectCropIsNotMigrated() {
        val fixture = ShapeCropFixture()
        fixture.effect.enabled = false
        fixture.database.migrateShapeEffectCropsToLayouts()
        assertTrue(fixture.firstScene.widgets[0].layout.crop.isFull())
    }

    @Test
    fun shapeEffectCropOfMirroredVideoSourceIsMirrored() {
        val fixture = ShapeCropFixture(type = SettingsWidgetType.videoSource)
        fixture.widget.videoSource.mirror = true
        fixture.database.migrateShapeEffectCropsToLayouts()
        val crop = fixture.firstScene.widgets[0].layout.crop
        assertTrue(
            areEqual(
                doubleArrayOf(crop.x, crop.y, crop.width, crop.height),
                doubleArrayOf(0.6, 0.2, 0.3, 0.4),
                0.001,
            ),
        )
    }

    data class ChatWidthCase(
        val resolution: SettingsStreamResolution,
        val portrait: Boolean,
        val expected: Double,
    ) {
        val testDescription: String
            get() = "${resolution.rawValue}${if (portrait) " portrait" else ""}"
    }

    class ChatSizeFixture(sceneWidgetJson: String = "{}") {
        val database = Database()
        val widget = SettingsWidget(name = "Chat")
        val stream = SettingsStream(name = "Stream")
        val scene = SettingsScene(name = "Scene")
        val sceneWidget: SettingsSceneWidget

        init {
            widget.type = SettingsWidgetType.chat
            widget.chat = codableJson.decodeFromString(
                SettingsWidgetChat.serializer(),
                """{"fontSize": 24, "height": 0.5}""",
            )
            sceneWidget = codableJson.decodeFromString(SettingsSceneWidget.serializer(), sceneWidgetJson)
            sceneWidget.widgetId = widget.id
            stream.enabled = true
            scene.widgets = mutableListOf(sceneWidget)
            database.widgets = mutableListOf(widget)
            database.streams = mutableListOf(stream)
            database.scenes = mutableListOf(scene)
        }
    }

    @Test
    fun oldChatSceneWidgetWidthIsMigratedFromFontSize() {
        val cases = listOf(
            ChatWidthCase(
                resolution = SettingsStreamResolution.r1920x1080,
                portrait = false,
                expected = 25.0,
            ),
            ChatWidthCase(
                resolution = SettingsStreamResolution.r1920x1080,
                portrait = true,
                expected = 48000.0 / 1080.0,
            ),
            ChatWidthCase(
                resolution = SettingsStreamResolution.r1280x720,
                portrait = false,
                expected = 37.5,
            ),
        )
        for (testCase in cases) {
            val fixture = ChatSizeFixture()
            fixture.stream.resolution = testCase.resolution
            fixture.stream.portrait = testCase.portrait
            fixture.database.migrateChatWidgetSizesToLayouts()
            assertTrue(
                areEqual(
                    doubleArrayOf(fixture.sceneWidget.layout.width),
                    doubleArrayOf(testCase.expected),
                    0.0001,
                ),
            )
        }
    }

    @Test
    fun oldChatSceneWidgetHeightIsMigratedFromChatHeight() {
        val fixture = ChatSizeFixture()
        fixture.database.migrateChatWidgetSizesToLayouts()
        assertEquals(50.0, fixture.sceneWidget.layout.height)
    }

    @Test
    fun migratedChatSceneWidgetIsNotMigratedAgain() {
        val fixture = ChatSizeFixture(
            sceneWidgetJson = """{"width": 60, "height": 70, "widthAndHeightMigrated": true}""",
        )
        fixture.database.migrateChatWidgetSizesToLayouts()
        assertEquals(60.0, fixture.sceneWidget.layout.width)
        assertEquals(70.0, fixture.sceneWidget.layout.height)
    }

    @Test
    fun newChatSceneWidgetIsNotMigrated() {
        val fixture = ChatSizeFixture()
        val sceneWidget = SettingsSceneWidget(widget = fixture.widget)
        fixture.scene.widgets = mutableListOf(sceneWidget)
        fixture.database.migrateChatWidgetSizesToLayouts()
        assertEquals(20.0, sceneWidget.layout.width)
        assertEquals(100.0, sceneWidget.layout.height)
    }

    data class PomodoroTimerSizeCase(
        val resolution: SettingsStreamResolution,
        val portrait: Boolean,
        val size: Double,
        val ratio: Double,
        val expectedWidth: Double,
        val expectedHeight: Double,
    ) {
        val testDescription: String
            get() = "${resolution.rawValue}${if (portrait) " portrait" else ""} size $size ratio $ratio"
    }

    class PomodoroTimerSizeFixture(pomodoroTimerJson: String = """{"width": 2}""") {
        val database = Database()
        val widget = SettingsWidget(name = "Pomodoro timer")
        val stream = SettingsStream(name = "Stream")
        val firstScene = SettingsScene(name = "First")
        val secondScene = SettingsScene(name = "Second")
        val firstSceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())
        val secondSceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())

        init {
            widget.type = SettingsWidgetType.pomodoroTimer
            widget.pomodoroTimer = codableJson.decodeFromString(
                SettingsWidgetPomodoroTimer.serializer(),
                pomodoroTimerJson,
            )
            firstSceneWidget.widgetId = widget.id
            firstSceneWidget.layout = firstSceneWidget.layout.copy(size = 20.0)
            secondSceneWidget.widgetId = widget.id
            secondSceneWidget.layout = secondSceneWidget.layout.copy(size = 40.0)
            stream.enabled = true
            firstScene.widgets = mutableListOf(firstSceneWidget)
            secondScene.widgets = mutableListOf(
                SettingsSceneWidget(widgetId = UUID.randomUUID()),
                secondSceneWidget,
            )
            database.widgets = mutableListOf(widget)
            database.streams = mutableListOf(stream)
            database.scenes = mutableListOf(firstScene, secondScene)
        }
    }

    @Test
    fun oldPomodoroTimerSceneWidgetSizeIsMigratedFromSizeAndWidth() {
        val cases = listOf(
            PomodoroTimerSizeCase(
                resolution = SettingsStreamResolution.r1920x1080,
                portrait = false,
                size = 20.0,
                ratio = 1.6,
                expectedWidth = 18.0,
                expectedHeight = 8.4,
            ),
            PomodoroTimerSizeCase(
                resolution = SettingsStreamResolution.r1920x1080,
                portrait = true,
                size = 20.0,
                ratio = 1.6,
                expectedWidth = 32.0,
                expectedHeight = 4.725,
            ),
            PomodoroTimerSizeCase(
                resolution = SettingsStreamResolution.r1280x720,
                portrait = false,
                size = 50.0,
                ratio = 5.0,
                expectedWidth = 100.0,
                expectedHeight = 21.0,
            ),
            PomodoroTimerSizeCase(
                resolution = SettingsStreamResolution.r1920x1080,
                portrait = false,
                size = 1.0,
                ratio = 1.0,
                expectedWidth = 1.0,
                expectedHeight = 1.0,
            ),
        )
        for (testCase in cases) {
            val fixture = PomodoroTimerSizeFixture(
                pomodoroTimerJson = """{"width": ${testCase.ratio}}""",
            )
            fixture.stream.resolution = testCase.resolution
            fixture.stream.portrait = testCase.portrait
            fixture.firstSceneWidget.layout = fixture.firstSceneWidget.layout.copy(size = testCase.size)
            fixture.database.migratePomodoroTimerWidthsToLayouts()
            assertTrue(
                areEqual(
                    doubleArrayOf(
                        fixture.firstSceneWidget.layout.width,
                        fixture.firstSceneWidget.layout.height,
                    ),
                    doubleArrayOf(testCase.expectedWidth, testCase.expectedHeight),
                    0.0001,
                ),
            )
        }
    }

    @Test
    fun oldPomodoroTimerIsMigratedInEveryScene() {
        val fixture = PomodoroTimerSizeFixture()
        fixture.database.migratePomodoroTimerWidthsToLayouts()
        assertTrue(
            areEqual(
                doubleArrayOf(
                    fixture.secondSceneWidget.layout.width,
                    fixture.secondSceneWidget.layout.height,
                ),
                doubleArrayOf(45.0, 16.8),
                0.0001,
            ),
        )
    }

    @Test
    fun pomodoroTimerMigrationLeavesOtherWidgetsUntouched() {
        val fixture = PomodoroTimerSizeFixture()
        fixture.database.migratePomodoroTimerWidthsToLayouts()
        assertEquals(SettingsWidgetLayout(), fixture.secondScene.widgets[0].layout)
    }

    @Test
    fun migratedPomodoroTimerIsNotMigratedAgain() {
        val fixture =
            PomodoroTimerSizeFixture(pomodoroTimerJson = """{"width": 2, "layoutMigrated": true}""")
        fixture.database.migratePomodoroTimerWidthsToLayouts()
        assertEquals(100.0, fixture.firstSceneWidget.layout.width)
        assertEquals(100.0, fixture.firstSceneWidget.layout.height)
    }

    @Test
    fun newPomodoroTimerIsNotMigrated() {
        val fixture = PomodoroTimerSizeFixture()
        fixture.widget.pomodoroTimer = SettingsWidgetPomodoroTimer()
        val sceneWidget = SettingsSceneWidget(widget = fixture.widget)
        fixture.firstScene.widgets = mutableListOf(sceneWidget)
        fixture.database.migratePomodoroTimerWidthsToLayouts()
        assertEquals(18.0, sceneWidget.layout.width)
        assertEquals(8.4, sceneWidget.layout.height)
    }

    @Test
    fun migratedPomodoroTimerStaysMigratedAfterRoundTrip() {
        val fixture = PomodoroTimerSizeFixture()
        fixture.database.migratePomodoroTimerWidthsToLayouts()
        val encoded = codableJson.encodeToString(
            SettingsWidgetPomodoroTimer.serializer(),
            fixture.widget.pomodoroTimer,
        )
        val decoded = codableJson.decodeFromString(SettingsWidgetPomodoroTimer.serializer(), encoded)
        assertTrue(decoded.layoutMigrated)
    }

    data class WheelOfLuckSizeCase(
        val resolution: SettingsStreamResolution,
        val portrait: Boolean,
        val expectedSize: Double,
    ) {
        val testDescription: String
            get() = "${resolution.rawValue}${if (portrait) " portrait" else ""}"
    }

    class WheelOfLuckSizeFixture(wheelOfLuckJson: String = "{}") {
        val database = Database()
        val widget = SettingsWidget(name = "Wheel of luck")
        val stream = SettingsStream(name = "Stream")
        val firstScene = SettingsScene(name = "First")
        val secondScene = SettingsScene(name = "Second")
        val firstSceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())
        val secondSceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())

        init {
            widget.type = SettingsWidgetType.wheelOfLuck
            widget.wheelOfLuck = codableJson.decodeFromString(
                SettingsWidgetWheelOfLuck.serializer(),
                wheelOfLuckJson,
            )
            firstSceneWidget.widgetId = widget.id
            secondSceneWidget.widgetId = widget.id
            stream.enabled = true
            firstScene.widgets = mutableListOf(firstSceneWidget)
            secondScene.widgets = mutableListOf(
                SettingsSceneWidget(widgetId = UUID.randomUUID()),
                secondSceneWidget,
            )
            database.widgets = mutableListOf(widget)
            database.streams = mutableListOf(stream)
            database.scenes = mutableListOf(firstScene, secondScene)
        }
    }

    @Test
    fun oldWheelOfLuckSceneWidgetSizeIsMigratedFromCanvasSize() {
        val cases = listOf(
            WheelOfLuckSizeCase(
                resolution = SettingsStreamResolution.r1920x1080,
                portrait = false,
                expectedSize = 4000.0 / 108.0,
            ),
            WheelOfLuckSizeCase(
                resolution = SettingsStreamResolution.r1920x1080,
                portrait = true,
                expectedSize = 2500.0 / 120.0,
            ),
            WheelOfLuckSizeCase(
                resolution = SettingsStreamResolution.r1280x720,
                portrait = false,
                expectedSize = 4000.0 / 108.0,
            ),
        )
        for (testCase in cases) {
            val fixture = WheelOfLuckSizeFixture()
            fixture.stream.resolution = testCase.resolution
            fixture.stream.portrait = testCase.portrait
            fixture.database.migrateWheelOfLuckSizesToLayouts()
            assertTrue(
                areEqual(
                    doubleArrayOf(fixture.firstSceneWidget.layout.size),
                    doubleArrayOf(testCase.expectedSize),
                    0.0001,
                ),
            )
        }
    }

    @Test
    fun oldWheelOfLuckIsMigratedInEveryScene() {
        val fixture = WheelOfLuckSizeFixture()
        fixture.database.migrateWheelOfLuckSizesToLayouts()
        assertTrue(
            areEqual(
                doubleArrayOf(fixture.secondSceneWidget.layout.size),
                doubleArrayOf(4000.0 / 108.0),
                0.0001,
            ),
        )
    }

    @Test
    fun wheelOfLuckMigrationLeavesOtherWidgetsUntouched() {
        val fixture = WheelOfLuckSizeFixture()
        fixture.database.migrateWheelOfLuckSizesToLayouts()
        assertEquals(SettingsWidgetLayout(), fixture.secondScene.widgets[0].layout)
    }

    @Test
    fun migratedWheelOfLuckIsNotMigratedAgain() {
        val fixture = WheelOfLuckSizeFixture(wheelOfLuckJson = """{"layoutMigrated": true}""")
        fixture.database.migrateWheelOfLuckSizesToLayouts()
        assertEquals(100.0, fixture.firstSceneWidget.layout.size)
    }

    @Test
    fun newWheelOfLuckIsNotMigrated() {
        val fixture = WheelOfLuckSizeFixture()
        fixture.widget.wheelOfLuck = SettingsWidgetWheelOfLuck()
        val sceneWidget = SettingsSceneWidget(widget = fixture.widget)
        fixture.firstScene.widgets = mutableListOf(sceneWidget)
        fixture.database.migrateWheelOfLuckSizesToLayouts()
        assertEquals(37.0, sceneWidget.layout.size)
    }

    @Test
    fun migratedWheelOfLuckStaysMigratedAfterRoundTrip() {
        val fixture = WheelOfLuckSizeFixture()
        fixture.database.migrateWheelOfLuckSizesToLayouts()
        val encoded = codableJson.encodeToString(
            SettingsWidgetWheelOfLuck.serializer(),
            fixture.widget.wheelOfLuck,
        )
        val decoded = codableJson.decodeFromString(SettingsWidgetWheelOfLuck.serializer(), encoded)
        assertTrue(decoded.layoutMigrated)
    }

    @Test
    fun widthAndHeightSurviveRoundTrip() {
        val sceneWidget = SettingsSceneWidget(widgetId = UUID.randomUUID())
        sceneWidget.layout = sceneWidget.layout.copy(width = 30.0, height = 40.0)
        val encoded = codableJson.encodeToString(SettingsSceneWidget.serializer(), sceneWidget)
        val decoded = codableJson.decodeFromString(SettingsSceneWidget.serializer(), encoded)
        assertEquals(30.0, decoded.layout.width)
        assertEquals(40.0, decoded.layout.height)
        assertTrue(decoded.widthAndHeightMigrated)
    }

    @Test
    fun shapeEffectCropIsNotEncoded() {
        val fixture = ShapeCropFixture()
        val json = codableJson.encodeToString(SettingsVideoEffectShape.serializer(), fixture.effect.shape)
        assertTrue(!json.contains("crop"))
    }
}
