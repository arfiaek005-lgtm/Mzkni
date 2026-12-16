package com.example.audio

import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SoundProfile(val title: String, val bassGain: Short, val midGain: Short, val trebleGain: Short) {
  BALANCED("Balanced", 0, 0, 0),
  DEEP_BASS("Deep Bass", 600, 200, -200),
  CRYSTAL_CLEAR("Crystal Clear", -200, 300, 700),
  WARM_VOCAL("Warm Vocal", 100, 500, 200),
  CLUB_VIBE("Club Vibe", 800, 400, 500)
}

class SonoraAudioEngine {
  private var loudnessEnhancer: LoudnessEnhancer? = null
  private var equalizer: Equalizer? = null
  private var currentAudioSessionId: Int = 0

  private val _isBoostEnabled = MutableStateFlow(false)
  val isBoostEnabled: StateFlow<Boolean> = _isBoostEnabled.asStateFlow()

  private val _boostLevel = MutableStateFlow(0f) // 0f to 100f (corresponds to 0 to 1500 mB)
  val boostLevel: StateFlow<Float> = _boostLevel.asStateFlow()

  private val _currentProfile = MutableStateFlow(SoundProfile.BALANCED)
  val currentProfile: StateFlow<SoundProfile> = _currentProfile.asStateFlow()

  private val _bassLevel = MutableStateFlow(0f) // -15db to +15db normalized
  val bassLevel: StateFlow<Float> = _bassLevel.asStateFlow()

  private val _midLevel = MutableStateFlow(0f)
  val midLevel: StateFlow<Float> = _midLevel.asStateFlow()

  private val _trebleLevel = MutableStateFlow(0f)
  val trebleLevel: StateFlow<Float> = _trebleLevel.asStateFlow()

  fun attachAudioSession(audioSessionId: Int) {
    if (audioSessionId <= 0) return
    if (currentAudioSessionId == audioSessionId && loudnessEnhancer != null) return

    release()
    currentAudioSessionId = audioSessionId

    try {
      loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
        setTargetGain((_boostLevel.value * 15).toInt()) // up to 1500 mB (15dB)
        enabled = _isBoostEnabled.value
      }

      equalizer = Equalizer(0, audioSessionId).apply {
        enabled = true
        applyProfile(_currentProfile.value)
      }
      Log.d("SonoraAudioEngine", "Successfully attached audio session: $audioSessionId")
    } catch (e: Exception) {
      Log.e("SonoraAudioEngine", "Failed to attach audio effects to session $audioSessionId", e)
    }
  }

  fun setBoostEnabled(enabled: Boolean) {
    _isBoostEnabled.value = enabled
    try {
      loudnessEnhancer?.enabled = enabled
    } catch (e: Exception) {
      Log.e("SonoraAudioEngine", "Error setting loudness enhancer enabled", e)
    }
  }

  fun setBoostLevel(level: Float) {
    _boostLevel.value = level.coerceIn(0f, 100f)
    try {
      // safe gain limit up to 1500 mB (15 dB)
      val gainMb = (_boostLevel.value * 15).toInt()
      loudnessEnhancer?.setTargetGain(gainMb)
    } catch (e: Exception) {
      Log.e("SonoraAudioEngine", "Error setting boost level", e)
    }
  }

  fun setSoundProfile(profile: SoundProfile) {
    _currentProfile.value = profile
    _bassLevel.value = profile.bassGain / 100f
    _midLevel.value = profile.midGain / 100f
    _trebleLevel.value = profile.trebleGain / 100f
    applyProfile(profile)
  }

  fun setCustomBandLevels(bass: Float, mid: Float, treble: Float) {
    _bassLevel.value = bass.coerceIn(-15f, 15f)
    _midLevel.value = mid.coerceIn(-15f, 15f)
    _trebleLevel.value = treble.coerceIn(-15f, 15f)

    try {
      equalizer?.let { eq ->
        val numBands = eq.numberOfBands
        if (numBands >= 3) {
          // Map 3 bands: low, mid, high
          val bassMb = (_bassLevel.value * 100).toInt().toShort()
          val midMb = (_midLevel.value * 100).toInt().toShort()
          val trebleMb = (_trebleLevel.value * 100).toInt().toShort()

          val band0 = 0
          val band1 = numBands / 2
          val band2 = numBands - 1

          eq.setBandLevel(band0.toShort(), bassMb)
          eq.setBandLevel(band1.toShort(), midMb)
          eq.setBandLevel(band2.toShort(), trebleMb)
        }
      }
    } catch (e: Exception) {
      Log.e("SonoraAudioEngine", "Error setting custom EQ bands", e)
    }
  }

  private fun applyProfile(profile: SoundProfile) {
    try {
      equalizer?.let { eq ->
        val numBands = eq.numberOfBands
        if (numBands >= 3) {
          val band0 = 0
          val band1 = numBands / 2
          val band2 = numBands - 1
          eq.setBandLevel(band0.toShort(), profile.bassGain)
          eq.setBandLevel(band1.toShort(), profile.midGain)
          eq.setBandLevel(band2.toShort(), profile.trebleGain)
        }
      }
    } catch (e: Exception) {
      Log.e("SonoraAudioEngine", "Error applying EQ profile", e)
    }
  }

  fun release() {
    try {
      loudnessEnhancer?.release()
      loudnessEnhancer = null
      equalizer?.release()
      equalizer = null
    } catch (e: Exception) {
      Log.e("SonoraAudioEngine", "Error releasing audio effects", e)
    }
  }
}
