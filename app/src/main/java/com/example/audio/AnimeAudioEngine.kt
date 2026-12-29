package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SfxType {
    STRIKE,
    BURST,
    DASH,
    DOMAIN,
    INFINITE_DOMAIN,
    PROP_SHATTER,
    RESCUE_FANFARE,
    WORLD_ENTER
}

class AnimeAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tts: TextToSpeech? = null
    @Volatile private var ttsReady = false
    @Volatile var enabled: Boolean = true
    @Volatile var language: AppLanguage = AppLanguage.AR

    private val sampleRate = 22050

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    applyTtsLanguage(language)
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    fun applyTtsLanguage(lang: AppLanguage) {
        language = lang
        val engine = tts ?: return
        if (!ttsReady) return
        try {
            val locale = if (lang == AppLanguage.AR) Locale.forLanguageTag("ar") else Locale.US
            val res = engine.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.US)
            }
            engine.setPitch(0.95f)
            engine.setSpeechRate(1.08f)
        } catch (_: Throwable) {
            // Keep app running silently if TTS locale is unavailable on device.
        }
    }

    fun playSfx(type: SfxType) {
        if (!enabled) return
        scope.launch {
            try {
                val samples = synthesize(type)
                playPcm(samples)
            } catch (_: Throwable) {
                // Ignore audio hardware failures on headless or muted emulators.
            }
        }
    }

    fun speakCallout(textAr: String, textEn: String, forcePitch: Float = 0.95f) {
        if (!enabled || !ttsReady) return
        val engine = tts ?: return
        val line = if (language == AppLanguage.AR) textAr else textEn
        if (line.isBlank()) return
        try {
            engine.setPitch(forcePitch)
            engine.speak(line, TextToSpeech.QUEUE_FLUSH, null, "anime_callout_${System.nanoTime()}")
        } catch (_: Throwable) {
            // Safely ignore TTS exceptions.
        }
    }

    fun speakTechniqueCallout(characterId: String, techniqueNameAr: String, slot: Int) {
        val isInfinite = characterId == "arhman_supreme"
        when {
            isInfinite && slot == 4 -> {
                playSfx(SfxType.INFINITE_DOMAIN)
                speakCallout("مجال عبدالرحمن اللانهائي!", "Abdulrahman Infinite Domain!", forcePitch = 0.8f)
            }
            isInfinite -> {
                playSfx(if (slot == 3) SfxType.DASH else SfxType.BURST)
                speakCallout(techniqueNameAr, "Infinite Power!", forcePitch = 0.84f)
            }
            slot == 4 -> {
                playSfx(SfxType.DOMAIN)
                speakCallout(techniqueNameAr, techniqueNameAr, forcePitch = 0.92f)
            }
            slot == 2 -> {
                playSfx(SfxType.BURST)
                speakCallout(techniqueNameAr, techniqueNameAr, forcePitch = 1.0f)
            }
            slot == 3 -> {
                playSfx(SfxType.DASH)
            }
            else -> {
                playSfx(SfxType.STRIKE)
            }
        }
    }

    fun speakWorldIntro(worldNameAr: String, worldNameEn: String, villainAr: String, villainEn: String) {
        playSfx(SfxType.WORLD_ENTER)
        speakCallout(
            "$worldNameAr! احذر من $villainAr",
            "$worldNameEn! Beware of $villainEn",
            forcePitch = 0.9f
        )
    }

    fun playRescueSuccess(heroNameAr: String) {
        playSfx(SfxType.RESCUE_FANFARE)
        speakCallout("تم إنقاذ $heroNameAr!", "$heroNameAr rescued!", forcePitch = 1.08f)
    }

    private fun synthesize(type: SfxType): ShortArray {
        val durationSec = when (type) {
            SfxType.STRIKE -> 0.14
            SfxType.DASH -> 0.22
            SfxType.PROP_SHATTER -> 0.25
            SfxType.BURST -> 0.42
            SfxType.WORLD_ENTER -> 0.45
            SfxType.DOMAIN -> 0.65
            SfxType.INFINITE_DOMAIN -> 0.85
            SfxType.RESCUE_FANFARE -> 0.72
        }
        val count = (sampleRate * durationSec).toInt()
        val buf = ShortArray(count)
        var phase = 0.0
        var phase2 = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = t / durationSec
            val value = when (type) {
                SfxType.STRIKE -> {
                    val freq = 620.0 - 460.0 * progress
                    phase += 2.0 * PI * freq / sampleRate
                    val env = exp(-t * 22.0)
                    val noise = (Random.nextDouble() - 0.5) * 0.45 * exp(-t * 32.0)
                    (sin(phase) * env * 0.7 + noise)
                }
                SfxType.DASH -> {
                    val freq = 220.0 + 780.0 * progress
                    phase += 2.0 * PI * freq / sampleRate
                    val env = sin(progress * PI)
                    val whoosh = (Random.nextDouble() - 0.5) * 0.55 * env
                    (sin(phase) * 0.35 + whoosh) * env
                }
                SfxType.PROP_SHATTER -> {
                    val freq = 1400.0 - 900.0 * progress
                    phase += 2.0 * PI * freq / sampleRate
                    val glass = (Random.nextDouble() - 0.5) * 0.85 * exp(-t * 14.0)
                    val ping = sin(phase) * 0.4 * exp(-t * 18.0)
                    glass + ping
                }
                SfxType.BURST -> {
                    // Kamehameha / energy charge + sweep
                    val freq = if (progress < 0.28) 180.0 + 620.0 * (progress / 0.28) else 760.0 - 520.0 * ((progress - 0.28) / 0.72)
                    phase += 2.0 * PI * freq / sampleRate
                    phase2 += 2.0 * PI * (freq * 1.5) / sampleRate
                    val env = sin(progress * PI).coerceAtLeast(0.0)
                    val roar = (Random.nextDouble() - 0.5) * 0.28 * env
                    (sin(phase) * 0.55 + sin(phase2) * 0.25 + roar) * env
                }
                SfxType.WORLD_ENTER -> {
                    val f1 = 261.63
                    val f2 = 392.0
                    phase += 2.0 * PI * (f1 + 40.0 * progress) / sampleRate
                    phase2 += 2.0 * PI * (f2 + 60.0 * progress) / sampleRate
                    val env = sin(progress * PI)
                    (sin(phase) * 0.42 + sin(phase2) * 0.38) * env
                }
                SfxType.DOMAIN -> {
                    val sub = 68.0 + 95.0 * (1.0 - progress)
                    val chime = 523.25 + 140.0 * sin(t * 18.0)
                    phase += 2.0 * PI * sub / sampleRate
                    phase2 += 2.0 * PI * chime / sampleRate
                    val env = (1.0 - progress * 0.85) * sin(progress * PI).coerceAtLeast(0.1)
                    (sin(phase) * 0.65 + sin(phase2) * 0.28) * env
                }
                SfxType.INFINITE_DOMAIN -> {
                    val sub = 55.0 + 180.0 * exp(-t * 2.4)
                    val chord = if (progress < 0.33) 440.0 else if (progress < 0.66) 554.37 else 659.25
                    phase += 2.0 * PI * sub / sampleRate
                    phase2 += 2.0 * PI * chord / sampleRate
                    val env = sin(progress * PI).coerceAtLeast(0.08)
                    val shimmer = (Random.nextDouble() - 0.5) * 0.22 * env
                    (sin(phase) * 0.6 + sin(phase2) * 0.36 + shimmer) * env
                }
                SfxType.RESCUE_FANFARE -> {
                    val freq = when {
                        progress < 0.25 -> 523.25 // C5
                        progress < 0.50 -> 659.25 // E5
                        progress < 0.75 -> 783.99 // G5
                        else -> 1046.50           // C6
                    }
                    phase += 2.0 * PI * freq / sampleRate
                    phase2 += 2.0 * PI * (freq * 0.5) / sampleRate
                    val env = (1.0 - (progress % 0.25) * 1.4).coerceIn(0.25, 1.0) * (1.0 - progress * 0.25)
                    (sin(phase) * 0.52 + sin(phase2) * 0.26) * env
                }
            }
            buf[i] = (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.75).toInt().toShort()
        }
        return buf
    }

    private fun playPcm(samples: ShortArray) {
        val byteLen = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteLen)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = (samples.size * 1000L / sampleRate) + 40L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }

    fun release() {
        scope.cancel()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
    }
}
