package com.moblin.android.view.settings.moblincloud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import com.moblin.android.various.model.moblinCloudLogout
import com.moblin.android.various.model.moblinCloudLogin
import com.moblin.android.various.MoblinCloudAuthPlatform
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moblin.android.common.various.isValidHttpUrl
import com.moblin.android.localized
import com.moblin.android.platform.swiftui.AssetImage
import com.moblin.android.platform.swiftui.Button
import com.moblin.android.platform.swiftui.Form
import com.moblin.android.platform.swiftui.Picker
import com.moblin.android.platform.swiftui.Section
import com.moblin.android.platform.swiftui.Toggle
import com.moblin.android.platform.swiftui.formPalette
import com.moblin.android.platform.uikit.UIApplication
import com.moblin.android.platform.uikit.open
import com.moblin.android.various.model.Model
import com.moblin.android.various.model.moblinCloudApiUrl
import com.moblin.android.various.model.moblinCloudLoadPlaces
import com.moblin.android.various.model.moblinCloudMediaShareWidgetUpdated
import com.moblin.android.various.model.moblinCloudSendWheelOfLuck
import com.moblin.android.various.model.reloadMoblinCloud
import com.moblin.android.various.settings.Database
import com.moblin.android.various.settings.SettingsMoblinCloud
import com.moblin.android.various.settings.SettingsWidgetBrowser
import com.moblin.android.various.settings.SettingsWidgetBrowserMode
import com.moblin.android.various.settings.SettingsWidgetType
import com.moblin.android.view.controlbar.quickbutton.MoblinCloudPlaceLocationView
import com.moblin.android.view.controlbar.quickbutton.QuickButtonLivePlaceView
import com.moblin.android.view.utils.TextButtonView
import com.moblin.android.view.utils.TextEditNavigationView
import java.util.UUID
import com.moblin.android.LocalModel

@Composable
fun MediaShareModeWarningView(browser: SettingsWidgetBrowser) {
    if (browser.mode != SettingsWidgetBrowserMode.audioAndVideoOnly || browser.localOnly) {
        Text(
            localized("⚠️ Configure the browser widget as audio and video only, with local only off."),
            color = formPalette().label
        )
    }
}

@Composable
private fun LoginButtonView(logo: String, title: String, action: () -> Unit) {
    Button(action = action) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssetImage(
                name = logo,
                modifier = Modifier.width(30.dp).height(25.dp),
                contentScale = ContentScale.Fit
            )
            Text(localized(title))
        }
    }
}

