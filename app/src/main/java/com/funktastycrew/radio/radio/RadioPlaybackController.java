package com.funktastycrew.radio.radio;

import android.content.Context;

public class RadioPlaybackController {

    private RadioPlayerExo player;

    public RadioPlaybackController(Context context) {
        player = new RadioPlayerExo(context);
    }

    public void play() {
        player.play();
    }

    public void pause() {
        player.pause();
    }

    public void stop() {
        player.stop();
    }

    public void mute() {
        player.mute();
    }

    public void unmute() {
        player.unmute();
    }

    public boolean isPlaying() {
        return player.isPlaying();
    }

    public boolean isMuted() {
        return player.isMuted();
    }
}

