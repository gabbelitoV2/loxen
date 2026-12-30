package com.moblin.android.various.model

import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PendingSceneUpdateSuite {
    @Test
    fun notNeededWithoutUpdates() {
        val pending = PendingSceneUpdate()
        assertFalse(pending.needed)
    }

    @Test
    fun singleUpdateIsKept() {
        val pending = PendingSceneUpdate()
        pending.add(attachCamera = true, updateRemoteScene = false)
        assertTrue(pending.needed)
        assertTrue(pending.attachCamera)
        assertFalse(pending.updateRemoteScene)
    }

    @Test
    fun updatesAreMerged() {
        val pending = PendingSceneUpdate()
        pending.add(attachCamera = true, updateRemoteScene = false)
        pending.add(attachCamera = false, updateRemoteScene = true)
        assertTrue(pending.needed)
        assertTrue(pending.attachCamera)
        assertTrue(pending.updateRemoteScene)
    }
}
