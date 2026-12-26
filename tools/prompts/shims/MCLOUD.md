<!-- scope: Moblin/View/Settings/SettingsView.swift, Moblin/View/Settings/Display/LocalOverlays/LocalOverlaysStatusSettingsView.swift, Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSettingsView.swift, Moblin/View/ControlBar/QuickButton/QuickButtonLiveView.swift, Moblin/Various/Model/ModelMoblinCloud.swift -->
## Moblin Cloud is hidden (MCLOUD, package com.moblin.android.platform.loxen)
Moblin Cloud is Moblin's own service, so Loxen hides it. Translate the Swift in full, and put these conditions around it, written exactly like this on one line:
- The `NavigationLink` to `MoblinCloudSettingsView` in `SettingsView` and the `Toggle` for `show.moblinCloud` -> inside `if (!com.moblin.android.platform.loxen.Loxen.hidesMoblinCloud) {`.
- The `NavigationLink` to `WidgetAlertsMoblinCloudSettingsView` -> `if (!com.moblin.android.platform.loxen.Loxen.hidesMoblinCloud) NavigationLink(destination = { WidgetAlertsMoblinCloudSettingsView(moblinCloud = widget.alerts.moblinCloud) }) {`.
- `if moblinCloud.enabled` in `QuickButtonLiveView` -> `if (moblinCloud.enabled && !com.moblin.android.platform.loxen.Loxen.hidesMoblinCloud) {`.
- The `guard` in `reloadMoblinCloud` -> `if (com.moblin.android.platform.loxen.Loxen.hidesMoblinCloud || !settings.enabled || key.isEmpty()) {`, then the `url == null` check on its own.
- `isShowingStatusMoblinCloud` -> `return database.show.moblinCloud && database.moblinCloud.enabled && !com.moblin.android.platform.loxen.Loxen.hidesMoblinCloud`.
