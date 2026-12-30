package com.moblin.android.various.model

import com.moblin.android.remotecontrol.RemoteControlJsonValue
import com.moblin.android.remotecontrol.remoteControlPatched
import com.moblin.android.various.settings.SettingsLocation
import com.moblin.android.various.settings.SettingsPrivacyRegion
import com.moblin.android.remotecontrol.hasUniqueRemoteControlIds

fun isValidRemoteControlPrivacyRegions(regions: List<SettingsPrivacyRegion>): Boolean {
    return regions.size <= 50 &&
        hasUniqueRemoteControlIds(regions) &&
        regions.all {
            it.latitude in -90.0..90.0 &&
                it.longitude in -180.0..180.0 &&
                it.latitudeDelta > 0 && it.latitudeDelta <= 180 &&
                it.longitudeDelta > 0 && it.longitudeDelta <= 360
        }
}

private fun isSame(regions: List<SettingsPrivacyRegion>, new: List<SettingsPrivacyRegion>): Boolean {
    return regions.size == new.size && regions.zip(new).all { (first, second) ->
        first.id == second.id &&
            first.latitude == second.latitude &&
            first.longitude == second.longitude &&
            first.latitudeDelta == second.latitudeDelta &&
            first.longitudeDelta == second.longitudeDelta
    }
}

fun Model.remoteControlGetLocation(secrets: Boolean): SettingsLocation? {
    return database.location.copy(privacyRegions = secrets)
}

fun Model.remoteControlPatchLocation(patch: RemoteControlJsonValue, secrets: Boolean): Boolean {
    val location = database.location.copy(privacyRegions = secrets) ?: return false
    val patched = remoteControlPatched(location, patch) ?: return false
    return remoteControlUpdateLocation(location = patched, secrets = secrets)
}

fun Model.remoteControlUpdateLocation(location: SettingsLocation, secrets: Boolean): Boolean {
    val new = location
    val location = database.location
    if (secrets && !isValidRemoteControlPrivacyRegions(new.privacyRegions)) {
        return false
    }
    val changes = ChangeTracker()
    changes.apply({ location.enabled }, { location.enabled = it }, new.enabled)
    changes.apply({ location.desiredAccuracy }, { location.desiredAccuracy = it }, new.desiredAccuracy)
    changes.apply({ location.distanceFilter }, { location.distanceFilter = it }, new.distanceFilter)
    if (secrets && !isSame(location.privacyRegions, new.privacyRegions)) {
        location.privacyRegions = new.privacyRegions
        reloadLocation()
    } else if (changes.changed) {
        reloadLocation()
    }
    location.resetWhenGoingLive = new.resetWhenGoingLive
    return true
}

fun Model.remoteControlResetLocationData(split: Boolean) {
    if (split) {
        resetSplitLocationData()
    } else {
        resetLocationData()
    }
}
