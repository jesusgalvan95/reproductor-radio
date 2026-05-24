package com.funktastycrew.radio;

import android.os.Handler;

public class SleepTimer {

    private Handler handler = new Handler();
    private Runnable runnable;
    private boolean isRunning = false;

    public interface TimerFinishedListener {
        void onFinished();
    }

    public void start(int minutes, TimerFinishedListener listener){
        stop();

        isRunning = true;

        runnable = () -> {
            isRunning = false;
            listener.onFinished();
        };

        long millis = minutes * 60L * 1000L;
        handler.postDelayed(runnable, millis);
    }
    public void stop(){
        if(isRunning && runnable != null){
            handler.removeCallbacks(runnable);
        }
        isRunning = false;
    }

    public boolean isRunning(){
        return isRunning;
    }
}
