package com.moblin.android.various.settings

import org.junit.Test
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsWidgetQuickButtonControlsSuite {
    class WidgetCase(
        private val testDescription: String,
        type: SettingsWidgetType,
        setup: (SettingsWidget) -> Unit,
    ) {
        val widget: SettingsWidget = SettingsWidget(name = "")

        init {
            widget.type = type
            setup(widget)
        }

        override fun toString(): String = testDescription
    }

    @Test
    fun hasControls() {
        val cases: List<Triple<String, SettingsWidgetType, (SettingsWidget) -> Unit>> = listOf(
            Triple("Text with timer", SettingsWidgetType.text) { w -> w.text.timers = w.text.timers + SettingsWidgetTextTimer() },
            Triple("Text with stopwatch", SettingsWidgetType.text) { w -> w.text.stopwatches = w.text.stopwatches + SettingsWidgetTextStopwatch() },
            Triple("Text with checkbox", SettingsWidgetType.text) { w -> w.text.checkboxes = w.text.checkboxes + SettingsWidgetTextCheckbox() },
            Triple("Text with rating", SettingsWidgetType.text) { w -> w.text.ratings = w.text.ratings + SettingsWidgetTextRating() },
            Triple("Text with lap times", SettingsWidgetType.text) { w -> w.text.lapTimes = w.text.lapTimes + SettingsWidgetTextLapTimes() },
            Triple("Generic scoreboard", SettingsWidgetType.scoreboard) { w -> w.scoreboard.sport = SettingsWidgetScoreboardSport.generic },
            Triple("Padel scoreboard", SettingsWidgetType.scoreboard) { w -> w.scoreboard.sport = SettingsWidgetScoreboardSport.padel },
            Triple("Wheel of luck", SettingsWidgetType.wheelOfLuck) { _ -> },
            Triple("Bingo card", SettingsWidgetType.bingoCard) { _ -> },
            Triple("Pomodoro timer", SettingsWidgetType.pomodoroTimer) { _ -> },
        )
        for ((description, type, setup) in cases) {
            val widgetCase = WidgetCase(description, type, setup)
            assertTrue(widgetCase.widget.hasQuickButtonControls(), widgetCase.toString())
        }
    }

    @Test
    fun hasNoControls() {
        val cases: List<Triple<String, SettingsWidgetType, (SettingsWidget) -> Unit>> = listOf(
            Triple("Text without controls", SettingsWidgetType.text) { _ -> },
            Triple("Image with timer in unused text settings", SettingsWidgetType.image) { w -> w.text.timers = w.text.timers + SettingsWidgetTextTimer() },
            Triple("Golf scoreboard", SettingsWidgetType.scoreboard) { w -> w.scoreboard.sport = SettingsWidgetScoreboardSport.golf },
            Triple("Basketball scoreboard", SettingsWidgetType.scoreboard) { w -> w.scoreboard.sport = SettingsWidgetScoreboardSport.basketball },
            Triple("Tennis scoreboard", SettingsWidgetType.scoreboard) { w -> w.scoreboard.sport = SettingsWidgetScoreboardSport.tennis },
            Triple("Image", SettingsWidgetType.image) { _ -> },
            Triple("Browser", SettingsWidgetType.browser) { _ -> },
            Triple("Scene", SettingsWidgetType.scene) { _ -> },
            Triple("Video source", SettingsWidgetType.videoSource) { _ -> },
        )
        for ((description, type, setup) in cases) {
            val widgetCase = WidgetCase(description, type, setup)
            assertTrue(!widgetCase.widget.hasQuickButtonControls(), widgetCase.toString())
        }
    }
}
