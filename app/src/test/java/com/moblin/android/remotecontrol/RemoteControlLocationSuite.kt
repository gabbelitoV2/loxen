package com.moblin.android.remotecontrol

import com.moblin.android.platform.codable.codableJson
import com.moblin.android.platform.core.uuidString
import com.moblin.android.various.model.isValidRemoteControlPrivacyRegions
import com.moblin.android.various.settings.SettingsLocation
import com.moblin.android.various.settings.SettingsLocationDesiredAccuracy
import com.moblin.android.various.settings.SettingsLocationDistanceFilter
import com.moblin.android.various.settings.SettingsPrivacyRegion
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun json(text: String): RemoteControlJsonValue =
    codableJson.decodeFromString(RemoteControlJsonValue.Serializer, text)

private fun makeLocation(): SettingsLocation {
    val location = SettingsLocation()
    location.enabled = true
    location.distanceFilter = SettingsLocationDistanceFilter.tenMeters
    location.distance = 1200.0
    val region = SettingsPrivacyRegion()
    region.latitude = 57.7
    region.longitude = 11.9
    location.privacyRegions = listOf(region)
    return location
}

@RunWith(RobolectricTestRunner::class)
class RemoteControlLocationSuite {
    @Test
    fun privacyRegionsAreNotSentWithoutSecrets() {
        val location = makeLocation()
        val sent = assertNotNull(location.copy(privacyRegions = false))
        assertTrue(sent.privacyRegions.isEmpty())
        assertTrue(sent.enabled)
        assertEquals(SettingsLocationDistanceFilter.tenMeters, sent.distanceFilter)
        assertEquals(1200.0, sent.distance)
        assertEquals(1, location.privacyRegions.size)
        val members = RemoteControlResponse.GetLocation(sent).toJsonElement().toString()
        val response = (json(members) as RemoteControlJsonValue.Object).value["getLocation"]
        val sentLocation = ((response as RemoteControlJsonValue.Object).value["location"]
            as RemoteControlJsonValue.Object).value
        assertEquals(RemoteControlJsonValue.Array(emptyList()), sentLocation["privacyRegions"])
        assertEquals(json("""{"best":{}}"""), sentLocation["desiredAccuracy"])
        assertEquals(json("""{"tenMeters":{}}"""), sentLocation["distanceFilter"])
    }

    @Test
    fun privacyRegionsAreSentWithSecrets() {
        val location = makeLocation()
        val sent = assertNotNull(location.copy(privacyRegions = true))
        assertEquals(location.privacyRegions.map { it.id }, sent.privacyRegions.map { it.id })
        assertEquals(57.7, sent.privacyRegions.first().latitude)
    }

    @Test
    fun patchChangesAPrivacyRegionById() {
        val location = assertNotNull(makeLocation().copy(privacyRegions = true))
        val id = location.privacyRegions[0].id
        val patch = json("""{"privacyRegions":[{"id":"${id.uuidString}","latitude":59.3}]}""")
        val patched = assertNotNull(remoteControlPatched(location, patch))
        assertEquals(1, patched.privacyRegions.size)
        assertEquals(59.3, patched.privacyRegions[0].latitude)
        assertEquals(11.9, patched.privacyRegions[0].longitude)
    }

    @Test
    fun privacyRegionsAreValidated() {
        fun region(change: (SettingsPrivacyRegion) -> Unit): SettingsPrivacyRegion {
            val region = SettingsPrivacyRegion()
            change(region)
            return region
        }
        val valid = region { }
        assertTrue(isValidRemoteControlPrivacyRegions(emptyList()))
        assertTrue(isValidRemoteControlPrivacyRegions(listOf(valid, region { it.latitude = -90.0 })))
        assertFalse(isValidRemoteControlPrivacyRegions(listOf(valid, valid)))
        assertFalse(isValidRemoteControlPrivacyRegions(listOf(region { it.latitude = 91.0 })))
        assertFalse(isValidRemoteControlPrivacyRegions(listOf(region { it.longitude = -181.0 })))
        assertFalse(isValidRemoteControlPrivacyRegions(listOf(region { it.latitudeDelta = 0.0 })))
        assertFalse(isValidRemoteControlPrivacyRegions(listOf(region { it.longitudeDelta = 361.0 })))
        assertFalse(isValidRemoteControlPrivacyRegions(listOf(region { it.latitude = Double.NaN })))
        assertFalse(isValidRemoteControlPrivacyRegions((0 until 51).map { region { } }))
    }

    @Test
    fun patchKeepsWhatItDoesNotName() {
        val location = assertNotNull(makeLocation().copy(privacyRegions = false))
        val patch = json("""{"desiredAccuracy":{"hundredMeters":{}},"resetWhenGoingLive":true}""")
        val patched = assertNotNull(remoteControlPatched(location, patch))
        assertEquals(SettingsLocationDesiredAccuracy.hundredMeters, patched.desiredAccuracy)
        assertTrue(patched.resetWhenGoingLive)
        assertTrue(patched.enabled)
        assertEquals(SettingsLocationDistanceFilter.tenMeters, patched.distanceFilter)
    }

    @Test
    fun patchWithAnUnknownValueIsRefused() {
        val location = assertNotNull(makeLocation().copy(privacyRegions = false))
        assertNull(remoteControlPatched(location, json("""{"distanceFilter":{"oneMile":{}}}""")))
        assertNull(remoteControlPatched(location, json("""{"enabled":"yes"}""")))
    }

    @Test
    fun requestsDecode() {
        fun decoded(text: String): RemoteControlRequest = RemoteControlRequest.fromJson(text)
        val get = decoded("""{"getLocation":{"secrets":true}}""") as RemoteControlRequest.GetLocation
        assertTrue(get.secrets)
        assertFails { decoded("""{"getLocation":{}}""") }
        val update = decoded("""{"updateLocation":{"location":{"enabled":true},"secrets":false}}""")
            as RemoteControlRequest.UpdateLocation
        assertFalse(update.secrets)
        assertTrue(update.location.enabled)
        assertEquals(SettingsLocationDesiredAccuracy.best, update.location.desiredAccuracy)
        val patch = decoded("""{"patchLocation":{"patch":{"enabled":true},"secrets":true}}""")
            as RemoteControlRequest.PatchLocation
        assertTrue(patch.secrets)
        assertEquals(json("""{"enabled":true}"""), patch.patch)
        val reset = decoded("""{"resetLocationData":{"split":true}}""") as RemoteControlRequest.ResetLocationData
        assertTrue(reset.split)
    }
}
