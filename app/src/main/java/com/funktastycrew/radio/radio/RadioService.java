package com.funktastycrew.radio.radio;

import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;

public class RadioService extends Service {

    public static final String ACTION_PLAY      = "com.funktastycrew.com.funktastycrew.com.funktastycrew.radio.PLAY";
    public static final String ACTION_PAUSE     = "com.funktastycrew.com.funktastycrew.com.funktastycrew.radio.PAUSE";
    public static final String ACTION_MUTE      = "com.funktastycrew.com.funktastycrew.com.funktastycrew.radio.MUTE";
    public static final String ACTION_UNMUTE    = "com.funktastycrew.com.funktastycrew.com.funktastycrew.radio.UNMUTE";
    public static final String ACTION_GET_STATE = "com.funktastycrew.com.funktastycrew.com.funktastycrew.radio.GET_STATE";

    public static final String ACTION_STATE  = "com.funktastycrew.com.funktastycrew.com.funktastycrew.radio.STATE";
    public static final String EXTRA_PLAYING = "playing";
    public static final String EXTRA_MUTED   = "muted";

    private RadioPlaybackController playback;
    private RadioNotificationManager notification;

    private AudioManager audioManager;
    @Nullable private AudioFocusRequest focusRequest;

    // Si perdemos foco temporalmente y estaba sonando, reanudamos al recuperarlo
    private boolean resumeOnFocusGain = false;

    private final AudioManager.OnAudioFocusChangeListener afListener = focus -> {
        switch (focus) {

            case AudioManager.AUDIOFOCUS_LOSS:
                // Pérdida total: no reanudamos automáticamente
                resumeOnFocusGain = false;
                playback.pause();
                notification.update(false);
                sendState();
                break;

            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                // Pérdida temporal: reanudar solo si estaba sonando
                resumeOnFocusGain = playback.isPlaying();
                playback.pause();
                notification.update(false);
                sendState();
                break;

            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                // Para radio, mejor pausar para evitar mezcla (Instagram, etc.)
                resumeOnFocusGain = playback.isPlaying();
                playback.pause();
                notification.update(false);
                sendState();
                break;

            case AudioManager.AUDIOFOCUS_GAIN:
                // Recuperamos foco: reanudar si antes estaba sonando
                if (resumeOnFocusGain) {
                    resumeOnFocusGain = false;
                    playback.play();
                    notification.update(true);
                    sendState();
                }
                break;
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();

        playback = new RadioPlaybackController(this);
        notification = new RadioNotificationManager(this);

        // ✅ ARRANQUE FOREGROUND INMEDIATO (CLAVE)
        startForeground(
                RadioNotificationManager.NOTIFICATION_ID,
                notification.build(false)
        );

        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);

        // Pedimos foco inicial (prepara listener; no obliga a reproducir)

    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent == null || intent.getAction() == null)
            return START_NOT_STICKY;

        switch (intent.getAction()) {

            case ACTION_PLAY:
                // Intentamos pedir foco, pero NO bloqueamos la reproducción si falla
                requestFocus();
                resumeOnFocusGain = false;
                playback.play();
                notification.update(true);
                break;

            case ACTION_PAUSE:
                resumeOnFocusGain = false;
                playback.pause();
                notification.update(false);
                break;

            case ACTION_MUTE:
                playback.mute();
                break;

            case ACTION_UNMUTE:
                playback.unmute();
                break;

            case ACTION_GET_STATE:
                // Solo devolvemos estado
                break;
        }

        sendState();
        return START_NOT_STICKY;
    }

    private boolean requestFocus() {
        if (audioManager == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();

            focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attrs)
                    .setOnAudioFocusChangeListener(afListener)
                    .setWillPauseWhenDucked(true)
                    .build();

            int res = audioManager.requestAudioFocus(focusRequest);
            return res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;

        } else {
            @SuppressWarnings("deprecation")
            int res = audioManager.requestAudioFocus(
                    afListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
            );
            return res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
    }

    private void abandonFocus() {
        if (audioManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (focusRequest != null) {
                audioManager.abandonAudioFocusRequest(focusRequest);
            }
        } else {
            @SuppressWarnings("deprecation")
            int ignored = audioManager.abandonAudioFocus(afListener);
        }
    }

    private void sendState() {
        Intent i = new Intent(ACTION_STATE);
        i.setPackage(getPackageName());
        i.putExtra(EXTRA_PLAYING, playback.isPlaying());
        i.putExtra(EXTRA_MUTED, playback.isMuted());
        sendBroadcast(i);
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        // El usuario desliza la app → se cierra TODO
        playback.stop();
        abandonFocus();
        stopForeground(true);
        stopSelf();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

