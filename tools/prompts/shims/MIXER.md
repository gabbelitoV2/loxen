<!-- scope: Moblin/Media/HaishinKit/Media/Audio/ -->
## Audio mixer samples (MIXER)
- `UnsafeMutablePointer<Float>` sample memory is a `FloatArray`. Pointer arithmetic becomes a sample `offset` argument: `fadeOutAudioMixerSamples(samples: samples + n)` -> `fadeOutAudioMixerSamples(samples, offset = n)`. `position` indexes the fade table and is never used for the sample offset.
- The mixer's PCM buffers are 16-bit: a Float sample is written as `(x * 32768f).roundToInt().coerceIn(-32768, 32767)`, and read as `sample / 32768f`.
- `AVAudioPCMBuffer.makeSampleBuffer(...)` copies the samples: never hand on a MediaSample that shares `data` with a buffer that is written again.
