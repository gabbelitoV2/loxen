package com.moblin.android.platform.loxen

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

// The views are generated and rewritten by the sync, so this checks that no new way into a hidden page appears.
class HiddenMoblinServicesSuite {
    private val root = listOf(File("src/main/java"), File("app/src/main/java")).first { it.isDirectory }
        .resolve("com/moblin/android")

    private val ownPages = setOf("MoblinCloudSettingsView.kt", "WidgetAlertsMoblinCloudSettingsView.kt")

    private fun unguarded(entry: Regex, guard: String): List<String> =
        root.resolve("view").walkTopDown().filter { it.extension == "kt" && it.name !in ownPages }.flatMap { file ->
            val lines = file.readText().replace("\r\n", "\n").lines()
            lines.indices.filter { entry.containsMatchIn(lines[it]) }
                .filter { index -> lines.subList(maxOf(0, index - 8), index + 1).none { guard in it } }
                .map { "${file.name}:${it + 1}" }
        }.toList()

    @Test
    fun everyWayIntoMoblinCloudIsHidden() {
        assertTrue(Loxen.hidesMoblinCloud)
        val entry = Regex("""(Label|Text|Toggle)\((title = )?(localized\()?"Moblin Cloud"""")
        assertEquals(emptyList(), unguarded(entry, "Loxen.hidesMoblinCloud"))
        val search = root.resolve("view/settings/SettingsSearchView.kt").readText()
        assertTrue("return builder.items.filterNot { com.moblin.android.platform.loxen.Loxen.hidesMoblinCloud" in search)
    }

    @Test
    fun everyMoblinWebsiteToggleIsHidden() {
        assertTrue(Loxen.hidesMoblinWebsite)
        assertEquals(emptyList(), unguarded(Regex("goLiveNotificationMoblinWebsite = it"), "Loxen.hidesMoblinWebsite"))
    }
}
