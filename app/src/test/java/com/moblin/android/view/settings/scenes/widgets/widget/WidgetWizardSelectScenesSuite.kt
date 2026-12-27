package com.moblin.android.view.settings.scenes.widgets.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.moblin.android.LocalModel
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.various.Media
import com.moblin.android.various.MediaDelegate
import com.moblin.android.various.model.Model
import java.lang.reflect.Proxy
import com.moblin.android.view.settings.scenes.widgets.WidgetsSettingsView
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetWizardSelectScenesSuite {
    @get:Rule
    val rule = createComposeRule()

    private fun setContent(content: @Composable (Model) -> Unit): Model {
        val model = Model()
        val database = model.database
        database.scenes.first { it.name == "Back" }.name = "Rear"
        model.sceneSelector.selectedSceneId = database.scenes.first { it.name == "Front" }.id
        model.createWidgetWizard.reset()
        rule.setContent {
            CompositionLocalProvider(LocalModel provides model) {
                Form {
                    content(model)
                }
            }
        }
        return model
    }

    private fun mediaDelegate(): MediaDelegate {
        return Proxy.newProxyInstance(MediaDelegate::class.java.classLoader, arrayOf(MediaDelegate::class.java)) { _, method, _ ->
            when (method.returnType) {
                java.lang.Boolean.TYPE -> false
                Integer.TYPE -> 0
                java.lang.Long.TYPE -> 0L
                java.lang.Double.TYPE -> 0.0
                java.lang.Float.TYPE -> 0f
                else -> null
            }
        } as MediaDelegate
    }

    private fun assertWidgetIsOnlyIn(model: Model, sceneName: String) {
        val widget = model.createWidgetWizard.widget
        assertTrue(model.database.widgets.any { it === widget })
        val scenes = model.database.scenes.filter { scene -> scene.widgets.any { it.widgetId == widget.id } }
        assertEquals(listOf(sceneName), scenes.map { it.name })
    }

    private fun create(model: Model) {
        model.media = Media(delegate = mediaDelegate())
        rule.onNodeWithText("Create").performClick()
        rule.waitForIdle()
    }

    private fun createButton(model: Model): @Composable () -> Unit = {
        WidgetWizardCreateButtonView(
            model = model,
            createWidgetWizard = model.createWidgetWizard,
            presentingCreateWizard = true,
            onPresentingCreateWizardChange = {},
        )
    }

    @Test
    fun createAddsTheWidgetOnlyToTheSelectedScene() {
        val model = setContent { model ->
            createButton(model)()
        }
        create(model)
        assertWidgetIsOnlyIn(model, "Front")
    }

    @Test
    fun createAddsTheWidgetOnlyToTheSceneOfTheWizard() {
        val model = setContent { model ->
            createButton(model)()
        }
        model.createWidgetWizard.sceneId = model.database.scenes.first { it.name == "Rear" }.id
        create(model)
        assertWidgetIsOnlyIn(model, "Rear")
    }

    @Test
    fun createInCreateWizardSheetAddsTheWidgetToTheSelectedScene() {
        val model = setContent { model ->
            WidgetsSettingsView(database = model.database)
        }
        model.media = Media(delegate = mediaDelegate())
        rule.onNodeWithText("Create").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        model.createWidgetWizard.widget.text.formatString = "Hello"
        rule.waitForIdle()
        rule.onAllNodesWithText("Create").onLast().performScrollTo().performClick()
        rule.waitForIdle()
        assertWidgetIsOnlyIn(model, "Front")
    }
}
