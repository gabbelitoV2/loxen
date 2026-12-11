# Port report

Generated 2026-12-11T05:57:07+00:00

## Summary

| tier | done | error | stale | pending | skipped |
|---|---|---|---|---|---|
| logic | 134 | 33 | 0 | 0 | 0 |
| platform | 46 | 13 | 0 | 0 | 0 |
| test | 77 | 22 | 0 | 0 | 0 |
| media | 104 | 57 | 0 | 0 | 0 |
| ui | 287 | 106 | 0 | 0 | 0 |
| apple_only | 1 | 0 | 0 | 0 | 0 |
| skip | 0 | 0 | 0 | 0 | 22 |

## Needs manual work

- Moblin/StreamingPlatforms/Twitch/TwitchAuth.swift
  - ASWebAuthenticationSession and ASWebAuthenticationSessionPresentationContextProviding (startSession and presentationAnchor return false/null)
- Moblin/Various/Model/ModelAppleWatch.swift
  - WatchConnectivity (WCSession, WCSessionDelegate, sendMessage, isReachable, isWatchAppInstalled) - no Android counterpart; bodies stubbed
- Moblin/Various/Model/ModelStore.swift
  - StoreKit product fetching, transaction listening and purchasing have no Android counterpart
- Moblin/Various/Model/ModelWorkout.swift
  - HealthKit (HKHealthStore, HKWorkoutSession, HKLiveWorkoutBuilder, HKQuantityType, HKQuantitySample, HKWorkoutConfiguration, HKLiveWorkoutDataSource) — no Android counterpart; all bodies are inert stubs
  - WatchConnectivity workout relay — no Android counterpart

## Apple only / needs Gabriel

Not port work: the Swift uses an Apple-only service, or the Android counterpart needs Gabriel.

### Apple only

- Moblin Watch/Shared/WatchProtocol.swift
  - HealthKit (HKStatistics, HKUnit, heart rate / energy / distance / step / power / cadence quantity types)
- Moblin/Media/WiFiAware/WiFiAwareReceiver.swift
  - WiFiAware framework (Wi-Fi Aware listening, publishable/subscribable service pairing)
  - Network.framework declarative NetworkListener / NetworkConnection API
- Moblin/Media/WiFiAware/WiFiAwareSender.swift
  - WiFiAware NetworkBrowser / NetworkConnection over UDP (Network.framework on Wi-Fi Aware)
- Moblin/Various/ChatPost.swift
  - WatchConnectivity: WatchProtocolChatHighlight / WatchProtocolChatHighlightKind do not exist on Android, so ChatHighlight.toWatchProtocol() is TODO().
- Moblin/Various/Gimbal.swift
  - DockKit (DockAccessoryManager, DockAccessory, DockAccessory.StateChange, DockAccessory.AccessoryEvent, DockAccessory.Animation): no Android counterpart, replaced with TODO
- Moblin/Various/Model/ModelAppleWatch.swift
  - WatchConnectivity (WCSession, WCSessionDelegate, WCSessionActivationState)
  - WatchMessageToWatch and WatchMessageFromWatch
  - WatchProtocol* payload types (WatchProtocolScene, WatchProtocolChatMessage, WatchProtocolPadelScoreboard, ...)
  - UIImage (UIKit)
- Moblin/Various/Model/ModelMusic.swift
  - MusicKit MusicAuthorization.request()
  - MusicKit MusicCatalogResourceRequest / MusicCatalogSearchRequest (Song lookup by URL id and search by term)
  - MusicKit ApplicationMusicPlayer (queue assignment/insertion, play, pause, prepareToPlay, skipToNextEntry, skipToPreviousEntry, state.playbackStatus, isPreparedToPlay)
  - MusicKit Song and MusicItemID types (findSong result type kept as placeholder Any?)
- Moblin/Various/Model/ModelStreamDeck.swift
  - StreamDeckKit (StreamDeckSession.setUp, StreamDeckLayout, StreamDeckKeyAreaLayout)
  - UIApplication.canOpenURL
- Moblin/Various/Model/ModelWorkout.swift
  - HealthKit (HKHealthStore, HKWorkoutConfiguration, HKWorkoutSession, HKWorkoutSessionDelegate, HKLiveWorkoutBuilder, HKLiveWorkoutBuilderDelegate, HKLiveWorkoutDataSource, HKQuantitySample, HKUnit, HKSampleType, HKWorkoutSessionState)
  - WatchConnectivity (source of the WatchProtocolWorkoutType workout kinds)
  - ContinuousClock.Instant and HKWorkoutSession state transitions used for sample rate limiting
- Moblin/View/Settings/AppleMusic/AppleMusicSettingsView.swift
  - MusicKit MusicSubscription.subscriptionUpdates
  - MusicKit MusicSubscriptionOffer (musicSubscriptionOffer modifier)
  - MusicKit ApplicationMusicPlayer state and queue (musicPlayer)
- Moblin/View/Settings/StreamDeck/StreamDeckLayoutSettingsView.swift
  - ColorPicker -> TODO("ColorPicker has no Compose counterpart")
- Moblin/View/Settings/WiFiAware/WiFiAwareSettingsView.swift
  - WiFiAware (WAPublishableService.allServices, WASubscribableService.allServices, WAPairedDevice.allDevices, WACapabilities.supportedFeatures, WAFeature.wifiAware)
  - DeviceDiscoveryUI.DevicePairingView
  - DeviceDiscoveryUI.DevicePicker
- MoblinTests/Moblin/Various/Utils/CmTimeSuite.swift
  - no Android counterpart for CMTime preferredTimescale quantization

### Needs Gabriel

- Moblin/Various/Model/ModelStore.swift
  - StoreKit: Product.products(for:), Transaction.updates, VerificationResult, AppStore.sync(), Product.purchase(), Transaction.currentEntitlements, Transaction.finish() (needs Google Play Billing and the icon products in the Play Console)

## Errors

