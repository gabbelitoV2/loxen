# Port report

Generated 2026-12-12T10:21:49+00:00

## Summary

| tier | done | error | stale | pending | skipped |
|---|---|---|---|---|---|
| logic | 133 | 34 | 0 | 0 | 0 |
| platform | 46 | 13 | 0 | 0 | 0 |
| test | 76 | 23 | 0 | 0 | 0 |
| media | 104 | 57 | 0 | 0 | 0 |
| ui | 286 | 107 | 0 | 0 | 0 |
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

- Common/Various/CommonUtils.swift: 402 Insufficient Balance (request_id: e6bcc9d4-1734-4952-bfd6-3f20e4cff099) (path: /anthropic/v1/messages, type: billing_error)
- Common/Various/Validate.swift: 402 Insufficient Balance (request_id: 1be4631a-529b-4878-b307-05bebceef55e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/CatPrinter/CatPrinter.swift: 402 Insufficient Balance (request_id: f4f0b6c7-5fdc-4448-a13e-d11ad8b6050d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Dji/DjiDevice/DjiDevice.swift: 402 Insufficient Balance (request_id: 4c4e88f6-ce17-4ac8-ae03-0fd28d8451f9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Emotes/Seventv.swift: 402 Insufficient Balance (request_id: 1af6b859-f2dd-4bac-bce7-de09845334df) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/GoPro/GoProDevice.swift: 402 Insufficient Balance (request_id: cf51aee0-a2f6-49e3-8206-a6406eccf5c8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Tesla/TeslaVehicle.swift: 402 Insufficient Balance (request_id: 5d5c89e3-1b6d-4977-932f-9437348113b6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Codec/Audio/AudioEncoder.swift: 402 Insufficient Balance (request_id: 49bfdb42-01f3-461e-bfcb-37083e8da201) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Audio/AudioUnit.swift: 402 Insufficient Balance (request_id: 82bdd300-405b-4b15-b8e7-34f43ae15559) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/MacScreenCapture.swift: 402 Insufficient Balance (request_id: b6545c83-bd45-4f3a-b1d2-3a66921e51c9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/MacScreenCaptureTarget.swift: 402 Insufficient Balance (request_id: f6db8aee-141d-4ff0-9213-184aa17abdb9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Processor.swift: 402 Insufficient Balance (request_id: 275d11ee-7ed0-41c4-aec6-e001a3884db5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/BufferedVideo.swift: 402 Insufficient Balance (request_id: b191effc-3493-4ede-83f2-47909612b061) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoCaptureSession.swift: 402 Insufficient Balance (request_id: 66f5d3f2-3dba-4e8e-8fb8-f0db3a4923ae) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoEffect.swift: 402 Insufficient Balance (request_id: 9500149e-7cb6-43b3-892a-d77c4dcd0a8c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoEffectsProcessor.swift: 402 Insufficient Balance (request_id: e4647ef0-b582-41af-a11c-08fb32cfc6b4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoUnit.swift: 402 Insufficient Balance (request_id: 23ed4bbe-99d5-4ee3-9170-9999ee39d646) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnit.swift: 402 Insufficient Balance (request_id: 31a491c0-1970-4382-8f9f-dd601517a500) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnit.swift: 402 Insufficient Balance (request_id: b8acc89b-afab-44ae-8d26-2d3d42cf84e2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/MpegTsWriter.swift: 402 Insufficient Balance (request_id: 6f19e9e8-3b7a-4656-aaa6-e7de2af57371) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Util/ByteWriter.swift: 402 Insufficient Balance (request_id: b2535ce9-38c0-4f4e-9d6c-06d69669f17f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/MobcamIngestClient.swift: 402 Insufficient Balance (request_id: 6e56bc33-4129-4aac-8e78-1fe616b21183) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/MobcamStreamProtocol.swift: 402 Insufficient Balance (request_id: 7b4f1245-b2b9-4f62-aac1-544252b18e6e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/Usbmux.swift: 402 Insufficient Balance (request_id: 66325151-195e-4105-97be-07b1a5daea1c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServer.swift: 402 Insufficient Balance (request_id: 2a6207dc-f96f-4461-80d8-ede4d6c1d9cb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServerChunkStream.swift: 402 Insufficient Balance (request_id: ff3bf1a5-d72f-43d6-9109-4218ef0747dd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServerClient.swift: 402 Insufficient Balance (request_id: c7368d0a-a94f-4686-a435-bf6e0fa52de8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtspClient/RtspClient.swift: 402 Insufficient Balance (request_id: 83e38964-bc6f-41f9-a166-d76b3dc49703) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtspClient/RtspTransport.swift: 402 Insufficient Balance (request_id: 9341fabb-89cc-44e9-94d8-31f081c570ee) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/RemoteConnection.swift: 402 Insufficient Balance (request_id: 71250981-55e9-4622-919f-847ea1820c5e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/SrtAckDeduplicator.swift: 402 Insufficient Balance (request_id: a2bdb0d1-cd3a-4a2e-b4ed-954d86517371) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/SrtlaClient.swift: 402 Insufficient Balance (request_id: b211b35d-60d1-4b89-87c0-ec69ae2f5706) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Webrtc/WebrtcIngestClient.swift: 402 Insufficient Balance (request_id: a8bcde24-3cff-4dac-8ef8-2197ec727aff) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/MoblinApp.swift: 402 Insufficient Balance (request_id: 2feec79b-cac8-45bf-9d68-9231e0007d6a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Moblink/MoblinkStreamer.swift: 402 Insufficient Balance (request_id: 89d66019-481c-49d1-9ee8-d8c35a889cfb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Obs/ObsWebSocket.swift: 402 Insufficient Balance (request_id: 5bbc6930-8f94-4b20-a1e2-9866c4fbf645) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControl.swift: 402 Insufficient Balance (request_id: 7f1c6942-62ad-482b-a6dd-b7ce47575401) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlAssistant.swift: 402 Insufficient Balance (request_id: f720fb99-24da-4f28-9fee-fce1bca7aabc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlChatConfigValidation.swift: 402 Insufficient Balance (request_id: 7160fe75-2fab-448a-ad50-449bc2c90382) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlMacrosValidation.swift: 402 Insufficient Balance (request_id: 70a03fe7-d3b3-4b91-8a47-f5ced00fa2fd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlSceneConfigValidation.swift: 402 Insufficient Balance (request_id: 68bd5961-9264-4497-ae95-b368ca32dd13) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlStreamConfigValidation.swift: 402 Insufficient Balance (request_id: c2ca1143-a568-4bd6-ada5-b22114a8fd4c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlStreamer.swift: 402 Insufficient Balance (request_id: 900c95bb-c24f-47fa-9de4-463657badfa2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Doink/DoinkApi.swift: 402 Insufficient Balance (request_id: 9b156e24-33ba-40cd-a3f3-35bc2097765c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Doink/DoinkAuth.swift: 402 Insufficient Balance (request_id: 953d5d5c-b03d-4166-b36b-29f2492082ad) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/OpenStreamingPlatform/OpenStreamingPlatformChat.swift: 402 Insufficient Balance (request_id: a4034765-6bfc-4784-9250-aca1dca93a97) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/AnimatedImageSource.swift: 402 Insufficient Balance (request_id: 9ea36298-2e39-4f81-9ce3-132b477ba570) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/ChatBotCommand.swift: 402 Insufficient Balance (request_id: cb666490-f19b-45d3-9106-69ab066785c6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/FeatureVideos.swift: 402 Insufficient Balance (request_id: 36d7fbb4-f789-4b02-ab75-66125863255a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/MacUpdate.swift: 402 Insufficient Balance (request_id: 4c70ea58-26f7-4312-a58f-4db7bb4d472e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Media.swift: 402 Insufficient Balance (request_id: eb344587-76e0-4d2b-876b-9a7e6186ecef) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/MoblinSettingsUrl.swift: 402 Insufficient Balance (request_id: 10ee9579-ade4-4f0b-b2ce-645dd4d2be03) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/Model.swift: 402 Insufficient Balance (request_id: e03fba07-9303-477e-a78f-b849d00c7d0e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAppMode.swift: 402 Insufficient Balance (request_id: f987af0f-1b19-4e12-9bb5-d065d2fb3bcb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAudio.swift: 402 Insufficient Balance (request_id: 2ea2ea3c-fde5-464f-8a5e-19d00a901b2b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelBlackSharkCoolerDevice.swift: 402 Insufficient Balance (request_id: 56722585-4047-461e-9561-f4a030e8dcf0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelCamera.swift: 402 Insufficient Balance (request_id: 3c4a98d3-2102-4363-b738-937d1b317f67) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelChatBot.swift: 402 Insufficient Balance (request_id: c0dcd81b-356b-44ce-981f-961b1e83f23f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelDoink.swift: 402 Insufficient Balance (request_id: 969c97ae-88b1-465b-8fe1-be03650ebaf9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacGlobalHotkeys.swift: 402 Insufficient Balance (request_id: 03667919-4599-4ade-90a3-23002213e293) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacStatusItem.swift: 402 Insufficient Balance (request_id: 39ba1e04-3a73-41d2-a295-3a42f5fe8a3c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacUpdate.swift: 402 Insufficient Balance (request_id: 1635a101-2de9-4a03-9ff2-73bbcf60cdf5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacros.swift: 402 Insufficient Balance (request_id: b2bd2799-a6f1-4a84-99f2-b1b9b2c5a4ce) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMobcamClient.swift: 402 Insufficient Balance (request_id: 99af147d-406b-4e10-b754-092d1480abee) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMoblinCloud.swift: 402 Insufficient Balance (request_id: 3462e2ed-f09f-4d1f-ad61-654bb80ae91c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControl.swift: 402 Insufficient Balance (request_id: db6ce9ff-71d3-4246-a0ad-d4183d6c8507) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlChat.swift: 402 Insufficient Balance (request_id: cefc064b-6e70-4d9f-b54e-2142e0b0919d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlMacros.swift: 402 Insufficient Balance (request_id: 59f1b894-9e86-4501-a1f6-b699f13a9cc5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlScenes.swift: 402 Insufficient Balance (request_id: 962188a0-729d-48a4-844e-fd16001ddf82) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlSettingsUpdate.swift: 402 Insufficient Balance (request_id: f89e8cf1-48e3-4cc4-8d69-f1018d8cc5c6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlStreams.swift: 402 Insufficient Balance (request_id: bec738aa-8ebd-4192-bf36-907b3860a5ba) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelResolvedScene.swift: 402 Insufficient Balance (request_id: 497e88bb-4b95-4c8d-9810-b45abd752f73) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRtspClient.swift: 402 Insufficient Balance (request_id: fa59587f-d8b3-4c5d-b1b5-6c8886a36534) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelScene.swift: 402 Insufficient Balance (request_id: 8dba36de-d1e4-4d38-8ed1-cc2a63e60055) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSceneEditor.swift: 402 Insufficient Balance (request_id: 77ab4710-edb8-4cab-b001-9c6e7bdcb83e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelScreenCapture.swift: 402 Insufficient Balance (request_id: 81de0ea1-c903-4ad4-b6c4-b91945a45c33) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSettingsImportExport.swift: 402 Insufficient Balance (request_id: 182f26b1-11c6-44a5-aa5c-8e191e3b1024) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSettingsUrl.swift: 402 Insufficient Balance (request_id: e9b5a9ff-537d-4104-a600-bb9bc208ba40) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSrtClient.swift: 402 Insufficient Balance (request_id: e3bf3220-5a11-4beb-927e-aaa0cc5a598b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelStream.swift: 402 Insufficient Balance (request_id: b0a6f4cd-1dc9-401f-ac0c-830eeb669ce9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelStreamWizard.swift: 402 Insufficient Balance (request_id: bc7665b7-d4d4-476d-9eea-a159474251c3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelWhipServer.swift: 402 Insufficient Balance (request_id: 1384de3d-4097-4e36-bfe3-5e950a659aed) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/Settings.swift: 402 Insufficient Balance (request_id: e1b39b55-6b68-4d74-bbad-e6890d2c7f74) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsAudio.swift: 402 Insufficient Balance (request_id: d7bea0e5-f043-4b7e-a463-85d5d791a191) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsChat.swift: 402 Insufficient Balance (request_id: 9c080bb9-d521-4fc8-b1f8-81f56583f3e1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsIngests.swift: 402 Insufficient Balance (request_id: 3091dd43-012c-4ecb-99b0-eae51bfd0f47) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsKeyboard.swift: 402 Insufficient Balance (request_id: b650c2c3-feed-43f7-82f1-874a75acf115) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsMacros.swift: 402 Insufficient Balance (request_id: 139809c4-9a50-4d62-94c1-d4bef239c62f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsQuickButtons.swift: 402 Insufficient Balance (request_id: 7acf23df-8cfa-485f-b034-53b4d86d3c77) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsScene.swift: 402 Insufficient Balance (request_id: 0f39af31-130d-425a-aefb-9927d91e6698) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsScreenCapture.swift: 402 Insufficient Balance (request_id: 45fedefb-2242-4d8c-a384-974a0a9972e3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsStream.swift: 402 Insufficient Balance (request_id: e7d73dd5-8a82-4cf7-96e8-0cd18f87a52f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffect.swift: 402 Insufficient Balance (request_id: c43c9382-b510-4c0b-be91-ad8d0fab61d0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffectFace.swift: 402 Insufficient Balance (request_id: 08273fe3-a115-4990-9cd3-dc9871827e06) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffectMedia.swift: 402 Insufficient Balance (request_id: 23690254-1d95-4e90-9d5f-12d1dd391260) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Browser/BrowserEffect.swift: 402 Insufficient Balance (request_id: 8d0078c8-2b13-4c89-9f1b-7180e8ac94c4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ChatEffect.swift: 402 Insufficient Balance (request_id: 5b2fef53-3c18-485b-8d88-6d08ceb50bca) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/EffectUtils.swift: 402 Insufficient Balance (request_id: fa2f302a-4a7a-4794-92c7-a3a2a1a8aa92) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/PngTuberEffect.swift: 402 Insufficient Balance (request_id: 2a89f57c-019c-464b-89b9-c1ae3dde3ca8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/PomodoroTimerEffect.swift: 402 Insufficient Balance (request_id: 6be780c0-98d7-4ad8-8a4b-f837790ddc61) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ReactionEffect.swift: 402 Insufficient Balance (request_id: e5b59c47-6fa6-4811-a7e4-5985fbbdd76c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ReactionEffectDragon.swift: 402 Insufficient Balance (request_id: c8759ab9-266f-41bb-bf79-692ca9dafedb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Replay/ReplayEffect.swift: 402 Insufficient Balance (request_id: d580fe22-a6a1-43b0-82f8-6b7dd455ac68) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ShapeEffect.swift: 402 Insufficient Balance (request_id: 243c591a-0696-493f-b1ac-eb20749453ff) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VTuber/VTuberEffect.swift: 402 Insufficient Balance (request_id: c79a86e1-7093-4c3b-8915-c2e754bedc3f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VTuber/VTuberLive2DEffect.swift: 402 Insufficient Balance (request_id: 5a3244e7-a8d8-441e-a380-c3d39a542a39) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/WheelOfLuckEffect.swift: 402 Insufficient Balance (request_id: c859ef84-02f3-441d-8617-fe5d61ac38db) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/ControlBarLandscapeView.swift: 402 Insufficient Balance (request_id: 0ccba7b1-5def-45c2-91ca-b90f885087e5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/ControlBarPortraitView.swift: 402 Insufficient Balance (request_id: 5b86d3ac-15b0-4d14-bdea-fe42bbe7e6bc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonGoProView.swift: 402 Insufficient Balance (request_id: 260c2769-50ae-477f-b823-b663b779ed76) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonReactionsView.swift: 402 Insufficient Balance (request_id: 323cebcd-04e2-4bb9-8578-56c2608b0811) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonSceneWidgetsView.swift: 402 Insufficient Balance (request_id: d7d48573-fcb0-4d3e-867d-5fb793b1541b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonWidgetControlsView.swift: 402 Insufficient Balance (request_id: fdd233d0-b9f7-41a0-8f55-d19a85510e18) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorGeometry.swift: 402 Insufficient Balance (request_id: 9161c060-494f-436e-b979-8dabf086c021) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorView.swift: 402 Insufficient Balance (request_id: 042061d6-7a51-41f2-bd4e-83b2b065f800) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButtonsFilterView.swift: 402 Insufficient Balance (request_id: a4693a2e-940d-49c4-ad43-32293e705d74) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButtonsView.swift: 402 Insufficient Balance (request_id: 2b197d41-5fca-4384-9487-cf1b95226d0f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/MainView.swift: 402 Insufficient Balance (request_id: 2da8a054-f481-42d2-833a-136496c00e57) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/About/AboutSettingsView.swift: 402 Insufficient Balance (request_id: d1f8efbd-cc68-42c7-bed8-1e3b24c45490) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/About/AboutVersionHistorySettingsView.swift: 402 Insufficient Balance (request_id: 8852896c-42d3-470f-ae5d-b689a133efa4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 05303e61-e462-4aa3-a45e-40dd73e4fde0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDevicesSettingsView.swift: 402 Insufficient Balance (request_id: e6396a13-e1fd-4e6d-9464-733f2fd69578) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/CatPrinters/CatPrinterSettingsView.swift: 402 Insufficient Balance (request_id: a46f8843-8987-4ede-932d-70113291948c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/CatPrinters/CatPrintersSettingsView.swift: 402 Insufficient Balance (request_id: 79746f5b-4aba-46e9-9d13-3a81eb6008f2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatBotSettingsView.swift: 402 Insufficient Balance (request_id: 7abcacd0-e8ff-4993-93e0-0f6d74597648) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatNicknamesSettingsView.swift: 402 Insufficient Balance (request_id: b2782fc4-b64e-4ace-9a8e-67abc20b90c8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorStreamSettingsView.swift: 402 Insufficient Balance (request_id: f7295b32-64e0-47e0-9d8b-a2648c194144) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorStreamsSettingsView.swift: 402 Insufficient Balance (request_id: 61264c7c-3ff6-4026-a04a-cbf5f01ae4fb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Display/LocalOverlays/LocalOverlaysStatusSettingsView.swift: 402 Insufficient Balance (request_id: 5f22a132-d200-4ed4-870a-14aec57f8c6f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DjiDevices/DjiDeviceSettingsView.swift: 402 Insufficient Balance (request_id: b02b40aa-8a72-4ada-8efb-f30ee76e621e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DjiDevices/DjiDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 7010e90b-d811-4b33-8011-b382496886bd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/GoPro/GoProBleDeviceSettingsView.swift: 402 Insufficient Balance (request_id: b2e2476f-478f-406f-aa22-d690772f4052) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/GoPro/GoProSettingsView.swift: 402 Insufficient Balance (request_id: e101c50b-4831-4f40-b125-1400448f3bab) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/IngestsSettingsView.swift: 402 Insufficient Balance (request_id: 0f00bcf2-2c92-47df-85b0-e4d0841e106f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/MobcamClient/MobcamClientSettingsView.swift: 402 Insufficient Balance (request_id: e8a5d82d-0d6c-4a5a-8cba-c3391c52384a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/MobcamClient/MobcamClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: af3c08f1-5896-4986-a621-5ca05f497df0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RistServer/RistServerSettingsView.swift: 402 Insufficient Balance (request_id: 34776ad1-b32c-48e7-8c90-39862919c2c0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RistServer/RistServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 01cb3639-99f0-469c-8e5c-c7c9364d88ce) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtmpServer/RtmpServerSettingsView.swift: 402 Insufficient Balance (request_id: 4bb054c5-e65c-4a6a-8c19-694f15bba667) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtmpServer/RtmpServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: a72c2f6c-b879-4cf8-988f-363da32cd4bf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtspClient/RtspClientSettingsView.swift: 402 Insufficient Balance (request_id: 3fb51bf8-1365-4cc5-9eb8-5e3e428454f2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtspClient/RtspClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: a701d769-e5b3-489a-950a-b1aa5c49c48a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtClient/SrtClientSettingsView.swift: 402 Insufficient Balance (request_id: cbd454fb-b472-47d9-a926-f70d4bf076d6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtClient/SrtClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: 80d83ab3-820b-4b51-8105-0e3b993a7d4c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtlaServer/SrtlaServerSettingsView.swift: 402 Insufficient Balance (request_id: f38bace1-51cc-4d14-bca2-d0ec67bec24c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtlaServer/SrtlaServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 94f0727f-48ad-4389-b711-1b03d484e42c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhepClient/WhepClientSettingsView.swift: 402 Insufficient Balance (request_id: dcb0b9fe-b3b2-4813-b5af-42a311f3f280) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhipServer/WhipServerSettingsView.swift: 402 Insufficient Balance (request_id: 105fee97-3ccb-4ba4-9785-4795ed0c37f0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhipServer/WhipServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 7af0748e-c8aa-4d01-ac6e-284ea185a032) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Keyboard/KeyboardKeySettingsView.swift: 402 Insufficient Balance (request_id: e09e2d8a-46e1-429d-a935-4f32917337dd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Keyboard/KeyboardSettingsView.swift: 402 Insufficient Balance (request_id: 75d3a918-9b05-42a1-8af9-8f5d3c86e28f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SaveReset/SettingsResetView.swift: 402 Insufficient Balance (request_id: 1785f3a5-9834-496d-8f03-04104eba0887) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneSettingsView.swift: 402 Insufficient Balance (request_id: 61144458-e327-4720-af86-7c0719a5b6d4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneWidgetSettingsView.swift: 402 Insufficient Balance (request_id: 4f9de1f7-ba33-4af0-8fa8-b6a915e61986) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneWizardSettingsView.swift: 402 Insufficient Balance (request_id: cae8f544-8ea8-47f5-9fb5-57e0ea58cc91) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsChatBotSettingsView.swift: 402 Insufficient Balance (request_id: 207d80c8-5303-4118-b659-ac52638399d3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsImageSettingsView.swift: 402 Insufficient Balance (request_id: aa5c85d2-ac10-4964-b91c-41338c1c7381) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSettingsView.swift: 402 Insufficient Balance (request_id: 7f1c9ba5-70a5-4bde-b875-58b18ff59134) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSpeechToTextSettingsView.swift: 402 Insufficient Balance (request_id: 51e7c36e-d1c9-4c31-acd0-696b19324db3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Browser/WidgetBrowserSettingsView.swift: 402 Insufficient Balance (request_id: c090171b-0e26-49e9-ba40-7ef2440dcf83) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Chat/WidgetChatSettingsView.swift: 402 Insufficient Balance (request_id: 02a95a0c-db2f-4c74-8565-566b6be18b03) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Effects/ShapeEffectView.swift: 402 Insufficient Balance (request_id: 1d761950-3fee-40fc-b7fb-4c9a476aa540) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/PngTuber/WidgetPngTuberSettingsView.swift: 402 Insufficient Balance (request_id: f3420487-23a0-4724-a28c-bd4a152dd1b8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/PomodoroTimer/WidgetPomodoroTimerSettingsView.swift: 402 Insufficient Balance (request_id: 5a5c1bd4-125d-494e-96ba-6ffa43dc28b4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Scene/WidgetSceneSettingsView.swift: 402 Insufficient Balance (request_id: be9e9fbf-bc0a-4173-ba3d-e5b887b0cb52) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/VTuber/WidgetVTuberSettingsView.swift: 402 Insufficient Balance (request_id: 20e4d220-1378-465c-9af6-db045d74b7e8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/VideoSource/WidgetVideoSourceSettingsView.swift: 402 Insufficient Balance (request_id: 2f02e185-337c-476a-ae1e-a415857cb4db) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WheelOfLuck/WidgetWheelOfLuckSettingsView.swift: 402 Insufficient Balance (request_id: 71c3e824-e2c0-4c4c-b8e9-45f4bae7192d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WidgetSettingsView.swift: 402 Insufficient Balance (request_id: 963b78a9-b458-44e8-9869-d0d741e93fe7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WidgetWizardSettingsView.swift: 402 Insufficient Balance (request_id: 377db6f4-93cc-492b-a426-9b2f16c5cb26) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardPngTuberSettingsView.swift: 402 Insufficient Balance (request_id: 983346ca-102a-4ea5-9f3c-cbb38b615a90) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardSceneSettingsView.swift: 402 Insufficient Balance (request_id: 582d4576-b667-4867-bb46-60b81db34d37) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardVTuberSettingsView.swift: 402 Insufficient Balance (request_id: a129b09f-3ee9-4c6c-a0e1-96b70c4d2b6d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardVideoSourceSettingsView.swift: 402 Insufficient Balance (request_id: 44e1cd9a-edc0-411f-8a1f-a0c6f7162fd4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ScreenCapture/ScreenCaptureSettingsView.swift: 402 Insufficient Balance (request_id: 42e0cea6-d538-4319-bb52-0c4a6d755b46) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ScreenCapture/ScreenCapturesSettingsView.swift: 402 Insufficient Balance (request_id: d3d9e54e-c299-4898-947f-80a5347cca72) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SettingsSearchView.swift: 402 Insufficient Balance (request_id: bfbb6797-2995-4f39-b018-1b714032a493) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SettingsView.swift: 402 Insufficient Balance (request_id: 0b79c43b-292c-4d75-b543-1c7e5fb082a8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Store/StoreSettingsView.swift: 402 Insufficient Balance (request_id: 0a14bf0c-856c-41bd-8e9e-27d339dd71b9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Doink/StreamDoinkSettingsView.swift: 402 Insufficient Balance (request_id: 704fe68a-7c2a-4561-9be5-b8b312cb4318) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/MultiStreaming/StreamMultiStreamingSettingsView.swift: 402 Insufficient Balance (request_id: 651c6175-676a-4edc-9c67-582f51a1f720) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Replay/StreamReplaySettingsView.swift: 402 Insufficient Balance (request_id: be0fb370-e5ef-4f12-b85f-3f42040c0a29) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Srt/StreamSrtSettingsView.swift: 402 Insufficient Balance (request_id: d0d0c44b-c47b-4b23-a88b-67f8ccba080a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/StreamSettingsView.swift: 402 Insufficient Balance (request_id: 958ef223-d764-44ea-9506-f2c3c2349700) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/StreamWizardSettingsView.swift: 402 Insufficient Balance (request_id: a058cfdd-f18d-4455-b59b-5fbdb31c286f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Url/StreamUrlSettingsView.swift: 402 Insufficient Balance (request_id: 19f5864a-b689-4940-ba64-ccb80110d7f3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupDirectSettingsView.swift: 402 Insufficient Balance (request_id: 250e6b6f-291a-4f07-a099-c175d9ef2be1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupDoinkTargetsSettingsView.swift: 402 Insufficient Balance (request_id: 9e297696-551c-422d-a95b-6a92e6b33b1a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupSettingsView.swift: 402 Insufficient Balance (request_id: 619e107d-20b3-4455-a18a-548e4e982b60) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardDoinkSettingsView.swift: 402 Insufficient Balance (request_id: 5e067006-7f99-43fc-be72-fc9a5ec2d63d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/WorkoutDevices/WorkoutDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 930c28be-7223-4536-adaf-1184d937623b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/WorkoutDevices/WorkoutDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 326e7344-a486-499e-b2bc-8f79ec5af1aa) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/ReplayView.swift: 402 Insufficient Balance (request_id: db114ab1-3725-41f8-ad22-1b762b8e2b50) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/VideoPreviewView.swift: 402 Insufficient Balance (request_id: f0d741e5-dcea-49a0-8f50-e9eedbd9f433) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/StreamOverlayChatView.swift: 402 Insufficient Balance (request_id: e638fb9f-2df9-4828-9a44-70a0f2296816) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/StreamView.swift: 402 Insufficient Balance (request_id: 495ab4da-b374-4bc6-825e-77cde32ff2c4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/AnimatedImageView.swift: 402 Insufficient Balance (request_id: 691ee91c-b7f9-4760-a71e-61845fdb162d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/BannersView.swift: 402 Insufficient Balance (request_id: b6644f23-3144-4f72-a4f1-42e0b9bcec39) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ButtonView.swift: 402 Insufficient Balance (request_id: 437f1096-2eff-41ac-976e-83977f3f9c18) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ChatLineView.swift: 402 Insufficient Balance (request_id: 3f9c01e3-f23c-4549-b104-b0a14f1de66f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/CreateNameSectionView.swift: 402 Insufficient Balance (request_id: 0cc84337-a100-4565-87c4-d7ec482dfe92) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/CreateNameUrlSheetView.swift: 402 Insufficient Balance (request_id: 08198e69-d317-4404-a9b7-0638513c938b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/EmotesPlayer.swift: 402 Insufficient Balance (request_id: 70fa04ee-b614-4f6a-a3a0-cb117d8130cd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/InlinePickerView.swift: 402 Insufficient Balance (request_id: ef36dd8f-acc1-4bb6-95b5-1869a985b289) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/NameEditView.swift: 402 Insufficient Balance (request_id: 2ce5987d-23ec-4b40-a308-564bec8d88cf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/PositionEditView.swift: 402 Insufficient Balance (request_id: 037893f8-fd6c-4049-aac8-cb11d0159cd5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ShortcutView.swift: 402 Insufficient Balance (request_id: 2bd2fe27-74bd-494e-9dc0-23691cf0aa6b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/SizeEditView.swift: 402 Insufficient Balance (request_id: a4066a70-8972-4aee-9279-43bfd89063ee) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ValueEditView.swift: 402 Insufficient Balance (request_id: 86c36228-d2b9-463b-b64c-e3f00c27b98d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/VoicesView.swift: 402 Insufficient Balance (request_id: b3d5356c-9b3e-4011-87a2-4648d1138bda) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/WiFiSsidEditView.swift: 402 Insufficient Balance (request_id: 441a067e-d174-41c6-a334-bb7eb04e646e) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Codec/Audio/AudioEncoderSuite.swift: 402 Insufficient Balance (request_id: a9f8f233-44dd-4737-92a2-40f8afde521a) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpTestUtils.swift: 402 Insufficient Balance (request_id: 92334608-6578-457b-9fd7-fb7474d28240) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/MobcamStream/MobcamStreamSuite.swift: 402 Insufficient Balance (request_id: dc2b2446-02ea-4b17-96ce-225910b28f1d) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/MobcamStream/UsbmuxSuite.swift: 402 Insufficient Balance (request_id: 89d3ace6-0944-4d1f-8522-3d4fd56d0ada) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/Srtla/SrtAckDeduplicatorSuite.swift: 402 Insufficient Balance (request_id: 587c7b4b-b70f-491e-aae7-139470380118) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlChatConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 0c186634-58a9-4774-9e79-2137fce191cf) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlMacrosValidationSuite.swift: 402 Insufficient Balance (request_id: e5740266-3f3b-4300-993b-c7b7ba961865) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlSceneConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 80d80183-2b9a-404c-b84d-650e389c6403) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlStreamConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 07c6d33c-d3f1-45ba-b896-6ac94ff7d07b) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/ChatBotCommandSuite.swift: 402 Insufficient Balance (request_id: 72d815bc-c845-4041-a78d-482c9f2bf0d9) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/MacUpdateSuite.swift: 402 Insufficient Balance (request_id: 1ba374b8-cd35-46f5-9f57-83d425ea4b0d) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/MoblinSettingsUrlSuite.swift: 402 Insufficient Balance (request_id: e7227675-851d-47f7-8b75-4e66bab8a9a7) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Model/SceneResolverSuite.swift: 402 Insufficient Balance (request_id: 552d32cd-244d-4ef8-88f7-7c5411ad5861) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSceneWidgetSuite.swift: 402 Insufficient Balance (request_id: 38c0d8d0-58f8-4ef5-86bb-82775e293d99) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsScreenCaptureSuite.swift: 402 Insufficient Balance (request_id: 30bce330-6ae0-4901-b2f0-9d18e0455ad8) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSecretsSuite.swift: 402 Insufficient Balance (request_id: ac033a39-562a-4991-80c8-5e62ddf5704f) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSuite.swift: 402 Insufficient Balance (request_id: 1c1a0857-9282-48ab-b464-889eb8172803) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsWidgetQuickButtonControlsSuite.swift: 402 Insufficient Balance (request_id: 9ee1eb84-142b-4b21-9df8-f1cc3c1fc9b1) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Utils/ChatLineViewSuite.swift: 402 Insufficient Balance (request_id: 5d007473-b317-4fe1-91bf-a96222208c58) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/ChatEffectSuite.swift: 402 Insufficient Balance (request_id: 7bca196f-234e-4034-ba1c-c432ac22b8ee) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/EffectUtilsSuite.swift: 402 Insufficient Balance (request_id: 6087f9cb-cf9d-4e49-910a-ad047b25a83d) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/PngTuberEffectSuite.swift: 402 Insufficient Balance (request_id: 95b7dd0d-ba98-4234-a209-d3bbe80007cb) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorGeometrySuite.swift: 402 Insufficient Balance (request_id: 8995878d-0aab-489c-9314-91c5b5f0d1ff) (path: /anthropic/v1/messages, type: billing_error)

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
