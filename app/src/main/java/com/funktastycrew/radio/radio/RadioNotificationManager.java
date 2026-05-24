package com.funktastycrew.radio.radio;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.media.app.NotificationCompat.MediaStyle;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import com.funktastycrew.radio.R;


public class RadioNotificationManager {

    public static final int NOTIFICATION_ID = 1;
    private static final String CHANNEL_ID = "radio_channel";

    private final Context context;
    private final NotificationManager notificationManager;
    private final MediaSessionCompat mediaSession;

    public RadioNotificationManager(Context context) {
        this.context = context;

        notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        createNotificationChannel();

        mediaSession = new MediaSessionCompat(context, "RadioSession");
        mediaSession.setActive(true);

        // 🎧 MediaSession = ÚNICA fuente de Play / Pause
        mediaSession.setCallback(new MediaSessionCompat.Callback() {
            @Override
            public void onPlay() {
                context.startService(
                        new Intent(context, RadioService.class)
                                .setAction(RadioService.ACTION_PLAY)
                );
            }

            @Override
            public void onPause() {
                context.startService(
                        new Intent(context, RadioService.class)
                                .setAction(RadioService.ACTION_PAUSE)
                );
            }
        });
    }

    public Notification build(boolean isPlaying) {

        updatePlaybackState(isPlaying);

        return new NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle("Funktasty Crew Radio")
                .setContentText("Reproduciendo en directo")
                .setSmallIcon(R.drawable.ic_radio)
                .setLargeIcon(
                        BitmapFactory.decodeResource(
                                context.getResources(), R.drawable.logo_app))
                .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setStyle(
                        new MediaStyle()
                                .setMediaSession(mediaSession.getSessionToken())
                                // Android gestiona el botón Play/Pause automáticamente
                                .setShowActionsInCompactView(0)
                )
                .build();
    }

    public void update(boolean isPlaying) {
        updatePlaybackState(isPlaying);
        notificationManager.notify(
                NOTIFICATION_ID,
                build(isPlaying)
        );
    }

    private void updatePlaybackState(boolean isPlaying) {
        PlaybackStateCompat state =
                new PlaybackStateCompat.Builder()
                        .setActions(
                                PlaybackStateCompat.ACTION_PLAY |
                                        PlaybackStateCompat.ACTION_PAUSE |
                                        PlaybackStateCompat.ACTION_PLAY_PAUSE
                        )
                        .setState(
                                isPlaying
                                        ? PlaybackStateCompat.STATE_PLAYING
                                        : PlaybackStateCompat.STATE_PAUSED,
                                PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN,
                                1f
                        )
                        .build();

        mediaSession.setPlaybackState(state);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Radio",
                            NotificationManager.IMPORTANCE_LOW
                    );
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