- Common/Various/CommonUtils.swift: 402 Insufficient Balance (request_id: 53e6c10b-5bb5-484d-9e3e-e26f9b73e710) (path: /anthropic/v1/messages, type: billing_error)
- Common/Various/Validate.swift: 402 Insufficient Balance (request_id: fc5880e1-74e8-400c-9fcd-3c870fb9ce25) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/CatPrinter/CatPrinter.swift: 402 Insufficient Balance (request_id: 0eda6531-a10f-4626-9f4f-54f70063094f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Dji/DjiDevice/DjiDevice.swift: 402 Insufficient Balance (request_id: 935a756f-0846-4d71-88f3-6ace0bb03ac9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Emotes/Seventv.swift: 402 Insufficient Balance (request_id: 9b931fd0-1a74-4f1e-aae3-6831c0e49b83) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/GoPro/GoProDevice.swift: 402 Insufficient Balance (request_id: 8677187a-faa1-4a38-922f-f77ed7cac207) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Tesla/TeslaVehicle.swift: 402 Insufficient Balance (request_id: ab9e1b0e-3450-4c13-9bba-e0e5ec496aeb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Codec/Audio/AudioEncoder.swift: 402 Insufficient Balance (request_id: 3d298f62-565b-4574-b1b0-b715c48617c3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Audio/AudioUnit.swift: 402 Insufficient Balance (request_id: b5cede70-4e02-4b76-afaa-e5ce874ff6a5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/MacScreenCapture.swift: 402 Insufficient Balance (request_id: cd9c58be-58fb-4bc4-8161-ed5b7e2b3a39) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/MacScreenCaptureTarget.swift: 402 Insufficient Balance (request_id: e80fee4b-43ef-4604-8594-cd34a936ba16) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Processor.swift: 402 Insufficient Balance (request_id: 79270f30-611b-4935-a8f8-cb329eae2dff) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/BufferedVideo.swift: 402 Insufficient Balance (request_id: e26cf2ee-5dcf-429f-824b-0b8f1b038848) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoCaptureSession.swift: 402 Insufficient Balance (request_id: 18a7bcd0-946e-4a44-bad7-27f66dff70ed) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoEffect.swift: 402 Insufficient Balance (request_id: 042c5468-f356-4711-ba18-60839368a9c7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoEffectsProcessor.swift: 402 Insufficient Balance (request_id: 0ee1bc02-969d-44fe-b6cd-ca46a55d5275) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoUnit.swift: 402 Insufficient Balance (request_id: 3aa763b3-c690-4111-963a-a012f8aa3406) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnit.swift: 402 Insufficient Balance (request_id: 133da920-c3db-42ef-9d7b-e865ce218135) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnit.swift: 402 Insufficient Balance (request_id: e4ff0359-38c5-427b-b999-c12d15e3c98c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/MpegTsWriter.swift: 402 Insufficient Balance (request_id: 0290efe4-6ef1-41a4-9a23-a0a5ec08cc9e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Util/ByteWriter.swift: 402 Insufficient Balance (request_id: 52e5ca7c-a0ff-4efa-9022-e4dae3bcfc35) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/MobcamIngestClient.swift: 402 Insufficient Balance (request_id: cb89a947-4443-40a8-98ad-04a6d0c20972) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/MobcamStreamProtocol.swift: 402 Insufficient Balance (request_id: ca282117-fd66-4fcc-8ed5-c20dbb4f1548) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/Usbmux.swift: 402 Insufficient Balance (request_id: c3182360-25ae-44fe-bbab-513820cbd930) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServer.swift: 402 Insufficient Balance (request_id: a96b74c2-1acd-4c7f-8bb9-598d6fcbf480) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServerChunkStream.swift: 402 Insufficient Balance (request_id: ee7ad5f4-ee84-4d57-b135-0e05720bd9d1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServerClient.swift: 402 Insufficient Balance (request_id: 9c8fc455-b064-419f-8096-15ccaa4384b9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtspClient/RtspClient.swift: 402 Insufficient Balance (request_id: 0db5d89d-757a-4422-8175-248a920ac108) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtspClient/RtspTransport.swift: 402 Insufficient Balance (request_id: ad70764d-b2b8-46b5-85af-bcbb19a10c61) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/RemoteConnection.swift: 402 Insufficient Balance (request_id: 6ec7aa6c-513b-44cc-8fef-d7f6ff5c537c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/SrtAckDeduplicator.swift: 402 Insufficient Balance (request_id: 5c2af039-6011-404f-9be0-b2a4aaea7d30) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/SrtlaClient.swift: 402 Insufficient Balance (request_id: 69976083-0fb2-4be1-82c8-e6d057042635) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Webrtc/WebrtcIngestClient.swift: 402 Insufficient Balance (request_id: 56f54762-a2ff-4858-bb1d-3e092dfb1de0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/MoblinApp.swift: 402 Insufficient Balance (request_id: 1fc378de-05c3-4373-8c83-3bd805b5a069) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Moblink/MoblinkStreamer.swift: 402 Insufficient Balance (request_id: ecce35e9-b7c4-420f-b298-c9babdb2256f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Obs/ObsWebSocket.swift: 402 Insufficient Balance (request_id: 79167bbf-e874-42d3-b73c-0d998386b432) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControl.swift: 402 Insufficient Balance (request_id: 1ae68d45-531a-4f7c-a4b1-55d27025abc4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlAssistant.swift: 402 Insufficient Balance (request_id: 2986446a-e008-4424-b211-45792b8115e4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlChatConfigValidation.swift: 402 Insufficient Balance (request_id: a71b1313-4d99-4d79-974d-b57f0dacfde9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlMacrosValidation.swift: 402 Insufficient Balance (request_id: da475b49-df9f-420b-b493-e5bed9395c9a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlSceneConfigValidation.swift: 402 Insufficient Balance (request_id: c43007ef-cedb-4696-89db-e0d52dac0fde) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlStreamConfigValidation.swift: 402 Insufficient Balance (request_id: 986dc603-3d62-48c7-a8b1-e60f843d33d1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlStreamer.swift: 402 Insufficient Balance (request_id: 3b461915-8807-48c8-9985-b0eb3a715e86) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Doink/DoinkApi.swift: 402 Insufficient Balance (request_id: 063c93e8-24bc-4c5f-a01b-66c278e4acfa) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Doink/DoinkAuth.swift: 402 Insufficient Balance (request_id: 751137b2-446d-46c2-8205-e62e638dafea) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/OpenStreamingPlatform/OpenStreamingPlatformChat.swift: 402 Insufficient Balance (request_id: 02316672-0beb-4e98-a5ff-2f62af78aec5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/AnimatedImageSource.swift: 402 Insufficient Balance (request_id: 083f7e86-17ff-4414-8d70-05d589fa9464) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/ChatBotCommand.swift: 402 Insufficient Balance (request_id: dfa94701-3c63-4cf8-8f09-3fd5d03ce793) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/FeatureVideos.swift: 402 Insufficient Balance (request_id: 6899c47a-9716-4292-a635-66324a10574a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/MacUpdate.swift: 402 Insufficient Balance (request_id: 287fe5f2-3451-4b96-8968-198e82ce8489) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Media.swift: 402 Insufficient Balance (request_id: 3b3fb354-c31b-4462-bd0f-8d1d44ee2a20) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/Model.swift: 402 Insufficient Balance (request_id: e6d0c2f8-98f7-43c2-a207-648de83c2dc5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAppMode.swift: 402 Insufficient Balance (request_id: 61ae6705-4799-4b1b-8cd3-94f8bbf0b0e2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAudio.swift: 402 Insufficient Balance (request_id: 28f7ec4d-f38f-4cb9-b280-27529ebce896) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelBlackSharkCoolerDevice.swift: 402 Insufficient Balance (request_id: d4012240-295f-426d-a4bd-27b626462768) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelCamera.swift: 402 Insufficient Balance (request_id: ada49ed5-74ed-46c4-a92c-58b17cabddbf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelChatBot.swift: 402 Insufficient Balance (request_id: bb6f7821-2f3e-4efa-843a-8db0a12475fe) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelDoink.swift: 402 Insufficient Balance (request_id: e3bc6e57-c376-481f-96bf-430abc88d7d0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacGlobalHotkeys.swift: 402 Insufficient Balance (request_id: d91613c9-abdf-47e5-a9c9-1b9b5853c075) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacStatusItem.swift: 402 Insufficient Balance (request_id: 58011a0a-b4d8-4aba-924b-e1d3e61034fd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacUpdate.swift: 402 Insufficient Balance (request_id: dcc3f1ec-2b46-44d7-b6ab-a9b924b3bf09) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacros.swift: 402 Insufficient Balance (request_id: 336abdb4-2f6b-4189-b6a7-f8fb4520f8c4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMobcamClient.swift: 402 Insufficient Balance (request_id: ae34a5f0-5b27-4fde-b9e3-ea032a69a23d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMoblinCloud.swift: 402 Insufficient Balance (request_id: 3e357f70-8365-4a43-a580-5b7c5bafb640) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControl.swift: 402 Insufficient Balance (request_id: 2347a683-7f07-47f6-8388-66fe64618c05) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlChat.swift: 402 Insufficient Balance (request_id: 5967fd79-e0a1-44c5-82dc-d9fa67448b53) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlMacros.swift: 402 Insufficient Balance (request_id: ab20d90b-7c76-4ca2-93be-fd160c608470) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlScenes.swift: 402 Insufficient Balance (request_id: c094421c-eb21-4429-bd31-8ddb3a2c730a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlSettingsUpdate.swift: 402 Insufficient Balance (request_id: 51b53c10-f051-4290-a720-d9a3694c0590) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlStreams.swift: 402 Insufficient Balance (request_id: 37a3c56d-6998-418a-97d1-72df03217dc3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelResolvedScene.swift: 402 Insufficient Balance (request_id: 28b8fbf4-01a7-4e50-a60f-832e0b6d2c66) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRtspClient.swift: 402 Insufficient Balance (request_id: d15c854c-3110-4d37-84e2-ea7debfcc7dd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelScene.swift: 402 Insufficient Balance (request_id: 51274b00-ba8e-479b-9739-f146b9594552) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSceneEditor.swift: 402 Insufficient Balance (request_id: a1d1c012-8579-495d-a51d-2c8e7505e125) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelScreenCapture.swift: 402 Insufficient Balance (request_id: b1870ebd-2750-40f7-84ce-3aa209399687) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSettingsImportExport.swift: 402 Insufficient Balance (request_id: 3ea54ecd-06b6-4116-8d7e-217a9f7d289b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSrtClient.swift: 402 Insufficient Balance (request_id: fc7adea8-9626-4b9d-918e-a1291e37c245) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelStream.swift: 402 Insufficient Balance (request_id: 6d65fb3c-ce5a-4a49-a211-236b5fd64a99) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelStreamWizard.swift: 402 Insufficient Balance (request_id: ef0a6253-bc1c-409a-984a-abdc522d9e34) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelWhipServer.swift: 402 Insufficient Balance (request_id: b9083286-b468-4f28-a36a-1c86dc9e3939) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/Settings.swift: 402 Insufficient Balance (request_id: f58cb020-01af-4686-893d-a54b5bf996bf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsAudio.swift: 402 Insufficient Balance (request_id: 04f3062b-fd48-4f2d-bd64-734ac1d80ef9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsChat.swift: 402 Insufficient Balance (request_id: 415ab3a5-e6f1-4304-aef0-e22e92893969) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsIngests.swift: 402 Insufficient Balance (request_id: 4d1aecec-2773-42d9-8c4f-9771cd21ee91) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsKeyboard.swift: 402 Insufficient Balance (request_id: 92e78496-3b99-4d84-983c-7ff6ee546ce8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsMacros.swift: 402 Insufficient Balance (request_id: 6c9ba243-41ab-4669-b3df-aa62c2074944) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsQuickButtons.swift: 402 Insufficient Balance (request_id: c58d52c9-ff37-48fa-a0df-107662246503) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsScene.swift: 402 Insufficient Balance (request_id: ae8df307-c7ea-4662-8453-5340e3c6564e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsScreenCapture.swift: 402 Insufficient Balance (request_id: 3051e600-f3ea-408b-b269-5c2b84bb1736) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsStream.swift: 402 Insufficient Balance (request_id: 5b3cb000-b160-46dd-a4c5-7400469dc121) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffect.swift: 402 Insufficient Balance (request_id: 486f35c7-c111-47af-ad1a-ee967e6b7077) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffectFace.swift: 402 Insufficient Balance (request_id: b544c389-c479-42f4-a4e5-dd5057d24bf3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffectMedia.swift: 402 Insufficient Balance (request_id: 06b82290-6fc8-493f-a19c-77c8f80216ec) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Browser/BrowserEffect.swift: 402 Insufficient Balance (request_id: 61de16cc-167e-47c9-adb0-4fc78cb159a3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ChatEffect.swift: 402 Insufficient Balance (request_id: 31482d25-ef35-44e1-acda-207bf9924a4b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/EffectUtils.swift: 402 Insufficient Balance (request_id: a54e72d2-00df-4c1e-8410-a6eac4ca1108) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/PngTuberEffect.swift: 402 Insufficient Balance (request_id: 97e710eb-8bac-469d-a38f-088dce8256eb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/PomodoroTimerEffect.swift: 402 Insufficient Balance (request_id: 316453cd-adf5-4829-933e-363685b2ac1b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ReactionEffect.swift: 402 Insufficient Balance (request_id: f0504b03-0d6d-4c07-aece-7ca79e056c30) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ReactionEffectDragon.swift: 402 Insufficient Balance (request_id: 0d8a3683-5e3f-4c84-9e75-913857909026) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Replay/ReplayEffect.swift: 402 Insufficient Balance (request_id: bf32d590-3f2e-4286-8710-6440b0744723) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ShapeEffect.swift: 402 Insufficient Balance (request_id: efc1c88b-12ef-42c8-89c5-977b694e2fa1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VTuber/VTuberEffect.swift: 402 Insufficient Balance (request_id: 357a5b7b-a4a8-4685-8942-a7e21797cdfd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VTuber/VTuberLive2DEffect.swift: 402 Insufficient Balance (request_id: 866c511b-755c-4c76-bc67-82101387c5f2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/WheelOfLuckEffect.swift: 402 Insufficient Balance (request_id: 5a3cdace-93cb-4429-9a60-986521dbdbe7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/ControlBarLandscapeView.swift: 402 Insufficient Balance (request_id: e6ea59aa-0231-4d4f-a5fe-f35648b8821f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/ControlBarPortraitView.swift: 402 Insufficient Balance (request_id: 59697e9e-4a28-4df2-b4fb-c1edccdb3184) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonGoProView.swift: 402 Insufficient Balance (request_id: 080fd194-4b05-44fd-832a-283b44ed5cd0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonReactionsView.swift: 402 Insufficient Balance (request_id: 192bbec6-9995-4157-8db3-2b97a2be1df0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonSceneWidgetsView.swift: 402 Insufficient Balance (request_id: a85ec119-04ba-4b56-8e85-1ff6baef0282) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonWidgetControlsView.swift: 402 Insufficient Balance (request_id: 59e66fe8-fe99-400b-98cd-c40f9d904104) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorGeometry.swift: 402 Insufficient Balance (request_id: 83fb9114-be86-4206-9aa5-9a3ac5dca620) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorView.swift: 402 Insufficient Balance (request_id: 2c980c79-af16-4cc5-9d0b-e22719b07a18) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButtonsFilterView.swift: 402 Insufficient Balance (request_id: ac19f217-2220-49cf-8ae6-9242cac6113d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButtonsView.swift: 402 Insufficient Balance (request_id: 8929fbfe-4207-4490-a678-7781a16bf1c0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/MainView.swift: 402 Insufficient Balance (request_id: 5c2215a1-3153-4389-9679-97457927edca) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/About/AboutSettingsView.swift: 402 Insufficient Balance (request_id: 043f5a9a-e650-4cc5-8ee3-19e52d19f6a5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/About/AboutVersionHistorySettingsView.swift: 402 Insufficient Balance (request_id: a6f56b48-1c6a-47e6-adfc-fc316f6a1ba3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 5bbd39ca-f0e3-4961-856d-becac17cdc0f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 96c72ae0-3b0b-4a17-bc37-357882a361ae) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/CatPrinters/CatPrinterSettingsView.swift: 402 Insufficient Balance (request_id: cdfb95ca-3f34-4b4e-87cd-bb2934408ac2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/CatPrinters/CatPrintersSettingsView.swift: 402 Insufficient Balance (request_id: 36fad027-26c3-4dc2-8137-13018cfab468) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatBotSettingsView.swift: 402 Insufficient Balance (request_id: 66949d8b-05d4-4689-bdc8-6a7141387b82) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatNicknamesSettingsView.swift: 402 Insufficient Balance (request_id: 18fd0140-05e1-409e-955d-28346609765a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorStreamSettingsView.swift: 402 Insufficient Balance (request_id: 15e5978f-486e-47f8-9d0e-e9ff25e78d38) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorStreamsSettingsView.swift: 402 Insufficient Balance (request_id: b2ec7971-3536-4630-a6a6-33cddfc9bea1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Display/LocalOverlays/LocalOverlaysStatusSettingsView.swift: 402 Insufficient Balance (request_id: 95ed0674-ab5c-499b-85a2-1874f4fee86e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DjiDevices/DjiDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 4c672068-fb0b-48bd-8038-a605b27811ac) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DjiDevices/DjiDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 11a556b8-85d5-4ce2-b324-b9868fea2ea0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/GoPro/GoProBleDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 0fb092e7-5274-417a-9fd0-733afa0f58f0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/GoPro/GoProSettingsView.swift: 402 Insufficient Balance (request_id: 0e0093ef-c259-42c7-a92f-96a9f21c804c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/IngestsSettingsView.swift: 402 Insufficient Balance (request_id: 2142eb16-4840-478e-bf0f-917c731c4348) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/MobcamClient/MobcamClientSettingsView.swift: 402 Insufficient Balance (request_id: 35770f0e-32dd-486a-88d3-d73fe6e78855) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/MobcamClient/MobcamClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: 1ff81193-58bd-436b-bf1e-d3f66165816e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RistServer/RistServerSettingsView.swift: 402 Insufficient Balance (request_id: 2fb5928d-3c8d-4c79-8824-2e175278ad42) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RistServer/RistServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 2dfdd017-3608-4dc5-b4d7-f325354075a0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtmpServer/RtmpServerSettingsView.swift: 402 Insufficient Balance (request_id: 971737a3-d641-476f-9e97-bba261f8dbd3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtmpServer/RtmpServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: fae73b27-89f1-4276-9410-c52c28f14105) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtspClient/RtspClientSettingsView.swift: 402 Insufficient Balance (request_id: cc84d102-7068-4a29-842c-59e833ad38ad) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtspClient/RtspClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: 3bacb06a-1ed7-4d47-a4b9-1cc99c0a19f1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtClient/SrtClientSettingsView.swift: 402 Insufficient Balance (request_id: 6ee4b0c6-0b3f-4607-8559-72808620352f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtClient/SrtClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: 938be00e-ce81-43a8-bb28-39b9e8880568) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtlaServer/SrtlaServerSettingsView.swift: 402 Insufficient Balance (request_id: 12a5f346-634e-4601-b757-b57748afbd75) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtlaServer/SrtlaServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: d90db64b-c85c-4910-ad42-bae04e963b2c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhepClient/WhepClientSettingsView.swift: 402 Insufficient Balance (request_id: e0b362bf-0c81-459f-b835-71c983e707e7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhipServer/WhipServerSettingsView.swift: 402 Insufficient Balance (request_id: e6be4db3-d08c-460c-8a66-4d1a177d62a3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhipServer/WhipServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 5e1005ab-9b2d-4377-91bc-2661659d04ee) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Keyboard/KeyboardKeySettingsView.swift: 402 Insufficient Balance (request_id: a55f3a1c-4c28-40c8-9f96-e8f134dd976d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Keyboard/KeyboardSettingsView.swift: 402 Insufficient Balance (request_id: cd02d18f-c6af-494c-9675-df8f788a0a13) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SaveReset/SettingsResetView.swift: 402 Insufficient Balance (request_id: 7a6a6328-e7e2-46fb-93d7-df5826ae625c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneSettingsView.swift: 402 Insufficient Balance (request_id: 8ab68b5b-2b72-4d87-a340-8354d733f040) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneWidgetSettingsView.swift: 402 Insufficient Balance (request_id: 52cac551-ac49-40f9-a4c4-89d0a00b50f5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneWizardSettingsView.swift: 402 Insufficient Balance (request_id: a617018a-fa6c-4030-a624-aebe1083e45d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsChatBotSettingsView.swift: 402 Insufficient Balance (request_id: 45c78dca-fab5-4dd9-b682-c16f48bad4ac) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsImageSettingsView.swift: 402 Insufficient Balance (request_id: 81addddf-db52-4faa-bf51-6ecd9f66cda8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSettingsView.swift: 402 Insufficient Balance (request_id: 328e0ca9-fd59-47f0-a209-0f483a2eebb7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSpeechToTextSettingsView.swift: 402 Insufficient Balance (request_id: a6d9d258-4523-4060-ab4e-cdedb66f497d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Browser/WidgetBrowserSettingsView.swift: 402 Insufficient Balance (request_id: 6dcafaad-00d0-4709-bdea-eb3d8fde32f6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Chat/WidgetChatSettingsView.swift: 402 Insufficient Balance (request_id: c70877a1-5203-4e0a-92c1-46294e02afbb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Effects/ShapeEffectView.swift: 402 Insufficient Balance (request_id: afef7df2-a4af-404c-986f-3427bd6d751a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/PngTuber/WidgetPngTuberSettingsView.swift: 402 Insufficient Balance (request_id: 3b243fe0-f27b-4cde-b09c-363c3dacdf8e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/PomodoroTimer/WidgetPomodoroTimerSettingsView.swift: 402 Insufficient Balance (request_id: 3faa9b8d-6e65-4780-9c59-25c51cf025bf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Scene/WidgetSceneSettingsView.swift: 402 Insufficient Balance (request_id: f616cb0f-1ca2-4b70-81a5-52b51cccfded) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/VTuber/WidgetVTuberSettingsView.swift: 402 Insufficient Balance (request_id: 21453278-1e52-4fa3-8104-0a1378275414) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/VideoSource/WidgetVideoSourceSettingsView.swift: 402 Insufficient Balance (request_id: 7bf45e07-8fc6-4fa4-ab0d-1455b7c75c1c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WheelOfLuck/WidgetWheelOfLuckSettingsView.swift: 402 Insufficient Balance (request_id: 9059e58e-8ecb-4b5d-96e3-6a25e967ff8f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WidgetSettingsView.swift: 402 Insufficient Balance (request_id: 6687405a-f2c7-4db8-a52f-bd3ed8d6b4b6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WidgetWizardSettingsView.swift: 402 Insufficient Balance (request_id: aaf112c6-f6b8-4dc8-bc95-d60b3adc14f2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardPngTuberSettingsView.swift: 402 Insufficient Balance (request_id: 18e67b69-cdcf-467d-b3f9-e49d090b54d1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardSceneSettingsView.swift: 402 Insufficient Balance (request_id: cc793e23-8cfd-414b-bf18-8b364e4d690f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardVTuberSettingsView.swift: 402 Insufficient Balance (request_id: dc48f409-9acd-4496-a148-a6bd0b136363) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardVideoSourceSettingsView.swift: 402 Insufficient Balance (request_id: c9347a86-099e-493e-bbb2-0a7c1b209ec3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ScreenCapture/ScreenCaptureSettingsView.swift: 402 Insufficient Balance (request_id: 44cb34a3-6b21-4bb7-96d8-b74014f15de2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ScreenCapture/ScreenCapturesSettingsView.swift: 402 Insufficient Balance (request_id: a8202eff-eb00-4ab8-98cc-67ffc46bb8c5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SettingsSearchView.swift: 402 Insufficient Balance (request_id: 00182118-3ed8-4133-a353-589e6a44e61c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SettingsView.swift: 402 Insufficient Balance (request_id: 80e315a8-aacb-4679-94b9-0efc227584fd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Store/StoreSettingsView.swift: 402 Insufficient Balance (request_id: ca3f2a0f-446c-45cd-bb66-fb64ab0f23e0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Doink/StreamDoinkSettingsView.swift: 402 Insufficient Balance (request_id: dbe1e2de-b31c-4060-8f2e-49a2c8583972) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/MultiStreaming/StreamMultiStreamingSettingsView.swift: 402 Insufficient Balance (request_id: bda14010-1b0f-496b-99a6-77c0b2c81f92) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Replay/StreamReplaySettingsView.swift: 402 Insufficient Balance (request_id: 6779bc02-e22d-4b35-ae2c-6a63d8d65197) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Srt/StreamSrtSettingsView.swift: 402 Insufficient Balance (request_id: f6f1882a-37bf-4401-a470-0b25ec996844) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/StreamSettingsView.swift: 402 Insufficient Balance (request_id: aab96989-691c-4a5a-91ae-a39444413000) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/StreamWizardSettingsView.swift: 402 Insufficient Balance (request_id: 0d41cc7c-1d4f-4949-8cd4-398926b346e3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Url/StreamUrlSettingsView.swift: 402 Insufficient Balance (request_id: af7a868c-e3a2-4ddd-9c90-4a6b8967558b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupDirectSettingsView.swift: 402 Insufficient Balance (request_id: fa09079a-8fe5-4bd6-9b41-243d51643eec) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupDoinkTargetsSettingsView.swift: 402 Insufficient Balance (request_id: 78182875-1ed7-49f7-90f8-a475bd92e1ec) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupSettingsView.swift: 402 Insufficient Balance (request_id: ea38c977-7417-49ff-86eb-22ca0be71bb3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardDoinkSettingsView.swift: 402 Insufficient Balance (request_id: 9678e819-f68e-42e9-9fc5-9b298a616eb2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/WorkoutDevices/WorkoutDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 46858b28-6aec-4663-be0f-f400076f86f4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/WorkoutDevices/WorkoutDevicesSettingsView.swift: 402 Insufficient Balance (request_id: deb5e690-a8cd-4846-9cde-f00f49933fd2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/ReplayView.swift: 402 Insufficient Balance (request_id: 05115df4-a3fb-4b56-a9c8-d76aae559fd5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/VideoPreviewView.swift: 402 Insufficient Balance (request_id: 2cf1e541-fdf5-447b-a9f7-f9f50de6e7bc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/StreamOverlayChatView.swift: 402 Insufficient Balance (request_id: dfaf94c2-41ad-431c-a9ce-def11b7fd70d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/StreamView.swift: 402 Insufficient Balance (request_id: aa0dc58d-dd13-4e89-a8e4-a2a380d208eb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/AnimatedImageView.swift: 402 Insufficient Balance (request_id: 25ead689-7fcf-424d-880b-efa7b4dc8f17) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/BannersView.swift: 402 Insufficient Balance (request_id: 607e2441-711d-4cfe-88e9-2c365be1c360) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ButtonView.swift: 402 Insufficient Balance (request_id: e1fedc8e-8624-4023-a357-fcc208d2a55d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ChatLineView.swift: 402 Insufficient Balance (request_id: 2ff6c6a5-ad17-4aa8-b113-91025a627e4b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/CreateNameSectionView.swift: 402 Insufficient Balance (request_id: 5d0d6178-4def-4065-b9fa-92bfe7f2cacb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/CreateNameUrlSheetView.swift: 402 Insufficient Balance (request_id: 3dd490c5-0559-459a-bac0-6ca8c7b90023) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/EmotesPlayer.swift: 402 Insufficient Balance (request_id: ae388ea1-2837-4568-a1a9-414433783c63) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/InlinePickerView.swift: 402 Insufficient Balance (request_id: 3838753b-b843-459b-bba2-81f70292f9bc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/NameEditView.swift: 402 Insufficient Balance (request_id: 878dca29-b52e-43bb-a7e6-979c0000375a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/PositionEditView.swift: 402 Insufficient Balance (request_id: 16e9faae-0876-4b5f-91e8-238a2b526044) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ShortcutView.swift: 402 Insufficient Balance (request_id: b945b97a-d50b-4503-9f03-321c22993f41) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/SizeEditView.swift: 402 Insufficient Balance (request_id: d69048b0-a30d-42f4-ae9e-b845dca7799e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ValueEditView.swift: 402 Insufficient Balance (request_id: 3597410f-ef01-4ff7-84a5-8b3313e0ac7d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/VoicesView.swift: 402 Insufficient Balance (request_id: 57211ab7-1b51-433f-adb3-947ca695f5da) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/WiFiSsidEditView.swift: 402 Insufficient Balance (request_id: 8de7e45a-d68e-42ff-b044-c0ecdc5c4692) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Codec/Audio/AudioEncoderSuite.swift: 402 Insufficient Balance (request_id: 8e4e6585-6f33-4057-9918-d2d24e9417ee) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpTestUtils.swift: 402 Insufficient Balance (request_id: 73a10d07-86e0-4afc-b69d-a75f8a3f7583) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/MobcamStream/MobcamStreamSuite.swift: 402 Insufficient Balance (request_id: 97387d79-7219-4a5f-bd83-861e503e7690) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/MobcamStream/UsbmuxSuite.swift: 402 Insufficient Balance (request_id: ec9b3f03-9014-4fe6-92f4-a0181ecf6c8a) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/Srtla/SrtAckDeduplicatorSuite.swift: 402 Insufficient Balance (request_id: 072c88f9-fb88-48d7-ba22-69bf14eabf27) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlChatConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 5e5dc271-ca75-4c2a-aa4f-07a01e91cd57) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlMacrosValidationSuite.swift: 402 Insufficient Balance (request_id: 6d083d3e-4458-4a91-82a5-219d251fe051) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlSceneConfigValidationSuite.swift: 402 Insufficient Balance (request_id: f6fa86ce-a31f-4c08-8702-fad402ca6188) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlStreamConfigValidationSuite.swift: 402 Insufficient Balance (request_id: e8489911-bfee-4fe7-81fe-d3331d138a98) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/ChatBotCommandSuite.swift: 402 Insufficient Balance (request_id: 069c2836-5044-42c5-b642-26b7aa9ca6c1) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/MacUpdateSuite.swift: 402 Insufficient Balance (request_id: dbce6879-af2e-495d-b85e-505f18c52376) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Model/SceneResolverSuite.swift: 402 Insufficient Balance (request_id: ed5b07d9-3136-4ae3-bc8e-6a7b267d9d47) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSceneWidgetSuite.swift: 402 Insufficient Balance (request_id: e6fd910a-3729-4a00-892b-5042c7cd8b3a) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsScreenCaptureSuite.swift: 402 Insufficient Balance (request_id: e74619c4-53a8-4b79-9432-b3054cf0f9b6) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSecretsSuite.swift: 402 Insufficient Balance (request_id: e42ba431-b314-44e9-8b08-7d8bc0ace091) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSuite.swift: 402 Insufficient Balance (request_id: f30f1a84-23e7-43b4-b1d0-1d8460a86e1a) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsWidgetQuickButtonControlsSuite.swift: 402 Insufficient Balance (request_id: 53e1b10e-45c1-4095-af74-367212a4747b) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Utils/ChatLineViewSuite.swift: 402 Insufficient Balance (request_id: ecd7dcd7-d4fc-4e32-a761-9f0314d15dff) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/ChatEffectSuite.swift: 402 Insufficient Balance (request_id: 5da14dfc-9c71-4ad5-96c0-6be10e824368) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/EffectUtilsSuite.swift: 402 Insufficient Balance (request_id: e5bfeb8f-4fa6-4c2b-9e28-e7f6ddbbcc88) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/PngTuberEffectSuite.swift: 402 Insufficient Balance (request_id: f5a793ab-405f-4c75-a054-411d9d575700) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorGeometrySuite.swift: 402 Insufficient Balance (request_id: 992264b8-1db8-45c6-853a-beb9a96d6769) (path: /anthropic/v1/messages, type: billing_error)

## Ported files

| Swift | Kotlin | model | seconds |
|---|---|---|---|
| Common/Various/AVAudioPCMBuffer+Extension.swift | app/src/main/java/com/moblin/android/common/various/AVAudioPCMBuffer+Extension.kt | deepseek-flash | 14.5 |
| Common/Various/AudioLevel.swift | app/src/main/java/com/moblin/android/common/various/AudioLevel.kt | deepseek-flash | 25.0 |
| Common/Various/CMBlockBuffer+Extension.swift | app/src/main/java/com/moblin/android/common/various/CMBlockBuffer+Extension.kt | deepseek-flash | 3.8 |
| Common/Various/CMFormatDescription+Extension.swift | app/src/main/java/com/moblin/android/common/various/CMFormatDescription+Extension.kt | deepseek-flash | 10.2 |
| Common/Various/CMSampleBuffer+Extension.swift | app/src/main/java/com/moblin/android/common/various/CMSampleBuffer+Extension.kt | deepseek-flash | 7.7 |
| Common/View/StreamOverlayIconAndTextView.swift | app/src/main/java/com/moblin/android/common/view/StreamOverlayIconAndTextView.kt | deepseek-flash | 23.0 |
| Common/View/StreamOverlayTextView.swift | app/src/main/java/com/moblin/android/common/view/StreamOverlayTextView.kt | deepseek-flash | 2.3 |
| Common/View/ThermalStateView.swift | app/src/main/java/com/moblin/android/common/view/ThermalStateView.kt | deepseek-flash | 10.5 |
| Moblin Live Activity/Shared/MoblinLiveActivity.swift | app/src/main/java/com/moblin/android/moblinliveactivity/shared/MoblinLiveActivity.kt | deepseek-flash | 4.1 |
| Moblin Watch/Shared/WatchProtocol.swift | app/src/main/java/com/moblin/android/moblinwatch/shared/WatchProtocol.kt | deepseek-flash | 10.4 |
| Moblin Watch/Shared/WatchSettings.swift | app/src/main/java/com/moblin/android/moblinwatch/shared/WatchSettings.kt | deepseek-flash | 122.2 |
| Moblin/Integrations/BlackSharkCooler/BlackSharkCoolerDevice.swift | app/src/main/java/com/moblin/android/integrations/blacksharkcooler/BlackSharkCoolerDevice.kt | deepseek-flash | 15.0 |
| Moblin/Integrations/CatPrinter/AtkinsonDithering.swift | app/src/main/java/com/moblin/android/integrations/catprinter/AtkinsonDithering.kt | deepseek-flash | 9.3 |
| Moblin/Integrations/CatPrinter/CatPrinterCommands.swift | app/src/main/java/com/moblin/android/integrations/catprinter/CatPrinterCommands.kt | deepseek-flash | 61.4 |
| Moblin/Integrations/CatPrinter/CatPrinterCommandsMxw01.swift | app/src/main/java/com/moblin/android/integrations/catprinter/CatPrinterCommandsMxw01.kt | deepseek-flash | 50.7 |
| Moblin/Integrations/CatPrinter/FloydSteinbergDithering.swift | app/src/main/java/com/moblin/android/integrations/catprinter/FloydSteinbergDithering.kt | deepseek-flash | 12.1 |
| Moblin/Integrations/Dji/DjiDevice/DjiDeviceMessage.swift | app/src/main/java/com/moblin/android/integrations/dji/djidevice/DjiDeviceMessage.kt | deepseek-flash | 9.3 |
| Moblin/Integrations/Dji/DjiDevice/DjiDeviceModel.swift | app/src/main/java/com/moblin/android/integrations/dji/djidevice/DjiDeviceModel.kt | deepseek-flash | 5.7 |
| Moblin/Integrations/Dji/DjiDevice/DjiDeviceScanner.swift | app/src/main/java/com/moblin/android/integrations/dji/djidevice/DjiDeviceScanner.kt | deepseek-flash | 5.4 |
| Moblin/Integrations/Dji/DjiMessage.swift | app/src/main/java/com/moblin/android/integrations/dji/DjiMessage.kt | deepseek-flash | 42.8 |
| Moblin/Integrations/ElevenLabs/ElevenLabs.swift | app/src/main/java/com/moblin/android/integrations/elevenlabs/ElevenLabs.kt | deepseek-flash | 19.5 |
| Moblin/Integrations/Emotes/Bttv.swift | app/src/main/java/com/moblin/android/integrations/emotes/Bttv.kt | deepseek-flash | 32.3 |
| Moblin/Integrations/Emotes/Emotes.swift | app/src/main/java/com/moblin/android/integrations/emotes/Emotes.kt | deepseek-flash | 9.5 |
| Moblin/Integrations/Emotes/Ffz.swift | app/src/main/java/com/moblin/android/integrations/emotes/Ffz.kt | deepseek-flash | 5.3 |
| Moblin/Integrations/GoPro/GoPro.swift | app/src/main/java/com/moblin/android/integrations/gopro/GoPro.kt | deepseek-flash | 6.0 |
| Moblin/Integrations/GoPro/GoProBleProtocol.swift | app/src/main/java/com/moblin/android/integrations/gopro/GoProBleProtocol.kt | deepseek-flash | 48.6 |
| Moblin/Integrations/GoPro/GoProDeviceScanner.swift | app/src/main/java/com/moblin/android/integrations/gopro/GoProDeviceScanner.kt | deepseek-flash | 11.6 |
| Moblin/Integrations/GoPro/Protobuf/live_streaming.pb.swift | app/src/main/java/com/moblin/android/integrations/gopro/protobuf/live_streaming.pb.kt | deepseek-flash | 68.2 |
| Moblin/Integrations/GoPro/Protobuf/network_management.pb.swift | app/src/main/java/com/moblin/android/integrations/gopro/protobuf/network_management.pb.kt | deepseek-flash | 143.8 |
| Moblin/Integrations/GoPro/Protobuf/response_generic.pb.swift | app/src/main/java/com/moblin/android/integrations/gopro/protobuf/response_generic.pb.kt | deepseek-flash | 36.2 |
| Moblin/Integrations/OpenAi/OpenAi.swift | app/src/main/java/com/moblin/android/integrations/openai/OpenAi.kt | deepseek-flash | 76.0 |
| Moblin/Integrations/RealtimeIrl/RealtimeIrl.swift | app/src/main/java/com/moblin/android/integrations/realtimeirl/RealtimeIrl.kt | deepseek-flash | 16.5 |
| Moblin/Integrations/Tesla/TeslaVehicleScanner.swift | app/src/main/java/com/moblin/android/integrations/tesla/TeslaVehicleScanner.kt | deepseek-flash | 4.8 |
| Moblin/Integrations/TtsMonster/TtsMonster.swift | app/src/main/java/com/moblin/android/integrations/ttsmonster/TtsMonster.kt | deepseek-flash | 8.8 |
| Moblin/Integrations/WorkoutDevice/WorkoutDevice.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDevice.kt | deepseek-flash | 49.0 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceCrankCadence.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceCrankCadence.kt | deepseek-flash | 20.8 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceCyclingPower.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceCyclingPower.kt | deepseek-flash | 33.6 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceCyclingSpeedCadence.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceCyclingSpeedCadence.kt | deepseek-flash | 24.3 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceHeartRate.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceHeartRate.kt | deepseek-flash | 11.2 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceRunning.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceRunning.kt | deepseek-flash | 25.9 |
| Moblin/Intents/MoblinShortcuts.swift | app/src/main/java/com/moblin/android/intents/MoblinShortcuts.kt | deepseek-flash | 3.2 |
| Moblin/Intents/MuteIntent.swift | app/src/main/java/com/moblin/android/intents/MuteIntent.kt | deepseek-flash | 5.4 |
| Moblin/Intents/SnapshotIntent.swift | app/src/main/java/com/moblin/android/intents/SnapshotIntent.kt | deepseek-flash | 2.9 |
| Moblin/Intents/UnmuteIntent.swift | app/src/main/java/com/moblin/android/intents/UnmuteIntent.kt | deepseek-flash | 9.9 |
| Moblin/Media/AdaptiveBitrate/AdaptiveBitrate.swift | app/src/main/java/com/moblin/android/media/adaptivebitrate/AdaptiveBitrate.kt | deepseek-flash | 26.4 |
| Moblin/Media/AdaptiveBitrate/AdaptiveBitrateRistExperiment.swift | app/src/main/java/com/moblin/android/media/adaptivebitrate/AdaptiveBitrateRistExperiment.kt | deepseek-flash | 8.3 |
| Moblin/Media/AdaptiveBitrate/AdaptiveBitrateSrtBelabox.swift | app/src/main/java/com/moblin/android/media/adaptivebitrate/AdaptiveBitrateSrtBelabox.kt | deepseek-flash | 96.0 |
| Moblin/Media/AdaptiveBitrate/AdaptiveBitrateSrtFight.swift | app/src/main/java/com/moblin/android/media/adaptivebitrate/AdaptiveBitrateSrtFight.kt | deepseek-flash | 9.0 |
| Moblin/Media/HaishinKit/Codec/Audio/AudioEncoderRingBuffer.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/audio/AudioEncoderRingBuffer.kt | deepseek-flash | 60.5 |
| Moblin/Media/HaishinKit/Codec/Audio/AudioEncoderSettings.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/audio/AudioEncoderSettings.kt | deepseek-flash | 66.6 |
| Moblin/Media/HaishinKit/Codec/Video/VTSessionProperty.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/video/VTSessionProperty.kt | deepseek-flash | 17.8 |
| Moblin/Media/HaishinKit/Codec/Video/VideoDecoder.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/video/VideoDecoder.kt | deepseek-flash | 10.3 |
| Moblin/Media/HaishinKit/Codec/Video/VideoEncoder.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/video/VideoEncoder.kt | deepseek-flash | 8.7 |
| Moblin/Media/HaishinKit/Codec/Video/VideoEncoderSettings.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/video/VideoEncoderSettings.kt | deepseek-flash | 8.1 |
| Moblin/Media/HaishinKit/Extension/AVCaptureColorSpace+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/AVCaptureColorSpace+Extension.kt | deepseek-flash | 5.8 |
| Moblin/Media/HaishinKit/Extension/AVCaptureDevice.Format+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/AVCaptureDevice.Format+Extension.kt | deepseek-flash | 7.2 |
| Moblin/Media/HaishinKit/Extension/AVFrameRateRange+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/AVFrameRateRange+Extension.kt | deepseek-flash | 4.5 |
| Moblin/Media/HaishinKit/Extension/AudioStreamBasicDescription+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/AudioStreamBasicDescription+Extension.kt | deepseek-flash | 18.1 |
| Moblin/Media/HaishinKit/Extension/Bool+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/Bool+Extension.kt | deepseek-flash | 2.3 |
| Moblin/Media/HaishinKit/Extension/CMVideoDimensions+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/CMVideoDimensions+Extension.kt | deepseek-flash | 68.6 |
| Moblin/Media/HaishinKit/Extension/CMVideoFormatDescription+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/CMVideoFormatDescription+Extension.kt | deepseek-flash | 12.4 |
| Moblin/Media/HaishinKit/Extension/CVPixelBuffer+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/CVPixelBuffer+Extension.kt | deepseek-flash | 44.0 |
| Moblin/Media/HaishinKit/Extension/Data+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/Data+Extension.kt | deepseek-flash | 2.9 |
| Moblin/Media/HaishinKit/Extension/ExpressibleByIntegerLiteral+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/ExpressibleByIntegerLiteral+Extension.kt | deepseek-flash | 5.0 |
| Moblin/Media/HaishinKit/Extension/URL+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/URL+Extension.kt | deepseek-flash | 29.5 |
| Moblin/Media/HaishinKit/Extension/VTCompressionSession+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/VTCompressionSession+Extension.kt | deepseek-flash | 23.6 |
| Moblin/Media/HaishinKit/Extension/VTDecompressionSession+Extension.swift | app/src/main/java/com/moblin/android/media/haishinkit/extension/VTDecompressionSession+Extension.kt | deepseek-flash | 34.3 |
| Moblin/Media/HaishinKit/Flv/Flv.swift | app/src/main/java/com/moblin/android/media/haishinkit/flv/Flv.kt | deepseek-flash | 5.6 |
| Moblin/Media/HaishinKit/Media/Audio/BufferedAudio.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/audio/BufferedAudio.kt | deepseek-flash | 74.3 |
| Moblin/Media/HaishinKit/Media/BufferedStats.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/BufferedStats.kt | deepseek-flash | 6.0 |
| Moblin/Media/HaishinKit/Media/DriftTracker.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/DriftTracker.kt | deepseek-flash | 7.2 |
| Moblin/Media/HaishinKit/Media/Recorder.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/Recorder.kt | deepseek-flash | 16.1 |
| Moblin/Media/HaishinKit/Media/Video/Hlg.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/Hlg.kt | deepseek-flash | 22.6 |
| Moblin/Media/HaishinKit/Media/Video/PreviewView.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/PreviewView.kt | deepseek-flash | 44.4 |
| Moblin/Media/HaishinKit/Media/Video/VideoFpsEstimator.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/VideoFpsEstimator.kt | deepseek-flash | 5.9 |
| Moblin/Media/HaishinKit/Media/Video/VideoLowFpsImage.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/VideoLowFpsImage.kt | deepseek-flash | 3.6 |
| Moblin/Media/HaishinKit/Media/Video/VideoSnapshots.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/VideoSnapshots.kt | deepseek-flash | 9.9 |
| Moblin/Media/HaishinKit/Mpeg/Adts.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/Adts.kt | deepseek-flash | 7.4 |
| Moblin/Media/HaishinKit/Mpeg/AudioSpecificConfig.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/AudioSpecificConfig.kt | deepseek-flash | 20.4 |
| Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnitPps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/avc/AvcNalUnitPps.kt | deepseek-flash | 6.5 |
| Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnitSei.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/avc/AvcNalUnitSei.kt | deepseek-flash | 64.9 |
| Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnitSps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/avc/AvcNalUnitSps.kt | deepseek-flash | 7.5 |
| Moblin/Media/HaishinKit/Mpeg/Avc/MpegTsVideoConfigAvc.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/avc/MpegTsVideoConfigAvc.kt | deepseek-flash | 27.8 |
| Moblin/Media/HaishinKit/Mpeg/Crc32.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/Crc32.kt | deepseek-flash | 28.5 |
| Moblin/Media/HaishinKit/Mpeg/ElementaryStreamSpecificData.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/ElementaryStreamSpecificData.kt | deepseek-flash | 44.7 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnitPps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/HevcNalUnitPps.kt | deepseek-flash | 3.6 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnitSei.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/HevcNalUnitSei.kt | deepseek-flash | 95.9 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnitSps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/HevcNalUnitSps.kt | deepseek-flash | 8.0 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnitVps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/HevcNalUnitVps.kt | deepseek-flash | 6.5 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/MpegTsVideoConfigHevc.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/MpegTsVideoConfigHevc.kt | deepseek-flash | 59.9 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsAdaptationField.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsAdaptationField.kt | deepseek-flash | 25.8 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsAudioConfig.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsAudioConfig.kt | deepseek-flash | 6.8 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsPacket.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsPacket.kt | deepseek-flash | 58.2 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsPacketizedElementaryStream.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsPacketizedElementaryStream.kt | deepseek-flash | 69.5 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsProgramSpecificInformation.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsProgramSpecificInformation.kt | deepseek-flash | 42.9 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsReader.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsReader.kt | deepseek-flash | 21.3 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsTimecodeGenerator.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsTimecodeGenerator.kt | deepseek-flash | 14.5 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsVideoConfig.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsVideoConfig.kt | deepseek-flash | 3.0 |
| Moblin/Media/HaishinKit/Mpeg/NalUnitReader.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/NalUnitReader.kt | deepseek-flash | 21.8 |
| Moblin/Media/HaishinKit/Mpeg/NalUnitStream.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/NalUnitStream.kt | deepseek-flash | 7.2 |
| Moblin/Media/HaishinKit/Mpeg/NalUnitWriter.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/NalUnitWriter.kt | deepseek-flash | 16.9 |
| Moblin/Media/HaishinKit/Mpeg/Opus.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/Opus.kt | deepseek-flash | 40.7 |
| Moblin/Media/HaishinKit/Rist/RistStream.swift | app/src/main/java/com/moblin/android/media/haishinkit/rist/RistStream.kt | deepseek-flash | 14.3 |
| Moblin/Media/HaishinKit/Rtmp/Amf/Amf.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/amf/Amf.kt | deepseek-flash | 11.5 |
| Moblin/Media/HaishinKit/Rtmp/RtmpChunk.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpChunk.kt | deepseek-flash | 22.8 |
| Moblin/Media/HaishinKit/Rtmp/RtmpMessage.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpMessage.kt | deepseek-flash | 84.6 |
| Moblin/Media/HaishinKit/Rtmp/RtmpSocket.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpSocket.kt | deepseek-flash | 30.0 |
| Moblin/Media/HaishinKit/Rtmp/RtmpStream.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpStream.kt | deepseek-flash | 115.2 |
| Moblin/Media/HaishinKit/Rtmp/RtmpStreamInfo.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpStreamInfo.kt | deepseek-flash | 36.9 |
| Moblin/Media/HaishinKit/Srt/SrtPerformanceData.swift | app/src/main/java/com/moblin/android/media/haishinkit/srt/SrtPerformanceData.kt | deepseek-flash | 10.1 |
| Moblin/Media/HaishinKit/Srt/SrtSender.swift | app/src/main/java/com/moblin/android/media/haishinkit/srt/SrtSender.kt | deepseek-flash | 86.7 |
| Moblin/Media/HaishinKit/Srt/SrtSocketOption.swift | app/src/main/java/com/moblin/android/media/haishinkit/srt/SrtSocketOption.kt | deepseek-flash | 11.3 |
| Moblin/Media/HaishinKit/Srt/SrtStreamMoblin.swift | app/src/main/java/com/moblin/android/media/haishinkit/srt/SrtStreamMoblin.kt | deepseek-flash | 29.6 |
| Moblin/Media/HaishinKit/Srt/SrtStreamOfficial.swift | app/src/main/java/com/moblin/android/media/haishinkit/srt/SrtStreamOfficial.kt | deepseek-flash | 88.3 |
| Moblin/Media/HaishinKit/Util/AnyUtil.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/AnyUtil.kt | deepseek-flash | 4.0 |
| Moblin/Media/HaishinKit/Util/Atomic.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/Atomic.kt | deepseek-flash | 30.9 |
| Moblin/Media/HaishinKit/Util/BitrateStats.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/BitrateStats.kt | deepseek-flash | 5.2 |
| Moblin/Media/HaishinKit/Util/ByteReader.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/ByteReader.kt | deepseek-flash | 40.4 |
| Moblin/Media/HaishinKit/Util/MD5.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/MD5.kt | deepseek-flash | 7.4 |
| Moblin/Media/HaishinKit/Whip/WhipStream.swift | app/src/main/java/com/moblin/android/media/haishinkit/whip/WhipStream.kt | deepseek-flash | 20.4 |
| Moblin/Media/MobcamStream/MobcamStream.swift | app/src/main/java/com/moblin/android/media/mobcamstream/MobcamStream.kt | deepseek-flash | 18.3 |
| Moblin/Media/RistServer/RistServer.swift | app/src/main/java/com/moblin/android/media/ristserver/RistServer.kt | deepseek-flash | 7.3 |
| Moblin/Media/RistServer/RistServerClient.swift | app/src/main/java/com/moblin/android/media/ristserver/RistServerClient.kt | deepseek-flash | 3.8 |
| Moblin/Media/SrtClient/SrtClient.swift | app/src/main/java/com/moblin/android/media/srtclient/SrtClient.kt | deepseek-flash | 8.2 |
| Moblin/Media/Srtla/Client/LocalListener.swift | app/src/main/java/com/moblin/android/media/srtla/client/LocalListener.kt | deepseek-flash | 46.0 |
| Moblin/Media/Srtla/Common/Srt.swift | app/src/main/java/com/moblin/android/media/srtla/common/Srt.kt | deepseek-flash | 39.9 |
| Moblin/Media/Srtla/Common/Srtla.swift | app/src/main/java/com/moblin/android/media/srtla/common/Srtla.kt | deepseek-flash | 9.8 |
| Moblin/Media/Srtla/Server/SrtServer.swift | app/src/main/java/com/moblin/android/media/srtla/server/SrtServer.kt | deepseek-flash | 5.9 |
| Moblin/Media/Srtla/Server/SrtServerClient.swift | app/src/main/java/com/moblin/android/media/srtla/server/SrtServerClient.kt | deepseek-flash | 5.2 |
| Moblin/Media/Srtla/Server/SrtlaServer.swift | app/src/main/java/com/moblin/android/media/srtla/server/SrtlaServer.kt | deepseek-flash | 33.5 |
| Moblin/Media/Srtla/Server/SrtlaServerClient.swift | app/src/main/java/com/moblin/android/media/srtla/server/SrtlaServerClient.kt | deepseek-flash | 105.5 |
| Moblin/Media/Srtla/Server/SrtlaServerClientConnection.swift | app/src/main/java/com/moblin/android/media/srtla/server/SrtlaServerClientConnection.kt | deepseek-flash | 26.2 |
| Moblin/Media/Wav.swift | app/src/main/java/com/moblin/android/media/Wav.kt | deepseek-flash | 15.3 |
| Moblin/Media/Webrtc/WebrtcCommon.swift | app/src/main/java/com/moblin/android/media/webrtc/WebrtcCommon.kt | deepseek-flash | 5.5 |
| Moblin/Media/Webrtc/WhepClient/WhepClient.swift | app/src/main/java/com/moblin/android/media/webrtc/whepclient/WhepClient.kt | deepseek-flash | 6.8 |
| Moblin/Media/Webrtc/WhipServer/WhipServer.swift | app/src/main/java/com/moblin/android/media/webrtc/whipserver/WhipServer.kt | deepseek-flash | 10.1 |
| Moblin/Media/Webrtc/WhipServer/WhipServerClient.swift | app/src/main/java/com/moblin/android/media/webrtc/whipserver/WhipServerClient.kt | deepseek-flash | 6.3 |
| Moblin/Media/WiFiAware/WiFiAwareReceiver.swift | app/src/main/java/com/moblin/android/media/wifiaware/WiFiAwareReceiver.kt | deepseek-flash | 15.7 |
| Moblin/Media/WiFiAware/WiFiAwareSender.swift | app/src/main/java/com/moblin/android/media/wifiaware/WiFiAwareSender.kt | deepseek-flash | 73.0 |
| Moblin/Media/WrappingTimestamp.swift | app/src/main/java/com/moblin/android/media/WrappingTimestamp.kt | deepseek-flash | 9.6 |
| Moblin/Moblink/MoblinkProtocol.swift | app/src/main/java/com/moblin/android/moblink/MoblinkProtocol.kt | claude-opus-5 | 151.2 |
| Moblin/Moblink/MoblinkRelay.swift | app/src/main/java/com/moblin/android/moblink/MoblinkRelay.kt | deepseek-flash | 127.2 |
| Moblin/Moblink/MoblinkScanner.swift | app/src/main/java/com/moblin/android/moblink/MoblinkScanner.kt | deepseek-flash | 8.0 |
| Moblin/RemoteControl/RemoteControlRelay.swift | app/src/main/java/com/moblin/android/remotecontrol/RemoteControlRelay.kt | deepseek-flash | 40.2 |
| Moblin/RemoteControl/RemoteControlWeb.swift | app/src/main/java/com/moblin/android/remotecontrol/RemoteControlWeb.kt | deepseek-flash | 29.7 |
| Moblin/StreamingPlatforms/Kick/KickApi.swift | app/src/main/java/com/moblin/android/streamingplatforms/kick/KickApi.kt | deepseek-flash | 16.4 |
| Moblin/StreamingPlatforms/Kick/KickAuth.swift | app/src/main/java/com/moblin/android/streamingplatforms/kick/KickAuth.kt | deepseek-flash | 47.2 |
| Moblin/StreamingPlatforms/Kick/KickPlatformStatus.swift | app/src/main/java/com/moblin/android/streamingplatforms/kick/KickPlatformStatus.kt | deepseek-flash | 21.6 |
| Moblin/StreamingPlatforms/Kick/KickPusher.swift | app/src/main/java/com/moblin/android/streamingplatforms/kick/KickPusher.kt | deepseek-flash | 14.0 |
| Moblin/StreamingPlatforms/Platform.swift | app/src/main/java/com/moblin/android/streamingplatforms/Platform.kt | deepseek-flash | 7.3 |
| Moblin/StreamingPlatforms/Soop/SoopChat.swift | app/src/main/java/com/moblin/android/streamingplatforms/soop/SoopChat.kt | deepseek-flash | 11.3 |
| Moblin/StreamingPlatforms/Soop/SoopPlatformStatus.swift | app/src/main/java/com/moblin/android/streamingplatforms/soop/SoopPlatformStatus.kt | deepseek-flash | 22.6 |
| Moblin/StreamingPlatforms/Twitch/TwitchApi.swift | app/src/main/java/com/moblin/android/streamingplatforms/twitch/TwitchApi.kt | deepseek-flash | 50.3 |
| Moblin/StreamingPlatforms/Twitch/TwitchAuth.swift | app/src/main/java/com/moblin/android/streamingplatforms/twitch/TwitchAuth.kt | deepseek-flash | 12.6 |
| Moblin/StreamingPlatforms/Twitch/TwitchChat.swift | app/src/main/java/com/moblin/android/streamingplatforms/twitch/TwitchChat.kt | deepseek-flash | 21.0 |
| Moblin/StreamingPlatforms/Twitch/TwitchCommon.swift | app/src/main/java/com/moblin/android/streamingplatforms/twitch/TwitchCommon.kt | deepseek-flash | 4.7 |
| Moblin/StreamingPlatforms/Twitch/TwitchEventSub.swift | app/src/main/java/com/moblin/android/streamingplatforms/twitch/TwitchEventSub.kt | deepseek-flash | 23.2 |
| Moblin/StreamingPlatforms/YouTube/YouTubeApi.swift | app/src/main/java/com/moblin/android/streamingplatforms/youtube/YouTubeApi.kt | deepseek-flash | 13.0 |
| Moblin/StreamingPlatforms/YouTube/YouTubeAuth.swift | app/src/main/java/com/moblin/android/streamingplatforms/youtube/YouTubeAuth.kt | deepseek-flash | 10.7 |
| Moblin/StreamingPlatforms/YouTube/YouTubeLiveChat.swift | app/src/main/java/com/moblin/android/streamingplatforms/youtube/YouTubeLiveChat.kt | deepseek-flash | 19.4 |
| Moblin/Various/BluetoothScanner.swift | app/src/main/java/com/moblin/android/various/BluetoothScanner.kt | deepseek-flash | 10.3 |
| Moblin/Various/BondingStatisticsFormatter.swift | app/src/main/java/com/moblin/android/various/BondingStatisticsFormatter.kt | deepseek-flash | 12.5 |
| Moblin/Various/CacheAsyncImage.swift | app/src/main/java/com/moblin/android/various/CacheAsyncImage.kt | deepseek-flash | 13.9 |
| Moblin/Various/ChatPost.swift | app/src/main/java/com/moblin/android/various/ChatPost.kt | deepseek-flash | 13.0 |
| Moblin/Various/ChatTextToSpeech.swift | app/src/main/java/com/moblin/android/various/ChatTextToSpeech.kt | deepseek-flash | 22.2 |
| Moblin/Various/Detection.swift | app/src/main/java/com/moblin/android/various/Detection.kt | deepseek-flash | 21.6 |
| Moblin/Various/FaxReceiver.swift | app/src/main/java/com/moblin/android/various/FaxReceiver.kt | deepseek-flash | 8.8 |
| Moblin/Various/Gimbal.swift | app/src/main/java/com/moblin/android/various/Gimbal.kt | deepseek-flash | 27.5 |
| Moblin/Various/Haptics.swift | app/src/main/java/com/moblin/android/various/Haptics.kt | deepseek-flash | 102.1 |
| Moblin/Various/KeepSpeakerAlive.swift | app/src/main/java/com/moblin/android/various/KeepSpeakerAlive.kt | deepseek-flash | 4.2 |
| Moblin/Various/Keychain.swift | app/src/main/java/com/moblin/android/various/Keychain.kt | deepseek-flash | 33.7 |
| Moblin/Various/Logger.swift | app/src/main/java/com/moblin/android/various/Logger.kt | deepseek-flash | 9.6 |
| Moblin/Various/MainTimer.swift | app/src/main/java/com/moblin/android/various/MainTimer.kt | deepseek-flash | 6.7 |
| Moblin/Various/Managers/GForceManager.swift | app/src/main/java/com/moblin/android/various/managers/GForceManager.kt | deepseek-flash | 17.4 |
| Moblin/Various/Managers/GeographyManager.swift | app/src/main/java/com/moblin/android/various/managers/GeographyManager.kt | deepseek-flash | 12.4 |
| Moblin/Various/Managers/Location.swift | app/src/main/java/com/moblin/android/various/managers/Location.kt | deepseek-flash | 6.8 |
| Moblin/Various/Managers/WeatherManager.swift | app/src/main/java/com/moblin/android/various/managers/WeatherManager.kt | deepseek-flash | 10.5 |
| Moblin/Various/MediaPlayer.swift | app/src/main/java/com/moblin/android/various/MediaPlayer.kt | deepseek-flash | 18.2 |
| Moblin/Various/MoblinSettingsUrl.swift | app/src/main/java/com/moblin/android/various/MoblinSettingsUrl.kt | deepseek-flash | 18.0 |
| Moblin/Various/Model/Chat/ChatProvider.swift | app/src/main/java/com/moblin/android/various/model/chat/ChatProvider.kt | deepseek-flash | 7.9 |
| Moblin/Various/Model/ModelAppIntents.swift | app/src/main/java/com/moblin/android/various/model/ModelAppIntents.kt | deepseek-flash | 2.9 |
| Moblin/Various/Model/ModelAppleWatch.swift | app/src/main/java/com/moblin/android/various/model/ModelAppleWatch.kt | deepseek-flash | 10.1 |
| Moblin/Various/Model/ModelAutoSceneSwitcher.swift | app/src/main/java/com/moblin/android/various/model/ModelAutoSceneSwitcher.kt | deepseek-flash | 10.8 |
| Moblin/Various/Model/ModelBluetooth.swift | app/src/main/java/com/moblin/android/various/model/ModelBluetooth.kt | deepseek-flash | 7.5 |
| Moblin/Various/Model/ModelCatPrinters.swift | app/src/main/java/com/moblin/android/various/model/ModelCatPrinters.kt | deepseek-flash | 11.7 |
| Moblin/Various/Model/ModelChat.swift | app/src/main/java/com/moblin/android/various/model/ModelChat.kt | deepseek-flash | 16.6 |
| Moblin/Various/Model/ModelControlBar.swift | app/src/main/java/com/moblin/android/various/model/ModelControlBar.kt | deepseek-flash | 19.2 |
| Moblin/Various/Model/ModelDisconnectProtection.swift | app/src/main/java/com/moblin/android/various/model/ModelDisconnectProtection.kt | deepseek-flash | 4.1 |
| Moblin/Various/Model/ModelDjiDevice.swift | app/src/main/java/com/moblin/android/various/model/ModelDjiDevice.kt | deepseek-flash | 11.1 |
| Moblin/Various/Model/ModelFaceBackgroundImage.swift | app/src/main/java/com/moblin/android/various/model/ModelFaceBackgroundImage.kt | deepseek-flash | 10.6 |
| Moblin/Various/Model/ModelGameController.swift | app/src/main/java/com/moblin/android/various/model/ModelGameController.kt | deepseek-flash | 10.9 |
| Moblin/Various/Model/ModelGimbal.swift | app/src/main/java/com/moblin/android/various/model/ModelGimbal.kt | deepseek-flash | 21.1 |
| Moblin/Various/Model/ModelGoProDevice.swift | app/src/main/java/com/moblin/android/various/model/ModelGoProDevice.kt | deepseek-flash | 9.2 |
| Moblin/Various/Model/ModelHaptics.swift | app/src/main/java/com/moblin/android/various/model/ModelHaptics.kt | deepseek-flash | 5.2 |
| Moblin/Various/Model/ModelHttpProxy.swift | app/src/main/java/com/moblin/android/various/model/ModelHttpProxy.kt | deepseek-flash | 27.8 |
| Moblin/Various/Model/ModelKeyboard.swift | app/src/main/java/com/moblin/android/various/model/ModelKeyboard.kt | deepseek-flash | 5.9 |
| Moblin/Various/Model/ModelKick.swift | app/src/main/java/com/moblin/android/various/model/ModelKick.kt | deepseek-flash | 28.6 |
| Moblin/Various/Model/ModelLiveActivity.swift | app/src/main/java/com/moblin/android/various/model/ModelLiveActivity.kt | deepseek-flash | 4.2 |
| Moblin/Various/Model/ModelLocation.swift | app/src/main/java/com/moblin/android/various/model/ModelLocation.kt | deepseek-flash | 5.4 |
| Moblin/Various/Model/ModelLog.swift | app/src/main/java/com/moblin/android/various/model/ModelLog.kt | deepseek-flash | 35.3 |
| Moblin/Various/Model/ModelMediaPlayer.swift | app/src/main/java/com/moblin/android/various/model/ModelMediaPlayer.kt | deepseek-flash | 10.0 |
| Moblin/Various/Model/ModelMoblink.swift | app/src/main/java/com/moblin/android/various/model/ModelMoblink.kt | deepseek-flash | 50.7 |
| Moblin/Various/Model/ModelMusic.swift | app/src/main/java/com/moblin/android/various/model/ModelMusic.kt | deepseek-flash | 16.7 |
| Moblin/Various/Model/ModelNavigation.swift | app/src/main/java/com/moblin/android/various/model/ModelNavigation.kt | deepseek-flash | 4.6 |
| Moblin/Various/Model/ModelObs.swift | app/src/main/java/com/moblin/android/various/model/ModelObs.kt | deepseek-flash | 31.2 |
| Moblin/Various/Model/ModelPhotoShoot.swift | app/src/main/java/com/moblin/android/various/model/ModelPhotoShoot.kt | deepseek-flash | 59.5 |
| Moblin/Various/Model/ModelPictureInPicture.swift | app/src/main/java/com/moblin/android/various/model/ModelPictureInPicture.kt | deepseek-flash | 36.4 |
| Moblin/Various/Model/ModelRecording.swift | app/src/main/java/com/moblin/android/various/model/ModelRecording.kt | deepseek-flash | 8.3 |
| Moblin/Various/Model/ModelReplay.swift | app/src/main/java/com/moblin/android/various/model/ModelReplay.kt | deepseek-flash | 8.1 |
| Moblin/Various/Model/ModelRistServer.swift | app/src/main/java/com/moblin/android/various/model/ModelRistServer.kt | deepseek-flash | 10.7 |
| Moblin/Various/Model/ModelRtmpServer.swift | app/src/main/java/com/moblin/android/various/model/ModelRtmpServer.kt | deepseek-flash | 6.5 |
| Moblin/Various/Model/ModelScoreboard.swift | app/src/main/java/com/moblin/android/various/model/ModelScoreboard.kt | deepseek-flash | 26.4 |
| Moblin/Various/Model/ModelSettingsUrl.swift | app/src/main/java/com/moblin/android/various/model/ModelSettingsUrl.kt | deepseek-flash | 11.7 |
| Moblin/Various/Model/ModelShowTaps.swift | app/src/main/java/com/moblin/android/various/model/ModelShowTaps.kt | deepseek-flash | 8.2 |
| Moblin/Various/Model/ModelSnapshot.swift | app/src/main/java/com/moblin/android/various/model/ModelSnapshot.kt | deepseek-flash | 43.5 |
| Moblin/Various/Model/ModelSoop.swift | app/src/main/java/com/moblin/android/various/model/ModelSoop.kt | deepseek-flash | 16.0 |
| Moblin/Various/Model/ModelSoundBoard.swift | app/src/main/java/com/moblin/android/various/model/ModelSoundBoard.kt | deepseek-flash | 9.0 |
| Moblin/Various/Model/ModelSpeechToText.swift | app/src/main/java/com/moblin/android/various/model/ModelSpeechToText.kt | deepseek-flash | 10.3 |
| Moblin/Various/Model/ModelSrtlaServer.swift | app/src/main/java/com/moblin/android/various/model/ModelSrtlaServer.kt | deepseek-flash | 7.1 |
| Moblin/Various/Model/ModelStealthMode.swift | app/src/main/java/com/moblin/android/various/model/ModelStealthMode.kt | deepseek-flash | 18.4 |
| Moblin/Various/Model/ModelStore.swift | app/src/main/java/com/moblin/android/various/model/ModelStore.kt | deepseek-flash | 5.0 |
| Moblin/Various/Model/ModelStreamDeck.swift | app/src/main/java/com/moblin/android/various/model/ModelStreamDeck.kt | deepseek-flash | 43.2 |
| Moblin/Various/Model/ModelTally.swift | app/src/main/java/com/moblin/android/various/model/ModelTally.kt | deepseek-flash | 7.9 |
| Moblin/Various/Model/ModelTesla.swift | app/src/main/java/com/moblin/android/various/model/ModelTesla.kt | deepseek-flash | 43.3 |
| Moblin/Various/Model/ModelTextToSpeech.swift | app/src/main/java/com/moblin/android/various/model/ModelTextToSpeech.kt | deepseek-flash | 7.3 |
| Moblin/Various/Model/ModelTwitch.swift | app/src/main/java/com/moblin/android/various/model/ModelTwitch.kt | deepseek-flash | 31.1 |
| Moblin/Various/Model/ModelVariables.swift | app/src/main/java/com/moblin/android/various/model/ModelVariables.kt | deepseek-flash | 24.9 |
| Moblin/Various/Model/ModelVideoPreview.swift | app/src/main/java/com/moblin/android/various/model/ModelVideoPreview.kt | deepseek-flash | 4.3 |
| Moblin/Various/Model/ModelWebBrowser.swift | app/src/main/java/com/moblin/android/various/model/ModelWebBrowser.kt | deepseek-flash | 14.7 |
| Moblin/Various/Model/ModelWhepClient.swift | app/src/main/java/com/moblin/android/various/model/ModelWhepClient.kt | deepseek-flash | 9.4 |
| Moblin/Various/Model/ModelWiFiAware.swift | app/src/main/java/com/moblin/android/various/model/ModelWiFiAware.kt | deepseek-flash | 97.5 |
| Moblin/Various/Model/ModelWorkout.swift | app/src/main/java/com/moblin/android/various/model/ModelWorkout.kt | deepseek-flash | 8.7 |
| Moblin/Various/Model/ModelWorkoutDevice.swift | app/src/main/java/com/moblin/android/various/model/ModelWorkoutDevice.kt | deepseek-flash | 43.6 |
| Moblin/Various/Model/ModelYouTube.swift | app/src/main/java/com/moblin/android/various/model/ModelYouTube.kt | deepseek-flash | 15.4 |
| Moblin/Various/Model/ModelZoom.swift | app/src/main/java/com/moblin/android/various/model/ModelZoom.kt | deepseek-flash | 13.0 |
| Moblin/Various/Network/DnsLookup.swift | app/src/main/java/com/moblin/android/various/network/DnsLookup.kt | deepseek-flash | 6.9 |
| Moblin/Various/Network/HttpClient.swift | app/src/main/java/com/moblin/android/various/network/HttpClient.kt | deepseek-flash | 41.9 |
| Moblin/Various/Network/HttpProxyServer.swift | app/src/main/java/com/moblin/android/various/network/HttpProxyServer.kt | deepseek-flash | 80.7 |
| Moblin/Various/Network/HttpServer.swift | app/src/main/java/com/moblin/android/various/network/HttpServer.kt | deepseek-flash | 61.3 |
| Moblin/Various/Network/HttpUrlSession.swift | app/src/main/java/com/moblin/android/various/network/HttpUrlSession.kt | deepseek-flash | 4.2 |
| Moblin/Various/Network/IpMonitor.swift | app/src/main/java/com/moblin/android/various/network/IpMonitor.kt | deepseek-flash | 52.0 |
| Moblin/Various/Network/NetworkInterfaceTypeSelector.swift | app/src/main/java/com/moblin/android/various/network/NetworkInterfaceTypeSelector.kt | deepseek-flash | 30.4 |
| Moblin/Various/Network/NetworkUtils.swift | app/src/main/java/com/moblin/android/various/network/NetworkUtils.kt | deepseek-flash | 65.6 |
| Moblin/Various/Network/Ports.swift | app/src/main/java/com/moblin/android/various/network/Ports.kt | deepseek-flash | 3.6 |
| Moblin/Various/Network/WebSocketClient.swift | app/src/main/java/com/moblin/android/various/network/WebSocketClient.kt | deepseek-flash | 27.6 |
| Moblin/Various/ReplayFrameExtractor.swift | app/src/main/java/com/moblin/android/various/ReplayFrameExtractor.kt | deepseek-flash | 8.9 |
| Moblin/Various/Settings/SettingsCatPrinter.swift | app/src/main/java/com/moblin/android/various/settings/SettingsCatPrinter.kt | deepseek-flash | 111.6 |
| Moblin/Various/Settings/SettingsDebug.swift | app/src/main/java/com/moblin/android/various/settings/SettingsDebug.kt | deepseek-flash | 11.2 |
| Moblin/Various/Settings/SettingsDeepLinkCreator.swift | app/src/main/java/com/moblin/android/various/settings/SettingsDeepLinkCreator.kt | deepseek-flash | 10.4 |
| Moblin/Various/Settings/SettingsDjiDevice.swift | app/src/main/java/com/moblin/android/various/settings/SettingsDjiDevice.kt | deepseek-flash | 39.5 |
| Moblin/Various/Settings/SettingsGameController.swift | app/src/main/java/com/moblin/android/various/settings/SettingsGameController.kt | deepseek-flash | 18.4 |
| Moblin/Various/Settings/SettingsGimbal.swift | app/src/main/java/com/moblin/android/various/settings/SettingsGimbal.kt | deepseek-flash | 6.8 |
| Moblin/Various/Settings/SettingsGoPro.swift | app/src/main/java/com/moblin/android/various/settings/SettingsGoPro.kt | deepseek-flash | 97.8 |
| Moblin/Various/Settings/SettingsHttpProxy.swift | app/src/main/java/com/moblin/android/various/settings/SettingsHttpProxy.kt | deepseek-flash | 61.3 |
| Moblin/Various/Settings/SettingsLocation.swift | app/src/main/java/com/moblin/android/various/settings/SettingsLocation.kt | deepseek-flash | 140.2 |
| Moblin/Various/Settings/SettingsMoblink.swift | app/src/main/java/com/moblin/android/various/settings/SettingsMoblink.kt | deepseek-flash | 57.5 |
| Moblin/Various/Settings/SettingsNavigation.swift | app/src/main/java/com/moblin/android/various/settings/SettingsNavigation.kt | deepseek-flash | 22.4 |
| Moblin/Various/Settings/SettingsRemoteControl.swift | app/src/main/java/com/moblin/android/various/settings/SettingsRemoteControl.kt | deepseek-flash | 13.6 |
| Moblin/Various/Settings/SettingsSelfieStick.swift | app/src/main/java/com/moblin/android/various/settings/SettingsSelfieStick.kt | deepseek-flash | 8.1 |
| Moblin/Various/Settings/SettingsStreamDeck.swift | app/src/main/java/com/moblin/android/various/settings/SettingsStreamDeck.kt | deepseek-flash | 8.3 |
| Moblin/Various/Settings/SettingsTalkback.swift | app/src/main/java/com/moblin/android/various/settings/SettingsTalkback.kt | deepseek-flash | 29.2 |
| Moblin/Various/ShowTaps.swift | app/src/main/java/com/moblin/android/various/ShowTaps.kt | deepseek-flash | 229.9 |
| Moblin/Various/SimpleTimer.swift | app/src/main/java/com/moblin/android/various/SimpleTimer.kt | deepseek-flash | 4.5 |
| Moblin/Various/SpeechSynthesizer.swift | app/src/main/java/com/moblin/android/various/SpeechSynthesizer.kt | deepseek-flash | 23.3 |
| Moblin/Various/SpeechToText.swift | app/src/main/java/com/moblin/android/various/SpeechToText.kt | deepseek-flash | 5.6 |
| Moblin/Various/Storages/AlertMediaStorage.swift | app/src/main/java/com/moblin/android/various/storages/AlertMediaStorage.kt | deepseek-flash | 3.8 |
| Moblin/Various/Storages/FileStorage.swift | app/src/main/java/com/moblin/android/various/storages/FileStorage.kt | deepseek-flash | 58.0 |
| Moblin/Various/Storages/ImageStorage.swift | app/src/main/java/com/moblin/android/various/storages/ImageStorage.kt | deepseek-flash | 15.4 |
| Moblin/Various/Storages/LogsStorage.swift | app/src/main/java/com/moblin/android/various/storages/LogsStorage.kt | deepseek-flash | 20.3 |
| Moblin/Various/Storages/MediaPlayerStorage.swift | app/src/main/java/com/moblin/android/various/storages/MediaPlayerStorage.kt | deepseek-flash | 28.4 |
| Moblin/Various/Storages/PngTuberStorage.swift | app/src/main/java/com/moblin/android/various/storages/PngTuberStorage.kt | deepseek-flash | 5.1 |
| Moblin/Various/Storages/RecordingsStorage.swift | app/src/main/java/com/moblin/android/various/storages/RecordingsStorage.kt | deepseek-flash | 19.1 |
| Moblin/Various/Storages/ReplayTransitionsStorage.swift | app/src/main/java/com/moblin/android/various/storages/ReplayTransitionsStorage.kt | deepseek-flash | 15.8 |
| Moblin/Various/Storages/ReplaysStorage.swift | app/src/main/java/com/moblin/android/various/storages/ReplaysStorage.kt | deepseek-flash | 21.6 |
| Moblin/Various/Storages/SimpleStorage.swift | app/src/main/java/com/moblin/android/various/storages/SimpleStorage.kt | deepseek-flash | 4.6 |
| Moblin/Various/Storages/StreamingHistory.swift | app/src/main/java/com/moblin/android/various/storages/StreamingHistory.kt | deepseek-flash | 124.6 |
| Moblin/Various/Storages/VTuberStorage.swift | app/src/main/java/com/moblin/android/various/storages/VTuberStorage.kt | deepseek-flash | 2.8 |
| Moblin/Various/Subtitles/Subtitles.swift | app/src/main/java/com/moblin/android/various/subtitles/Subtitles.kt | deepseek-flash | 10.6 |
| Moblin/Various/Subtitles/TextAligner.swift | app/src/main/java/com/moblin/android/various/subtitles/TextAligner.kt | deepseek-flash | 7.7 |
| Moblin/Various/Subtitles/Translator.swift | app/src/main/java/com/moblin/android/various/subtitles/Translator.kt | deepseek-flash | 46.0 |
| Moblin/Various/TextToSpeechVoice.swift | app/src/main/java/com/moblin/android/various/TextToSpeechVoice.kt | deepseek-flash | 16.7 |
| Moblin/Various/Utils/CameraUtils.swift | app/src/main/java/com/moblin/android/various/utils/CameraUtils.kt | deepseek-flash | 23.0 |
| Moblin/Various/Utils/FileSystemUtils.swift | app/src/main/java/com/moblin/android/various/utils/FileSystemUtils.kt | deepseek-flash | 7.5 |
| Moblin/Various/Utils/LocationUtils.swift | app/src/main/java/com/moblin/android/various/utils/LocationUtils.kt | deepseek-flash | 19.9 |
| Moblin/Various/Utils/UiUtils.swift | app/src/main/java/com/moblin/android/various/utils/UiUtils.kt | deepseek-flash | 14.7 |
| Moblin/Various/Utils/Utils.swift | app/src/main/java/com/moblin/android/various/utils/Utils.kt | deepseek-flash | 21.1 |
| Moblin/Various/Utils/WiFiUtils.swift | app/src/main/java/com/moblin/android/various/utils/WiFiUtils.kt | deepseek-flash | 5.1 |
| Moblin/Various/Variables.swift | app/src/main/java/com/moblin/android/various/Variables.kt | deepseek-flash | 20.9 |
| Moblin/Various/WebBrowserController.swift | app/src/main/java/com/moblin/android/various/WebBrowserController.kt | deepseek-flash | 41.9 |
| Moblin/VideoEffects/Alerts/AlertsEffectVideoReader.swift | app/src/main/java/com/moblin/android/videoeffects/alerts/AlertsEffectVideoReader.kt | deepseek-flash | 18.9 |
| Moblin/VideoEffects/AnamorphicLensEffect.swift | app/src/main/java/com/moblin/android/videoeffects/AnamorphicLensEffect.kt | deepseek-flash | 7.7 |
| Moblin/VideoEffects/BeautyEffect.swift | app/src/main/java/com/moblin/android/videoeffects/BeautyEffect.kt | deepseek-flash | 6.0 |
| Moblin/VideoEffects/BingoCardEffect.swift | app/src/main/java/com/moblin/android/videoeffects/BingoCardEffect.kt | deepseek-flash | 103.0 |
| Moblin/VideoEffects/Browser/BrowserEffectServer.swift | app/src/main/java/com/moblin/android/videoeffects/browser/BrowserEffectServer.kt | deepseek-flash | 98.6 |
| Moblin/VideoEffects/CameraManEffect.swift | app/src/main/java/com/moblin/android/videoeffects/CameraManEffect.kt | deepseek-flash | 21.3 |
| Moblin/VideoEffects/ChatEmoteComboEffect.swift | app/src/main/java/com/moblin/android/videoeffects/ChatEmoteComboEffect.kt | deepseek-flash | 95.9 |
| Moblin/VideoEffects/Crt/CrtBarrelDistortionFilter.swift | app/src/main/java/com/moblin/android/videoeffects/crt/CrtBarrelDistortionFilter.kt | deepseek-flash | 13.4 |
| Moblin/VideoEffects/Crt/CrtEffect.swift | app/src/main/java/com/moblin/android/videoeffects/crt/CrtEffect.kt | deepseek-flash | 16.1 |
| Moblin/VideoEffects/Dewarp360/Dewarp360Effect.swift | app/src/main/java/com/moblin/android/videoeffects/dewarp360/Dewarp360Effect.kt | deepseek-flash | 19.1 |
| Moblin/VideoEffects/Dewarp360/Dewarp360Filter.swift | app/src/main/java/com/moblin/android/videoeffects/dewarp360/Dewarp360Filter.kt | deepseek-flash | 5.5 |
| Moblin/VideoEffects/DrawOnStreamEffect.swift | app/src/main/java/com/moblin/android/videoeffects/DrawOnStreamEffect.kt | deepseek-flash | 51.6 |
| Moblin/VideoEffects/FaceEffect.swift | app/src/main/java/com/moblin/android/videoeffects/FaceEffect.kt | deepseek-flash | 113.2 |
| Moblin/VideoEffects/FixedHorizonEffect.swift | app/src/main/java/com/moblin/android/videoeffects/FixedHorizonEffect.kt | deepseek-flash | 37.6 |
| Moblin/VideoEffects/FourThreeEffect.swift | app/src/main/java/com/moblin/android/videoeffects/FourThreeEffect.kt | deepseek-flash | 9.6 |
| Moblin/VideoEffects/GrayScaleEffect.swift | app/src/main/java/com/moblin/android/videoeffects/GrayScaleEffect.kt | deepseek-flash | 9.5 |
| Moblin/VideoEffects/ImageEffect.swift | app/src/main/java/com/moblin/android/videoeffects/ImageEffect.kt | deepseek-flash | 7.7 |
| Moblin/VideoEffects/LutEffect.swift | app/src/main/java/com/moblin/android/videoeffects/LutEffect.kt | deepseek-flash | 14.7 |
| Moblin/VideoEffects/MapEffect.swift | app/src/main/java/com/moblin/android/videoeffects/MapEffect.kt | deepseek-flash | 13.3 |
| Moblin/VideoEffects/MaskEffect.swift | app/src/main/java/com/moblin/android/videoeffects/MaskEffect.kt | deepseek-flash | 15.0 |
| Moblin/VideoEffects/MovieEffect.swift | app/src/main/java/com/moblin/android/videoeffects/MovieEffect.kt | deepseek-flash | 7.7 |
| Moblin/VideoEffects/OpacityEffect.swift | app/src/main/java/com/moblin/android/videoeffects/OpacityEffect.kt | deepseek-flash | 9.5 |
| Moblin/VideoEffects/PinchEffect.swift | app/src/main/java/com/moblin/android/videoeffects/PinchEffect.kt | deepseek-flash | 9.0 |
| Moblin/VideoEffects/PixellateEffect.swift | app/src/main/java/com/moblin/android/videoeffects/PixellateEffect.kt | deepseek-flash | 9.7 |
| Moblin/VideoEffects/PollEffect.swift | app/src/main/java/com/moblin/android/videoeffects/PollEffect.kt | deepseek-flash | 42.6 |
| Moblin/VideoEffects/QrCodeEffect.swift | app/src/main/java/com/moblin/android/videoeffects/QrCodeEffect.kt | deepseek-flash | 13.7 |
| Moblin/VideoEffects/RemoveBackgroundEffect.swift | app/src/main/java/com/moblin/android/videoeffects/RemoveBackgroundEffect.kt | deepseek-flash | 53.0 |
| Moblin/VideoEffects/Replay/ReplayEffectReplayReader.swift | app/src/main/java/com/moblin/android/videoeffects/replay/ReplayEffectReplayReader.kt | deepseek-flash | 29.9 |
| Moblin/VideoEffects/Replay/ReplayEffectStingerReader.swift | app/src/main/java/com/moblin/android/videoeffects/replay/ReplayEffectStingerReader.kt | deepseek-flash | 110.6 |
| Moblin/VideoEffects/Scoreboard/ScoreboardEffect.swift | app/src/main/java/com/moblin/android/videoeffects/scoreboard/ScoreboardEffect.kt | deepseek-flash | 48.1 |
| Moblin/VideoEffects/Scoreboard/ScoreboardEffectGenericView.swift | app/src/main/java/com/moblin/android/videoeffects/scoreboard/ScoreboardEffectGenericView.kt | deepseek-flash | 27.9 |
| Moblin/VideoEffects/Scoreboard/ScoreboardEffectGolfFullScorecardView.swift | app/src/main/java/com/moblin/android/videoeffects/scoreboard/ScoreboardEffectGolfFullScorecardView.kt | deepseek-flash | 56.1 |
| Moblin/VideoEffects/Scoreboard/ScoreboardEffectGolfView.swift | app/src/main/java/com/moblin/android/videoeffects/scoreboard/ScoreboardEffectGolfView.kt | deepseek-flash | 79.2 |
| Moblin/VideoEffects/Scoreboard/ScoreboardEffectModularView.swift | app/src/main/java/com/moblin/android/videoeffects/scoreboard/ScoreboardEffectModularView.kt | deepseek-flash | 177.1 |
| Moblin/VideoEffects/Scoreboard/ScoreboardEffectPadelView.swift | app/src/main/java/com/moblin/android/videoeffects/scoreboard/ScoreboardEffectPadelView.kt | deepseek-flash | 51.0 |
| Moblin/VideoEffects/SepiaEffect.swift | app/src/main/java/com/moblin/android/videoeffects/SepiaEffect.kt | deepseek-flash | 11.3 |
| Moblin/VideoEffects/SlideshowEffect.swift | app/src/main/java/com/moblin/android/videoeffects/SlideshowEffect.kt | deepseek-flash | 11.2 |
| Moblin/VideoEffects/SnapshotEffect.swift | app/src/main/java/com/moblin/android/videoeffects/SnapshotEffect.kt | deepseek-flash | 18.1 |
| Moblin/VideoEffects/Text/TextEffect.swift | app/src/main/java/com/moblin/android/videoeffects/text/TextEffect.kt | deepseek-flash | 26.9 |
| Moblin/VideoEffects/Text/TextEffectFormatter.swift | app/src/main/java/com/moblin/android/videoeffects/text/TextEffectFormatter.kt | deepseek-flash | 212.4 |
| Moblin/VideoEffects/Text/TextFormatStringLoader.swift | app/src/main/java/com/moblin/android/videoeffects/text/TextFormatStringLoader.kt | deepseek-flash | 73.3 |
| Moblin/VideoEffects/TripleEffect.swift | app/src/main/java/com/moblin/android/videoeffects/TripleEffect.kt | deepseek-flash | 14.0 |
| Moblin/VideoEffects/TwinEffect.swift | app/src/main/java/com/moblin/android/videoeffects/TwinEffect.kt | deepseek-flash | 12.7 |
| Moblin/VideoEffects/VTuber/VTuberVrmEffect.swift | app/src/main/java/com/moblin/android/videoeffects/vtuber/VTuberVrmEffect.kt | deepseek-flash | 7.1 |
| Moblin/VideoEffects/VideoSourceEffect.swift | app/src/main/java/com/moblin/android/videoeffects/VideoSourceEffect.kt | deepseek-flash | 13.6 |
| Moblin/VideoEffects/WhirlpoolEffect.swift | app/src/main/java/com/moblin/android/videoeffects/WhirlpoolEffect.kt | deepseek-flash | 12.5 |
| Moblin/View/ControlBar/BatteryView.swift | app/src/main/java/com/moblin/android/view/controlbar/BatteryView.kt | deepseek-flash | 20.0 |
| Moblin/View/ControlBar/ControlBarBackgroundView.swift | app/src/main/java/com/moblin/android/view/controlbar/ControlBarBackgroundView.kt | deepseek-flash | 10.2 |
| Moblin/View/ControlBar/ControlBarUtils.swift | app/src/main/java/com/moblin/android/view/controlbar/ControlBarUtils.kt | deepseek-flash | 7.4 |
| Moblin/View/ControlBar/QuickButton/Chat/Moderation/QuickButtonChatModerationKickView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/moderation/QuickButtonChatModerationKickView.kt | deepseek-flash | 13.1 |
| Moblin/View/ControlBar/QuickButton/Chat/Moderation/QuickButtonChatModerationTwitchView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/moderation/QuickButtonChatModerationTwitchView.kt | deepseek-flash | 33.9 |
| Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatChatterInfoView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/QuickButtonChatChatterInfoView.kt | deepseek-flash | 60.9 |
| Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatLinkConfirmation.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/QuickButtonChatLinkConfirmation.kt | deepseek-flash | 9.8 |
| Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatModerationView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/QuickButtonChatModerationView.kt | deepseek-flash | 133.3 |
| Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/QuickButtonChatView.kt | deepseek-flash | 27.9 |
| Moblin/View/ControlBar/QuickButton/QuickButtonAutoSceneSwitcherView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonAutoSceneSwitcherView.kt | deepseek-flash | 8.7 |
| Moblin/View/ControlBar/QuickButton/QuickButtonBitrateView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonBitrateView.kt | deepseek-flash | 37.6 |
| Moblin/View/ControlBar/QuickButton/QuickButtonDjiDevicesView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonDjiDevicesView.kt | deepseek-flash | 3.2 |
| Moblin/View/ControlBar/QuickButton/QuickButtonLiveView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonLiveView.kt | deepseek-flash | 48.3 |
| Moblin/View/ControlBar/QuickButton/QuickButtonLutsView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonLutsView.kt | deepseek-flash | 29.0 |
| Moblin/View/ControlBar/QuickButton/QuickButtonMacrosView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonMacrosView.kt | deepseek-flash | 36.0 |
| Moblin/View/ControlBar/QuickButton/QuickButtonMicView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonMicView.kt | deepseek-flash | 8.9 |
| Moblin/View/ControlBar/QuickButton/QuickButtonObsView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonObsView.kt | deepseek-flash | 16.6 |
| Moblin/View/ControlBar/QuickButton/QuickButtonSoundBoardView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonSoundBoardView.kt | deepseek-flash | 15.4 |
| Moblin/View/ControlBar/QuickButton/QuickButtonStreamSwitcherView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonStreamSwitcherView.kt | deepseek-flash | 21.0 |
| Moblin/View/ControlBar/RemoteControlAssistant/ControlBarRemoteControlAssistantView.swift | app/src/main/java/com/moblin/android/view/controlbar/remotecontrolassistant/ControlBarRemoteControlAssistantView.kt | deepseek-flash | 48.9 |
| Moblin/View/ControlBar/StreamButton.swift | app/src/main/java/com/moblin/android/view/controlbar/StreamButton.kt | deepseek-flash | 15.4 |
| Moblin/View/ControlBar/ThermalStateSheetView.swift | app/src/main/java/com/moblin/android/view/controlbar/ThermalStateSheetView.kt | deepseek-flash | 18.3 |
| Moblin/View/ExternalDisplay/ExternalDisplayView.swift | app/src/main/java/com/moblin/android/view/externaldisplay/ExternalDisplayView.kt | deepseek-flash | 13.6 |
| Moblin/View/Main/KeyPressView.swift | app/src/main/java/com/moblin/android/view/main/KeyPressView.kt | deepseek-flash | 4.1 |
| Moblin/View/Main/LockScreenView.swift | app/src/main/java/com/moblin/android/view/main/LockScreenView.kt | deepseek-flash | 4.1 |
| Moblin/View/Main/SnapshotCountdownView.swift | app/src/main/java/com/moblin/android/view/main/SnapshotCountdownView.kt | deepseek-flash | 3.8 |
| Moblin/View/Main/StealthModeView.swift | app/src/main/java/com/moblin/android/view/main/StealthModeView.kt | deepseek-flash | 79.5 |
| Moblin/View/Settings/About/AboutAttributionsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/about/AboutAttributionsSettingsView.kt | deepseek-flash | 20.8 |
| Moblin/View/Settings/AppleMusic/AppleMusicSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/applemusic/AppleMusicSettingsView.kt | deepseek-flash | 9.9 |
| Moblin/View/Settings/Audio/AudioSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/audio/AudioSettingsView.kt | deepseek-flash | 10.9 |
| Moblin/View/Settings/Audio/MicsDelaySettingsView.swift | app/src/main/java/com/moblin/android/view/settings/audio/MicsDelaySettingsView.kt | deepseek-flash | 19.3 |
| Moblin/View/Settings/Audio/MicsGainSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/audio/MicsGainSettingsView.kt | deepseek-flash | 15.0 |
| Moblin/View/Settings/BitratePresets/BitratePresetsPresetSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/bitratepresets/BitratePresetsPresetSettingsView.kt | deepseek-flash | 19.8 |
| Moblin/View/Settings/BitratePresets/BitratePresetsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/bitratepresets/BitratePresetsSettingsView.kt | deepseek-flash | 55.5 |
| Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDeviceScannerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/blacksharkcoolers/BlackSharkCoolerDeviceScannerSettingsView.kt | deepseek-flash | 24.8 |
| Moblin/View/Settings/Camera/CameraControls/CameraControlsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/cameracontrols/CameraControlsView.kt | deepseek-flash | 3.7 |
| Moblin/View/Settings/Camera/CameraSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/CameraSettingsView.kt | deepseek-flash | 12.5 |
| Moblin/View/Settings/Camera/FixedHorizon/FixedHorizonView.swift | app/src/main/java/com/moblin/android/view/settings/camera/fixedhorizon/FixedHorizonView.kt | deepseek-flash | 3.3 |
| Moblin/View/Settings/Camera/MirrorFrontCamera/MirrorFrontCameraView.swift | app/src/main/java/com/moblin/android/view/settings/camera/mirrorfrontcamera/MirrorFrontCameraView.kt | deepseek-flash | 2.5 |
| Moblin/View/Settings/Camera/TapScreenToFocus/TapScreenToFocusSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/tapscreentofocus/TapScreenToFocusSettingsView.kt | deepseek-flash | 9.9 |
| Moblin/View/Settings/Camera/VideoStabilization/VideoStabilizationSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/videostabilization/VideoStabilizationSettingsView.kt | deepseek-flash | 8.7 |
| Moblin/View/Settings/Camera/Zoom/ZoomPresetSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/zoom/ZoomPresetSettingsView.kt | deepseek-flash | 4.1 |
| Moblin/View/Settings/Camera/Zoom/ZoomSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/zoom/ZoomSettingsView.kt | deepseek-flash | 6.4 |
| Moblin/View/Settings/Camera/Zoom/ZoomSwitchToSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/zoom/ZoomSwitchToSettingsView.kt | deepseek-flash | 34.7 |
| Moblin/View/Settings/CatPrinters/CatPrinterScannerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/catprinters/CatPrinterScannerSettingsView.kt | deepseek-flash | 53.7 |
| Moblin/View/Settings/Chat/ChatFiltersSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/chat/ChatFiltersSettingsView.kt | deepseek-flash | 7.0 |
| Moblin/View/Settings/Chat/ChatSettingsAppearanceView.swift | app/src/main/java/com/moblin/android/view/settings/chat/ChatSettingsAppearanceView.kt | deepseek-flash | 15.1 |
| Moblin/View/Settings/Chat/ChatSettingsLayoutView.swift | app/src/main/java/com/moblin/android/view/settings/chat/ChatSettingsLayoutView.kt | deepseek-flash | 26.8 |
| Moblin/View/Settings/Chat/ChatSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/chat/ChatSettingsView.kt | deepseek-flash | 8.6 |
| Moblin/View/Settings/Chat/ChatTextToSpeechSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/chat/ChatTextToSpeechSettingsView.kt | deepseek-flash | 13.8 |
| Moblin/View/Settings/Debug/DebugLogSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/debug/DebugLogSettingsView.kt | deepseek-flash | 34.2 |
| Moblin/View/Settings/Debug/DebugSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/debug/DebugSettingsView.kt | deepseek-flash | 17.1 |
| Moblin/View/Settings/Debug/DebugVideoSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/debug/DebugVideoSettingsView.kt | deepseek-flash | 86.7 |
| Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorQuickButtonsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/deeplinkcreator/DeepLinkCreatorQuickButtonsSettingsView.kt | deepseek-flash | 36.5 |
| Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/deeplinkcreator/DeepLinkCreatorSettingsView.kt | deepseek-flash | 69.5 |
| Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorWebBrowserSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/deeplinkcreator/DeepLinkCreatorWebBrowserSettingsView.kt | deepseek-flash | 9.0 |
| Moblin/View/Settings/Display/DisplaySettingsView.swift | app/src/main/java/com/moblin/android/view/settings/display/DisplaySettingsView.kt | deepseek-flash | 16.8 |
| Moblin/View/Settings/Display/LocalOverlays/LocalOverlaysZoomAndSceneControlsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/display/localoverlays/LocalOverlaysZoomAndSceneControlsSettingsView.kt | deepseek-flash | 7.3 |
| Moblin/View/Settings/Display/NetworkInterfaceNames/LocalOverlaysNetworkInterfaceNamesSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/display/networkinterfacenames/LocalOverlaysNetworkInterfaceNamesSettingsView.kt | deepseek-flash | 5.7 |
| Moblin/View/Settings/Display/QuickButtons/QuickButtonsButtonSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/display/quickbuttons/QuickButtonsButtonSettingsView.kt | deepseek-flash | 15.3 |
| Moblin/View/Settings/Display/QuickButtons/QuickButtonsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/display/quickbuttons/QuickButtonsSettingsView.kt | deepseek-flash | 11.3 |
| Moblin/View/Settings/Display/StreamButton/StreamButtonsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/display/streambutton/StreamButtonsSettingsView.kt | deepseek-flash | 47.9 |
| Moblin/View/Settings/DjiDevices/DjiDeviceScannerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/djidevices/DjiDeviceScannerSettingsView.kt | deepseek-flash | 22.3 |
| Moblin/View/Settings/GameControllers/GameControllersControllerButtonSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/gamecontrollers/GameControllersControllerButtonSettingsView.kt | deepseek-flash | 10.2 |
| Moblin/View/Settings/GameControllers/GameControllersControllerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/gamecontrollers/GameControllersControllerSettingsView.kt | deepseek-flash | 10.7 |
| Moblin/View/Settings/GameControllers/GameControllersControllerThumbStickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/gamecontrollers/GameControllersControllerThumbStickSettingsView.kt | deepseek-flash | 26.1 |
| Moblin/View/Settings/GameControllers/GameControllersSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/gamecontrollers/GameControllersSettingsView.kt | deepseek-flash | 5.4 |
| Moblin/View/Settings/Gimbal/GimbalSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/gimbal/GimbalSettingsView.kt | deepseek-flash | 149.3 |
| Moblin/View/Settings/HelpAndSupport/HelpAndSupportSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/helpandsupport/HelpAndSupportSettingsView.kt | deepseek-flash | 7.2 |
| Moblin/View/Settings/HttpProxy/HttpProxySettingsView.swift | app/src/main/java/com/moblin/android/view/settings/httpproxy/HttpProxySettingsView.kt | deepseek-flash | 5.2 |
| Moblin/View/Settings/ImportExport/ExportSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/importexport/ExportSettingsView.kt | deepseek-flash | 15.0 |
| Moblin/View/Settings/ImportExport/ImportExportSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/importexport/ImportExportSettingsView.kt | deepseek-flash | 5.5 |
| Moblin/View/Settings/ImportExport/ImportSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/importexport/ImportSettingsView.kt | deepseek-flash | 5.6 |
| Moblin/View/Settings/Ingests/WhepClient/WhepClientStreamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/ingests/whepclient/WhepClientStreamSettingsView.kt | deepseek-flash | 10.2 |
| Moblin/View/Settings/Location/LocationSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/location/LocationSettingsView.kt | deepseek-flash | 7.3 |
| Moblin/View/Settings/Macros/MacrosSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/macros/MacrosSettingsView.kt | deepseek-flash | 22.4 |
| Moblin/View/Settings/MediaPlayer/MediaPlayerFileSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/mediaplayer/MediaPlayerFileSettingsView.kt | deepseek-flash | 21.9 |
| Moblin/View/Settings/MediaPlayer/MediaPlayerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/mediaplayer/MediaPlayerSettingsView.kt | deepseek-flash | 5.7 |
| Moblin/View/Settings/MediaPlayer/MediaPlayersSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/mediaplayer/MediaPlayersSettingsView.kt | deepseek-flash | 5.6 |
| Moblin/View/Settings/MoblinCloud/MoblinCloudSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/moblincloud/MoblinCloudSettingsView.kt | deepseek-flash | 12.9 |
| Moblin/View/Settings/Moblink/MoblinkSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/moblink/MoblinkSettingsView.kt | deepseek-flash | 36.7 |
| Moblin/View/Settings/Recordings/RecordingsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/recordings/RecordingsSettingsView.kt | deepseek-flash | 46.7 |
| Moblin/View/Settings/RemoteControl/RemoteControlSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/remotecontrol/RemoteControlSettingsView.kt | deepseek-flash | 34.8 |
| Moblin/View/Settings/SaveReset/SettingsSaveView.swift | app/src/main/java/com/moblin/android/view/settings/savereset/SettingsSaveView.kt | deepseek-flash | 7.0 |
| Moblin/View/Settings/Scenes/AutoSwitchers/AutoSwitchersSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/autoswitchers/AutoSwitchersSettingsView.kt | deepseek-flash | 127.3 |
| Moblin/View/Settings/Scenes/DisconnectProtection/DisconnectProtectionSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/disconnectprotection/DisconnectProtectionSettingsView.kt | deepseek-flash | 31.4 |
| Moblin/View/Settings/Scenes/ScenesSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/ScenesSettingsView.kt | deepseek-flash | 14.1 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsKickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/alerts/WidgetAlertsKickSettingsView.kt | deepseek-flash | 82.2 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsMoblinCloudSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/alerts/WidgetAlertsMoblinCloudSettingsView.kt | deepseek-flash | 3.6 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSoundSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/alerts/WidgetAlertsSoundSettingsView.kt | deepseek-flash | 35.3 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsTextSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/alerts/WidgetAlertsTextSettingsView.kt | deepseek-flash | 31.6 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsTwitchSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/alerts/WidgetAlertsTwitchSettingsView.kt | deepseek-flash | 12.4 |
| Moblin/View/Settings/Scenes/Widgets/Widget/BingoCard/WidgetBingoCardSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/bingocard/WidgetBingoCardSettingsView.kt | deepseek-flash | 7.2 |
| Moblin/View/Settings/Scenes/Widgets/Widget/ChatEmoteCombo/WidgetChatEmoteComboSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/chatemotecombo/WidgetChatEmoteComboSettingsView.kt | deepseek-flash | 6.6 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Crop/WidgetCropSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/crop/WidgetCropSettingsView.kt | deepseek-flash | 5.4 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Effects/AnamorphicLensEffectView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/effects/AnamorphicLensEffectView.kt | deepseek-flash | 12.4 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Effects/Dewarp360EffectView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/effects/Dewarp360EffectView.kt | deepseek-flash | 5.3 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Effects/LutEffectView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/effects/LutEffectView.kt | deepseek-flash | 7.0 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Effects/MaskEffectView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/effects/MaskEffectView.kt | deepseek-flash | 21.0 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Effects/OpacityEffectView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/effects/OpacityEffectView.kt | deepseek-flash | 4.4 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Effects/RemoveBackgroundEffectView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/effects/RemoveBackgroundEffectView.kt | deepseek-flash | 5.1 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Effects/WidgetEffectWizardSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/effects/WidgetEffectWizardSettingsView.kt | deepseek-flash | 15.1 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Effects/WidgetEffectsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/effects/WidgetEffectsView.kt | deepseek-flash | 21.5 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Image/WidgetImageSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/image/WidgetImageSettingsView.kt | deepseek-flash | 11.2 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Map/WidgetMapSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/map/WidgetMapSettingsView.kt | deepseek-flash | 19.2 |
| Moblin/View/Settings/Scenes/Widgets/Widget/QrCode/WidgetQrCodeSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/qrcode/WidgetQrCodeSettingsView.kt | deepseek-flash | 6.0 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Scoreboard/WidgetScoreboardGenericSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/scoreboard/WidgetScoreboardGenericSettingsView.kt | deepseek-flash | 77.1 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Scoreboard/WidgetScoreboardGolfFullScorecardSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/scoreboard/WidgetScoreboardGolfFullScorecardSettingsView.kt | deepseek-flash | 13.3 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Scoreboard/WidgetScoreboardGolfSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/scoreboard/WidgetScoreboardGolfSettingsView.kt | deepseek-flash | 7.4 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Scoreboard/WidgetScoreboardModularSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/scoreboard/WidgetScoreboardModularSettingsView.kt | deepseek-flash | 91.1 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Scoreboard/WidgetScoreboardPadelSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/scoreboard/WidgetScoreboardPadelSettingsView.kt | deepseek-flash | 9.6 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Scoreboard/WidgetScoreboardSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/scoreboard/WidgetScoreboardSettingsView.kt | deepseek-flash | 11.6 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Slideshow/WidgetSlideshowSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/slideshow/WidgetSlideshowSettingsView.kt | deepseek-flash | 86.6 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Snapshot/WidgetSnapshotSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/snapshot/WidgetSnapshotSettingsView.kt | deepseek-flash | 5.0 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Text/WidgetTextSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/text/WidgetTextSettingsView.kt | deepseek-flash | 45.8 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardBingoCardSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardBingoCardSettingsView.kt | deepseek-flash | 19.8 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardBrowserSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardBrowserSettingsView.kt | deepseek-flash | 25.1 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardImageSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardImageSettingsView.kt | deepseek-flash | 21.5 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardScoreboardSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardScoreboardSettingsView.kt | deepseek-flash | 31.0 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardSlideshowSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardSlideshowSettingsView.kt | deepseek-flash | 57.2 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardTextSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardTextSettingsView.kt | deepseek-flash | 12.3 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardWheelOfLuckSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardWheelOfLuckSettingsView.kt | deepseek-flash | 27.5 |
| Moblin/View/Settings/Scenes/Widgets/WidgetsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/WidgetsSettingsView.kt | deepseek-flash | 6.6 |
| Moblin/View/Settings/SelfieStick/SelfieStickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/selfiestick/SelfieStickSettingsView.kt | deepseek-flash | 6.7 |
| Moblin/View/Settings/StreamDeck/StreamDeckLayoutSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streamdeck/StreamDeckLayoutSettingsView.kt | deepseek-flash | 15.5 |
| Moblin/View/Settings/StreamingHistory/StreamingHistorySettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streaminghistory/StreamingHistorySettingsView.kt | deepseek-flash | 43.9 |
| Moblin/View/Settings/StreamingHistory/StreamingHistoryStreamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streaminghistory/StreamingHistoryStreamSettingsView.kt | deepseek-flash | 33.7 |
| Moblin/View/Settings/Streams/Stream/Audio/StreamAudioSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/audio/StreamAudioSettingsView.kt | deepseek-flash | 69.7 |
| Moblin/View/Settings/Streams/Stream/Chat/StreamEmotesSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/chat/StreamEmotesSettingsView.kt | deepseek-flash | 7.8 |
| Moblin/View/Settings/Streams/Stream/GoLiveNotification/GoLiveNotificationSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/golivenotification/GoLiveNotificationSettingsView.kt | deepseek-flash | 57.9 |
| Moblin/View/Settings/Streams/Stream/Kick/StreamKickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/kick/StreamKickSettingsView.kt | deepseek-flash | 66.7 |
| Moblin/View/Settings/Streams/Stream/Mobcam/StreamMobcamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/mobcam/StreamMobcamSettingsView.kt | deepseek-flash | 2.2 |
| Moblin/View/Settings/Streams/Stream/ObsRemoteControl/StreamObsRemoteControlSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/obsremotecontrol/StreamObsRemoteControlSettingsView.kt | deepseek-flash | 40.4 |
| Moblin/View/Settings/Streams/Stream/OpenStreamingPlatform/StreamOpenStreamingPlatformSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/openstreamingplatform/StreamOpenStreamingPlatformSettingsView.kt | deepseek-flash | 14.6 |
| Moblin/View/Settings/Streams/Stream/PreviewStream/StreamPreviewStreamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/previewstream/StreamPreviewStreamSettingsView.kt | deepseek-flash | 27.4 |
| Moblin/View/Settings/Streams/Stream/RealtimeIrl/StreamRealtimeIrlSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/realtimeirl/StreamRealtimeIrlSettingsView.kt | deepseek-flash | 6.8 |
| Moblin/View/Settings/Streams/Stream/Recording/StreamRecordingAudioSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/recording/StreamRecordingAudioSettingsView.kt | deepseek-flash | 16.2 |
| Moblin/View/Settings/Streams/Stream/Recording/StreamRecordingSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/recording/StreamRecordingSettingsView.kt | deepseek-flash | 10.0 |
| Moblin/View/Settings/Streams/Stream/Rist/StreamRistSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/rist/StreamRistSettingsView.kt | deepseek-flash | 12.3 |
| Moblin/View/Settings/Streams/Stream/Rtmp/StreamRtmpSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/rtmp/StreamRtmpSettingsView.kt | deepseek-flash | 17.6 |
| Moblin/View/Settings/Streams/Stream/Snapshot/StreamSnapshotSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/snapshot/StreamSnapshotSettingsView.kt | deepseek-flash | 7.9 |
| Moblin/View/Settings/Streams/Stream/Soop/StreamSoopSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/soop/StreamSoopSettingsView.kt | deepseek-flash | 11.4 |
| Moblin/View/Settings/Streams/Stream/Srt/StreamSrtAdaptiveBitrateSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/srt/StreamSrtAdaptiveBitrateSettingsView.kt | deepseek-flash | 53.0 |
| Moblin/View/Settings/Streams/Stream/Srt/StreamSrtConnectionPriority2View.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/srt/StreamSrtConnectionPriority2View.kt | deepseek-flash | 49.4 |
| Moblin/View/Settings/Streams/Stream/Twitch/StreamTwitchSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/twitch/StreamTwitchSettingsView.kt | deepseek-flash | 19.6 |
| Moblin/View/Settings/Streams/Stream/Video/StreamVideoSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/video/StreamVideoSettingsView.kt | deepseek-flash | 19.6 |
| Moblin/View/Settings/Streams/Stream/Whip/StreamWhipSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/whip/StreamWhipSettingsView.kt | deepseek-flash | 6.1 |
| Moblin/View/Settings/Streams/Stream/Wizard/Custom/StreamWizardCustomRistSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/custom/StreamWizardCustomRistSettingsView.kt | deepseek-flash | 44.3 |
| Moblin/View/Settings/Streams/Stream/Wizard/Custom/StreamWizardCustomRtmpSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/custom/StreamWizardCustomRtmpSettingsView.kt | deepseek-flash | 39.9 |
| Moblin/View/Settings/Streams/Stream/Wizard/Custom/StreamWizardCustomSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/custom/StreamWizardCustomSettingsView.kt | deepseek-flash | 14.8 |
| Moblin/View/Settings/Streams/Stream/Wizard/Custom/StreamWizardCustomSrtSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/custom/StreamWizardCustomSrtSettingsView.kt | deepseek-flash | 4.6 |
| Moblin/View/Settings/Streams/Stream/Wizard/Custom/StreamWizardCustomWhipSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/custom/StreamWizardCustomWhipSettingsView.kt | deepseek-flash | 28.5 |
| Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/MyServers/StreamWizardNetworkSetupMyServersRtmpSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/networksetup/myservers/StreamWizardNetworkSetupMyServersRtmpSettingsView.kt | deepseek-flash | 52.0 |
| Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/MyServers/StreamWizardNetworkSetupMyServersSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/networksetup/myservers/StreamWizardNetworkSetupMyServersSettingsView.kt | deepseek-flash | 11.3 |
| Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/MyServers/StreamWizardNetworkSetupMyServersSrtSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/networksetup/myservers/StreamWizardNetworkSetupMyServersSrtSettingsView.kt | deepseek-flash | 29.7 |
| Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupBelaboxSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/networksetup/StreamWizardNetworkSetupBelaboxSettingsView.kt | deepseek-flash | 32.9 |
| Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupObsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/networksetup/StreamWizardNetworkSetupObsSettingsView.kt | deepseek-flash | 38.4 |
| Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardKickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/platform/StreamWizardKickSettingsView.kt | deepseek-flash | 41.9 |
| Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardObsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/platform/StreamWizardObsSettingsView.kt | deepseek-flash | 11.4 |
| Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardSoopSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/platform/StreamWizardSoopSettingsView.kt | deepseek-flash | 28.8 |
| Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardTwitchSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/platform/StreamWizardTwitchSettingsView.kt | deepseek-flash | 32.5 |
| Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardYouTubeSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/platform/StreamWizardYouTubeSettingsView.kt | deepseek-flash | 61.3 |
| Moblin/View/Settings/Streams/Stream/Wizard/StreamWizardGeneralSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/StreamWizardGeneralSettingsView.kt | deepseek-flash | 29.4 |
| Moblin/View/Settings/Streams/Stream/Wizard/StreamWizardMobcamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/StreamWizardMobcamSettingsView.kt | deepseek-flash | 6.7 |
| Moblin/View/Settings/Streams/Stream/Wizard/StreamWizardObsRemoteControlSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/wizard/StreamWizardObsRemoteControlSettingsView.kt | deepseek-flash | 39.4 |
| Moblin/View/Settings/Streams/Stream/YouTube/StreamYouTubeSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/youtube/StreamYouTubeSettingsView.kt | deepseek-flash | 16.0 |
| Moblin/View/Settings/Streams/StreamsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/StreamsSettingsView.kt | deepseek-flash | 8.6 |
| Moblin/View/Settings/Talkback/TalkbackSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/talkback/TalkbackSettingsView.kt | deepseek-flash | 44.4 |
| Moblin/View/Settings/Tesla/TeslaSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/tesla/TeslaSettingsView.kt | deepseek-flash | 8.4 |
| Moblin/View/Settings/Tesla/TeslaVehicleScannerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/tesla/TeslaVehicleScannerSettingsView.kt | deepseek-flash | 29.6 |
| Moblin/View/Settings/Watch/Chat/WatchChatSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/watch/chat/WatchChatSettingsView.kt | deepseek-flash | 3.7 |
| Moblin/View/Settings/Watch/Display/LocalOverlays/WatchLocalOverlaysSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/watch/display/localoverlays/WatchLocalOverlaysSettingsView.kt | deepseek-flash | 30.3 |
| Moblin/View/Settings/Watch/Display/WatchDisplaySettingsView.swift | app/src/main/java/com/moblin/android/view/settings/watch/display/WatchDisplaySettingsView.kt | deepseek-flash | 9.6 |
| Moblin/View/Settings/Watch/WatchSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/watch/WatchSettingsView.kt | deepseek-flash | 5.2 |
| Moblin/View/Settings/WiFiAware/WiFiAwareSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/wifiaware/WiFiAwareSettingsView.kt | deepseek-flash | 77.8 |
| Moblin/View/Settings/WorkoutDevices/WorkoutDeviceScannerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/workoutdevices/WorkoutDeviceScannerSettingsView.kt | deepseek-flash | 53.5 |
| Moblin/View/Stream/CameraLevelView.swift | app/src/main/java/com/moblin/android/view/stream/CameraLevelView.kt | deepseek-flash | 8.6 |
| Moblin/View/Stream/DrawOnStreamView.swift | app/src/main/java/com/moblin/android/view/stream/DrawOnStreamView.kt | deepseek-flash | 12.3 |
| Moblin/View/Stream/Overlay/Right/AudioLevelView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/AudioLevelView.kt | deepseek-flash | 30.2 |
| Moblin/View/Stream/Overlay/Right/CameraSettingsControlView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/CameraSettingsControlView.kt | deepseek-flash | 20.6 |
| Moblin/View/Stream/Overlay/Right/MediaPlayerControlsView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/MediaPlayerControlsView.kt | deepseek-flash | 11.1 |
| Moblin/View/Stream/Overlay/Right/SceneSelectorView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/SceneSelectorView.kt | deepseek-flash | 5.0 |
| Moblin/View/Stream/Overlay/Right/SegmentedPicker.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/SegmentedPicker.kt | deepseek-flash | 38.1 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightBeautyView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightBeautyView.kt | deepseek-flash | 55.4 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightFaceView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightFaceView.kt | deepseek-flash | 8.4 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightPinchView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightPinchView.kt | deepseek-flash | 5.3 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightPixellateView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightPixellateView.kt | deepseek-flash | 8.5 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightTorchView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightTorchView.kt | deepseek-flash | 5.4 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightWhirlpoolView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightWhirlpoolView.kt | deepseek-flash | 9.2 |
| Moblin/View/Stream/Overlay/Right/ZoomPresetSelctorView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/ZoomPresetSelctorView.kt | deepseek-flash | 7.2 |
| Moblin/View/Stream/Overlay/Right/ZoomSliderView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/ZoomSliderView.kt | deepseek-flash | 46.2 |
| Moblin/View/Stream/Overlay/StreamOverlayDebugView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/StreamOverlayDebugView.kt | deepseek-flash | 5.2 |
| Moblin/View/Stream/Overlay/StreamOverlayLeftView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/StreamOverlayLeftView.kt | deepseek-flash | 26.8 |
| Moblin/View/Stream/Overlay/StreamOverlayNavigationView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/StreamOverlayNavigationView.kt | deepseek-flash | 14.2 |
| Moblin/View/Stream/Overlay/StreamOverlayRightView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/StreamOverlayRightView.kt | deepseek-flash | 29.4 |
| Moblin/View/Stream/StreamGridView.swift | app/src/main/java/com/moblin/android/view/stream/StreamGridView.kt | deepseek-flash | 4.0 |
| Moblin/View/Stream/StreamOverlayView.swift | app/src/main/java/com/moblin/android/view/stream/StreamOverlayView.kt | deepseek-flash | 13.3 |
| Moblin/View/Stream/StreamViewLayout.swift | app/src/main/java/com/moblin/android/view/stream/StreamViewLayout.kt | deepseek-flash | 14.0 |
| Moblin/View/Stream/TallyView.swift | app/src/main/java/com/moblin/android/view/stream/TallyView.kt | deepseek-flash | 30.2 |
| Moblin/View/Utils/AddButtonView.swift | app/src/main/java/com/moblin/android/view/utils/AddButtonView.kt | deepseek-flash | 2.6 |
| Moblin/View/Utils/BorderlessButtonView.swift | app/src/main/java/com/moblin/android/view/utils/BorderlessButtonView.kt | deepseek-flash | 2.4 |
| Moblin/View/Utils/ChatActionButtonsView.swift | app/src/main/java/com/moblin/android/view/utils/ChatActionButtonsView.kt | deepseek-flash | 67.2 |
| Moblin/View/Utils/ChatLineStyle.swift | app/src/main/java/com/moblin/android/view/utils/ChatLineStyle.kt | deepseek-flash | 10.4 |
| Moblin/View/Utils/ChatScrollView.swift | app/src/main/java/com/moblin/android/view/utils/ChatScrollView.kt | deepseek-flash | 49.3 |
| Moblin/View/Utils/CloseToolbarView.swift | app/src/main/java/com/moblin/android/view/utils/CloseToolbarView.kt | deepseek-flash | 5.2 |
| Moblin/View/Utils/CommandCopyView.swift | app/src/main/java/com/moblin/android/view/utils/CommandCopyView.kt | deepseek-flash | 5.9 |
| Moblin/View/Utils/ContextMenuDeleteButtonView.swift | app/src/main/java/com/moblin/android/view/utils/ContextMenuDeleteButtonView.kt | deepseek-flash | 16.5 |
| Moblin/View/Utils/ContextMenuDuplicateButtonView.swift | app/src/main/java/com/moblin/android/view/utils/ContextMenuDuplicateButtonView.kt | deepseek-flash | 3.3 |
| Moblin/View/Utils/CreateButtonView.swift | app/src/main/java/com/moblin/android/view/utils/CreateButtonView.kt | deepseek-flash | 3.6 |
| Moblin/View/Utils/DraggableItemPrefixView.swift | app/src/main/java/com/moblin/android/view/utils/DraggableItemPrefixView.kt | deepseek-flash | 2.9 |
| Moblin/View/Utils/EndAnchoredScrollView.swift | app/src/main/java/com/moblin/android/view/utils/EndAnchoredScrollView.kt | deepseek-flash | 15.6 |
| Moblin/View/Utils/FeatureVideoView.swift | app/src/main/java/com/moblin/android/view/utils/FeatureVideoView.kt | deepseek-flash | 25.5 |
| Moblin/View/Utils/FontPickerViews.swift | app/src/main/java/com/moblin/android/view/utils/FontPickerViews.kt | deepseek-flash | 58.0 |
| Moblin/View/Utils/FormFieldError.swift | app/src/main/java/com/moblin/android/view/utils/FormFieldError.kt | deepseek-flash | 2.9 |
| Moblin/View/Utils/HCenter.swift | app/src/main/java/com/moblin/android/view/utils/HCenter.kt | deepseek-flash | 11.1 |
| Moblin/View/Utils/IconAndTextView.swift | app/src/main/java/com/moblin/android/view/utils/IconAndTextView.kt | deepseek-flash | 24.9 |
| Moblin/View/Utils/InfoBannerView.swift | app/src/main/java/com/moblin/android/view/utils/InfoBannerView.kt | deepseek-flash | 5.5 |
| Moblin/View/Utils/MultiLineTextFieldView.swift | app/src/main/java/com/moblin/android/view/utils/MultiLineTextFieldView.kt | deepseek-flash | 18.7 |
| Moblin/View/Utils/OpenAiSettingsView.swift | app/src/main/java/com/moblin/android/view/utils/OpenAiSettingsView.kt | deepseek-flash | 14.4 |
| Moblin/View/Utils/QrCodeImageView.swift | app/src/main/java/com/moblin/android/view/utils/QrCodeImageView.kt | deepseek-flash | 11.1 |
| Moblin/View/Utils/RgbColorPickerView.swift | app/src/main/java/com/moblin/android/view/utils/RgbColorPickerView.kt | deepseek-flash | 12.3 |
| Moblin/View/Utils/ShareSheetView.swift | app/src/main/java/com/moblin/android/view/utils/ShareSheetView.kt | deepseek-flash | 3.3 |
| Moblin/View/Utils/SliderView.swift | app/src/main/java/com/moblin/android/view/utils/SliderView.kt | deepseek-flash | 2.7 |
| Moblin/View/Utils/StrokeModifier.swift | app/src/main/java/com/moblin/android/view/utils/StrokeModifier.kt | deepseek-flash | 43.3 |
| Moblin/View/Utils/SwipeLeftToDeleteButtonView.swift | app/src/main/java/com/moblin/android/view/utils/SwipeLeftToDeleteButtonView.kt | deepseek-flash | 2.9 |
| Moblin/View/Utils/SwipeLeftToDeleteHelpView.swift | app/src/main/java/com/moblin/android/view/utils/SwipeLeftToDeleteHelpView.kt | deepseek-flash | 1.9 |
| Moblin/View/Utils/SwipeLeftToDuplicateButtonView.swift | app/src/main/java/com/moblin/android/view/utils/SwipeLeftToDuplicateButtonView.kt | deepseek-flash | 3.9 |
| Moblin/View/Utils/SwipeLeftToDuplicateOrDeleteHelpView.swift | app/src/main/java/com/moblin/android/view/utils/SwipeLeftToDuplicateOrDeleteHelpView.kt | deepseek-flash | 3.0 |
| Moblin/View/Utils/SwipeLeftToRemoveHelpView.swift | app/src/main/java/com/moblin/android/view/utils/SwipeLeftToRemoveHelpView.kt | deepseek-flash | 3.3 |
| Moblin/View/Utils/TextEditNavigationView.swift | app/src/main/java/com/moblin/android/view/utils/TextEditNavigationView.kt | deepseek-flash | 36.7 |
| Moblin/View/Utils/TextEditView.swift | app/src/main/java/com/moblin/android/view/utils/TextEditView.kt | deepseek-flash | 37.4 |
| Moblin/View/Utils/TextItemView.swift | app/src/main/java/com/moblin/android/view/utils/TextItemView.kt | deepseek-flash | 5.4 |
| Moblin/View/Utils/TextValueView.swift | app/src/main/java/com/moblin/android/view/utils/TextValueView.kt | deepseek-flash | 4.0 |
| Moblin/View/Utils/TradingCardView.swift | app/src/main/java/com/moblin/android/view/utils/TradingCardView.kt | deepseek-flash | 5.8 |
| Moblin/View/Utils/UrlsView.swift | app/src/main/java/com/moblin/android/view/utils/UrlsView.kt | deepseek-flash | 49.5 |
| Moblin/View/Utils/VideoSourceRotationView.swift | app/src/main/java/com/moblin/android/view/utils/VideoSourceRotationView.kt | deepseek-flash | 5.3 |
| Moblin/View/WebBrowser/WebBrowserView.swift | app/src/main/java/com/moblin/android/view/webbrowser/WebBrowserView.kt | deepseek-flash | 102.1 |
| MoblinTests/Common/Various/ValidateSuite.swift | app/src/test/java/com/moblin/android/common/various/ValidateSuite.kt | deepseek-flash | 6.0 |
| MoblinTests/Moblin/Integrations/Dji/DjiDevice/DjiDeviceSuite.swift | app/src/test/java/com/moblin/android/integrations/dji/djidevice/DjiDeviceSuite.kt | deepseek-flash | 6.4 |
| MoblinTests/Moblin/Integrations/Emotes/EmotesSuite.swift | app/src/test/java/com/moblin/android/integrations/emotes/EmotesSuite.kt | deepseek-flash | 5.1 |
| MoblinTests/Moblin/Integrations/GoPro/GoProBleProtocolSuite.swift | app/src/test/java/com/moblin/android/integrations/gopro/GoProBleProtocolSuite.kt | deepseek-flash | 48.2 |
| MoblinTests/Moblin/Integrations/WorkoutDevice/WorkoutDeviceCrankCadenceSuite.swift | app/src/test/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceCrankCadenceSuite.kt | deepseek-flash | 10.1 |
| MoblinTests/Moblin/Integrations/WorkoutDevice/WorkoutDeviceCyclingPowerSuite.swift | app/src/test/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceCyclingPowerSuite.kt | deepseek-flash | 20.7 |
| MoblinTests/Moblin/Integrations/WorkoutDevice/WorkoutDeviceCyclingSpeedCadenceSuite.swift | app/src/test/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceCyclingSpeedCadenceSuite.kt | deepseek-flash | 50.9 |
| MoblinTests/Moblin/Media/AdaptiveBitrate/AdaptiveBitrateSuite.swift | app/src/test/java/com/moblin/android/media/adaptivebitrate/AdaptiveBitrateSuite.kt | deepseek-flash | 24.9 |
| MoblinTests/Moblin/Media/HaishinKit/Extension/VideoDimensionsSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/extension/VideoDimensionsSuite.kt | deepseek-flash | 11.1 |
| MoblinTests/Moblin/Media/HaishinKit/Media/Audio/AudioUnitSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/media/audio/AudioUnitSuite.kt | deepseek-flash | 10.2 |
| MoblinTests/Moblin/Media/HaishinKit/Media/Audio/BufferedAudioSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/media/audio/BufferedAudioSuite.kt | deepseek-flash | 32.5 |
| MoblinTests/Moblin/Media/HaishinKit/Media/DriftTrackerSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/media/DriftTrackerSuite.kt | deepseek-flash | 21.4 |
| MoblinTests/Moblin/Media/HaishinKit/Media/RecorderSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/media/RecorderSuite.kt | deepseek-flash | 78.6 |
| MoblinTests/Moblin/Media/HaishinKit/Media/Video/BufferedVideoSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/media/video/BufferedVideoSuite.kt | deepseek-flash | 11.6 |
| MoblinTests/Moblin/Media/HaishinKit/Media/Video/VideoColorSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/media/video/VideoColorSuite.kt | deepseek-flash | 25.6 |
| MoblinTests/Moblin/Media/HaishinKit/Mpeg/MpegTsReaderSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/mpeg/MpegTsReaderSuite.kt | deepseek-flash | 34.7 |
| MoblinTests/Moblin/Media/HaishinKit/Mpeg/MpegTsSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/mpeg/MpegTsSuite.kt | deepseek-flash | 16.0 |
| MoblinTests/Moblin/Media/HaishinKit/Mpeg/MpegTsTimecodeGeneratorSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/mpeg/MpegTsTimecodeGeneratorSuite.kt | deepseek-flash | 106.9 |
| MoblinTests/Moblin/Media/HaishinKit/Mpeg/NalUnitReaderSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/mpeg/NalUnitReaderSuite.kt | deepseek-flash | 25.5 |
| MoblinTests/Moblin/Media/HaishinKit/Mpeg/NalUnitSeiSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/mpeg/NalUnitSeiSuite.kt | deepseek-flash | 61.9 |
| MoblinTests/Moblin/Media/HaishinKit/Mpeg/NalUnitWriterSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/mpeg/NalUnitWriterSuite.kt | deepseek-flash | 13.7 |
| MoblinTests/Moblin/Media/HaishinKit/Mpeg/TSTimestampSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/mpeg/TSTimestampSuite.kt | deepseek-flash | 46.8 |
| MoblinTests/Moblin/Media/HaishinKit/Rist/RistSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rist/RistSuite.kt | deepseek-flash | 37.2 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/Amf/AmfSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/amf/AmfSuite.kt | deepseek-flash | 94.1 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpChunkSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/RtmpChunkSuite.kt | deepseek-flash | 39.5 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpHandshakeSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/RtmpHandshakeSuite.kt | deepseek-flash | 15.8 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpMediaSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/RtmpMediaSuite.kt | deepseek-flash | 72.4 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpMessageSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/RtmpMessageSuite.kt | deepseek-flash | 95.1 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpSocketSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/RtmpSocketSuite.kt | deepseek-flash | 7.2 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpStreamInfoSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/RtmpStreamInfoSuite.kt | deepseek-flash | 53.6 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpStreamSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/RtmpStreamSuite.kt | deepseek-flash | 90.9 |
| MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/rtmp/RtmpSuite.kt | deepseek-flash | 38.3 |
| MoblinTests/Moblin/Media/HaishinKit/Srt/SrtSenderSuite.swift | app/src/test/java/com/moblin/android/media/haishinkit/srt/SrtSenderSuite.kt | deepseek-flash | 61.2 |
| MoblinTests/Moblin/Media/HaishinKit/Util/Md5Suite.swift | app/src/test/java/com/moblin/android/media/haishinkit/util/Md5Suite.kt | deepseek-flash | 7.9 |
| MoblinTests/Moblin/Media/RtspClient/RtspClientSuite.swift | app/src/test/java/com/moblin/android/media/rtspclient/RtspClientSuite.kt | deepseek-flash | 8.9 |
| MoblinTests/Moblin/Media/Srtla/SrtSuite.swift | app/src/test/java/com/moblin/android/media/srtla/SrtSuite.kt | deepseek-flash | 8.3 |
| MoblinTests/Moblin/Media/WavSuite.swift | app/src/test/java/com/moblin/android/media/WavSuite.kt | deepseek-flash | 35.4 |
| MoblinTests/Moblin/Media/Webrtc/WebrtcIngestClientSuite.swift | app/src/test/java/com/moblin/android/media/webrtc/WebrtcIngestClientSuite.kt | deepseek-flash | 14.2 |
| MoblinTests/Moblin/Media/WrappingTimestampSuite.swift | app/src/test/java/com/moblin/android/media/WrappingTimestampSuite.kt | deepseek-flash | 15.1 |
| MoblinTests/Moblin/Moblink/MoblinkSuite.swift | app/src/test/java/com/moblin/android/moblink/MoblinkSuite.kt | deepseek-flash | 25.3 |
| MoblinTests/Moblin/Obs/ObsWebSocketServerMock.swift | app/src/test/java/com/moblin/android/obs/ObsWebSocketServerMock.kt | deepseek-flash | 93.1 |
| MoblinTests/Moblin/Obs/ObsWebSocketSuite.swift | app/src/test/java/com/moblin/android/obs/ObsWebSocketSuite.kt | deepseek-flash | 140.0 |
| MoblinTests/Moblin/RemoteControl/RemoteControlSuite.swift | app/src/test/java/com/moblin/android/remotecontrol/RemoteControlSuite.kt | deepseek-flash | 53.8 |
| MoblinTests/Moblin/StreamingPlatforms/Kick/KickChatSegmentsSuite.swift | app/src/test/java/com/moblin/android/streamingplatforms/kick/KickChatSegmentsSuite.kt | deepseek-flash | 5.5 |
| MoblinTests/Moblin/StreamingPlatforms/Twitch/CheermotesSuite.swift | app/src/test/java/com/moblin/android/streamingplatforms/twitch/CheermotesSuite.kt | deepseek-flash | 17.3 |
| MoblinTests/Moblin/StreamingPlatforms/Twitch/TwitchChatSegmentsSuite.swift | app/src/test/java/com/moblin/android/streamingplatforms/twitch/TwitchChatSegmentsSuite.kt | deepseek-flash | 10.3 |
| MoblinTests/Moblin/StreamingPlatforms/Twitch/TwitchChatSuite.swift | app/src/test/java/com/moblin/android/streamingplatforms/twitch/TwitchChatSuite.kt | deepseek-flash | 75.3 |
| MoblinTests/Moblin/StreamingPlatforms/Twitch/TwitchEventSubSuite.swift | app/src/test/java/com/moblin/android/streamingplatforms/twitch/TwitchEventSubSuite.kt | deepseek-flash | 52.3 |
| MoblinTests/Moblin/StreamingPlatforms/Twitch/TwitchRaidHistorySuite.swift | app/src/test/java/com/moblin/android/streamingplatforms/twitch/TwitchRaidHistorySuite.kt | deepseek-flash | 5.8 |
| MoblinTests/Moblin/StreamingPlatforms/YouTube/YouTubeLiveChatSuite.swift | app/src/test/java/com/moblin/android/streamingplatforms/youtube/YouTubeLiveChatSuite.kt | deepseek-flash | 11.7 |
| MoblinTests/Moblin/Various/ChatPostEmoteSuite.swift | app/src/test/java/com/moblin/android/various/ChatPostEmoteSuite.kt | deepseek-flash | 6.3 |
| MoblinTests/Moblin/Various/ChatPostTextSuite.swift | app/src/test/java/com/moblin/android/various/ChatPostTextSuite.kt | deepseek-flash | 16.2 |
| MoblinTests/Moblin/Various/MoblinSettingsUrlSuite.swift | app/src/test/java/com/moblin/android/various/MoblinSettingsUrlSuite.kt | deepseek-flash | 9.6 |
| MoblinTests/Moblin/Various/Model/Chat/ChatProviderSuite.swift | app/src/test/java/com/moblin/android/various/model/chat/ChatProviderSuite.kt | deepseek-flash | 4.5 |
| MoblinTests/Moblin/Various/Model/ModelControlBarSuite.swift | app/src/test/java/com/moblin/android/various/model/ModelControlBarSuite.kt | deepseek-flash | 6.2 |
| MoblinTests/Moblin/Various/Model/ModelMusicSuite.swift | app/src/test/java/com/moblin/android/various/model/ModelMusicSuite.kt | deepseek-flash | 11.9 |
| MoblinTests/Moblin/Various/Model/ModelWebBrowserSuite.swift | app/src/test/java/com/moblin/android/various/model/ModelWebBrowserSuite.kt | deepseek-flash | 12.5 |
| MoblinTests/Moblin/Various/Network/HttpClientSuite.swift | app/src/test/java/com/moblin/android/various/network/HttpClientSuite.kt | deepseek-flash | 22.8 |
| MoblinTests/Moblin/Various/Network/HttpProxyServerSuite.swift | app/src/test/java/com/moblin/android/various/network/HttpProxyServerSuite.kt | deepseek-flash | 17.9 |
| MoblinTests/Moblin/Various/Network/HttpServerSuite.swift | app/src/test/java/com/moblin/android/various/network/HttpServerSuite.kt | deepseek-flash | 19.4 |
| MoblinTests/Moblin/Various/Network/NetworkUtilsSuite.swift | app/src/test/java/com/moblin/android/various/network/NetworkUtilsSuite.kt | deepseek-flash | 31.4 |
| MoblinTests/Moblin/Various/Network/WebSocketClientSuite.swift | app/src/test/java/com/moblin/android/various/network/WebSocketClientSuite.kt | deepseek-flash | 50.2 |
| MoblinTests/Moblin/Various/Settings/SettingsGameControllerSuite.swift | app/src/test/java/com/moblin/android/various/settings/SettingsGameControllerSuite.kt | deepseek-flash | 12.7 |
| MoblinTests/Moblin/Various/Settings/SettingsMacrosSuite.swift | app/src/test/java/com/moblin/android/various/settings/SettingsMacrosSuite.kt | deepseek-flash | 14.1 |
| MoblinTests/Moblin/Various/Settings/SettingsMoblinkSuite.swift | app/src/test/java/com/moblin/android/various/settings/SettingsMoblinkSuite.kt | deepseek-flash | 5.0 |
| MoblinTests/Moblin/Various/Settings/SettingsStreamSuite.swift | app/src/test/java/com/moblin/android/various/settings/SettingsStreamSuite.kt | deepseek-flash | 16.8 |
| MoblinTests/Moblin/Various/Storages/ReplaysStorageSuite.swift | app/src/test/java/com/moblin/android/various/storages/ReplaysStorageSuite.kt | deepseek-flash | 5.5 |
| MoblinTests/Moblin/Various/Subtitles/SubtitlesSuite.swift | app/src/test/java/com/moblin/android/various/subtitles/SubtitlesSuite.kt | deepseek-flash | 24.2 |
| MoblinTests/Moblin/Various/Subtitles/TextAlignerSuite.swift | app/src/test/java/com/moblin/android/various/subtitles/TextAlignerSuite.kt | deepseek-flash | 4.8 |
| MoblinTests/Moblin/Various/Utils/CameraUtilsSuite.swift | app/src/test/java/com/moblin/android/various/utils/CameraUtilsSuite.kt | deepseek-flash | 25.1 |
| MoblinTests/Moblin/Various/Utils/CmTimeSuite.swift | app/src/test/java/com/moblin/android/various/utils/CmTimeSuite.kt | deepseek-flash | 44.9 |
| MoblinTests/Moblin/Various/Utils/UtilsSuite.swift | app/src/test/java/com/moblin/android/various/utils/UtilsSuite.kt | deepseek-flash | 15.0 |
| MoblinTests/Moblin/VideoEffects/LutEffectSuite.swift | app/src/test/java/com/moblin/android/videoeffects/LutEffectSuite.kt | deepseek-flash | 111.8 |
| MoblinTests/Moblin/VideoEffects/Text/TextEffectSuite.swift | app/src/test/java/com/moblin/android/videoeffects/text/TextEffectSuite.kt | deepseek-flash | 157.7 |
| MoblinTests/Moblin/View/Settings/Macros/MacrosSettingsViewSuite.swift | app/src/test/java/com/moblin/android/view/settings/macros/MacrosSettingsViewSuite.kt | deepseek-flash | 8.4 |
| MoblinTests/Moblin/View/Settings/SettingsSearchSuite.swift | app/src/test/java/com/moblin/android/view/settings/SettingsSearchSuite.kt | deepseek-flash | 9.7 |
| MoblinTests/TestUtils.swift | app/src/test/java/com/moblin/android/TestUtils.kt | deepseek-flash | 6.6 |