@Composable
fun MoblinCloudSettingsView(model: Model = LocalModel.current, database: Database, moblinCloud: SettingsMoblinCloud) {
    Form(title = localized("Moblin Cloud")) {
        Section {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AssetImage(
                    name = "MoblinCloudLogo",
                    modifier = Modifier.height(60.dp),
                    contentScale = ContentScale.Fit
                )
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        localized("Moblin Cloud"),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        localized("Let viewers interact with your stream from your own page."),
                        fontSize = 15.sp,
                        color = formPalette().secondaryLabel
                    )
                }
            }
        }
        Section(
            header = if (moblinCloud.key.isEmpty()) {
                localized("Login")
            } else {
                null
            },
            footer = if (moblinCloud.key.isEmpty()) {
                localized("Login with the account you use at [cloud.moblin.app](https://cloud.moblin.app).")
            } else {
                null
            }
        ) {
            if (moblinCloud.key.isEmpty()) {
                LoginButtonView(logo = "TwitchLogo", title = "Twitch") {
                    model.moblinCloudLogin(platform = MoblinCloudAuthPlatform.twitch)
                }
                LoginButtonView(logo = "KickLogo", title = "Kick") {
                    model.moblinCloudLogin(platform = MoblinCloudAuthPlatform.kick)
                }
                LoginButtonView(logo = "GoogleLogo", title = "Google") {
                    model.moblinCloudLogin(platform = MoblinCloudAuthPlatform.google)
                }
            } else {
                TextButtonView(title = "Logout") {
                    model.moblinCloudLogout()
                }
            }
        }
        if (moblinCloud.key.isNotEmpty()) {
            Section {
                Toggle(
                    "Enabled",
                    isOn = moblinCloud.enabled,
                    onChange = { enabled ->
                        moblinCloud.enabled = enabled
                        model.reloadMoblinCloud()
                    }
                )
            }
            if (moblinCloud.enabled) {
                Section(
                    header = localized("Travels"),
                    footer = localized(
                        "Puts the place you are at on your public map when you go live, unless your " +
                            "current place is within 25 km. Needs location, and never adds a place in a " +
                            "privacy region."
                    )
                ) {
                    QuickButtonLivePlaceView(model = model, places = model.moblinCloudPlaces)
                    Toggle(
                        "Add a place when going live",
                        isOn = moblinCloud.addPlaceWhenGoingLive,
                        onChange = { addPlaceWhenGoingLive ->
                            moblinCloud.addPlaceWhenGoingLive = addPlaceWhenGoingLive
                        }
                    )
                    if (moblinCloud.addPlaceWhenGoingLive) {
                        MoblinCloudPlaceLocationView(
                            model = model,
                            location = database.location,
                            text = "⚠️ Enable Location to add a place when going live."
                        )
                    }
                }
            }
            val alertsWidgets = database.widgets.filter { it.type == SettingsWidgetType.alerts }
            val alertsOptions: List<UUID?> = listOf<UUID?>(null) + alertsWidgets.map { it.id }
            val wheelOfLuckWidgets = database.widgets.filter { it.type == SettingsWidgetType.wheelOfLuck }
            val wheelOfLuckOptions: List<UUID?> = listOf<UUID?>(null) + wheelOfLuckWidgets.map { it.id }
            val mediaWidgets = database.widgets.filter { it.type == SettingsWidgetType.browser }
            val mediaOptions: List<UUID?> = listOf<UUID?>(null) + mediaWidgets.map { it.id }
            Section(
                header = localized("Widgets"),
                footer = localized(
                    "Viewers can only spin the wheel or request videos while a widget is picked. " +
                        "Create widgets in Settings → Scenes and add them to your scenes."
                )
            ) {
                Picker(
                    title = "Message",
                    selection = moblinCloud.alertsWidgetId,
                    options = alertsOptions,
                    text = { id ->
                        if (id == null) {
                            localized("-- None --")
                        } else {
                            database.widgets.firstOrNull { it.id == id }?.name ?: ""
                        }
                    },
                    onChange = { id ->
                        moblinCloud.alertsWidgetId = id
                    }
                )
                Picker(
                    title = "Wheel of luck",
                    selection = moblinCloud.wheelOfLuckWidgetId,
                    options = wheelOfLuckOptions,
                    text = { id ->
                        if (id == null) {
                            localized("-- None --")
                        } else {
                            database.widgets.firstOrNull { it.id == id }?.name ?: ""
                        }
                    },
                    onChange = { id ->
                        moblinCloud.wheelOfLuckWidgetId = id
                        model.moblinCloudSendWheelOfLuck()
                    }
                )
                Picker(
                    title = "Media share",
                    selection = moblinCloud.mediaWidgetId,
                    options = mediaOptions,
                    text = { id ->
                        if (id == null) {
                            localized("-- None --")
                        } else {
                            database.widgets.firstOrNull { it.id == id }?.name ?: ""
                        }
                    },
                    onChange = { id ->
                        moblinCloud.mediaWidgetId = id
                        model.moblinCloudMediaShareWidgetUpdated()
                    }
                )
                val mediaWidgetId = moblinCloud.mediaWidgetId
                if (mediaWidgetId != null) {
                    val widget = database.findWidget(id = mediaWidgetId)
                    if (widget != null) {
                        MediaShareModeWarningView(browser = widget.browser)
                    }
                }
            }
        }
        Section(
            footer = localized("Moblin Cloud API server.")
        ) {
            key(moblinCloud.url) {
                TextEditNavigationView(
                    title = localized("URL"),
                    value = moblinCloud.url,
                    onChange = { isValidHttpUrl(it) },
                    onSubmit = {
                        moblinCloud.url = it
                        model.reloadMoblinCloud()
                    }
                )
            }
            if (moblinCloud.url != moblinCloudApiUrl) {
                TextButtonView(title = "Reset") {
                    moblinCloud.url = moblinCloudApiUrl
                    model.reloadMoblinCloud()
                }
            }
        }
        Section {
            Button(title = localized("Read the guide"), systemImage = "book") {
                UIApplication.shared.open("https://moblin.app/docs/#guides/moblin-cloud")
            }
        }
        DisposableEffect(Unit) {
            model.moblinCloudLoadPlaces()
            onDispose {}
        }
    }
}
