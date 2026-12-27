package com.moblin.android.various

import com.moblin.android.platform.avfoundation.AVSpeechBoundary
import com.moblin.android.platform.avfoundation.AVSpeechSynthesizer
import com.moblin.android.platform.avfoundation.AVSpeechSynthesizerDelegate
import com.moblin.android.platform.avfoundation.AVSpeechUtterance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class SpeechSynthesizer(private val queue: CoroutineScope) : AVSpeechSynthesizerDelegate {
    private val synthesizer = AVSpeechSynthesizer()
    private var synthesizingUtterance: AVSpeechUtterance? = null
    private var onFinished: (() -> Unit)? = null
    private var volume: Float = 1.0f

    init {
        synthesizer.usesApplicationAudioSession = false
        synthesizer.delegate = this
    }

    fun speak(utterance: AVSpeechUtterance, volume: Float, onFinished: (() -> Unit)? = null) {
        stop()
        this.onFinished = onFinished
        this.volume = volume
        synthesizingUtterance = utterance
        utterance.volume = volume
        synthesizer.speak(utterance)
    }

    fun stop() {
        synthesizingUtterance = null
        onFinished = null
        synthesizer.stopSpeaking(at = AVSpeechBoundary.immediate)
    }

    private fun play() {
        synthesizingUtterance = null
        finished()
    }

    private fun finished() {
        synthesizingUtterance = null
        val onFinished = onFinished
        this.onFinished = null
        onFinished?.invoke()
    }

    override fun speechSynthesizerDidStart(synthesizer: AVSpeechSynthesizer, utterance: AVSpeechUtterance) {}

    override fun speechSynthesizerDidFinish(synthesizer: AVSpeechSynthesizer, utterance: AVSpeechUtterance) {
        queue.launch {
            if (utterance !== synthesizingUtterance) {
                return@launch
            }
            play()
        }
    }

    override fun speechSynthesizerDidCancel(synthesizer: AVSpeechSynthesizer, utterance: AVSpeechUtterance) {
        queue.launch {
            if (utterance !== synthesizingUtterance) {
                return@launch
            }
            finished()
        }
    }
}
