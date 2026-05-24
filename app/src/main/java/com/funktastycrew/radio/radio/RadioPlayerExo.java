package com.funktastycrew.radio.radio;

import android.content.Context;

import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;

public class RadioPlayerExo {

    private static final String RADIO_URL =
            "https://stream.produccionesdale.com/listen/funktasty/emision";

    private ExoPlayer exoPlayer;
    private final Context context;

    private boolean playing = false;
    private boolean muted = false;

    public RadioPlayerExo(Context context) {
        this.context = context.getApplicationContext();
    }

    private void createPlayer() {
        exoPlayer = new ExoPlayer.Builder(context).build();

        // ✅ IMPORTANTE: atributos de audio para que Android trate esto como MEDIA
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build();

        // El "true" ayuda a que gestione focus/ducking correctamente
        exoPlayer.setAudioAttributes(attrs, false);

        MediaItem mediaItem = MediaItem.fromUri(RADIO_URL);
        exoPlayer.setMediaItem(mediaItem);
        exoPlayer.prepare();
    }

    // ▶️ PLAY SIEMPRE AL DIRECTO
    public void play() {
        if (exoPlayer == null) {
            createPlayer();
        } else {
            // 🔥 Saltar al directo
            exoPlayer.stop();
            exoPlayer.clearMediaItems();
            createPlayer();
        }

        // ✅ CLAVE: respetar el estado de mute
        if (muted) {
            exoPlayer.setVolume(0f);
        } else {
            exoPlayer.setVolume(1f);
        }

        exoPlayer.play();
        playing = true;
    }

    // ⏸ PAUSE (solo pausa, no destruye)
    public void pause() {
        if (exoPlayer != null) {
            exoPlayer.pause();
            playing = false;
        }
    }

    // ⏹ STOP TOTAL (cuando se cierra la app)
    public void stop() {
        if (exoPlayer != null) {
            exoPlayer.stop();
            exoPlayer.release();
            exoPlayer = null;
        }
        playing = false;
        muted = false;
    }

    public void mute() {
        muted = true;
        if (exoPlayer != null) {
            exoPlayer.setVolume(0f);
        }
    }

    public void unmute() {
        muted = false;
        if (exoPlayer != null) {
            exoPlayer.setVolume(1f);
        }
    }

    public boolean isPlaying() {
        return playing;
    }

    public boolean isMuted() {
        return muted;
    }
}
