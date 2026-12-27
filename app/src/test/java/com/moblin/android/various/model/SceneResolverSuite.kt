package com.moblin.android.various.model

import com.moblin.android.various.settings.SettingsScene
import com.moblin.android.various.settings.SettingsSceneWidget
import com.moblin.android.various.settings.SettingsWidget
import com.moblin.android.various.settings.SettingsWidgetType
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun makeWidget(name: String, enabled: Boolean = true): SettingsWidget {
    val widget = SettingsWidget(name = name)
    widget.enabled = enabled
    return widget
}

private fun makeSceneWidget(
    name: String,
    scene: SettingsScene,
    enabled: Boolean = true,
): SettingsWidget {
    val widget = makeWidget(name, enabled)
    widget.type = SettingsWidgetType.scene
    widget.scene.sceneId = scene.id
    return widget
}

private fun makeScene(name: String, widgets: List<SettingsWidget>): SettingsScene {
    val scene = SettingsScene(name = name)
    scene.widgets = widgets.map { SettingsSceneWidget(widgetId = it.id) }.toMutableList()
    return scene
}

@RunWith(RobolectricTestRunner::class)
class SceneResolverSuite {
    @Test
    fun nestedScene() {
        val text = makeWidget("Text")
        val image = makeWidget("Image")
        val nested = makeScene("Nested", listOf(image))
        val sceneWidget = makeSceneWidget("Scene", nested)
        val main = makeScene("Main", listOf(text, sceneWidget))
        val resolver = SceneResolver(listOf(main, nested), listOf(text, image, sceneWidget))
        val resolved = resolver.resolve(main)
        assertEquals(listOf("Text", "Scene", "Image"), resolved.widgets.map { it.widget.name })
        assertEquals(listOf("Main", "Main", "Nested"), resolved.widgets.map { it.scene.name })
    }

    @Test
    fun disabledSceneWidget() {
        val image = makeWidget("Image")
        val nested = makeScene("Nested", listOf(image))
        val sceneWidget = makeSceneWidget("Scene", nested, enabled = false)
        val main = makeScene("Main", listOf(sceneWidget))
        val resolver = SceneResolver(listOf(main, nested), listOf(image, sceneWidget))
        assertEquals(listOf("Scene"), resolver.resolve(main).widgets.map { it.widget.name })
        assertTrue(resolver.resolve(main).drawnWidgets().isEmpty())
        val resolved = resolver.resolve(main, includeDisabledSceneWidgets = true)
        assertEquals(listOf("Scene", "Image"), resolved.widgets.map { it.widget.name })
        assertEquals(listOf(false, false), resolved.widgets.map { it.enabled })
        assertTrue(resolved.drawnWidgets().isEmpty())
    }

    @Test
    fun disabledNestedSceneWidgetDisablesItsContent() {
        val image = makeWidget("Image")
        val innerScene = makeScene("Inner", listOf(image))
        val innerWidget = makeSceneWidget("Inner scene", innerScene, enabled = false)
        val outerScene = makeScene("Outer", listOf(innerWidget))
        val outerWidget = makeSceneWidget("Outer scene", outerScene)
        val main = makeScene("Main", listOf(outerWidget))
        val resolver = SceneResolver(
            scenes = listOf(main, outerScene, innerScene),
            widgets = listOf(image, innerWidget, outerWidget),
        )
        val resolved = resolver.resolve(main, includeDisabledSceneWidgets = true)
        assertEquals(
            listOf("Outer scene", "Inner scene", "Image"),
            resolved.widgets.map { it.widget.name },
        )
        assertEquals(listOf(true, false, false), resolved.widgets.map { it.enabled })
        assertEquals(listOf("Outer scene"), resolved.drawnWidgets().map { it.widget.name })
    }

    @Test
    fun duplicatedWidgetIsDrawnOnce() {
        val text = makeWidget("Text")
        val nested = makeScene("Nested", listOf(text))
        val sceneWidget = makeSceneWidget("Scene", nested)
        val main = makeScene("Main", listOf(text, sceneWidget))
        val resolver = SceneResolver(listOf(main, nested), listOf(text, sceneWidget))
        val resolved = resolver.resolve(main)
        assertEquals(listOf(false, true, true), resolved.widgets.map { it.front })
        assertEquals(
            listOf("Main", "Nested"),
            resolved.widgets.filter { it.front }.map { it.scene.name },
        )
    }

