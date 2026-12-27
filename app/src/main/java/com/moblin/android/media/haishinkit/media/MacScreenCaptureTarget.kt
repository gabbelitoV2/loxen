package com.moblin.android.media.haishinkit.media

import java.util.UUID

sealed class MacScreenCaptureTargetKind {
    object FirstDisplay : MacScreenCaptureTargetKind()
    data class Display(val uuid: String) : MacScreenCaptureTargetKind()
    data class Application(val bundleIdentifier: String) : MacScreenCaptureTargetKind()
    data class Window(val bundleIdentifier: String, val id: Int) : MacScreenCaptureTargetKind()
}

data class MacScreenCaptureTarget(
    val id: UUID,
    val name: String,
    val kind: MacScreenCaptureTargetKind,
    val showCursor: Boolean,
)

interface MacScreenCapturing {
    val target: MacScreenCaptureTarget
    fun stop()
}

data class MacScreenCaptureDisplay(
    val uuid: String,
    val width: Int,
    val height: Int,
)

data class MacScreenCaptureApplication(
    val bundleIdentifier: String,
    val name: String,
)

data class MacScreenCaptureWindow(
    val id: Int,
    val bundleIdentifier: String,
    val applicationName: String,
    val title: String,
)

data class MacScreenCaptureContent(
    var displays: MutableList<MacScreenCaptureDisplay> = mutableListOf(),
    var applications: MutableList<MacScreenCaptureApplication> = mutableListOf(),
    var windows: MutableList<MacScreenCaptureWindow> = mutableListOf(),
)

fun findMacScreenCaptureWindow(
    windows: List<MacScreenCaptureWindow>,
    bundleIdentifier: String,
    id: Int,
): Int? {
    val index = windows.indexOfFirst { it.bundleIdentifier == bundleIdentifier && it.id == id }
    return if (index >= 0) index else null
}
