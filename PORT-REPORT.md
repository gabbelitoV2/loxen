# Port report

Generated 2026-12-14T08:49:47+00:00

## Summary

| tier | done | error | stale | pending | skipped |
|---|---|---|---|---|---|
| logic | 116 | 51 | 0 | 0 | 0 |
| platform | 39 | 20 | 0 | 0 | 0 |
| test | 76 | 23 | 0 | 0 | 0 |
| media | 90 | 72 | 0 | 0 | 0 |
| ui | 257 | 137 | 0 | 0 | 0 |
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

- Common/Various/CommonUtils.swift: 402 Insufficient Balance (request_id: 1c5037c6-913c-4ab8-bcf7-059731a9ffa5) (path: /anthropic/v1/messages, type: billing_error)
- Common/Various/Validate.swift: 402 Insufficient Balance (request_id: a8e1cc1d-ec7f-4be1-a519-ea2921892924) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/BlackSharkCooler/BlackSharkCoolerDevice.swift: 402 Insufficient Balance (request_id: 595b556b-41da-41b6-b851-c552ddba6f52) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/CatPrinter/CatPrinter.swift: 402 Insufficient Balance (request_id: c2a5d6db-c6e9-477f-b757-0b71cd2322d6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Dji/DjiDevice/DjiDevice.swift: 402 Insufficient Balance (request_id: 22ada198-981e-40b0-b6b8-9bfa18157be4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Dji/DjiDevice/DjiDeviceMessage.swift: 402 Insufficient Balance (request_id: bb3013d6-a96a-4f6d-862c-6befe9586119) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Dji/DjiDevice/DjiDeviceModel.swift: 402 Insufficient Balance (request_id: b63fcec8-3a5f-4284-9234-a03fca10719b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/ElevenLabs/ElevenLabs.swift: 402 Insufficient Balance (request_id: 91bf9cf4-df1f-4c2e-b2de-846ccaefb22f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Emotes/Seventv.swift: 402 Insufficient Balance (request_id: d93c78fb-acec-403e-920d-cb147ffac9e8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/GoPro/GoProBleProtocol.swift: 402 Insufficient Balance (request_id: b16061cb-1e13-4253-a920-36e77631ee48) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/GoPro/GoProDevice.swift: 402 Insufficient Balance (request_id: 0a250433-83b1-4cd8-b043-690e14c6b96c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/Tesla/TeslaVehicle.swift: 402 Insufficient Balance (request_id: 28656f2f-a295-4e03-aaee-3da44db0541a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/TtsMonster/TtsMonster.swift: 402 Insufficient Balance (request_id: 602f5897-c105-43af-8f64-909d9dba9880) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Integrations/WorkoutDevice/WorkoutDeviceCyclingPower.swift: 402 Insufficient Balance (request_id: c5161acf-b280-4345-a5a3-9ae69f54d4aa) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/AdaptiveBitrate/AdaptiveBitrate.swift: 402 Insufficient Balance (request_id: a7cc3863-ed89-4bcc-8753-4c69635b0a38) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Codec/Audio/AudioEncoder.swift: 402 Insufficient Balance (request_id: b59bb94e-d6ba-4a93-bc83-2d8d6eea4f4a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Codec/Video/VideoEncoderSettings.swift: 402 Insufficient Balance (request_id: 981b3fa5-b0be-4090-adbd-95b40755bb98) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Extension/VTDecompressionSession+Extension.swift: 402 Insufficient Balance (request_id: bcec164b-3438-4109-b721-c096ef8e9f13) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Audio/AudioUnit.swift: 402 Insufficient Balance (request_id: f6205ff8-982d-4d6a-a885-53cf8c319a92) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/MacScreenCapture.swift: 402 Insufficient Balance (request_id: 617fab45-fce6-4f29-8c91-196f34966d00) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/MacScreenCaptureTarget.swift: 402 Insufficient Balance (request_id: 81903c27-8ddc-4512-8bad-a32a9a23b48a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Processor.swift: 402 Insufficient Balance (request_id: 8fe354ba-b752-4a1c-8184-31144b012e5d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/BufferedVideo.swift: 402 Insufficient Balance (request_id: ef1ba656-61fb-4e15-a537-e86b2ce779ce) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/PreviewView.swift: 402 Insufficient Balance (request_id: 099f21ee-d132-48c8-96d5-d9094eaf6b37) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoCaptureSession.swift: 402 Insufficient Balance (request_id: 32df9418-19c2-4f9e-b368-51de5268474e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoEffect.swift: 402 Insufficient Balance (request_id: cd28e022-db32-48f2-830a-23eecb5a328f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoEffectsProcessor.swift: 402 Insufficient Balance (request_id: b7acde18-949e-4b91-a7fb-cf836a46788d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Media/Video/VideoUnit.swift: 402 Insufficient Balance (request_id: cc875bd6-2e09-44af-bb79-301626684870) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Adts.swift: 402 Insufficient Balance (request_id: 5e67ff26-0d08-4fa0-a601-ebbd9eef0ce0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Avc/AvcNalUnit.swift: 402 Insufficient Balance (request_id: 79290359-673a-4ed0-8717-ec9e70a085e8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Avc/MpegTsVideoConfigAvc.swift: 402 Insufficient Balance (request_id: acd9e2e6-9f5c-4af2-847c-19d200d9aa5c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/Hevc/HevcNalUnit.swift: 402 Insufficient Balance (request_id: deb582ca-9654-406a-a641-98b7fd559751) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/MpegTsAudioConfig.swift: 402 Insufficient Balance (request_id: 5af2d93b-8e8e-4de4-879c-a08f20b20131) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/MpegTsPacketizedElementaryStream.swift: 402 Insufficient Balance (request_id: 69581887-954c-4ae7-b571-57fd9ca7f0e5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Mpeg/MpegTsWriter.swift: 402 Insufficient Balance (request_id: ff884591-8b1b-471d-9011-d68403bb8897) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Rist/RistStream.swift: 402 Insufficient Balance (request_id: 8dcd6bca-b3e0-4a44-a9f5-3887fb765df8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Srt/SrtSender.swift: 402 Insufficient Balance (request_id: 4fb8fa2d-185e-47a8-b43f-aeafff8bb070) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Srt/SrtSocketOption.swift: 402 Insufficient Balance (request_id: d8d17c26-ac36-45be-ae5f-14259ac0f98d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Srt/SrtStreamOfficial.swift: 402 Insufficient Balance (request_id: 8cd36489-8350-4f6f-8782-b09a38bdb68d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Util/ByteReader.swift: 402 Insufficient Balance (request_id: e1157f4d-4024-47af-a181-30d52b10d074) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Util/ByteWriter.swift: 402 Insufficient Balance (request_id: 166f4ebe-422f-473e-a95b-b1d5a29f4e07) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/HaishinKit/Whip/WhipStream.swift: 402 Insufficient Balance (request_id: 0ea61589-78ca-4674-ab97-46c52dcc969e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/MobcamIngestClient.swift: 402 Insufficient Balance (request_id: 473426c7-0ac2-486c-b2fe-41673c634ea4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/MobcamStreamProtocol.swift: 402 Insufficient Balance (request_id: 62cecd87-1d06-4e9c-aec3-b424137e0e7d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/MobcamStream/Usbmux.swift: 402 Insufficient Balance (request_id: 2cfb2332-6968-4f1b-a9b7-1aab6ddd4cf9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServer.swift: 402 Insufficient Balance (request_id: f67e659b-6352-47b1-806f-96da42031958) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServerChunkStream.swift: 402 Insufficient Balance (request_id: 4cd60d26-e226-44b0-9c0d-7de8ad822dd4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtmpServer/RtmpServerClient.swift: 402 Insufficient Balance (request_id: f05a5548-43dc-42ad-a937-65e973ebfa5e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtspClient/RtspClient.swift: 402 Insufficient Balance (request_id: 320b50dd-10b5-4eda-8339-4e712376ee45) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/RtspClient/RtspTransport.swift: 402 Insufficient Balance (request_id: 2709f973-8a2d-43b0-911d-02e1160754c1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/RemoteConnection.swift: 402 Insufficient Balance (request_id: 3ae6027b-7ae2-412a-9818-fc9cfd67b914) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/SrtAckDeduplicator.swift: 402 Insufficient Balance (request_id: 6b476735-c7b2-4c15-877b-3ae10127da0c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Srtla/Client/SrtlaClient.swift: 402 Insufficient Balance (request_id: 9a408dfc-6700-40b2-be78-a9fecf5bdc64) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Webrtc/WebrtcCommon.swift: 402 Insufficient Balance (request_id: 637a25b6-8cee-48c0-a22e-9b4ad536c22d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Media/Webrtc/WebrtcIngestClient.swift: 402 Insufficient Balance (request_id: 7aa7741d-91af-467c-a3f1-513c06dc63ce) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/MoblinApp.swift: 402 Insufficient Balance (request_id: 76f0b24c-054f-4ccb-a917-36cc7d825ca6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Moblink/MoblinkStreamer.swift: 402 Insufficient Balance (request_id: f93985f0-17a3-40cd-a832-3111aa691f78) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Obs/ObsWebSocket.swift: 402 Insufficient Balance (request_id: 27bb19e6-ab18-4790-af54-e69af37a27ba) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControl.swift: 402 Insufficient Balance (request_id: 7451e9f9-b111-4350-85b8-b99076737d95) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlAssistant.swift: 402 Insufficient Balance (request_id: 86f0af98-b842-4d5d-b01e-86c03056284c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlChatConfigValidation.swift: 402 Insufficient Balance (request_id: 09676c45-be45-4b09-8de0-0c83cb94ef8c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlMacrosValidation.swift: 402 Insufficient Balance (request_id: d2c76eca-3f2a-4298-bd6f-2abf761ebd5b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlSceneConfigValidation.swift: 402 Insufficient Balance (request_id: d364e476-78e6-4b87-894c-c41d24fdff01) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlStreamConfigValidation.swift: 402 Insufficient Balance (request_id: 74b1c4fa-ab66-4356-8e2d-2b38000a5caa) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/RemoteControl/RemoteControlStreamer.swift: 402 Insufficient Balance (request_id: 9253cce3-b4a4-458c-a4f7-2f4b4c632768) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Doink/DoinkApi.swift: 402 Insufficient Balance (request_id: dbb9e3d1-0f13-4dc1-bf58-fd2d0037ddab) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Doink/DoinkAuth.swift: 402 Insufficient Balance (request_id: 9bc7c426-7dae-4a5c-aa14-0214bff82253) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Kick/KickApi.swift: 402 Insufficient Balance (request_id: 7f599e89-1a92-486d-8369-1e5e9f1ed100) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Kick/KickPusher.swift: 402 Insufficient Balance (request_id: a48708cf-1379-4361-9692-066b04a486fe) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/OpenStreamingPlatform/OpenStreamingPlatformChat.swift: 402 Insufficient Balance (request_id: bd3f6a23-c589-46a2-b3d3-86d5533396c0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Twitch/TwitchApi.swift: 402 Insufficient Balance (request_id: 7e1d4db6-3b95-4602-80d7-eb74ba64367d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/Twitch/TwitchChat.swift: 402 Insufficient Balance (request_id: 2cc38739-5b90-4614-9ce7-653e84e277f6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/StreamingPlatforms/YouTube/YouTubeApi.swift: 402 Insufficient Balance (request_id: 5e5a38ce-e228-47d5-a63a-49aee0ef13f8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/AnimatedImageSource.swift: 402 Insufficient Balance (request_id: 74b3ea4b-2320-480d-800a-96c2c70f12bc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/ChatBotCommand.swift: 402 Insufficient Balance (request_id: a481f476-4d9d-413c-9c6a-52e65c9b924e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/FeatureVideos.swift: 402 Insufficient Balance (request_id: 4f637a56-76c2-4421-9ff4-a22b27510f94) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/MacUpdate.swift: 402 Insufficient Balance (request_id: a4234e5f-953d-4ad4-8f64-cc07dc3f0218) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Managers/WeatherManager.swift: 402 Insufficient Balance (request_id: f27dfb87-65aa-44bd-8780-696c124682e0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Media.swift: 402 Insufficient Balance (request_id: df0bb38d-a08d-41ca-b3aa-2959bce79571) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/MoblinSettingsUrl.swift: 402 Insufficient Balance (request_id: b42cfc9a-6e41-41ee-9354-86d5da53fa04) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/Chat/ChatProvider.swift: 402 Insufficient Balance (request_id: 3821a297-83b1-4a3b-86bf-c40b5f71bc46) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/Model.swift: 402 Insufficient Balance (request_id: 8755fa41-da2f-4483-a059-90321c8cfb89) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAppMode.swift: 402 Insufficient Balance (request_id: df5f27d4-ec12-457e-8bb7-d8ecb629add3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelAudio.swift: 402 Insufficient Balance (request_id: d9e52088-70ef-4fe4-b90b-b0245fe4f509) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelBlackSharkCoolerDevice.swift: 402 Insufficient Balance (request_id: 0c5bd30d-124d-440c-82a3-3430fe9c5faf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelCamera.swift: 402 Insufficient Balance (request_id: a4907c22-e341-4b15-a267-345229092b67) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelCatPrinters.swift: 402 Insufficient Balance (request_id: d259a1ca-0df0-45f9-8072-58b2ac1b2a5b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelChat.swift: 402 Insufficient Balance (request_id: 2e8a7a36-1a1a-4ef9-9d20-541a61df2a35) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelChatBot.swift: 402 Insufficient Balance (request_id: e0f19997-f593-4299-ab23-c8efeee1633c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelDoink.swift: 402 Insufficient Balance (request_id: 06575869-7d42-4b1c-80ae-43325583083a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelLocation.swift: 402 Insufficient Balance (request_id: f7f3f609-90aa-4727-b22b-ab88dbd0c1ba) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacGlobalHotkeys.swift: 402 Insufficient Balance (request_id: f044b4a1-ddaa-449d-8161-7c1c19fc5f4b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacStatusItem.swift: 402 Insufficient Balance (request_id: 26f8c886-12b3-4ba2-8d07-72134d73dda1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacUpdate.swift: 402 Insufficient Balance (request_id: 6ea13c01-816c-4543-8352-fb47fb04419e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMacros.swift: 402 Insufficient Balance (request_id: e0f8d1c1-6ebd-4fd5-97a4-42829488ecb7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMediaPlayer.swift: 402 Insufficient Balance (request_id: 87a90b82-146d-4f23-a7ad-fea07d3f98a4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMobcamClient.swift: 402 Insufficient Balance (request_id: 71b7224e-970a-4084-b919-665eb0a4ce2b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMoblinCloud.swift: 402 Insufficient Balance (request_id: e430d10c-cfe5-4f19-b58e-7c780cbf3926) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelMoblink.swift: 402 Insufficient Balance (request_id: a8a27c93-5ff1-4c88-a5e1-abb6d8aa6810) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelObs.swift: 402 Insufficient Balance (request_id: 93357e23-cf6c-4f26-b059-be0357de8397) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControl.swift: 402 Insufficient Balance (request_id: a327be73-7bb7-48c7-93ab-5242e2656127) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlChat.swift: 402 Insufficient Balance (request_id: 841e7b81-ca43-4744-87a4-cb97f13e6730) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlMacros.swift: 402 Insufficient Balance (request_id: 244bfddf-4d3c-4278-8577-ac893e2c06ac) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlScenes.swift: 402 Insufficient Balance (request_id: 07f2a9a1-8e21-43b3-bd74-759f79d2f60f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlSettingsUpdate.swift: 402 Insufficient Balance (request_id: 732ede7b-2c57-4467-a112-4e3bab43fc2c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRemoteControlStreams.swift: 402 Insufficient Balance (request_id: 97bb591e-7772-4ad4-858e-b702c8ac0769) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelResolvedScene.swift: 402 Insufficient Balance (request_id: 9e1eeafb-ce67-4ada-ab5d-377cb7e6d383) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRtmpServer.swift: 402 Insufficient Balance (request_id: adb8ea1c-e5a5-4b84-811e-64e677da40cb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelRtspClient.swift: 402 Insufficient Balance (request_id: da22935f-f551-489c-8636-cbcc750d31d7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelScene.swift: 402 Insufficient Balance (request_id: 39804848-1673-430c-818a-993768fb2227) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSceneEditor.swift: 402 Insufficient Balance (request_id: 644b871d-dcc1-4321-98ce-6626db950e4d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelScreenCapture.swift: 402 Insufficient Balance (request_id: 9179e3f6-8db0-4113-ba41-65e26a126d72) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSettingsImportExport.swift: 402 Insufficient Balance (request_id: 7ce4bbb1-0cd4-48cb-9228-83fd64199d8e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSettingsUrl.swift: 402 Insufficient Balance (request_id: 454dbb3e-e141-4b62-8d34-18559c8a46f4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelSrtClient.swift: 402 Insufficient Balance (request_id: 29b1d1a7-4f62-4931-9ba7-ae113ef4e489) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelStream.swift: 402 Insufficient Balance (request_id: 05ee1f50-8208-469d-95f9-fb84dff51f01) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelStreamWizard.swift: 402 Insufficient Balance (request_id: 3ccb8e05-71ac-4417-93c8-7f14d8b05f50) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelTwitch.swift: 402 Insufficient Balance (request_id: 5c0ee0ba-a222-4a3e-aa5b-6a554b112f1d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelWebBrowser.swift: 402 Insufficient Balance (request_id: f6faa3a5-6941-49b6-b595-96992b50b812) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelWhipServer.swift: 402 Insufficient Balance (request_id: 389fb143-9078-49e8-ba2b-44ef6f6b2f6a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Model/ModelWorkoutDevice.swift: 402 Insufficient Balance (request_id: 54c1aefd-3895-4f87-afbc-10037daf3eb1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/Settings.swift: 402 Insufficient Balance (request_id: aed8c4ba-641d-4e9d-ba6b-aad1772e1546) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsAudio.swift: 402 Insufficient Balance (request_id: fe1649a7-a166-44df-8190-9c461ceff48d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsChat.swift: 402 Insufficient Balance (request_id: 17e5fb3d-004a-4673-9331-9286528505ee) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsDebug.swift: 402 Insufficient Balance (request_id: f157c416-0295-4452-9ce6-fc20244dff3a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsGimbal.swift: 402 Insufficient Balance (request_id: ec96118d-b28e-413d-8ac0-3e3d7b46a96a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsIngests.swift: 402 Insufficient Balance (request_id: 8883252c-5792-48ae-a882-49818365cb71) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsKeyboard.swift: 402 Insufficient Balance (request_id: 2fc332d1-9c8b-4385-a6f4-29185780e7ff) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsMacros.swift: 402 Insufficient Balance (request_id: 47b27e87-1bb4-4b89-a34d-1247d2921cc0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsQuickButtons.swift: 402 Insufficient Balance (request_id: 0d46e81a-0087-4dc9-9b6b-323107d092d1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsRemoteControl.swift: 402 Insufficient Balance (request_id: 26479ad7-13f8-4db8-aeb8-828b3f7625bd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsScene.swift: 402 Insufficient Balance (request_id: 93c1afef-a27c-440f-86a8-44cd70be6d2b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsScreenCapture.swift: 402 Insufficient Balance (request_id: dbfac38a-ff4f-4438-ae77-129ae8299908) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Settings/SettingsStream.swift: 402 Insufficient Balance (request_id: f7d01373-f029-4e89-8ec8-11fe9295a92c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/Various/Utils/LocationUtils.swift: 402 Insufficient Balance (request_id: ea782d73-db92-4144-b4f7-82bcea4dfa52) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffect.swift: 402 Insufficient Balance (request_id: 8902e2a5-abf9-4176-8bfa-ee869e863060) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffectFace.swift: 402 Insufficient Balance (request_id: 4c73ee10-3c11-42a5-a77c-5f34e860620d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Alerts/AlertsEffectMedia.swift: 402 Insufficient Balance (request_id: 4aeffe49-d6fd-4f7f-b409-5d12bc5df56e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Browser/BrowserEffect.swift: 402 Insufficient Balance (request_id: eba34e20-45c1-4c84-8857-2a9978122ef0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ChatEffect.swift: 402 Insufficient Balance (request_id: 103ab09e-71e5-4207-92f0-35f5d74778bd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/EffectUtils.swift: 402 Insufficient Balance (request_id: 2a7e6eef-3147-473d-949f-c826931af8d4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/MapEffect.swift: 402 Insufficient Balance (request_id: 405b82f7-bb4f-45f7-80ed-45f9e219056e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/PngTuberEffect.swift: 402 Insufficient Balance (request_id: f9e4315e-317b-43b5-9c4a-d885c14e8e77) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/PomodoroTimerEffect.swift: 402 Insufficient Balance (request_id: cd258945-da2e-4436-8374-521761af72e2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ReactionEffect.swift: 402 Insufficient Balance (request_id: 4816470c-f7e1-4ca0-808e-fc07506de4a4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ReactionEffectDragon.swift: 402 Insufficient Balance (request_id: e807a123-8346-47ae-9724-c94cc4a8aee0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Replay/ReplayEffect.swift: 402 Insufficient Balance (request_id: 856c672b-daa5-4906-b524-4037535140d3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/ShapeEffect.swift: 402 Insufficient Balance (request_id: 11dc97e6-67d2-4e1f-801a-c4d51131dcbd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/SmoothMapEffect.swift: 402 Insufficient Balance (request_id: bb8b8ddf-c2ae-4c1a-a453-c42572ed5751) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/Text/TextEffectFormatter.swift: 402 Insufficient Balance (request_id: 73ef8ba7-a0e3-4e76-a0fb-05957610da22) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VTuber/VTuberEffect.swift: 402 Insufficient Balance (request_id: 343335f3-9546-41b8-be38-5d05b9413994) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/VTuber/VTuberLive2DEffect.swift: 402 Insufficient Balance (request_id: cbd844c0-a6e7-4451-93d5-b9a7e38cb482) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/VideoEffects/WheelOfLuckEffect.swift: 402 Insufficient Balance (request_id: 8d98b99c-377d-40da-9962-ed2dd737a027) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/ControlBarLandscapeView.swift: 402 Insufficient Balance (request_id: 36d638cb-e65f-4342-8cbf-5a93bba4c4a9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/ControlBarPortraitView.swift: 402 Insufficient Balance (request_id: 6280105a-d2c0-4c44-89a5-43d3dd04c918) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatModerationView.swift: 402 Insufficient Balance (request_id: a752c440-5c9a-4ba7-a271-dee3645ede9d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/Chat/QuickButtonChatView.swift: 402 Insufficient Balance (request_id: 597dc06f-297a-405d-881c-a62355fd563f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonGoProView.swift: 402 Insufficient Balance (request_id: b1bfe379-f62b-4fcf-bc07-5d1a6f00d917) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonReactionsView.swift: 402 Insufficient Balance (request_id: 927e21c8-d8a1-410e-acbf-b0c76bffd38c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonSceneWidgetsView.swift: 402 Insufficient Balance (request_id: 7274c77a-b377-407f-be8b-78268dc70cbf) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/QuickButtonWidgetControlsView.swift: 402 Insufficient Balance (request_id: 8cae9e45-4c2f-456d-9eea-e7981d223e0f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorGeometry.swift: 402 Insufficient Balance (request_id: 70a23050-9ba2-429c-9cfa-f0c6ce6da5f0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorView.swift: 402 Insufficient Balance (request_id: 14a3eae9-8652-4d49-be7b-30158724b474) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButtonsFilterView.swift: 402 Insufficient Balance (request_id: 403a5d1d-2335-49b6-8440-b85ffd589ffe) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/QuickButtonsView.swift: 402 Insufficient Balance (request_id: 28ad7f84-f98b-414b-be1f-081f33f1968e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/ControlBar/RemoteControlAssistant/ControlBarRemoteControlAssistantView.swift: 402 Insufficient Balance (request_id: e89bde3c-14fb-495d-a618-3d5061f17c87) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/MainView.swift: 402 Insufficient Balance (request_id: aae8fe1c-ef77-45d2-8afc-7c8072728abe) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/About/AboutSettingsView.swift: 402 Insufficient Balance (request_id: 517e88a5-c1ea-4af6-967c-67d9525ff194) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/About/AboutVersionHistorySettingsView.swift: 402 Insufficient Balance (request_id: 5681cb06-21b3-4a90-af09-56f392f928d1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/AppleMusic/AppleMusicSettingsView.swift: 402 Insufficient Balance (request_id: ea348ba0-43f7-4188-959b-1a085b76ecee) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 3faa5451-6ef9-43d7-8b29-4f24a6031a47) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/BlackSharkCoolers/BlackSharkCoolerDevicesSettingsView.swift: 402 Insufficient Balance (request_id: c8824804-73d5-497b-8c71-e527050f9eb5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Camera/CameraSettingsView.swift: 402 Insufficient Balance (request_id: 1e62ad2a-45de-4516-a99a-01d138bd490e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Camera/MirrorFrontCamera/MirrorFrontCameraView.swift: 402 Insufficient Balance (request_id: 7f23b688-99d1-4ca3-9f28-baac73681de0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/CatPrinters/CatPrinterSettingsView.swift: 402 Insufficient Balance (request_id: 0ad1de04-7146-45a4-8c51-251cceb016ea) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/CatPrinters/CatPrintersSettingsView.swift: 402 Insufficient Balance (request_id: 535443c5-3639-4b24-abf2-84dc145ff3eb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatBotSettingsView.swift: 402 Insufficient Balance (request_id: 8159991e-d52b-4b72-b216-934dfa036fd8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatNicknamesSettingsView.swift: 402 Insufficient Balance (request_id: a66d3f03-15bd-4bca-a134-b03a85f62b6e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatSettingsLayoutView.swift: 402 Insufficient Balance (request_id: 31679260-727c-4f14-a89d-fb3e91dc45ff) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Chat/ChatSettingsView.swift: 402 Insufficient Balance (request_id: 68644658-37c5-42eb-bc8b-e304c8749269) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Debug/DebugSettingsView.swift: 402 Insufficient Balance (request_id: b6953791-5bdd-4c8d-a574-55181043f8e3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorSettingsView.swift: 402 Insufficient Balance (request_id: f548682a-a918-4097-8550-882382c3343b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorStreamSettingsView.swift: 402 Insufficient Balance (request_id: 5d707070-717e-4bf9-9089-3e317156124f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DeepLinkCreator/DeepLinkCreatorStreamsSettingsView.swift: 402 Insufficient Balance (request_id: 843d2a94-f795-4f64-a451-9819ff361807) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Display/LocalOverlays/LocalOverlaysStatusSettingsView.swift: 402 Insufficient Balance (request_id: 4b9b5c05-438a-461c-87ab-c5eed21bf7ea) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DjiDevices/DjiDeviceSettingsView.swift: 402 Insufficient Balance (request_id: 84be049c-eeff-4682-af94-4775c1647716) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/DjiDevices/DjiDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 27723948-ae8e-40c6-8344-0eeda7a2629d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/GoPro/GoProBleDeviceSettingsView.swift: 402 Insufficient Balance (request_id: bc4635a0-3cbf-4519-a6fe-ef6a338d4319) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/GoPro/GoProSettingsView.swift: 402 Insufficient Balance (request_id: 668a90f5-0aa1-4ab5-a2e0-a0736ebff9b4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/IngestsSettingsView.swift: 402 Insufficient Balance (request_id: f0e388f1-d4ad-4ea6-bb67-ad032ec58e32) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/MobcamClient/MobcamClientSettingsView.swift: 402 Insufficient Balance (request_id: fe57ba41-fca0-47ef-935c-d70b1dea7753) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/MobcamClient/MobcamClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: cc071042-1ce1-4a93-813a-11d06485b770) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RistServer/RistServerSettingsView.swift: 402 Insufficient Balance (request_id: 9dc020af-a6ed-4649-8f7b-23317f6c0e4e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RistServer/RistServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: a0148a10-e01a-4e49-a305-3a5c66200ec6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtmpServer/RtmpServerSettingsView.swift: 402 Insufficient Balance (request_id: fbd42887-c553-41e6-a1ba-6b9b87f4698f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtmpServer/RtmpServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 3e01ac8a-bc39-4c1d-8100-3a79bca65bd8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtspClient/RtspClientSettingsView.swift: 402 Insufficient Balance (request_id: cf2ce7ce-5beb-436b-bf20-070b535906ff) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/RtspClient/RtspClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: 6c824f66-0f11-486a-a9b6-3cafd5bf6da4) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtClient/SrtClientSettingsView.swift: 402 Insufficient Balance (request_id: f0551e29-b7b4-49bb-ad8f-6c1ceab7af0a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtClient/SrtClientStreamSettingsView.swift: 402 Insufficient Balance (request_id: a584b653-670d-47c8-94d6-a20fff91fd86) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtlaServer/SrtlaServerSettingsView.swift: 402 Insufficient Balance (request_id: b942e43b-8588-41f5-befa-49fa95d66d95) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/SrtlaServer/SrtlaServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 364ab204-11f5-4c73-8dd5-7be2b13d1dc9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhepClient/WhepClientSettingsView.swift: 402 Insufficient Balance (request_id: f0e7fe54-1b91-425e-b491-9fdefd27c43b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhipServer/WhipServerSettingsView.swift: 402 Insufficient Balance (request_id: 2bde7bd7-b4d2-4b28-8cec-cf2ee5c59cf2) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Ingests/WhipServer/WhipServerStreamSettingsView.swift: 402 Insufficient Balance (request_id: 115afece-12c0-491c-844b-d799d2d52e94) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Keyboard/KeyboardKeySettingsView.swift: 402 Insufficient Balance (request_id: 96a48f4f-e2ec-44f7-a617-22c3dd304dd0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Keyboard/KeyboardSettingsView.swift: 402 Insufficient Balance (request_id: 390b0e60-f283-4cb3-9f92-e46c3863f139) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/MediaPlayer/MediaPlayerSettingsView.swift: 402 Insufficient Balance (request_id: 276723eb-fbb8-41ad-86e1-710929a90814) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SaveReset/SettingsResetView.swift: 402 Insufficient Balance (request_id: b022a6a8-3a48-4500-be3f-66604b0b3edc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SaveReset/SettingsSaveView.swift: 402 Insufficient Balance (request_id: f1ff6d45-c81b-44dd-8c22-4ec20b3525b3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneSettingsView.swift: 402 Insufficient Balance (request_id: 47838dd5-9b05-41a0-98ee-c76fad0e535c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneWidgetSettingsView.swift: 402 Insufficient Balance (request_id: 68396797-e195-4e81-af3c-bb239fb2c747) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Scene/SceneWizardSettingsView.swift: 402 Insufficient Balance (request_id: 41c9a85e-5793-458c-9379-2877c62ae067) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsChatBotSettingsView.swift: 402 Insufficient Balance (request_id: 87c30ee1-5602-4ecc-bb84-87bab6b4ebef) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsImageSettingsView.swift: 402 Insufficient Balance (request_id: 3046b752-6bd2-4264-a4e5-f42c46d9d4a1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSettingsView.swift: 402 Insufficient Balance (request_id: 6b887a41-7125-4c75-af6e-f07a7d53d666) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Alerts/WidgetAlertsSpeechToTextSettingsView.swift: 402 Insufficient Balance (request_id: 9a3817f0-ff81-4a7f-b3a2-d772b31ccac0) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Browser/WidgetBrowserSettingsView.swift: 402 Insufficient Balance (request_id: 04fdc25b-d95c-4fe0-91e9-9e10cca7628c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Chat/WidgetChatSettingsView.swift: 402 Insufficient Balance (request_id: 32180362-eb3c-4846-a52d-096050e6ae60) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Effects/ShapeEffectView.swift: 402 Insufficient Balance (request_id: 0bf93352-de52-4553-87a5-5294194d1b10) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/PngTuber/WidgetPngTuberSettingsView.swift: 402 Insufficient Balance (request_id: 982585fb-7e21-40ff-a6f9-2e1ecd166bb3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/PomodoroTimer/WidgetPomodoroTimerSettingsView.swift: 402 Insufficient Balance (request_id: 82b61f72-4172-4621-aca7-ac6e98814bcc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Scene/WidgetSceneSettingsView.swift: 402 Insufficient Balance (request_id: 07eb2bb4-c021-4bde-99e2-242b200cc035) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/VTuber/WidgetVTuberSettingsView.swift: 402 Insufficient Balance (request_id: ce568f1e-c5b0-44a6-9b6c-42f286e6f67a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/VideoSource/WidgetVideoSourceSettingsView.swift: 402 Insufficient Balance (request_id: 4db2524b-8eb1-4d95-ad6f-da3c40912157) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WheelOfLuck/WidgetWheelOfLuckSettingsView.swift: 402 Insufficient Balance (request_id: 45c23d2a-4a40-4059-9516-95c3879f7a3c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WidgetSettingsView.swift: 402 Insufficient Balance (request_id: 2c1aaa18-445e-4d0f-8570-ab84b210ef79) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/WidgetWizardSettingsView.swift: 402 Insufficient Balance (request_id: 847b8f7b-ece7-4f3d-bf5c-cd7a6a24a503) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardPngTuberSettingsView.swift: 402 Insufficient Balance (request_id: aaca2d62-7457-4238-b684-e539dcd93c59) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardSceneSettingsView.swift: 402 Insufficient Balance (request_id: 34ed01ff-62da-4e37-b5d1-22fd24a279ad) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardVTuberSettingsView.swift: 402 Insufficient Balance (request_id: 66495e8f-5c00-4a27-be29-9b0aa97055fb) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Scenes/Widgets/Widget/Wizard/WidgetWizardVideoSourceSettingsView.swift: 402 Insufficient Balance (request_id: 039f84b7-a7d9-4a24-8c02-0b0328683d3b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ScreenCapture/ScreenCaptureSettingsView.swift: 402 Insufficient Balance (request_id: 219192f4-b5fb-49ca-8bde-5cb4a322c3d1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/ScreenCapture/ScreenCapturesSettingsView.swift: 402 Insufficient Balance (request_id: 8351d67c-db51-4dca-9e79-e2277abf341c) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SettingsSearchView.swift: 402 Insufficient Balance (request_id: 2da906bd-ec59-4497-9f8a-5098b8457ff8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/SettingsView.swift: 402 Insufficient Balance (request_id: 7d444614-b8fe-4823-b514-ae2193ea4dfc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Store/StoreSettingsView.swift: 402 Insufficient Balance (request_id: 8b888166-a61c-4360-b21b-801930525a65) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/StreamDeck/StreamDeckLayoutSettingsView.swift: 402 Insufficient Balance (request_id: cca1b70c-a3f8-4ea5-81a0-6736c716feb8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Doink/StreamDoinkSettingsView.swift: 402 Insufficient Balance (request_id: 93c903ab-d58a-4c9d-a15e-d5fd32215697) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/MultiStreaming/StreamMultiStreamingSettingsView.swift: 402 Insufficient Balance (request_id: 5a6c30ac-2e45-41aa-8919-6e38017ea3e3) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/ObsRemoteControl/StreamObsRemoteControlSettingsView.swift: 402 Insufficient Balance (request_id: 6deec6d9-ba1f-4883-9ee8-be1676341440) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/OpenStreamingPlatform/StreamOpenStreamingPlatformSettingsView.swift: 402 Insufficient Balance (request_id: 2f368a63-eee4-42a7-aa68-8089c779a014) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Replay/StreamReplaySettingsView.swift: 402 Insufficient Balance (request_id: 57ee58da-a1a1-4909-bbbb-955ac0ee8725) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Snapshot/StreamSnapshotSettingsView.swift: 402 Insufficient Balance (request_id: 1adeaeac-4ba7-411c-8e51-804b949aa928) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Srt/StreamSrtSettingsView.swift: 402 Insufficient Balance (request_id: c81ee3bd-31d9-44fb-8751-39e896e652d6) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/StreamSettingsView.swift: 402 Insufficient Balance (request_id: 97c8f675-7d76-4e8f-a67e-80498249fc7b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/StreamWizardSettingsView.swift: 402 Insufficient Balance (request_id: 80fec77e-1cdc-4e26-8bf7-b201551bb8e9) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Url/StreamUrlSettingsView.swift: 402 Insufficient Balance (request_id: 09c4d48c-37d8-4244-a314-9f9067d48cc7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupDirectSettingsView.swift: 402 Insufficient Balance (request_id: a9af3d51-9a08-4e65-95ea-a8a646349348) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupDoinkTargetsSettingsView.swift: 402 Insufficient Balance (request_id: 1b925b50-4fd2-4f26-9f75-9e7d4bd0917a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupObsSettingsView.swift: 402 Insufficient Balance (request_id: 48154fe6-1954-4815-8b49-bb0501d34af5) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/NetworkSetup/StreamWizardNetworkSetupSettingsView.swift: 402 Insufficient Balance (request_id: 2ab24635-335a-4403-a8e1-ea28f64a8bfd) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/Streams/Stream/Wizard/Platform/StreamWizardDoinkSettingsView.swift: 402 Insufficient Balance (request_id: 858e2376-ca65-4196-8035-1787d06c3631) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/WorkoutDevices/WorkoutDeviceSettingsView.swift: 402 Insufficient Balance (request_id: e0578ce0-e7b4-41f0-9adc-5698702df7e1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Settings/WorkoutDevices/WorkoutDevicesSettingsView.swift: 402 Insufficient Balance (request_id: 713a9378-4a4d-47f5-8fa7-006ea3e40aae) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/ReplayView.swift: 402 Insufficient Balance (request_id: 4edca166-2a16-4af6-bedd-dc8708e93a1f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/Right/VideoPreviewView.swift: 402 Insufficient Balance (request_id: f304865f-a9ec-4aa8-8897-bf7c165b18d1) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/StreamOverlayChatView.swift: 402 Insufficient Balance (request_id: 8255e0b4-bf66-478e-95d9-163853b4547d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/Overlay/StreamOverlayLeftView.swift: 402 Insufficient Balance (request_id: 8c207012-f336-420d-80e4-4c598341a8f7) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Stream/StreamView.swift: 402 Insufficient Balance (request_id: 32a1c6ad-be97-45b1-b82b-65418309ae30) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/AnimatedImageView.swift: 402 Insufficient Balance (request_id: 80dbafa7-8105-48f1-9079-e6902efc077b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/BannersView.swift: 402 Insufficient Balance (request_id: 964bb6fa-26ba-486c-9a92-22b2e0d261fc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ButtonView.swift: 402 Insufficient Balance (request_id: 1343df35-1cf4-41fc-a4bd-7d3f08fea380) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ChatLineStyle.swift: 402 Insufficient Balance (request_id: 0785e8c2-9274-427c-b31d-cbe1c5c9003d) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ChatLineView.swift: 402 Insufficient Balance (request_id: cf320d35-c156-4150-b144-abdbd0b5f51f) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/CreateNameSectionView.swift: 402 Insufficient Balance (request_id: 4abc53d5-1332-41d5-9e7e-9ce6a8120d34) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/CreateNameUrlSheetView.swift: 402 Insufficient Balance (request_id: 0fd2028c-1f11-4890-8465-22bfe10222ed) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/EmotesPlayer.swift: 402 Insufficient Balance (request_id: 0d9f0645-425c-4f05-82c9-ef8d09dadb05) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/IconAndTextView.swift: 402 Insufficient Balance (request_id: 70d421c6-a8e4-4aef-a279-fe0670c3c1ce) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/InlinePickerView.swift: 402 Insufficient Balance (request_id: 608c56ae-6118-4bb9-9e70-5ed7e5a9a81e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/NameEditView.swift: 402 Insufficient Balance (request_id: 394940ec-b2cf-452d-b3b4-75337df778bc) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/PositionEditView.swift: 402 Insufficient Balance (request_id: b25f7418-50c6-4615-b52c-c12219b7430e) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/QrCodeImageView.swift: 402 Insufficient Balance (request_id: 18205110-07b6-4fb2-b7e4-09cf31be5a97) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ShortcutView.swift: 402 Insufficient Balance (request_id: 66d38b81-1bad-40b0-ba2a-34b05fabfa96) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/SizeEditView.swift: 402 Insufficient Balance (request_id: f3101825-4d3f-4471-aa90-84f0b4d14ac8) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/SlashedImageView.swift: 402 Insufficient Balance (request_id: 85ca73a7-6ee4-4b3d-b785-df3616be107a) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/TradingCardView.swift: 402 Insufficient Balance (request_id: c0cde6fd-97b9-4ace-98c2-630c120eeb30) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/ValueEditView.swift: 402 Insufficient Balance (request_id: 87bdc045-df25-477f-9792-18a12e1a1773) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/VoicesView.swift: 402 Insufficient Balance (request_id: d93cc0c6-160d-48b2-9469-b81a5201bd6b) (path: /anthropic/v1/messages, type: billing_error)
- Moblin/View/Utils/WiFiSsidEditView.swift: 402 Insufficient Balance (request_id: 64947d90-9e3b-4e8d-9a51-299a5209b68b) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Codec/Audio/AudioEncoderSuite.swift: 402 Insufficient Balance (request_id: bb045c73-1b6a-446f-ac11-fb390fda4e69) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/HaishinKit/Rtmp/RtmpTestUtils.swift: 402 Insufficient Balance (request_id: b248c7aa-6b0e-4d1f-846f-101e48000ddd) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/MobcamStream/MobcamStreamSuite.swift: 402 Insufficient Balance (request_id: a1593844-166f-4802-a3ab-15b5072b4ddf) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/MobcamStream/UsbmuxSuite.swift: 402 Insufficient Balance (request_id: b0b3212a-5915-4346-9581-4d5aad52de06) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Media/Srtla/SrtAckDeduplicatorSuite.swift: 402 Insufficient Balance (request_id: dd1ae62b-9548-41ff-9b76-bdd966adcdbd) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlChatConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 202c4589-aa0b-47a7-851c-218fe6d54918) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlMacrosValidationSuite.swift: 402 Insufficient Balance (request_id: ebe968c9-ea79-48e3-8a95-8a4bf021b553) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlSceneConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 85f536d6-9371-44ab-86e9-2133e46f3a96) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/RemoteControl/RemoteControlStreamConfigValidationSuite.swift: 402 Insufficient Balance (request_id: 50766483-87ec-4406-87e4-403f717ebc2c) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/ChatBotCommandSuite.swift: 402 Insufficient Balance (request_id: 5052312e-103c-4e1e-84d8-a99e4d57e5fa) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/MacUpdateSuite.swift: 402 Insufficient Balance (request_id: a12e951a-b9d3-4698-a7f9-eb7fbb4ff997) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/MoblinSettingsUrlSuite.swift: 402 Insufficient Balance (request_id: dd4e7bb5-b3be-4f32-9620-d7e2c9f7ebd3) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Model/SceneResolverSuite.swift: 402 Insufficient Balance (request_id: f04a03e1-298c-4303-80de-d72cb1281c15) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSceneWidgetSuite.swift: 402 Insufficient Balance (request_id: 316e0edc-ccef-405a-857f-78450f3ae4b2) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsScreenCaptureSuite.swift: 402 Insufficient Balance (request_id: f9d35706-fb30-4564-8205-f9cf46245ea3) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSecretsSuite.swift: 402 Insufficient Balance (request_id: aa86bf78-afdb-4769-8ada-676913e57dc6) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsSuite.swift: 402 Insufficient Balance (request_id: f5c9e205-cf4c-4c45-85e2-6d3c2b5c60da) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Settings/SettingsWidgetQuickButtonControlsSuite.swift: 402 Insufficient Balance (request_id: 55105db2-aa70-419e-87b5-d0b9a775d3e7) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/Various/Utils/ChatLineViewSuite.swift: 402 Insufficient Balance (request_id: 5e2ed31c-f141-4ba5-8a4c-3e5253c05c33) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/ChatEffectSuite.swift: 402 Insufficient Balance (request_id: 89bb936e-fe3d-4003-914d-2e0cd97f37a7) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/EffectUtilsSuite.swift: 402 Insufficient Balance (request_id: c15f3a22-2b41-4de9-86b2-7a8e38774c73) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/VideoEffects/PngTuberEffectSuite.swift: 402 Insufficient Balance (request_id: 1b982a51-7d27-46aa-aabe-b3fbfbb465f1) (path: /anthropic/v1/messages, type: billing_error)
- MoblinTests/Moblin/View/ControlBar/QuickButton/SceneEditor/SceneEditorGeometrySuite.swift: 402 Insufficient Balance (request_id: bf5a0e51-6169-44ac-ab8f-4ae3fd2e4474) (path: /anthropic/v1/messages, type: billing_error)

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
| Moblin/Various/Model/ModelRecording.swift | app/src/main/java/com/moblin/android/various/model/ModelRecording.kt | deepseek-flash | 8.3 |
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
| Moblin/VideoEffects/VideoSourceEffect.swift | app/src/main/java/com/moblin/android/videoeffects/VideoSourceEffect.kt | deepseek-flash | 13.6 |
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
| Moblin/View/ControlBar/QuickButton/QuickButtonMicView.swift | app/src/main/java/com/moblin/android/view/controlbar/quickbutton/QuickButtonMicView.kt | deepseek-flash | 8.9 |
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
| Moblin/View/Settings/Audio/AudioSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/audio/AudioSettingsView.kt | deepseek-flash | 10.9 |
| Moblin/View/Settings/Audio/MicsDelaySettingsView.swift | app/src/main/java/com/moblin/android/view/settings/audio/MicsDelaySettingsView.kt | deepseek-flash | 19.3 |
| Moblin/View/Settings/Audio/MicsGainSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/audio/MicsGainSettingsView.kt | deepseek-flash | 15.0 |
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
| Moblin/View/Settings/ImportExport/ImportSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/importexport/ImportSettingsView.kt | deepseek-flash | 5.6 |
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
| Moblin/View/Settings/StreamingHistory/StreamingHistorySettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streaminghistory/StreamingHistorySettingsView.kt | deepseek-flash | 43.9 |
| Moblin/View/Settings/StreamingHistory/StreamingHistoryStreamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streaminghistory/StreamingHistoryStreamSettingsView.kt | deepseek-flash | 33.7 |
| Moblin/View/Settings/Streams/Stream/Audio/StreamAudioSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/audio/StreamAudioSettingsView.kt | deepseek-flash | 69.7 |
| Moblin/View/Settings/Streams/Stream/Chat/StreamEmotesSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/chat/StreamEmotesSettingsView.kt | deepseek-flash | 7.8 |
| Moblin/View/Settings/Streams/Stream/GoLiveNotification/GoLiveNotificationSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/golivenotification/GoLiveNotificationSettingsView.kt | deepseek-flash | 57.9 |
| Moblin/View/Settings/Streams/Stream/Kick/StreamKickSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/kick/StreamKickSettingsView.kt | deepseek-flash | 66.7 |
| Moblin/View/Settings/Streams/Stream/Mobcam/StreamMobcamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/mobcam/StreamMobcamSettingsView.kt | deepseek-flash | 2.2 |
| Moblin/View/Settings/Streams/Stream/PreviewStream/StreamPreviewStreamSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/previewstream/StreamPreviewStreamSettingsView.kt | deepseek-flash | 27.4 |
| Moblin/View/Settings/Streams/Stream/RealtimeIrl/StreamRealtimeIrlSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/realtimeirl/StreamRealtimeIrlSettingsView.kt | deepseek-flash | 6.8 |
| Moblin/View/Settings/Streams/Stream/Recording/StreamRecordingAudioSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/recording/StreamRecordingAudioSettingsView.kt | deepseek-flash | 16.2 |
| Moblin/View/Settings/Streams/Stream/Recording/StreamRecordingSettingsView.swift | app/src/main/java/com/moblin/android/view/settings/streams/stream/recording/StreamRecordingSettingsView.kt | deepseek-flash | 10.0 |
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
| Moblin/View/Stream/Overlay/Right/StreamOverlayRightBeautyView.swift | app/src/main/java/com/moblin/android/view/stream/overlay/right/StreamOverlayRightBeautyView.kt | deepseek-flash | 55.4 |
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