    @Test
    fun cyclicScenes() {
        val first = makeScene("First", emptyList())
        val second = makeScene("Second", emptyList())
        val firstWidget = makeSceneWidget("First", first)
        val secondWidget = makeSceneWidget("Second", second)
        first.widgets = mutableListOf(SettingsSceneWidget(widgetId = secondWidget.id))
        second.widgets = mutableListOf(SettingsSceneWidget(widgetId = firstWidget.id))
        val resolver = SceneResolver(listOf(first, second), listOf(firstWidget, secondWidget))
        assertEquals(listOf("Second", "First"), resolver.resolve(first).widgets.map { it.widget.name })
    }

    @Test
    fun remoteWidget() {
        val text = makeWidget("Text")
        val remoteImage = makeWidget("Remote image")
        val remoteScene = makeScene("Remote", listOf(remoteImage))
        val remoteWidget = makeSceneWidget("Remote scene", remoteScene)
        val main = makeScene("Main", listOf(text))
        val resolver = SceneResolver(
            scenes = listOf(main, remoteScene),
            widgets = listOf(text, remoteImage, remoteWidget),
            remoteWidgetId = remoteWidget.id,
        )
        assertEquals(listOf("Text"), resolver.resolve(main).widgets.map { it.widget.name })
        val resolved = resolver.resolve(main, includeRemote = true)
        assertEquals(
            listOf("Text", "Remote scene", "Remote image"),
            resolved.widgets.map { it.widget.name },
        )
        assertEquals(listOf(false, true, true), resolved.widgets.map { it.remote })
        assertEquals(listOf("Text"), resolved.localDrawnWidgets().map { it.widget.name })
    }

    @Test
    fun addableWidgets() {
        val text = makeWidget("Text")
        val image = makeWidget("Image")
        val nested = makeScene("Nested", listOf(image))
        val sceneWidget = makeSceneWidget("Scene", nested)
        val main = makeScene("Main", listOf(text, sceneWidget))
        val other = makeScene("Other", emptyList())
        val resolver = SceneResolver(
            scenes = listOf(main, nested, other),
            widgets = listOf(text, image, sceneWidget),
        )
        assertEquals(listOf("Image"), resolver.addableWidgets(main).map { it.name })
        assertEquals(listOf("Text"), resolver.addableWidgets(nested).map { it.name })
        assertEquals(listOf("Text", "Image", "Scene"), resolver.addableWidgets(other).map { it.name })
    }

    class PriorityCase(
        val testDescription: String,
        val scenes: List<Pair<String, List<String>>>,
        val frontWidgets: List<String>,
    )

    private class PriorityFixture(sceneNames: List<Pair<String, List<String>>>) {
        val resolver: SceneResolver
        val scenes: List<SettingsScene>
        val main: SettingsScene

        init {
            val scenes = sceneNames.map { SettingsScene(name = it.first) }
            val widgets = LinkedHashMap<String, SettingsWidget>()
            fun widget(name: String): SettingsWidget {
                widgets[name]?.let { return it }
                val shownScene = scenes.firstOrNull { name == "Show ${it.name}" }
                val widget: SettingsWidget = if (shownScene != null) {
                    makeSceneWidget(name, shownScene)
                } else {
                    val hiddenScene = scenes.firstOrNull { name == "Hide ${it.name}" }
                    if (hiddenScene != null) {
                        makeSceneWidget(name, hiddenScene, enabled = false)
                    } else {
                        makeWidget(name)
                    }
                }
                widgets[name] = widget
                return widget
            }
            for ((scene, sceneName) in scenes.zip(sceneNames)) {
                scene.widgets = sceneName.second
                    .map { SettingsSceneWidget(widgetId = widget(it).id) }
                    .toMutableList()
            }
            resolver = SceneResolver(scenes, widgets.values.toList())
            this.scenes = scenes
            main = scenes[0]
        }
    }

