# Port report

Generated 2026-12-20T05:12:57+00:00

## Summary

| tier | done | error | stale | pending | skipped |
|---|---|---|---|---|---|
| logic | 115 | 53 | 0 | 0 | 0 |
| platform | 38 | 21 | 0 | 0 | 0 |
| test | 76 | 29 | 0 | 0 | 0 |
| media | 86 | 80 | 0 | 0 | 0 |
| ui | 247 | 153 | 0 | 0 | 0 |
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

- Common/Various/CommonUtils.swift: 402 Insufficient Balance (request_id: c7980b44-8137-4540-8f66-19f80bde1497) (path: /anthropic/v1/messages, type: billing_error)
- Common/Various/Validate.swift: 402 Insufficient Balance (request_id: ad29a610-ee06-471c-8ab3-471c827de016) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/BlackSharkCooler/BlackSharkCoolerDevice.swift: 402 Insufficient Balance (request_id: a92bdf3a-1586-4b0b-98c2-6b2705452feb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/CatPrinter/CatPrinter.swift: 402 Insufficient Balance (request_id: bad0f3ea-866c-44bd-b565-be2ae4ab92bb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Dji/DjiDevice/DjiDevice.swift: 402 Insufficient Balance (request_id: caa25623-9a89-4f55-9b30-3a771296013a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Dji/DjiDevice/DjiDeviceMessage.swift: 402 Insufficient Balance (request_id: e50090fa-3013-41ab-aaba-dc6aa0c68f94) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Dji/DjiDevice/DjiDeviceModel.swift: 402 Insufficient Balance (request_id: c19cc2af-c6c8-49f5-9b21-62b84b282765) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/ElevenLabs/ElevenLabs.swift: 402 Insufficient Balance (request_id: 0a3505be-0069-440d-852f-ce7fba5ddb91) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Emotes/Seventv.swift: 402 Insufficient Balance (request_id: 2a60fa6b-9e1f-43f0-8a97-ed84c540ecc4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/GoPro/GoProBleProtocol.swift: 402 Insufficient Balance (request_id: 31830ceb-f1be-44bc-ae33-bea01fa87bbb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/GoPro/GoProDevice.swift: 402 Insufficient Balance (request_id: 795ed3ed-09cb-4c1b-8d35-4c7ca9bacda6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Tesla/TeslaVehicle.swift: 402 Insufficient Balance (request_id: 39ac718b-c0e5-4454-91cd-61382535674e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/TtsMonster/TtsMonster.swift: 402 Insufficient Balance (request_id: 2644e8f0-3f1a-4158-b237-85e4bf30e462) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/WorkoutDevice/WorkoutDeviceCyclingPower.swift: 402 Insufficient Balance (request_id: cc23b2d7-43c6-40cf-a64e-0765be04877b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/AdaptiveBitrate/AdaptiveBitrate.swift: 402 Insufficient Balance (request_id: abc4d6e5-eedc-47e8-801f-476a1474b423) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Codec/Audio/AudioEncoder.swift: 402 Insufficient Balance (request_id: 02260f31-a8f5-4bc7-938c-dbb3ba93b37e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Codec/Video/VideoEncoderSettings.swift: 402 Insufficient Balance (request_id: 5a77387f-2cf7-47a1-bb1b-5ec2de8f614f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Extension/VTDecompressionSession+Extension.swift: 402 Insufficient Balance (request_id: 7c3d0f99-5e4d-4e8d-b872-1609e68f9346) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Audio/AudioMixer.swift: 402 Insufficient Balance (request_id: 43f5d865-2063-4251-8407-779d8727285a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Audio/AudioMixerBufferedInput.swift: 402 Insufficient Balance (request_id: 3af58d6c-b6c9-449e-9fe4-e89c97dc39f3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Audio/AudioMixerDsp.swift: 402 Insufficient Balance (request_id: 3f18938f-82e9-4b87-b32f-4d0298b639c7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Audio/AudioMixerInput.swift: 402 Insufficient Balance (request_id: 9253e78c-6edd-4938-ae4d-99ca11920e61) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Audio/AudioUnit.swift: 402 Insufficient Balance (request_id: b4eca469-c667-4591-8eab-aa89e9130b96) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/MacScreenCapture.swift: 402 Insufficient Balance (request_id: 634145ce-1501-4f59-a874-a1f68c300e79) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/MacScreenCaptureTarget.swift: 402 Insufficient Balance (request_id: 908a45e0-b9d7-4c8c-811e-a3058199e503) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Processor.swift: 402 Insufficient Balance (request_id: 9a6de821-3186-4f11-9ed1-6888aa9fc691) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/BufferedVideo.swift: 402 Insufficient Balance (request_id: 0b4be55e-43d8-4277-954f-2e0cfb5056b8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/PreviewView.swift: 402 Insufficient Balance (request_id: d6c21569-507d-425b-a283-95a3d1bbf383) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoCaptureSession.swift: 402 Insufficient Balance (request_id: 25ca607c-3a9f-47be-8377-47502ba2b6d6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoEffect.swift: 402 Insufficient Balance (request_id: 83085b1b-ca1e-4a20-951d-8d36382d38aa) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoEffectsProcessor.swift: 402 Insufficient Balance (request_id: a2182567-29a5-4dba-ad57-79ccea72449d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoUnit.swift: 402 Insufficient Balance (request_id: d26242ee-d95a-42bf-a1fd-cb08a623294b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Adts.swift: 402 Insufficient Balance (request_id: 7a6b852a-cb88-4074-9fc7-2c989057e1d6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnit.swift: 402 Insufficient Balance (request_id: 964bdc4b-2ce4-48d5-ae97-1e60ee36e7b5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Avc/MpegTsVideoConfigAvc.swift: 402 Insufficient Balance (request_id: 680b7f0e-aeda-4985-820f-098a2a7c9f03) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnit.swift: 402 Insufficient Balance (request_id: 6fe92ff0-8d39-49b5-841c-828842803c1c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/MpegTsAudioConfig.swift: 402 Insufficient Balance (request_id: 10bc2911-82d8-4c58-a73e-d409107ceaaf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/MpegTsPacketizedElementaryStream.swift: 402 Insufficient Balance (request_id: b6f385b7-1322-4851-881e-a9058679875a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/MpegTsWriter.swift: 402 Insufficient Balance (request_id: e31e780a-5928-4a0a-851b-df5a1bc89658) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Rist/RistStream.swift: 402 Insufficient Balance (request_id: b0b134eb-7dd8-4882-8786-2659491e40e2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Srt/SrtSender.swift: 402 Insufficient Balance (request_id: dd40a66f-867c-40b4-aadd-d90e10ddd68b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Srt/SrtSocketOption.swift: 402 Insufficient Balance (request_id: 5bc2ade7-2cf0-418c-bf2b-fb38dca0e5d2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Srt/SrtStreamOfficial.swift: 402 Insufficient Balance (request_id: 90575008-0d7f-4385-ab97-0363366988aa) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Util/ByteReader.swift: 402 Insufficient Balance (request_id: 6fa10680-7430-4fea-9886-8fcf0a8200c2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Util/ByteWriter.swift: 402 Insufficient Balance (request_id: 9f433eb6-3580-4f2a-877e-2def29dae7d0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Whip/WhipStream.swift: 402 Insufficient Balance (request_id: 2f632270-0968-44aa-a155-39d68704a33c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/MobcamIngestClient.swift: 402 Insufficient Balance (request_id: d20b1432-f3bb-4616-9a93-afa4b5200556) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/MobcamStreamProtocol.swift: 402 Insufficient Balance (request_id: b98dbe99-ec93-41a9-a156-f22befab0ef8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/Usbmux.swift: 402 Insufficient Balance (request_id: 123e533d-e2b5-41a3-b5a5-bac29d8ef0e7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServer.swift: 402 Insufficient Balance (request_id: d10ab154-fd91-4ce4-9a7a-be5934133726) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServerChunkStream.swift: 402 Insufficient Balance (request_id: 3554164a-d5cd-4bbd-8b74-9c754ee9d504) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServerClient.swift: 402 Insufficient Balance (request_id: 4af277af-e0ab-4d8d-a9a9-5d440e162b8c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtspClient/RtspClient.swift: 402 Insufficient Balance (request_id: e1900bfc-78d2-4e8a-8335-aff7518f2037) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtspClient/RtspTransport.swift: 402 Insufficient Balance (request_id: 921a8ce5-a4a3-485b-bacb-4e8f6003616d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/RemoteConnection.swift: 402 Insufficient Balance (request_id: 19a1ca66-9b2c-4fb8-8d0b-649d3d23db29) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/SrtAckDeduplicator.swift: 402 Insufficient Balance (request_id: 8a7817d7-bd7b-4b2a-a5e0-72032042c1cc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/SrtlaClient.swift: 402 Insufficient Balance (request_id: a9ecee95-6426-496e-8042-389c91bda8d4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Webrtc/WebrtcCommon.swift: 402 Insufficient Balance (request_id: 47208e08-076f-455a-8691-bddefdaa08cf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Webrtc/WebrtcIngestClient.swift: 402 Insufficient Balance (request_id: 63d20f8f-e249-4abd-8c9b-2816194067ed) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/MoblinApp.swift: 402 Insufficient Balance (request_id: 7a933b78-fc4b-4d4d-9b2a-b53e7f6af993) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Moblink/MoblinkStreamer.swift: 402 Insufficient Balance (request_id: d21bb479-d59f-4d2c-a2dd-ace6db530408) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Obs/ObsWebSocket.swift: 402 Insufficient Balance (request_id: 99d53e66-3582-4ce8-a263-280ea748116f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControl.swift: 402 Insufficient Balance (request_id: 74c68666-baa0-422d-bced-8ec14189d3a4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlAssistant.swift: 402 Insufficient Balance (request_id: 17e0fd37-cc45-4fb6-a708-f43021345114) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlChatConfigValidation.swift: 402 Insufficient Balance (request_id: 5e65a941-a783-4204-b08f-b804e9d78e62) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlMacrosValidation.swift: 402 Insufficient Balance (request_id: 3ce829ce-1f83-4d25-b0dd-5b41bda64035) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlSceneConfigValidation.swift: 402 Insufficient Balance (request_id: 92c140e0-c130-4f13-b219-fcb788244d8a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlStreamConfigValidation.swift: 402 Insufficient Balance (request_id: c3514dc5-30e1-4e63-9e7f-bda64175c035) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlStreamer.swift: 402 Insufficient Balance (request_id: 3d4c9a79-5baa-4a17-a83c-cd349b984273) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Doink/DoinkApi.swift: 402 Insufficient Balance (request_id: 8654a26a-5f9a-4ce0-931f-96c127687e3d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Doink/DoinkAuth.swift: 402 Insufficient Balance (request_id: 332e1bc0-9f8b-4f3b-93bd-42e417a2fd95) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Kick/KickApi.swift: 402 Insufficient Balance (request_id: c95aea04-c6f9-40d5-82e7-c50436a921f0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Kick/KickPusher.swift: 402 Insufficient Balance (request_id: dd83c5a8-7bea-4de2-97c6-313a58a0a7ea) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/OpenStreamingPlatform/OpenStreamingPlatformChat.swift: 402 Insufficient Balance (request_id: 8048a837-19d7-4182-ab6a-54281aad9f64) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Twitch/TwitchApi.swift: 402 Insufficient Balance (request_id: 5f0e84be-eb2e-42b7-94ba-c57e3901aa0f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Twitch/TwitchChat.swift: 402 Insufficient Balance (request_id: 1273c63c-ee8b-473f-8f9f-08e241954e5c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/YouTube/YouTubeApi.swift: 402 Insufficient Balance (request_id: 16e93139-ca37-4325-a44e-15d8d8e004e7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/AnimatedImageSource.swift: 402 Insufficient Balance (request_id: 25e04235-8c88-4e1d-b7ae-62c111929a4a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/ChatBotCommand.swift: 402 Insufficient Balance (request_id: e26d1c1a-863e-458c-b6f3-91658acb8396) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/ChatTextToSpeech.swift: 402 Insufficient Balance (request_id: a4e9aa86-de2f-497c-84f5-1f920025c609) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/FeatureVideos.swift: 402 Insufficient Balance (request_id: 71a9a8a4-005d-481c-be6e-513f3a0e8a54) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/MacUpdate.swift: 402 Insufficient Balance (request_id: c023856a-0daf-48cc-91a9-7cf6c0cc1c9c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Managers/WeatherManager.swift: 402 Insufficient Balance (request_id: bc0b180e-18a9-464f-93dd-87c5507eef0a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Media.swift: 402 Insufficient Balance (request_id: f9713a31-f22c-4b8c-9c7f-2ba7596100a3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/MoblinSettingsUrl.swift: 402 Insufficient Balance (request_id: 69a5dbe0-c3d9-43d1-8943-112c62e23a61) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/Chat/ChatProvider.swift: 402 Insufficient Balance (request_id: b3ccdec6-3cda-468a-a82a-25ce975a4b0c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/Model.swift: 402 Insufficient Balance (request_id: fa57aaab-ae4b-4205-91bd-75cf00db5e0a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAppMode.swift: 402 Insufficient Balance (request_id: c05d25b0-7881-46b3-9eef-6d8fb8154cfd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAudio.swift: 402 Insufficient Balance (request_id: 3d0e8a12-e32b-4a97-813a-bb26c559f4c6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAudioMixer.swift: 402 Insufficient Balance (request_id: 76cf19a0-42e4-4f6c-8b31-0ca19717d470) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelBlackSharkCoolerDevice.swift: 402 Insufficient Balance (request_id: 40998c4a-ef37-46e2-b777-59db03cbd264) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelCamera.swift: 402 Insufficient Balance (request_id: a39c10de-b978-4dad-aa11-488c6d4a46e6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelCatPrinters.swift: 402 Insufficient Balance (request_id: e247ca96-5627-4150-a655-54d4b6d6c561) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelChat.swift: 402 Insufficient Balance (request_id: ed939ba2-af17-4618-8f6e-606023edb84a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelChatBot.swift: 402 Insufficient Balance (request_id: fe61ff84-b02d-4c5f-9e40-624e9629f30b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelDoink.swift: 402 Insufficient Balance (request_id: 682a05e0-feb5-45eb-9927-2709b03e61d3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelLocation.swift: 402 Insufficient Balance (request_id: b92f18f2-a342-4e7a-81d9-58ddc76db67e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacGlobalHotkeys.swift: 402 Insufficient Balance (request_id: a4350191-3251-456a-a9ea-8597a95a9bca) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacStatusItem.swift: 402 Insufficient Balance (request_id: 538beee5-6435-47cc-b8c7-dc978dabd9a7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacUpdate.swift: 402 Insufficient Balance (request_id: 6fe54aa9-6e79-453c-98c0-27d7621cef01) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacros.swift: 402 Insufficient Balance (request_id: dfbfacf3-d6ff-4d43-a9ba-1799efe0e182) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMediaPlayer.swift: 402 Insufficient Balance (request_id: 1308bb11-557d-49d8-acca-97aae0ade479) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMobcamClient.swift: 402 Insufficient Balance (request_id: b0cb30e8-f322-409b-a314-3d674123441a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMoblinCloud.swift: 402 Insufficient Balance (request_id: f617339d-ef56-4982-9c9f-d36fbed29217) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMoblink.swift: 402 Insufficient Balance (request_id: 82e634e1-dfc0-4135-8e89-6beb4839643c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelObs.swift: 402 Insufficient Balance (request_id: 059d82b7-b293-4970-ab8e-bd730dfb7e79) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRecording.swift: 402 Insufficient Balance (request_id: 401ff8ef-f7c6-489f-89d2-c1aa4f25456b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControl.swift: 402 Insufficient Balance (request_id: 21fb7864-1e54-4da6-8c08-46a5ded32ab5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlChat.swift: 402 Insufficient Balance (request_id: 9e2f6fbf-f917-49ac-8bb0-5f07de75aa7b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlMacros.swift: 402 Insufficient Balance (request_id: 15a58695-0667-4e2f-a2aa-d898a6e60588) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlScenes.swift: 402 Insufficient Balance (request_id: cd38c99d-733d-4379-a2f1-5724699590ea) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlSettingsUpdate.swift: 402 Insufficient Balance (request_id: 23e34be9-fb7e-48a2-9c0b-11c4c45f3ef3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlStreams.swift: 402 Insufficient Balance (request_id: 0c46ff2c-9306-43d1-ae6f-2f0ecda09c37) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelResolvedScene.swift: 402 Insufficient Balance (request_id: 61faa1ec-8ff7-4ebc-8165-c50bceaa95a8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRtmpServer.swift: 402 Insufficient Balance (request_id: e526a2b9-2bb7-4372-beb1-55d4f217f63a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRtspClient.swift: 402 Insufficient Balance (request_id: 8953a8c5-aa05-45b9-8939-0516ec46fdfc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelScene.swift: 402 Insufficient Balance (request_id: afcf7184-4f20-4852-9b7f-a2d59dce28a2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSceneEditor.swift: 402 Insufficient Balance (request_id: 50d61a13-2416-4142-b76e-29f85ba19974) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelScreenCapture.swift: 402 Insufficient Balance (request_id: e77468f4-7ea9-41d7-9c39-1ac300b7bba7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSettingsImportExport.swift: 402 Insufficient Balance (request_id: bb482de1-b395-4992-b4b5-c90515f25afc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSettingsUrl.swift: 402 Insufficient Balance (request_id: 39fcf79c-309d-401d-ae6b-0f608c6ae855) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSrtClient.swift: 402 Insufficient Balance (request_id: 03b7aff8-f453-4069-8a45-35d902bbbddc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelStream.swift: 402 Insufficient Balance (request_id: 62897fe7-0315-4e29-ab22-faaf5164ede3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelStreamWizard.swift: 402 Insufficient Balance (request_id: adbad280-8239-4fed-80fc-fce3eab6b45d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelTwitch.swift: 402 Insufficient Balance (request_id: 43bf3b94-88b4-4c08-b59c-b227fa0d2bba) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelWebBrowser.swift: 402 Insufficient Balance (request_id: 71f09bd8-09f7-4873-9159-1e712bbb1e57) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelWhipServer.swift: 402 Insufficient Balance (request_id: abeabcd7-b208-4d82-8d45-59f61c668cfb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelWorkoutDevice.swift: 402 Insufficient Balance (request_id: 072f58f7-5664-4309-8fa5-bdfb7bcf0552) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/Settings.swift: 402 Insufficient Balance (request_id: 447283ff-1dbf-49a7-bb87-b79ffac736e2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsAudio.swift: 402 Insufficient Balance (request_id: 45e6d784-d222-4a08-8be2-c3f1c636768c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsChat.swift: 402 Insufficient Balance (request_id: f961de7c-9554-4dbe-9656-157c3c762fcd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsDebug.swift: 402 Insufficient Balance (request_id: 9c59465d-0d8d-49d4-9bd2-79be9d4f4f2c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsGimbal.swift: 402 Insufficient Balance (request_id: 687fbf23-6bc3-4069-a6f7-fc6778a0b912) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsIngests.swift: 402 Insufficient Balance (request_id: 4e6a9a11-dc45-4532-91b5-096137cc3126) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsKeyboard.swift: 402 Insufficient Balance (request_id: 7d642e90-c389-4b5c-bac1-3c826bb7b95b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsMacros.swift: 402 Insufficient Balance (request_id: b5359453-7945-4c12-a044-18d3fcedecb6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsQuickButtons.swift: 402 Insufficient Balance (request_id: e61f90e0-c817-4da8-bac9-704ac352e5ba) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsRemoteControl.swift: 402 Insufficient Balance (request_id: d538dd5b-0de5-468c-bd86-efda7280f5c9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsScene.swift: 402 Insufficient Balance (request_id: 94d4b1a7-0154-484b-a725-b17a497f318f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsScreenCapture.swift: 402 Insufficient Balance (request_id: f33449fb-addd-4fb9-a09d-207d064ec3a4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsStream.swift: 402 Insufficient Balance (request_id: ead4d2e2-25d8-4df5-9b9d-41fa35a720d5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/SpeechSynthesizer.swift: 402 Insufficient Balance (request_id: 3b2fe0b5-1b47-40fa-bbf3-6a76690ca693) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Storages/BrowserStorage.swift: 402 Insufficient Balance (request_id: 6e0630a8-b352-4884-9e30-4b3d88982fd8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Utils/LocationUtils.swift: 402 Insufficient Balance (request_id: 5a0ee77b-6b19-49c3-abdb-979ffbba50fd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffect.swift: 402 Insufficient Balance (request_id: 4739765f-82b7-4cc4-b487-010bbe79f194) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffectFace.swift: 402 Insufficient Balance (request_id: 645de564-6ca0-4d80-9b17-79c900a49722) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffectMedia.swift: 402 Insufficient Balance (request_id: 7d9e0341-e4af-4e60-af8b-4c8b03fb98a1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/BeautyEffect.swift: 402 Insufficient Balance (request_id: 51037e2d-2c5b-48d5-830f-3392d555cd45) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Browser/BrowserEffect.swift: 402 Insufficient Balance (request_id: d042afc4-8a18-48e6-bc62-db4bd9bedfb3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Browser/BrowserEffectFiles.swift: 402 Insufficient Balance (request_id: e96694a9-5fa1-4934-8bd3-927acc9a6ea3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ChatEffect.swift: 402 Insufficient Balance (request_id: f89e07ed-b1a7-4d12-9805-597e87f14ed9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/EffectUtils.swift: 402 Insufficient Balance (request_id: 2ce10ef9-5d91-4a05-a951-db59accf28e1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/FaceEffect.swift: 402 Insufficient Balance (request_id: b470d392-1fc9-4508-84a6-e284bb0109a2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/MapEffect.swift: 402 Insufficient Balance (request_id: e4989e63-5782-458f-8988-a8b2ab50f014) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/PngTuberEffect.swift: 402 Insufficient Balance (request_id: 91f4ac9c-cc16-49c2-838b-3e93529e58b4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/PomodoroTimerEffect.swift: 402 Insufficient Balance (request_id: 8f829703-634e-4068-9154-8f37b58fa3c8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ReactionEffect.swift: 402 Insufficient Balance (request_id: 7f35eca3-0aa6-4eda-9ea9-a42a731eaa88) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ReactionEffectDragon.swift: 402 Insufficient Balance (request_id: 79ed10d7-8313-4131-bd35-20f7aa690e40) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Replay/ReplayEffect.swift: 402 Insufficient Balance (request_id: f6c3011c-2563-4ea2-8607-8c831f78054b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ShapeEffect.swift: 402 Insufficient Balance (request_id: cf71f2bd-d21f-4b6d-9267-3474ff7e02e3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/SmoothMapEffect.swift: 402 Insufficient Balance (request_id: 15ae524f-ec1a-49f5-97ef-68c315f09e0d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Text/TextEffectFormatter.swift: 402 Insufficient Balance (request_id: f196153b-2fda-407d-b660-b2a5f83a3692) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VTuber/VTuberEffect.swift: 402 Insufficient Balance (request_id: 855d2ab4-8ff9-4aec-aedd-42d67ab4fc3e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VTuber/VTuberLive2DEffect.swift: 402 Insufficient Balance (request_id: c88458f6-395b-4c96-a262-a0a7f3843416) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VideoSourceEffect.swift: 402 Insufficient Balance (request_id: 02b637ac-ac70-4950-9730-70a3c003b86d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/WheelOfLuckEffect.swift: 402 Insufficient Balance (request_id: 36cb4dc3-679c-41b6-9bf6-d7f402e280f4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/ControlBarLandscapeView.swift: 402 Insufficient Balance (request_id: 6139940e-2426-4bca-ae94-59f4982dee87) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/ControlBarPortraitView.swift: 402 Insufficient Balance (request_id: a53d6ebf-7630-46e4-b2cb-14a61584add5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatModerationView.swift: 402 Insufficient Balance (request_id: 9e4c6493-450e-4924-b1aa-f3a2aefaba37) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatView.swift: 402 Insufficient Balance (request_id: 12589eb5-504b-41a5-a44d-10fdd5a7c814) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonGoProView.swift: 402 Insufficient Balance (request_id: 93f7c2f6-5741-40f7-90cd-b5bd40450d91) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonMicView.swift: 402 Insufficient Balance (request_id: 83f8099a-b7d7-4ee5-9acf-65a996c4fe46) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonReactionsView.swift: 402 Insufficient Balance (request_id: 438c0ce9-6313-4667-a085-1c04eda762d0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonSceneWidgetsView.swift: 402 Insufficient Balance (request_id: a3343c19-3757-49ca-b568-5b93b6c0fbe1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonWidgetControlsView.swift: 402 Insufficient Balance (request_id: 0f4530da-fd7d-4ce2-9d53-0cd15ef472fc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorGeometry.swift: 402 Insufficient Balance (request_id: dd5f8c82-b950-44da-b883-9bc5df702ca3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorView.swift: 402 Insufficient Balance (request_id: 40fa5874-ba02-4c86-a091-698e8a56d156) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButtonsFilterView.swift: 402 Insufficient Balance (request_id: 1edb7310-c7ea-476c-824f-6ad7d061504c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButtonsView.swift: 402 Insufficient Balance (request_id: 8879eacf-555d-4460-b5ba-a068b8f521c3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/RemoteControlAssistant/ControlBarRemoteControlAssistantView.swift: 402 Insufficient Balance (request_id: 0b36da5b-b2f2-467c-a64c-e9345fe15032) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/MainView.swift: 402 Insufficient Balance (request_id: d058a999-7fb9-4c85-9d58-e152a9075735) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/About/AboutSettingsView.swift: 402 Insufficient Balance (request_id: 7c7fa2f5-c4bf-42f0-a4c0-7ee18bd5a355) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/About/AboutVersionHistorySettingsView.swift: 402 Insufficient Balance (request_id: ad399aa7-171d-4097-abd2-25e84373ade1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/AppleMusic/AppleMusicSettingsView.swift: 402 Insufficient Balance (request_id: 5ddd7eb5-3454-4427-9b2a-881e527f7ccb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Audio/AudioSettingsView.swift: 402 Insufficient Balance (request_id: 399a9b12-e710-4b7b-b1c6-5bf0cf033cf6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Audio/BuiltInMicsListView.swift: 402 Insufficient Balance (request_id: 0c0025b5-3304-4174-b9ed-d8505095cf39) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Audio/MicMixerView.swift: 402 Insufficient Balance (request_id: d7921696-d09c-4851-b061-860a62c5bc92) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Audio/MicsDelaySettingsView.swift: 402 Insufficient Balance (request_id: a08963c7-ec3f-4024-a920-a498a855b154) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Audio/MicsGainSettingsView.swift: 402 Insufficient Balance (request_id: a47408c7-522a-453b-aba4-d0da9f4a941c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 9cbae5ae-56b1-4bf8-ad80-5f62a7ecd573) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 71e7cecf-ffe4-4066-a511-75833528c895) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Camera/CameraSettingsView.swift: 402 Insufficient Balance (request_id: 31c3a87e-f9fe-4685-aa7d-c4b945b0a2c2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Camera/MirrorFrontCamera/MirrorFrontCameraView.swift: 402 Insufficient Balance (request_id: c6433810-a802-458e-b59a-9589edf224b9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/CatPrinters/CatPrinterSettingsView.swift: 402 Insufficient Balance (request_id: c43f8026-ba83-42a5-96fb-0d56c261f618) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/CatPrinters/CatPrintersSettingsView.swift: 402 Insufficient Balance (request_id: da73b778-cb7c-4e0f-a11c-93511be3e096) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatBotSettingsView.swift: 402 Insufficient Balance (request_id: 601256b8-95f9-4e84-a37e-8f2c91c3964d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatNicknamesSettingsView.swift: 402 Insufficient Balance (request_id: c358c47f-499c-49c7-8e50-2bdfc7b68c32) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatSettingsLayoutView.swift: 402 Insufficient Balance (request_id: fccb6c47-7876-44d3-b167-11137d298e6e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatSettingsView.swift: 402 Insufficient Balance (request_id: 49c6ca49-5787-437b-abd3-98a5f2712fcc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Debug/DebugSettingsView.swift: 402 Insufficient Balance (request_id: 6357490f-1684-4345-8761-dfa579d06765) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorSettingsView.swift: 402 Insufficient Balance (request_id: 8f6413a4-0269-4e8c-b827-edb6f05bb7de) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorStreamSettingsView.swift: 402 Insufficient Balance (request_id: 464af485-e926-4731-abd8-54db2fe12e40) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorStreamsSettingsView.swift: 402 Insufficient Balance (request_id: af3eb59b-c02c-4d27-ba17-46525b6f428e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Display/LocalOverlays/LocalOverlaysStatusSettingsView.swift: 402 Insufficient Balance (request_id: 0cdfa538-e311-4927-aaf3-c5f06cc98b5e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DjiDevices/DjiDeviceSettingsView.swift: 402 Insufficient Balance (request_id: a7eaa105-fcfe-4b53-b8d7-c1b7757e9bc2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DjiDevices/DjiDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 4a3d585c-1d28-462d-8b9c-bf85447d0aac) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/GoPro/GoProBleDeviceSettingsView.swift: 402 Insufficient Balance (request_id: fefbee13-9041-4862-a697-a51ea4384e57) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/GoPro/GoProSettingsView.swift: 402 Insufficient Balance (request_id: 14da563b-e0b0-4876-b12a-f77ec70a768e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ImportExport/ImportSettingsView.swift: 402 Insufficient Balance (request_id: 56cb6fa9-8b07-4aaf-8987-b0f1f77e8fb4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/IngestsSettingsView.swift: 402 Insufficient Balance (request_id: 7e65cc34-f3cb-4875-a4e6-eaad7ca63d6e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/MobcamClient/MobcamClientSettingsView.swift: 402 Insufficient Balance (request_id: 6f0820b9-37b9-44a8-87c7-48d01baeea5d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/MobcamClient/MobcamClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: 775111bd-7591-451d-9522-717fa48d8346) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RistServer/RistServerSettingsView.swift: 402 Insufficient Balance (request_id: c2952f85-f9e0-4ece-bbd1-581f8ce5b708) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RistServer/RistServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 8bd83f0f-6921-4706-819e-5ca971440701) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtmpServer/RtmpServerSettingsView.swift: 402 Insufficient Balance (request_id: 5665a979-7d34-46a1-a198-c95251813ca8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtmpServer/RtmpServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 32c6e22c-733a-4b5f-b5e7-f56f97522665) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtspClient/RtspClientSettingsView.swift: 402 Insufficient Balance (request_id: fbaeb80f-e8bd-4b50-8984-a631428fb786) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtspClient/RtspClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: 710b86f1-21a0-4a6e-9b12-583500b4b7fe) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtClient/SrtClientSettingsView.swift: 402 Insufficient Balance (request_id: 202f606b-055c-434d-9a5a-35c151768520) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtClient/SrtClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: 507ac738-1c56-47a2-b3eb-e1efa1287b37) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtlaServer/SrtlaServerSettingsView.swift: 402 Insufficient Balance (request_id: 755a90f5-0d3a-40d4-abd5-f83bac4f7ef7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtlaServer/SrtlaServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: d6ffdb1e-e21e-4afc-8445-290026c26c72) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhepClient/WhepClientSettingsView.swift: 402 Insufficient Balance (request_id: 71bff1c3-6790-4ad9-a7f6-fac78c086f14) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhipServer/WhipServerSettingsView.swift: 402 Insufficient Balance (request_id: f4601fa7-394d-47a9-bfd2-0821ac849a27) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhipServer/WhipServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: c5adc683-21c6-4c1a-9418-5166d1e9b1f3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Keyboard/KeyboardKeySettingsView.swift: 402 Insufficient Balance (request_id: 4243da5a-06a3-4223-8577-632c1d8a6572) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Keyboard/KeyboardSettingsView.swift: 402 Insufficient Balance (request_id: 09ece0a9-4ba7-4fe2-a5bb-257298678ca9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/MediaPlayer/MediaPlayerSettingsView.swift: 402 Insufficient Balance (request_id: 17f6d411-e556-48e7-9847-d32561e2c479) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SaveReset/SettingsResetView.swift: 402 Insufficient Balance (request_id: 84dca80d-a1d3-4c40-b109-85d004b26980) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SaveReset/SettingsSaveView.swift: 402 Insufficient Balance (request_id: e0998c3e-0dce-4474-9526-9544e918a1d7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneSettingsView.swift: 402 Insufficient Balance (request_id: 20167fb4-2b7b-4262-b539-249b76076fe7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneWidgetSettingsView.swift: 402 Insufficient Balance (request_id: f14677ac-53f2-4405-ad85-5ca4638d4d16) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneWizardSettingsView.swift: 402 Insufficient Balance (request_id: fca49234-4f4a-43c1-8be3-8a86b9c26975) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsChatBotSettingsView.swift: 402 Insufficient Balance (request_id: 036be8dd-4fcd-4cf4-bf25-1392df0f0c88) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsImageSettingsView.swift: 402 Insufficient Balance (request_id: d959f221-38ec-4612-9978-ffd8c3e7d20e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSettingsView.swift: 402 Insufficient Balance (request_id: 726a2b74-9e21-451a-a720-e775aabbcb37) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSoundSettingsView.swift: 402 Insufficient Balance (request_id: 225e0895-f5b3-4525-b57a-a669f2f708d7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSpeechToTextSettingsView.swift: 402 Insufficient Balance (request_id: 37c7735f-cd4b-4e0d-92ab-da04742a9d24) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Browser/WidgetBrowserFilesPickerView.swift: 402 Insufficient Balance (request_id: 2b2b8954-3767-4da4-b97e-b664b9ab3276) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Browser/WidgetBrowserSettingsView.swift: 402 Insufficient Balance (request_id: 2974bccf-3a1b-4fcf-a312-1b2d8ef26908) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Chat/WidgetChatSettingsView.swift: 402 Insufficient Balance (request_id: ec8271f2-d5f6-4810-a316-71bb06321986) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Effects/ShapeEffectView.swift: 402 Insufficient Balance (request_id: 892e15f6-8352-4874-a0e7-cc5442e4d2dd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/PngTuber/WidgetPngTuberSettingsView.swift: 402 Insufficient Balance (request_id: f172f2e2-913e-4af9-a711-1f79d2b4f611) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/PomodoroTimer/WidgetPomodoroTimerSettingsView.swift: 402 Insufficient Balance (request_id: e952a0bb-4358-4b01-b7a5-6536d7fa1670) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Scene/WidgetSceneSettingsView.swift: 402 Insufficient Balance (request_id: 2a7a0d42-d3b5-4389-9388-2853fd4d0336) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/VTuber/WidgetVTuberSettingsView.swift: 402 Insufficient Balance (request_id: 2e8c4f42-731d-4165-b20f-63a4639b6b16) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/VideoSource/WidgetVideoSourceSettingsView.swift: 402 Insufficient Balance (request_id: de4c926c-aca9-449b-9f90-493a5f0cd906) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WheelOfLuck/WidgetWheelOfLuckSettingsView.swift: 402 Insufficient Balance (request_id: 5e2db669-fa55-461a-a09f-7e65271e41fb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WidgetSettingsView.swift: 402 Insufficient Balance (request_id: 08610487-8126-4328-bddb-9c91838f3300) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WidgetWizardSettingsView.swift: 402 Insufficient Balance (request_id: b24e169e-7554-4f8e-a70d-6a07a4a6a3c7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardBrowserSettingsView.swift: 402 Insufficient Balance (request_id: 7aee24b7-691f-4a50-b748-e7033688e24d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardPngTuberSettingsView.swift: 402 Insufficient Balance (request_id: 4f73e20b-ddbe-45ff-b4a1-b707fae5af4f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardSceneSettingsView.swift: 402 Insufficient Balance (request_id: 23b043cb-1560-4758-9aee-09c8bc8bbb35) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardVTuberSettingsView.swift: 402 Insufficient Balance (request_id: a6d429ba-614d-4cb1-b14c-255353bf1e52) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardVideoSourceSettingsView.swift: 402 Insufficient Balance (request_id: 4041b718-834f-4a10-9647-b32143ab45dc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ScreenCapture/ScreenCaptureSettingsView.swift: 402 Insufficient Balance (request_id: 942b2c68-064c-4fa6-b2c3-a5d80a0cd1fd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ScreenCapture/ScreenCapturesSettingsView.swift: 402 Insufficient Balance (request_id: 5016d27b-e7db-44ad-9e11-44b80db497c6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SettingsSearchView.swift: 402 Insufficient Balance (request_id: a6be284f-ddad-45df-ab4f-bcb3ff7962ce) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SettingsView.swift: 402 Insufficient Balance (request_id: 1ae16b49-d122-4ba0-af1b-1f9a0172ddfe) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Store/StoreSettingsView.swift: 402 Insufficient Balance (request_id: 102d8142-7393-4ea2-a2bf-1863c4467d5b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/StreamDeck/StreamDeckLayoutSettingsView.swift: 402 Insufficient Balance (request_id: 2ce2f40a-9851-47c2-9d1e-ec48d14e9f8a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Doink/StreamDoinkSettingsView.swift: 402 Insufficient Balance (request_id: 86b989f8-f4b3-4ad4-b0dc-7849fa927945) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/MultiStreaming/StreamMultiStreamingSettingsView.swift: 402 Insufficient Balance (request_id: d80322ec-c123-4327-acdd-a58a48975eca) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/ObsRemoteControl/StreamObsRemoteControlSettingsView.swift: 402 Insufficient Balance (request_id: 064395ee-624e-4b35-81d9-5d56be4071b7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/OpenStreamingPlatform/StreamOpenStreamingPlatformSettingsView.swift: 402 Insufficient Balance (request_id: a2d2ff19-ce9d-4581-8de3-297e979b1ea5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/PreviewStream/StreamPreviewStreamSettingsView.swift: 402 Insufficient Balance (request_id: dc6b0e24-550c-48ff-9a21-f6b7b3a0ac7d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Recording/StreamRecordingSettingsView.swift: 402 Insufficient Balance (request_id: 6016be1b-ae91-4f9e-a448-33edb760689e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Replay/StreamReplaySettingsView.swift: 402 Insufficient Balance (request_id: 9a016012-0ccb-4f85-b27b-17f4c1be1a11) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Snapshot/StreamSnapshotSettingsView.swift: 402 Insufficient Balance (request_id: 2c3045b5-4545-4376-a1a1-4009b20cb8d5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Srt/StreamSrtSettingsView.swift: 402 Insufficient Balance (request_id: 52aece09-1c76-4ec0-aa78-231d3d67d6d6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/StreamSettingsView.swift: 402 Insufficient Balance (request_id: 345018fd-ff72-4ea9-9632-f2017be90f5d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/StreamWizardSettingsView.swift: 402 Insufficient Balance (request_id: 4c56b7a8-55df-4b1d-ab57-b51ed0d2929e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Url/StreamUrlSettingsView.swift: 402 Insufficient Balance (request_id: a510ac02-2430-4663-9cd4-d1d48f8c6090) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupDirectSettingsView.swift: 402 Insufficient Balance (request_id: 13f021f7-8441-43d3-aaba-3c7eb1fa6869) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupDoinkTargetsSettingsView.swift: 402 Insufficient Balance (request_id: 2630b5a9-6c55-450d-a8a9-6cefc71931fc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupObsSettingsView.swift: 402 Insufficient Balance (request_id: d5210a69-e85b-4abf-9c94-aa8629e37517) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupSettingsView.swift: 402 Insufficient Balance (request_id: 600841e3-951a-474e-81b7-5d0bb393a3a4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardDoinkSettingsView.swift: 402 Insufficient Balance (request_id: c49aacc5-053c-4e10-907f-8330bcd3bfdf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/WorkoutDevices/WorkoutDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 03f0ab88-85e9-4477-8209-9ce62ee057e6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/WorkoutDevices/WorkoutDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 58cea7b2-331a-42c5-bec1-568c67792b43) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/ReplayView.swift: 402 Insufficient Balance (request_id: 7a860994-cc24-47ce-a349-a0e8486427b0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/StreamOverlayRightBeautyView.swift: 402 Insufficient Balance (request_id: 2250ef18-1a79-46f1-ae6f-d52ea5751e0e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/VideoPreviewView.swift: 402 Insufficient Balance (request_id: 91446edb-29a8-464d-b43d-036dfdb30b4f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/StreamOverlayChatView.swift: 402 Insufficient Balance (request_id: 7f078575-0ed3-45fa-a419-d812e4160e70) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/StreamOverlayLeftView.swift: 402 Insufficient Balance (request_id: 3ea58b0d-1271-4bc0-bbe9-5ab96b254d90) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/StreamView.swift: 402 Insufficient Balance (request_id: 9912be78-fd7f-43ee-8cb2-9977abe3c7c7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/AnimatedImageView.swift: 402 Insufficient Balance (request_id: d23828a2-9699-4484-9714-ae30a8c2b3bb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/BannersView.swift: 402 Insufficient Balance (request_id: 80852353-3415-42f5-b76b-7fddbccc891a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ButtonView.swift: 402 Insufficient Balance (request_id: 2a4dddcf-6ddd-473d-b874-ad03788887e9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ChatLineStyle.swift: 402 Insufficient Balance (request_id: cb25c97c-ac1d-466c-ad3e-9c482aa64378) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ChatLineView.swift: 402 Insufficient Balance (request_id: 1566d41f-e2ac-4a62-825b-59948b4f4977) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/CreateNameSectionView.swift: 402 Insufficient Balance (request_id: 5d806f54-66af-4121-8ba5-b96291f1978a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/CreateNameUrlSheetView.swift: 402 Insufficient Balance (request_id: 9929bf35-65d7-4f3e-a8e3-2a70732e6467) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/DocumentPickerView.swift: 402 Insufficient Balance (request_id: d23c3d55-c859-4a9d-9853-124a50c34b56) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/EmotesPlayer.swift: 402 Insufficient Balance (request_id: e54d9fe5-316c-4709-86d6-95876d8fcc88) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/IconAndTextView.swift: 402 Insufficient Balance (request_id: 36667198-5677-4792-b9ca-033a81e44567) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/InlinePickerView.swift: 402 Insufficient Balance (request_id: 6d57708f-79ae-4fd8-90a5-1023ccd5aee8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/NameEditView.swift: 402 Insufficient Balance (request_id: bad4fa6b-65d8-4c01-942a-b7aff8a54aaf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/PositionEditView.swift: 402 Insufficient Balance (request_id: b42c1ecb-bcc6-485e-8c6d-e722134d12cd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/QrCodeImageView.swift: 402 Insufficient Balance (request_id: 794d55d6-7fd9-45f4-a1c2-3538ab814984) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ShortcutView.swift: 402 Insufficient Balance (request_id: 4169ffe4-3f31-40d8-a46b-9be33d1cdc5a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/SizeEditView.swift: 402 Insufficient Balance (request_id: 31f81086-766d-496f-80aa-71abcff5e081) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/SlashedImageView.swift: 402 Insufficient Balance (request_id: 581ae9c6-e796-45b3-9718-0e33b4f1fa60) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/TradingCardView.swift: 402 Insufficient Balance (request_id: e66091d3-7055-4528-8631-6c4da6edefe7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ValueEditView.swift: 402 Insufficient Balance (request_id: bebe273e-70f9-47a8-ab1a-951d000e7c1a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/VoicesView.swift: 402 Insufficient Balance (request_id: 9460d605-666a-42de-87d1-cb837d7f5037) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/WiFiSsidEditView.swift: 402 Insufficient Balance (request_id: caf60251-2fb1-4823-9e9a-4d2932255b36) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Codec/Audio/AudioEncoderSuite.swift: 402 Insufficient Balance (request_id: 22738181-0cab-4576-a03c-78d0983720c4) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Media/Audio/AudioMixerInputSuite.swift: 402 Insufficient Balance (request_id: b4e169a0-fcc1-4a82-9446-70ec20ff60f4) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Media/Audio/AudioMixerSuite.swift: 402 Insufficient Balance (request_id: 661adbd4-7e53-404d-a3e0-607ea3d44015) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Media/Audio/AudioMixerTestUtils.swift: 402 Insufficient Balance (request_id: f7d8d9aa-d082-44f1-8638-16b546406947) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpTestUtils.swift: 402 Insufficient Balance (request_id: 983c0a69-0f29-4614-ae49-1bf23288b84d) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/MobcamStream/MobcamStreamSuite.swift: 402 Insufficient Balance (request_id: 0d52f7ce-ffe6-4fa9-b181-2f9218fe47a4) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/MobcamStream/UsbmuxSuite.swift: 402 Insufficient Balance (request_id: 3d4ee44d-3623-4010-967d-a940953d7c0f) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/Srtla/SrtAckDeduplicatorSuite.swift: 402 Insufficient Balance (request_id: 2687c33f-2f5a-4b1e-9118-f09d07172a94) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlChatConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 6c244a10-c812-4c41-9834-e38c7b9f6060) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlMacrosValidationSuite.swift: 402 Insufficient Balance (request_id: e82d1181-64ad-4fa8-b7b0-39292eb4f5e9) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlSceneConfigValidationSuite.swift: 402 Insufficient Balance (request_id: eeea669f-28d6-4750-8950-6e53cde7b962) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlStreamConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 0888ecef-5111-4e10-aee6-c7c7e05ff08a) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/ChatBotCommandSuite.swift: 402 Insufficient Balance (request_id: b9c6938e-48fc-4397-8c66-d43f99e8a50a) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/MacUpdateSuite.swift: 402 Insufficient Balance (request_id: 82280122-3d61-48b1-a35f-ec9a948db998) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/MoblinSettingsUrlSuite.swift: 402 Insufficient Balance (request_id: 31441e02-49d0-4866-9ee9-736f670fa510) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Model/ModelAudioMixerSuite.swift: 402 Insufficient Balance (request_id: 423da1b6-b7c4-4760-9a90-da8796cfbffe) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Model/SceneResolverSuite.swift: 402 Insufficient Balance (request_id: e62a4ffe-0fe6-4e93-b6b2-a84d86db3737) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSceneWidgetSuite.swift: 402 Insufficient Balance (request_id: 618aa2a2-75d0-46c3-9089-b57f9e5ef63e) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsScreenCaptureSuite.swift: 402 Insufficient Balance (request_id: bd19222c-ec03-44f0-a7c2-0e7bc7f43e75) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSecretsSuite.swift: 402 Insufficient Balance (request_id: da7dcb74-e08f-4da5-ba21-f6cb60d590ed) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSuite.swift: 402 Insufficient Balance (request_id: c1a08ffa-6834-4b99-abed-dd72911908b0) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsWidgetBrowserSuite.swift: 402 Insufficient Balance (request_id: 45f31083-0767-41b5-ae12-7e8e61600610) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsWidgetQuickButtonControlsSuite.swift: 402 Insufficient Balance (request_id: 170af832-524d-49a0-862a-094b4278c8e4) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Utils/ChatLineViewSuite.swift: 402 Insufficient Balance (request_id: 5245d480-7a33-42ce-baab-4bc830c6f277) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/BrowserEffectFilesSuite.swift: 402 Insufficient Balance (request_id: 645bddca-86b7-4476-85ef-a2e608b0bf13) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/ChatEffectSuite.swift: 402 Insufficient Balance (request_id: c697188f-55c0-45c3-bebf-b7ae8d9022f5) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/EffectUtilsSuite.swift: 402 Insufficient Balance (request_id: 5bdb67b0-ecf3-42da-8433-71d5c6da6766) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/PngTuberEffectSuite.swift: 402 Insufficient Balance (request_id: 448962bf-dea4-4cfc-85ed-e156a2108e04) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorGeometrySuite.swift: 402 Insufficient Balance (request_id: 1856f963-2962-49ab-85f8-d1d24eac1752) (path: /anthropic/v1/messages, type: billing_error)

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
| Moblin/Integrations/CatPrinter/AtkinsonDithering.swift | app/src/main/java/com/moblin/android/integrations/catprinter/AtkinsonDithering.kt | deepseek-flash | 9.3 |
| Moblin/Integrations/CatPrinter/CatPrinterCommands.swift | app/src/main/java/com/moblin/android/integrations/catprinter/CatPrinterCommands.kt | deepseek-flash | 61.4 |
| Moblin/Integrations/CatPrinter/CatPrinterCommandsMxw01.swift | app/src/main/java/com/moblin/android/integrations/catprinter/CatPrinterCommandsMxw01.kt | deepseek-flash | 50.7 |
| Moblin/Integrations/CatPrinter/FloydSteinbergDithering.swift | app/src/main/java/com/moblin/android/integrations/catprinter/FloydSteinbergDithering.kt | deepseek-flash | 12.1 |
| Moblin/Integrations/Dji/DjiDevice/DjiDeviceScanner.swift | app/src/main/java/com/moblin/android/integrations/dji/djidevice/DjiDeviceScanner.kt | deepseek-flash | 5.4 |
| Moblin/Integrations/Dji/DjiMessage.swift | app/src/main/java/com/moblin/android/integrations/dji/DjiMessage.kt | deepseek-flash | 42.8 |
| Moblin/Integrations/Emotes/Bttv.swift | app/src/main/java/com/moblin/android/integrations/emotes/Bttv.kt | deepseek-flash | 32.3 |
| Moblin/Integrations/Emotes/Emotes.swift | app/src/main/java/com/moblin/android/integrations/emotes/Emotes.kt | deepseek-flash | 9.5 |
| Moblin/Integrations/Emotes/Ffz.swift | app/src/main/java/com/moblin/android/integrations/emotes/Ffz.kt | deepseek-flash | 5.3 |
| Moblin/Integrations/GoPro/GoPro.swift | app/src/main/java/com/moblin/android/integrations/gopro/GoPro.kt | deepseek-flash | 6.0 |
| Moblin/Integrations/GoPro/GoProDeviceScanner.swift | app/src/main/java/com/moblin/android/integrations/gopro/GoProDeviceScanner.kt | deepseek-flash | 11.6 |
| Moblin/Integrations/GoPro/Protobuf/live_streaming.pb.swift | app/src/main/java/com/moblin/android/integrations/gopro/protobuf/live_streaming.pb.kt | deepseek-flash | 68.2 |
| Moblin/Integrations/GoPro/Protobuf/network_management.pb.swift | app/src/main/java/com/moblin/android/integrations/gopro/protobuf/network_management.pb.kt | deepseek-flash | 143.8 |
| Moblin/Integrations/GoPro/Protobuf/response_generic.pb.swift | app/src/main/java/com/moblin/android/integrations/gopro/protobuf/response_generic.pb.kt | deepseek-flash | 36.2 |
| Moblin/Integrations/OpenAi/OpenAi.swift | app/src/main/java/com/moblin/android/integrations/openai/OpenAi.kt | deepseek-flash | 76.0 |
| Moblin/Integrations/RealtimeIrl/RealtimeIrl.swift | app/src/main/java/com/moblin/android/integrations/realtimeirl/RealtimeIrl.kt | deepseek-flash | 16.5 |
| Moblin/Integrations/Tesla/TeslaVehicleScanner.swift | app/src/main/java/com/moblin/android/integrations/tesla/TeslaVehicleScanner.kt | deepseek-flash | 4.8 |
| Moblin/Integrations/WorkoutDevice/WorkoutDevice.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDevice.kt | deepseek-flash | 49.0 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceCrankCadence.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceCrankCadence.kt | deepseek-flash | 20.8 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceCyclingSpeedCadence.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceCyclingSpeedCadence.kt | deepseek-flash | 24.3 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceHeartRate.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceHeartRate.kt | deepseek-flash | 11.2 |
| Moblin/Integrations/WorkoutDevice/WorkoutDeviceRunning.swift | app/src/main/java/com/moblin/android/integrations/workoutdevice/WorkoutDeviceRunning.kt | deepseek-flash | 25.9 |
| Moblin/Intents/MoblinShortcuts.swift | app/src/main/java/com/moblin/android/intents/MoblinShortcuts.kt | deepseek-flash | 3.2 |
| Moblin/Intents/MuteIntent.swift | app/src/main/java/com/moblin/android/intents/MuteIntent.kt | deepseek-flash | 5.4 |
| Moblin/Intents/SnapshotIntent.swift | app/src/main/java/com/moblin/android/intents/SnapshotIntent.kt | deepseek-flash | 2.9 |
| Moblin/Intents/UnmuteIntent.swift | app/src/main/java/com/moblin/android/intents/UnmuteIntent.kt | deepseek-flash | 9.9 |
| Moblin/Media/AdaptiveBitrate/AdaptiveBitrateRistExperiment.swift | app/src/main/java/com/moblin/android/media/adaptivebitrate/AdaptiveBitrateRistExperiment.kt | deepseek-flash | 8.3 |
| Moblin/Media/AdaptiveBitrate/AdaptiveBitrateSrtBelabox.swift | app/src/main/java/com/moblin/android/media/adaptivebitrate/AdaptiveBitrateSrtBelabox.kt | deepseek-flash | 96.0 |
| Moblin/Media/AdaptiveBitrate/AdaptiveBitrateSrtFight.swift | app/src/main/java/com/moblin/android/media/adaptivebitrate/AdaptiveBitrateSrtFight.kt | deepseek-flash | 9.0 |
| Moblin/Media/HaishinKit/Codec/Audio/AudioEncoderRingBuffer.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/audio/AudioEncoderRingBuffer.kt | deepseek-flash | 60.5 |
| Moblin/Media/HaishinKit/Codec/Audio/AudioEncoderSettings.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/audio/AudioEncoderSettings.kt | deepseek-flash | 66.6 |
| Moblin/Media/HaishinKit/Codec/Video/VTSessionProperty.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/video/VTSessionProperty.kt | deepseek-flash | 17.8 |
| Moblin/Media/HaishinKit/Codec/Video/VideoDecoder.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/video/VideoDecoder.kt | deepseek-flash | 10.3 |
| Moblin/Media/HaishinKit/Codec/Video/VideoEncoder.swift | app/src/main/java/com/moblin/android/media/haishinkit/codec/video/VideoEncoder.kt | deepseek-flash | 8.7 |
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
| Moblin/Media/HaishinKit/Flv/Flv.swift | app/src/main/java/com/moblin/android/media/haishinkit/flv/Flv.kt | deepseek-flash | 5.6 |
| Moblin/Media/HaishinKit/Media/Audio/BufferedAudio.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/audio/BufferedAudio.kt | deepseek-flash | 74.3 |
| Moblin/Media/HaishinKit/Media/BufferedStats.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/BufferedStats.kt | deepseek-flash | 6.0 |
| Moblin/Media/HaishinKit/Media/DriftTracker.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/DriftTracker.kt | deepseek-flash | 7.2 |
| Moblin/Media/HaishinKit/Media/Recorder.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/Recorder.kt | deepseek-flash | 16.1 |
| Moblin/Media/HaishinKit/Media/Video/Hlg.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/Hlg.kt | deepseek-flash | 22.6 |
| Moblin/Media/HaishinKit/Media/Video/VideoFpsEstimator.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/VideoFpsEstimator.kt | deepseek-flash | 5.9 |
| Moblin/Media/HaishinKit/Media/Video/VideoLowFpsImage.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/VideoLowFpsImage.kt | deepseek-flash | 3.6 |
| Moblin/Media/HaishinKit/Media/Video/VideoSnapshots.swift | app/src/main/java/com/moblin/android/media/haishinkit/media/video/VideoSnapshots.kt | deepseek-flash | 9.9 |
| Moblin/Media/HaishinKit/Mpeg/AudioSpecificConfig.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/AudioSpecificConfig.kt | deepseek-flash | 20.4 |
| Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnitPps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/avc/AvcNalUnitPps.kt | deepseek-flash | 6.5 |
| Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnitSei.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/avc/AvcNalUnitSei.kt | deepseek-flash | 64.9 |
| Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnitSps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/avc/AvcNalUnitSps.kt | deepseek-flash | 7.5 |
| Moblin/Media/HaishinKit/Mpeg/Crc32.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/Crc32.kt | deepseek-flash | 28.5 |
| Moblin/Media/HaishinKit/Mpeg/ElementaryStreamSpecificData.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/ElementaryStreamSpecificData.kt | deepseek-flash | 44.7 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnitPps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/HevcNalUnitPps.kt | deepseek-flash | 3.6 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnitSei.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/HevcNalUnitSei.kt | deepseek-flash | 95.9 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnitSps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/HevcNalUnitSps.kt | deepseek-flash | 8.0 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnitVps.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/HevcNalUnitVps.kt | deepseek-flash | 6.5 |
| Moblin/Media/HaishinKit/Mpeg/Hevc/MpegTsVideoConfigHevc.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/hevc/MpegTsVideoConfigHevc.kt | deepseek-flash | 59.9 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsAdaptationField.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsAdaptationField.kt | deepseek-flash | 25.8 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsPacket.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsPacket.kt | deepseek-flash | 58.2 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsProgramSpecificInformation.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsProgramSpecificInformation.kt | deepseek-flash | 42.9 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsReader.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsReader.kt | deepseek-flash | 21.3 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsTimecodeGenerator.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsTimecodeGenerator.kt | deepseek-flash | 14.5 |
| Moblin/Media/HaishinKit/Mpeg/MpegTsVideoConfig.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/MpegTsVideoConfig.kt | deepseek-flash | 3.0 |
| Moblin/Media/HaishinKit/Mpeg/NalUnitReader.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/NalUnitReader.kt | deepseek-flash | 21.8 |
| Moblin/Media/HaishinKit/Mpeg/NalUnitStream.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/NalUnitStream.kt | deepseek-flash | 7.2 |
| Moblin/Media/HaishinKit/Mpeg/NalUnitWriter.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/NalUnitWriter.kt | deepseek-flash | 16.9 |
| Moblin/Media/HaishinKit/Mpeg/Opus.swift | app/src/main/java/com/moblin/android/media/haishinkit/mpeg/Opus.kt | deepseek-flash | 40.7 |
| Moblin/Media/HaishinKit/Rtmp/Amf/Amf.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/amf/Amf.kt | deepseek-flash | 11.5 |
| Moblin/Media/HaishinKit/Rtmp/RtmpChunk.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpChunk.kt | deepseek-flash | 22.8 |
| Moblin/Media/HaishinKit/Rtmp/RtmpMessage.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpMessage.kt | deepseek-flash | 84.6 |
| Moblin/Media/HaishinKit/Rtmp/RtmpSocket.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpSocket.kt | deepseek-flash | 30.0 |
| Moblin/Media/HaishinKit/Rtmp/RtmpStream.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpStream.kt | deepseek-flash | 115.2 |
| Moblin/Media/HaishinKit/Rtmp/RtmpStreamInfo.swift | app/src/main/java/com/moblin/android/media/haishinkit/rtmp/RtmpStreamInfo.kt | deepseek-flash | 36.9 |
| Moblin/Media/HaishinKit/Srt/SrtPerformanceData.swift | app/src/main/java/com/moblin/android/media/haishinkit/srt/SrtPerformanceData.kt | deepseek-flash | 10.1 |
| Moblin/Media/HaishinKit/Srt/SrtStreamMoblin.swift | app/src/main/java/com/moblin/android/media/haishinkit/srt/SrtStreamMoblin.kt | deepseek-flash | 29.6 |
| Moblin/Media/HaishinKit/Util/AnyUtil.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/AnyUtil.kt | deepseek-flash | 4.0 |
| Moblin/Media/HaishinKit/Util/Atomic.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/Atomic.kt | deepseek-flash | 30.9 |
| Moblin/Media/HaishinKit/Util/BitrateStats.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/BitrateStats.kt | deepseek-flash | 5.2 |
| Moblin/Media/HaishinKit/Util/MD5.swift | app/src/main/java/com/moblin/android/media/haishinkit/util/MD5.kt | deepseek-flash | 7.4 |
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
| Moblin/StreamingPlatforms/Kick/KickAuth.swift | app/src/main/java/com/moblin/android/streamingplatforms/kick/KickAuth.kt | deepseek-flash | 47.2 |
| Moblin/StreamingPlatforms/Kick/KickPlatformStatus.swift | app/src/main/java/com/moblin/android/streamingplatforms/kick/KickPlatformStatus.kt | deepseek-flash | 21.6 |
| Moblin/StreamingPlatforms/Platform.swift | app/src/main/java/com/moblin/android/streamingplatforms/Platform.kt | deepseek-flash | 7.3 |
| Moblin/StreamingPlatforms/Soop/SoopChat.swift | app/src/main/java/com/moblin/android/streamingplatforms/soop/SoopChat.kt | deepseek-flash | 11.3 |
| Moblin/StreamingPlatforms/Soop/SoopPlatformStatus.swift | app/src/main/java/com/moblin/android/streamingplatforms/soop/SoopPlatformStatus.kt | deepseek-flash | 22.6 |
| Moblin/StreamingPlatforms/Twitch/TwitchAuth.swift | app/src/main/java/com/moblin/android/streamingplatforms/twitch/TwitchAuth.kt | deepseek-flash | 12.6 |
| Moblin/StreamingPlatforms/Twitch/TwitchCommon.swift | app/src/main/java/com/moblin/android/streamingplatforms/twitch/TwitchCommon.kt | deepseek-flash | 4.7 |
| Moblin/StreamingPlatforms/Twitch/TwitchEventSub.swift | app/src/main/java/com/moblin/android/streamingplatforms/twitch/TwitchEventSub.kt | deepseek-flash | 23.2 |
| Moblin/StreamingPlatforms/YouTube/YouTubeAuth.swift | app/src/main/java/com/moblin/android/streamingplatforms/youtube/YouTubeAuth.kt | deepseek-flash | 10.7 |
| Moblin/StreamingPlatforms/YouTube/YouTubeLiveChat.swift | app/src/main/java/com/moblin/android/streamingplatforms/youtube/YouTubeLiveChat.kt | deepseek-flash | 19.4 |
| Moblin/Various/BluetoothScanner.swift | app/src/main/java/com/moblin/android/various/BluetoothScanner.kt | deepseek-flash | 10.3 |
| Moblin/Various/BondingStatisticsFormatter.swift | app/src/main/java/com/moblin/android/various/BondingStatisticsFormatter.kt | deepseek-flash | 12.5 |
| Moblin/Various/CacheAsyncImage.swift | app/src/main/java/com/moblin/android/various/CacheAsyncImage.kt | deepseek-flash | 13.9 |
| Moblin/Various/ChatPost.swift | app/src/main/java/com/moblin/android/various/ChatPost.kt | deepseek-flash | 13.0 |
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
| Moblin/Various/MediaPlayer.swift | app/src/main/java/com/moblin/android/various/MediaPlayer.kt | deepseek-flash | 18.2 |
| Moblin/Various/Model/ModelAppIntents.swift | app/src/main/java/com/moblin/android/various/model/ModelAppIntents.kt | deepseek-flash | 2.9 |
| Moblin/Various/Model/ModelAppleWatch.swift | app/src/main/java/com/moblin/android/various/model/ModelAppleWatch.kt | deepseek-flash | 10.1 |
| Moblin/Various/Model/ModelAutoSceneSwitcher.swift | app/src/main/java/com/moblin/android/various/model/ModelAutoSceneSwitcher.kt | deepseek-flash | 10.8 |
| Moblin/Various/Model/ModelBluetooth.swift | app/src/main/java/com/moblin/android/various/model/ModelBluetooth.kt | deepseek-flash | 7.5 |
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
| Moblin/Various/Model/ModelLog.swift | app/src/main/java/com/moblin/android/various/model/ModelLog.kt | deepseek-flash | 35.3 |
| Moblin/Various/Model/ModelMusic.swift | app/src/main/java/com/moblin/android/various/model/ModelMusic.kt | deepseek-flash | 16.7 |
| Moblin/Various/Model/ModelNavigation.swift | app/src/main/java/com/moblin/android/various/model/ModelNavigation.kt | deepseek-flash | 4.6 |
| Moblin/Various/Model/ModelPhotoShoot.swift | app/src/main/java/com/moblin/android/various/model/ModelPhotoShoot.kt | deepseek-flash | 59.5 |
| Moblin/Various/Model/ModelPictureInPicture.swift | app/src/main/java/com/moblin/android/various/model/ModelPictureInPicture.kt | deepseek-flash | 36.4 |
| Moblin/Various/Model/ModelReplay.swift | app/src/main/java/com/moblin/android/various/model/ModelReplay.kt | deepseek-flash | 8.1 |
| Moblin/Various/Model/ModelRistServer.swift | app/src/main/java/com/moblin/android/various/model/ModelRistServer.kt | deepseek-flash | 10.7 |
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
| Moblin/Various/Model/ModelVariables.swift | app/src/main/java/com/moblin/android/various/model/ModelVariables.kt | deepseek-flash | 24.9 |
| Moblin/Various/Model/ModelVideoPreview.swift | app/src/main/java/com/moblin/android/various/model/ModelVideoPreview.kt | deepseek-flash | 4.3 |
| Moblin/Various/Model/ModelWhepClient.swift | app/src/main/java/com/moblin/android/various/model/ModelWhepClient.kt | deepseek-flash | 9.4 |
| Moblin/Various/Model/ModelWiFiAware.swift | app/src/main/java/com/moblin/android/various/model/ModelWiFiAware.kt | deepseek-flash | 97.5 |
| Moblin/Various/Model/ModelWorkout.swift | app/src/main/java/com/moblin/android/various/model/ModelWorkout.kt | deepseek-flash | 8.7 |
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
| Moblin/Various/Settings/SettingsDeepLinkCreator.swift | app/src/main/java/com/moblin/android/various/settings/SettingsDeepLinkCreator.kt | deepseek-flash | 10.4 |
| Moblin/Various/Settings/SettingsDjiDevice.swift | app/src/main/java/com/moblin/android/various/settings/SettingsDjiDevice.kt | deepseek-flash | 39.5 |
| Moblin/Various/Settings/SettingsGameController.swift | app/src/main/java/com/moblin/android/various/settings/SettingsGameController.kt | deepseek-flash | 18.4 |
| Moblin/Various/Settings/SettingsGoPro.swift | app/src/main/java/com/moblin/android/various/settings/SettingsGoPro.kt | deepseek-flash | 97.8 |
| Moblin/Various/Settings/SettingsHttpProxy.swift | app/src/main/java/com/moblin/android/various/settings/SettingsHttpProxy.kt | deepseek-flash | 61.3 |
| Moblin/Various/Settings/SettingsLocation.swift | app/src/main/java/com/moblin/android/various/settings/SettingsLocation.kt | deepseek-flash | 140.2 |
| Moblin/Various/Settings/SettingsMoblink.swift | app/src/main/java/com/moblin/android/various/settings/SettingsMoblink.kt | deepseek-flash | 57.5 |
| Moblin/Various/Settings/SettingsNavigation.swift | app/src/main/java/com/moblin/android/various/settings/SettingsNavigation.kt | deepseek-flash | 22.4 |
| Moblin/Various/Settings/SettingsSelfieStick.swift | app/src/main/java/com/moblin/android/various/settings/SettingsSelfieStick.kt | deepseek-flash | 8.1 |
| Moblin/Various/Settings/SettingsStreamDeck.swift | app/src/main/java/com/moblin/android/various/settings/SettingsStreamDeck.kt | deepseek-flash | 8.3 |
| Moblin/Various/Settings/SettingsTalkback.swift | app/src/main/java/com/moblin/android/various/settings/SettingsTalkback.kt | deepseek-flash | 29.2 |
| Moblin/Various/ShowTaps.swift | app/src/main/java/com/moblin/android/various/ShowTaps.kt | deepseek-flash | 229.9 |
| Moblin/Various/SimpleTimer.swift | app/src/main/java/com/moblin/android/various/SimpleTimer.kt | deepseek-flash | 4.5 |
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
| Moblin/Various/Utils/UiUtils.swift | app/src/main/java/com/moblin/android/various/utils/UiUtils.kt | deepseek-flash | 14.7 |
| Moblin/Various/Utils/Utils.swift | app/src/main/java/com/moblin/android/various/utils/Utils.kt | deepseek-flash | 21.1 |
| Moblin/Various/Utils/WiFiUtils.swift | app/src/main/java/com/moblin/android/various/utils/WiFiUtils.kt | deepseek-flash | 5.1 |
| Moblin/Various/Variables.swift | app/src/main/java/com/moblin/android/various/Variables.kt | deepseek-flash | 20.9 |
| Moblin/Various/WebBrowserController.swift | app/src/main/java/com/moblin/android/various/WebBrowserController.kt | deepseek-flash | 41.9 |
| Moblin/VideoEffects/Alerts/AlertsEffectVideoReader.swift | app/src/main/java/com/moblin/android/videoeffects/alerts/AlertsEffectVideoReader.kt | deepseek-flash | 18.9 |
| Moblin/VideoEffects/AnamorphicLensEffect.swift | app/src/main/java/com/moblin/android/videoeffects/AnamorphicLensEffect.kt | deepseek-flash | 7.7 |
| Moblin/VideoEffects/BingoCardEffect.swift | app/src/main/java/com/moblin/android/videoeffects/BingoCardEffect.kt | deepseek-flash | 103.0 |
| Moblin/VideoEffects/Browser/BrowserEffectServer.swift | app/src/main/java/com/moblin/android/videoeffects/browser/BrowserEffectServer.kt | deepseek-flash | 98.6 |
| Moblin/VideoEffects/CameraManEffect.swift | app/src/main/java/com/moblin/android/videoeffects/CameraManEffect.kt | deepseek-flash | 21.3 |
| Moblin/VideoEffects/ChatEmoteComboEffect.swift | app/src/main/java/com/moblin/android/videoeffects/ChatEmoteComboEffect.kt | deepseek-flash | 95.9 |
| Moblin/VideoEffects/Crt/CrtBarrelDistortionFilter.swift | app/src/main/java/com/moblin/android/videoeffects/crt/CrtBarrelDistortionFilter.kt | deepseek-flash | 13.4 |
| Moblin/VideoEffects/Crt/CrtEffect.swift | app/src/main/java/com/moblin/android/videoeffects/crt/CrtEffect.kt | deepseek-flash | 16.1 |
| Moblin/VideoEffects/Dewarp360/Dewarp360Effect.swift | app/src/main/java/com/moblin/android/videoeffects/dewarp360/Dewarp360Effect.kt | deepseek-flash | 19.1 |
| Moblin/VideoEffects/Dewarp360/Dewarp360Filter.swift | app/src/main/java/com/moblin/android/videoeffects/dewarp360/Dewarp360Filter.kt | deepseek-flash | 5.5 |
| Moblin/VideoEffects/DrawOnStreamEffect.swift | app/src/main/java/com/moblin/android/videoeffects/DrawOnStreamEffect.kt | deepseek-flash | 51.6 |
| Moblin/VideoEffects/FixedHorizonEffect.swift | app/src/main/java/com/moblin/android/videoeffects/FixedHorizonEffect.kt | deepseek-flash | 37.6 |
| Moblin/VideoEffects/FourThreeEffect.swift | app/src/main/java/com/moblin/android/videoeffects/FourThreeEffect.kt | deepseek-flash | 9.6 |
| Moblin/VideoEffects/GrayScaleEffect.swift | app/src/main/java/com/moblin/android/videoeffects/GrayScaleEffect.kt | deepseek-flash | 9.5 |
| Moblin/VideoEffects/ImageEffect.swift | app/src/main/java/com/moblin/android/videoeffects/ImageEffect.kt | deepseek-flash | 7.7 |
| Moblin/VideoEffects/LutEffect.swift | app/src/main/java/com/moblin/android/videoeffects/LutEffect.kt | deepseek-flash | 14.7 |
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
| Moblin/VideoEffects/Text/TextFormatStringLoader.swift | app/src/main/java/com/moblin/android/videoeffects/text/TextFormatStringLoader.kt | deepseek-flash | 73.3 |
| Moblin/VideoEffects/TripleEffect.swift | app/src/main/java/com/moblin/android/videoeffects/TripleEffect.kt | deepseek-flash | 14.0 |
| Moblin/VideoEffects/TwinEffect.swift | app/src/main/java/com/moblin/android/videoeffects/TwinEffect.kt | deepseek-flash | 12.7 |
| Moblin/VideoEffects/VTuber/VTuberVrmEffect.swift | app/src/main/java/com/moblin/android/videoeffects/vtuber/VTuberVrmEffect.kt | deepseek-flash | 7.1 |
| Moblin/VideoEffects/WhirlpoolEffect.swift | app/src/main/java/com/moblin/android/videoeffects/WhirlpoolEffect.kt | deepseek-flash | 12.5 |
| Moblin/View/ControlBar/BatteryView.swift | app/src/main/java/com/moblin/android/view/controlbar/BatteryView.kt | deepseek-flash | 20.0 |
| Moblin/View/ControlBar/ControlBarBackgroundView.swift | app/src/main/java/com/moblin/android/view/controlbar/ControlBarBackgroundView.kt | deepseek-flash | 10.2 |
| Moblin/View/ControlBar/ControlBarUtils.swift | app/src/main/java/com/moblin/android/view/controlbar/ControlBarUtils.kt | deepseek-flash | 7.4 |
| Moblin/View/ControlBar/QuickButton/Chat/Moderation/QuickButtonChatModerationKickView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/moderation/QuickButtonChatModerationKickView.kt | deepseek-flash | 13.1 |
| Moblin/View/ControlBar/QuickButton/Chat/Moderation/QuickButtonChatModerationTwitchView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/moderation/QuickButtonChatModerationTwitchView.kt | deepseek-flash | 33.9 |
| Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatChatterInfoView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/QuickButtonChatChatterInfoView.kt | deepseek-flash | 60.9 |
| Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatLinkConfirmation.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/chat/QuickButtonChatLinkConfirmation.kt | deepseek-flash | 9.8 |
| Moblin/View/ControlBar/QuickButton/QuickButtonAutoSceneSwitcherView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonAutoSceneSwitcherView.kt | deepseek-flash | 8.7 |
| Moblin/View/ControlBar/QuickButton/QuickButtonBitrateView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonBitrateView.kt | deepseek-flash | 37.6 |
| Moblin/View/ControlBar/QuickButton/QuickButtonDjiDevicesView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonDjiDevicesView.kt | deepseek-flash | 3.2 |
| Moblin/View/ControlBar/QuickButton/QuickButtonLiveView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonLiveView.kt | deepseek-flash | 48.3 |
| Moblin/View/ControlBar/QuickButton/QuickButtonLutsView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonLutsView.kt | deepseek-flash | 29.0 |
| Moblin/View/ControlBar/QuickButton/QuickButtonMacrosView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonMacrosView.kt | deepseek-flash | 36.0 |
| Moblin/View/ControlBar/QuickButton/QuickButtonObsView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonObsView.kt | deepseek-flash | 16.6 |
| Moblin/View/ControlBar/QuickButton/QuickButtonSoundBoardView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonSoundBoardView.kt | deepseek-flash | 15.4 |
| Moblin/View/ControlBar/QuickButton/QuickButtonStreamSwitcherView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonStreamSwitcherView.kt | deepseek-flash | 21.0 |
| Moblin/View/ControlBar/StreamButton.swift | app/src/main/java/com/moblin/android/view/controlbar/StreamButton.kt | deepseek-flash | 15.4 |
| Moblin/View/ControlBar/ThermalStateSheetView.swift | app/src/main/java/com/moblin/android/view/controlbar/ThermalStateSheetView.kt | deepseek-flash | 18.3 |
| Moblin/View/ExternalDisplay/ExternalDisplayView.swift | app/src/main/java/com/moblin/android/view/externaldisplay/ExternalDisplayView.kt | deepseek-flash | 13.6 |
| Moblin/View/Main/KeyPressView.swift | app/src/main/java/com/moblin/android/view/main/KeyPressView.kt | deepseek-flash | 4.1 |
| Moblin/View/Main/LockScreenView.swift | app/src/main/java/com/moblin/android/view/main/LockScreenView.kt | deepseek-flash | 4.1 |
| Moblin/View/Main/SnapshotCountdownView.swift | app/src/main/java/com/moblin/android/view/main/SnapshotCountdownView.kt | deepseek-flash | 3.8 |
| Moblin/View/Main/StealthModeView.swift | app/src/main/java/com/moblin/android/view/main/StealthModeView.kt | deepseek-flash | 79.5 |
| Moblin/View/Settings/About/AboutAttributionsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/about/AboutAttributionsSettingsView.kt | deepseek-flash | 20.8 |
| Moblin/View/Settings/BitratePresets/BitratePresetsPresetSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/bitratepresets/BitratePresetsPresetSettingsView.kt | deepseek-flash | 19.8 |
| Moblin/View/Settings/BitratePresets/BitratePresetsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/bitratepresets/BitratePresetsSettingsView.kt | deepseek-flash | 55.5 |
| Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDeviceScannerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/blacksharkcoolers/BlackSharkCoolerDeviceScannerSettingsView.kt | deepseek-flash | 24.8 |
| Moblin/View/Settings/Camera/CameraControls/CameraControlsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/cameracontrols/CameraControlsView.kt | deepseek-flash | 3.7 |
| Moblin/View/Settings/Camera/FixedHorizon/FixedHorizonView.swift | app/src/main/java/com/moblin/android/view/settings/camera/fixedhorizon/FixedHorizonView.kt | deepseek-flash | 3.3 |
| Moblin/View/Settings/Camera/TapScreenToFocus/TapScreenToFocusSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/tapscreentofocus/TapScreenToFocusSettingsView.kt | deepseek-flash | 9.9 |
| Moblin/View/Settings/Camera/VideoStabilization/VideoStabilizationSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/videostabilization/VideoStabilizationSettingsView.kt | deepseek-flash | 8.7 |
| Moblin/View/Settings/Camera/Zoom/ZoomPresetSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/zoom/ZoomPresetSettingsView.kt | deepseek-flash | 4.1 |
| Moblin/View/Settings/Camera/Zoom/ZoomSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/zoom/ZoomSettingsView.kt | deepseek-flash | 6.4 |
| Moblin/View/Settings/Camera/Zoom/ZoomSwitchToSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/camera/zoom/ZoomSwitchToSettingsView.kt | deepseek-flash | 34.7 |
| Moblin/View/Settings/CatPrinters/CatPrinterScannerSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/catprinters/CatPrinterScannerSettingsView.kt | deepseek-flash | 53.7 |
| Moblin/View/Settings/Chat/ChatFiltersSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/chat/ChatFiltersSettingsView.kt | deepseek-flash | 7.0 |
| Moblin/View/Settings/Chat/ChatSettingsAppearanceView.swift | app/src/main/java/com/moblin/android/view/settings/chat/ChatSettingsAppearanceView.kt | deepseek-flash | 15.1 |
| Moblin/View/Settings/Chat/ChatTextToSpeechSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/chat/ChatTextToSpeechSettingsView.kt | deepseek-flash | 13.8 |
| Moblin/View/Settings/Debug/DebugLogSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/debug/DebugLogSettingsView.kt | deepseek-flash | 34.2 |
| Moblin/View/Settings/Debug/DebugVideoSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/debug/DebugVideoSettingsView.kt | deepseek-flash | 86.7 |
| Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorQuickButtonsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/deeplinkcreator/DeepLinkCreatorQuickButtonsSettingsView.kt | deepseek-flash | 36.5 |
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
| Moblin/View/Settings/Ingests/WhepClient/WhepClientStreamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/ingests/whepclient/WhepClientStreamSettingsView.kt | deepseek-flash | 10.2 |
| Moblin/View/Settings/Location/LocationSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/location/LocationSettingsView.kt | deepseek-flash | 7.3 |
| Moblin/View/Settings/Macros/MacrosSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/macros/MacrosSettingsView.kt | deepseek-flash | 22.4 |
| Moblin/View/Settings/MediaPlayer/MediaPlayerFileSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/mediaplayer/MediaPlayerFileSettingsView.kt | deepseek-flash | 21.9 |
| Moblin/View/Settings/MediaPlayer/MediaPlayersSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/mediaplayer/MediaPlayersSettingsView.kt | deepseek-flash | 5.6 |
| Moblin/View/Settings/MoblinCloud/MoblinCloudSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/moblincloud/MoblinCloudSettingsView.kt | deepseek-flash | 12.9 |
| Moblin/View/Settings/Moblink/MoblinkSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/moblink/MoblinkSettingsView.kt | deepseek-flash | 36.7 |
| Moblin/View/Settings/Recordings/RecordingsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/recordings/RecordingsSettingsView.kt | deepseek-flash | 46.7 |
| Moblin/View/Settings/RemoteControl/RemoteControlSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/remotecontrol/RemoteControlSettingsView.kt | deepseek-flash | 34.8 |
| Moblin/View/Settings/Scenes/AutoSwitchers/AutoSwitchersSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/autoswitchers/AutoSwitchersSettingsView.kt | deepseek-flash | 127.3 |
| Moblin/View/Settings/Scenes/DisconnectProtection/DisconnectProtectionSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/disconnectprotection/DisconnectProtectionSettingsView.kt | deepseek-flash | 31.4 |
| Moblin/View/Settings/Scenes/ScenesSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/ScenesSettingsView.kt | deepseek-flash | 14.1 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsKickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/alerts/WidgetAlertsKickSettingsView.kt | deepseek-flash | 82.2 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsMoblinCloudSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/alerts/WidgetAlertsMoblinCloudSettingsView.kt | deepseek-flash | 3.6 |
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
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardImageSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardImageSettingsView.kt | deepseek-flash | 21.5 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardScoreboardSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardScoreboardSettingsView.kt | deepseek-flash | 31.0 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardSlideshowSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardSlideshowSettingsView.kt | deepseek-flash | 57.2 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardTextSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardTextSettingsView.kt | deepseek-flash | 12.3 |
| Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardWheelOfLuckSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/widget/wizard/WidgetWizardWheelOfLuckSettingsView.kt | deepseek-flash | 27.5 |
| Moblin/View/Settings/Scenes/Widgets/WidgetsSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/scenes/widgets/WidgetsSettingsView.kt | deepseek-flash | 6.6 |
| Moblin/View/Settings/SelfieStick/SelfieStickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/selfiestick/SelfieStickSettingsView.kt | deepseek-flash | 6.7 |
| Moblin/View/Settings/StreamingHistory/StreamingHistorySettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streaminghistory/StreamingHistorySettingsView.kt | deepseek-flash | 43.9 |
| Moblin/View/Settings/StreamingHistory/StreamingHistoryStreamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streaminghistory/StreamingHistoryStreamSettingsView.kt | deepseek-flash | 33.7 |
| Moblin/View/Settings/Streams/Stream/Audio/StreamAudioSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/audio/StreamAudioSettingsView.kt | deepseek-flash | 69.7 |
| Moblin/View/Settings/Streams/Stream/Chat/StreamEmotesSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/chat/StreamEmotesSettingsView.kt | deepseek-flash | 7.8 |
| Moblin/View/Settings/Streams/Stream/GoLiveNotification/GoLiveNotificationSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/golivenotification/GoLiveNotificationSettingsView.kt | deepseek-flash | 57.9 |
| Moblin/View/Settings/Streams/Stream/Kick/StreamKickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/kick/StreamKickSettingsView.kt | deepseek-flash | 66.7 |
| Moblin/View/Settings/Streams/Stream/Mobcam/StreamMobcamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/mobcam/StreamMobcamSettingsView.kt | deepseek-flash | 2.2 |
| Moblin/View/Settings/Streams/Stream/RealtimeIrl/StreamRealtimeIrlSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/realtimeirl/StreamRealtimeIrlSettingsView.kt | deepseek-flash | 6.8 |
| Moblin/View/Settings/Streams/Stream/Recording/StreamRecordingAudioSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/recording/StreamRecordingAudioSettingsView.kt | deepseek-flash | 16.2 |
| Moblin/View/Settings/Streams/Stream/Rist/StreamRistSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/rist/StreamRistSettingsView.kt | deepseek-flash | 12.3 |
| Moblin/View/Settings/Streams/Stream/Rtmp/StreamRtmpSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/rtmp/StreamRtmpSettingsView.kt | deepseek-flash | 17.6 |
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
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightFaceView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightFaceView.kt | deepseek-flash | 8.4 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightPinchView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightPinchView.kt | deepseek-flash | 5.3 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightPixellateView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightPixellateView.kt | deepseek-flash | 8.5 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightTorchView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightTorchView.kt | deepseek-flash | 5.4 |
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightWhirlpoolView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightWhirlpoolView.kt | deepseek-flash | 9.2 |
| Moblin/View/Stream/Overlay/Right/ZoomPresetSelctorView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/ZoomPresetSelctorView.kt | deepseek-flash | 7.2 |
| Moblin/View/Stream/Overlay/Right/ZoomSliderView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/ZoomSliderView.kt | deepseek-flash | 46.2 |
| Moblin/View/Stream/Overlay/StreamOverlayDebugView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/StreamOverlayDebugView.kt | deepseek-flash | 5.2 |
| Moblin/View/Stream/Overlay/StreamOverlayNavigationView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/StreamOverlayNavigationView.kt | deepseek-flash | 14.2 |
| Moblin/View/Stream/Overlay/StreamOverlayRightView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/StreamOverlayRightView.kt | deepseek-flash | 29.4 |
| Moblin/View/Stream/StreamGridView.swift | app/src/main/java/com/moblin/android/view/stream/StreamGridView.kt | deepseek-flash | 4.0 |
| Moblin/View/Stream/StreamOverlayView.swift | app/src/main/java/com/moblin/android/view/stream/StreamOverlayView.kt | deepseek-flash | 13.3 |
| Moblin/View/Stream/StreamViewLayout.swift | app/src/main/java/com/moblin/android/view/stream/StreamViewLayout.kt | deepseek-flash | 14.0 |
| Moblin/View/Stream/TallyView.swift | app/src/main/java/com/moblin/android/view/stream/TallyView.kt | deepseek-flash | 30.2 |
| Moblin/View/Utils/AddButtonView.swift | app/src/main/java/com/moblin/android/view/utils/AddButtonView.kt | deepseek-flash | 2.6 |
| Moblin/View/Utils/BorderlessButtonView.swift | app/src/main/java/com/moblin/android/view/utils/BorderlessButtonView.kt | deepseek-flash | 2.4 |
| Moblin/View/Utils/ChatActionButtonsView.swift | app/src/main/java/com/moblin/android/view/utils/ChatActionButtonsView.kt | deepseek-flash | 67.2 |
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
| Moblin/View/Utils/InfoBannerView.swift | app/src/main/java/com/moblin/android/view/utils/InfoBannerView.kt | deepseek-flash | 5.5 |
| Moblin/View/Utils/MultiLineTextFieldView.swift | app/src/main/java/com/moblin/android/view/utils/MultiLineTextFieldView.kt | deepseek-flash | 18.7 |
| Moblin/View/Utils/OpenAiSettingsView.swift | app/src/main/java/com/moblin/android/view/utils/OpenAiSettingsView.kt | deepseek-flash | 14.4 |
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