    @Test
    fun frontWidgetPriority() {
        val cases = listOf(
            PriorityCase(
                "widget behind scene widget",
                listOf("Main" to listOf("Text", "Show Nested"), "Nested" to listOf("Text")),
                listOf("Show Nested in Main", "Text in Nested"),
            ),
            PriorityCase(
                "widget in front of scene widget",
                listOf("Main" to listOf("Show Nested", "Text"), "Nested" to listOf("Text")),
                listOf("Show Nested in Main", "Text in Main"),
            ),
            PriorityCase(
                "deeper nested scene behind",
                listOf(
                    "Main" to listOf("Show First", "Show Second"),
                    "First" to listOf("Show Inner"),
                    "Inner" to listOf("Text"),
                    "Second" to listOf("Text"),
                ),
                listOf(
                    "Show First in Main",
                    "Show Inner in First",
                    "Show Second in Main",
                    "Text in Second",
                ),
            ),
            PriorityCase(
                "deeper nested scene in front",
                listOf(
                    "Main" to listOf("Show Second", "Show First"),
                    "First" to listOf("Show Inner"),
                    "Inner" to listOf("Text"),
                    "Second" to listOf("Text"),
                ),
                listOf(
                    "Show Second in Main",
                    "Show First in Main",
                    "Show Inner in First",
                    "Text in Inner",
                ),
            ),
            PriorityCase(
                "disabled copy in front of enabled copy",
                listOf(
                    "Main" to listOf("Show First", "Hide Second"),
                    "First" to listOf("Text"),
                    "Second" to listOf("Text"),
                ),
                listOf("Show First in Main", "Text in First", "Hide Second in Main, disabled"),
            ),
            PriorityCase(
                "scene shown in front and nested behind",
                listOf(
                    "Main" to listOf("Show First", "Show Second"),
                    "First" to listOf("Show Second", "Text"),
                    "Second" to listOf("Text"),
                ),
                listOf("Show First in Main", "Show Second in Main", "Text in Second"),
            ),
            PriorityCase(
                "scene shown behind and nested in front",
                listOf(
                    "Main" to listOf("Show Second", "Show First"),
                    "First" to listOf("Show Second", "Text"),
                    "Second" to listOf("Text"),
                ),
                listOf("Show First in Main", "Show Second in First", "Text in First"),
            ),
            PriorityCase(
                "only disabled copies",
                listOf(
                    "Main" to listOf("Hide First", "Hide Second"),
                    "First" to listOf("Text"),
                    "Second" to listOf("Text"),
                ),
                listOf(
                    "Hide First in Main, disabled",
                    "Hide Second in Main, disabled",
                    "Text in Second, disabled",
                ),
            ),
            PriorityCase(
                "scene shown by enabled and then disabled scene widget",
                listOf("Main" to listOf("Show Nested", "Hide Nested"), "Nested" to listOf("Text")),
                listOf("Show Nested in Main", "Text in Nested", "Hide Nested in Main, disabled"),
            ),
            PriorityCase(
                "scene shown by disabled and then enabled scene widget",
                listOf("Main" to listOf("Hide Nested", "Show Nested"), "Nested" to listOf("Text")),
                listOf("Hide Nested in Main, disabled", "Show Nested in Main", "Text in Nested"),
            ),
        )
        for (testCase in cases) {
            val fixture = PriorityFixture(testCase.scenes)
            assertEquals(
                testCase.frontWidgets,
                fixture.resolver
                    .resolve(fixture.main, includeDisabledSceneWidgets = true)
                    .widgets
                    .filter { it.front }
                    .map {
                        "${it.widget.name} in ${it.scene.name}" +
                            (if (it.enabled) "" else ", disabled")
                    },
            )
        }
    }

    class UniqueCase(
        val testDescription: String,
        val scenes: List<Pair<String, List<String>>>,
        val widgets: List<String>,
    )

    @Test
    fun uniqueSceneWidgets() {
        val cases = listOf(
            UniqueCase(
                "copies in main and nested scene",
                listOf("Main" to listOf("Text", "Show Nested"), "Nested" to listOf("Text")),
                listOf("Text in Main, hidden", "Show Nested in Main", "Text in Nested"),
            ),
            UniqueCase(
                "scene shown by disabled and enabled scene widget",
                listOf("Main" to listOf("Hide Nested", "Show Nested"), "Nested" to listOf("Text")),
                listOf("Hide Nested in Main, disabled", "Show Nested in Main", "Text in Nested"),
            ),
            UniqueCase(
                "hidden copy in scene shown by disabled and enabled scene widget",
                listOf(
                    "Main" to listOf("Hide Nested", "Show Nested", "Text"),
                    "Nested" to listOf("Text"),
                ),
                listOf(
                    "Hide Nested in Main, disabled",
                    "Show Nested in Main",
                    "Text in Nested, hidden",
                    "Text in Main",
                ),
            ),
        )
        for (testCase in cases) {
            val fixture = PriorityFixture(testCase.scenes)
            assertEquals(
                testCase.widgets,
                fixture.resolver
                    .resolve(fixture.main, includeDisabledSceneWidgets = true)
                    .uniqueSceneWidgets()
                    .map {
                        "${it.widget.name} in ${it.scene.name}" +
                            (if (it.enabled) "" else ", disabled") +
                            (if (it.front) "" else ", hidden")
                    },
            )
        }
    }

    class ParentCase(
        val testDescription: String,
        val scenes: List<Pair<String, List<String>>>,
        val widgets: List<String>,
    )

    @Test
    fun parentSceneWidgets() {
        val cases = listOf(
            ParentCase(
                "scene shown in front and nested behind",
                listOf(
                    "Main" to listOf("Show First", "Show Second"),
                    "First" to listOf("Show Second", "Text"),
                    "Second" to listOf("Text"),
                ),
                listOf(
                    "Show First in Main",
                    "Show Second in First under Show First in Main",
                    "Text in First under Show First in Main",
                    "Show Second in Main",
                    "Text in Second under Show Second in Main",
                ),
            ),
            ParentCase(
                "scene shown behind and nested in front",
                listOf(
                    "Main" to listOf("Show Second", "Show First"),
                    "First" to listOf("Show Second", "Text"),
                    "Second" to listOf("Text"),
                ),
                listOf(
                    "Show Second in Main",
                    "Show First in Main",
                    "Show Second in First under Show First in Main",
                    "Text in Second under Show Second in First",
                    "Text in First under Show First in Main",
                ),
            ),
        )
        for (testCase in cases) {
            val fixture = PriorityFixture(testCase.scenes)
            val resolved = fixture.resolver.resolve(fixture.main)
            assertEquals(
                testCase.widgets,
                resolved.widgets.map { widget ->
                    val parent = resolved.widgets.firstOrNull {
                        it.sceneWidget === widget.parentSceneWidget
                    }
                    "${widget.widget.name} in ${widget.scene.name}" +
                        (parent?.let { " under ${it.widget.name} in ${it.scene.name}" } ?: "")
                },
            )
        }
    }

    class ShowsSceneCase(
        val testDescription: String,
        val scenes: List<Pair<String, List<String>>>,
        val shownScenes: List<String>,
    )

    @Test
    fun showsScene() {
        val cases = listOf(
            ShowsSceneCase(
                "no scene widgets",
                listOf("Main" to listOf("Text"), "Other" to listOf("Text")),
                emptyList(),
            ),
            ShowsSceneCase(
                "nested scene",
                listOf("Main" to listOf("Show Nested"), "Nested" to listOf(), "Other" to listOf()),
                listOf("Nested"),
            ),
            ShowsSceneCase(
                "deeper nested scene",
                listOf(
                    "Main" to listOf("Show Nested"),
                    "Nested" to listOf("Show Inner"),
                    "Inner" to listOf(),
                ),
                listOf("Nested", "Inner"),
            ),
            ShowsSceneCase(
                "scene in disabled scene widget",
                listOf(
                    "Main" to listOf("Hide Nested"),
                    "Nested" to listOf("Show Inner"),
                    "Inner" to listOf(),
                ),
                emptyList(),
            ),
        )
        for (testCase in cases) {
            val fixture = PriorityFixture(testCase.scenes)
            val resolved = fixture.resolver.resolve(fixture.main)
            assertEquals(
                testCase.shownScenes,
                fixture.scenes.filter { resolved.showsScene(it) }.map { it.name },
            )
        }
    }

    @Test
    fun sceneWidgetShowingSceneIsNotAddable() {
        val text = makeWidget("Text")
        val scene = makeScene("Scene", emptyList())
        val sceneWidget = makeSceneWidget("Scene widget", scene)
        val resolver = SceneResolver(listOf(scene), listOf(text, sceneWidget))
        assertEquals(listOf("Text"), resolver.addableWidgets(scene).map { it.name })
    }

    @Test
    fun addableWidgetsWithOldDuplicates() {
        val text = makeWidget("Text")
        val image = makeWidget("Image")
        val main = makeScene("Main", listOf(text, text))
        val resolver = SceneResolver(listOf(main), listOf(text, image))
        assertEquals(listOf("Image"), resolver.addableWidgets(main).map { it.name })
    }

    @Test
    fun sceneWidgetWithoutScene() {
        val sceneWidget = makeWidget("Scene")
        sceneWidget.type = SettingsWidgetType.scene
        val main = makeScene("Main", listOf(sceneWidget))
        val resolver = SceneResolver(listOf(main), listOf(sceneWidget))
        val resolved = resolver.resolve(main)
        assertEquals(listOf("Scene"), resolved.widgets.map { it.widget.name })
    }
}
