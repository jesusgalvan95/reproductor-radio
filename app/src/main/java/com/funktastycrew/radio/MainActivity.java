package com.funktastycrew.radio;

import android.Manifest;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.funktastycrew.radio.radio.RadioService;

public class MainActivity extends AppCompatActivity {

    private ImageButton playButton;
    private ImageButton volumeButton;
    private ImageView equalizer;

    private boolean isPlaying = false;
    private boolean isMuted = false;

    private static final int NOTIF_PERMISSION = 1001;

    private CountDownTimer sleepTimer;
    private int sleepMinutesSelected = 1;

    private final BroadcastReceiver radioReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            isPlaying = intent.getBooleanExtra(RadioService.EXTRA_PLAYING, false);
            isMuted = intent.getBooleanExtra(RadioService.EXTRA_MUTED, false);

            playButton.setImageResource(isPlaying ? R.drawable.pause : R.drawable.play_arrow);
            volumeButton.setImageResource(isMuted ? R.drawable.volume_off : R.drawable.volume_up);

            AnimatedVectorDrawable anim = (AnimatedVectorDrawable) equalizer.getDrawable();
            if (anim != null) {
                if (isPlaying) anim.start();
                else anim.stop();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestNotificationPermission();

        playButton = findViewById(R.id.playButton);
        volumeButton = findViewById(R.id.volumeButton);
        equalizer = findViewById(R.id.equalizer);

        // ▶️ PLAY / PAUSE
        playButton.setOnClickListener(v -> {
            Intent i = new Intent(this, RadioService.class);
            i.setAction(isPlaying ? RadioService.ACTION_PAUSE : RadioService.ACTION_PLAY);
            startService(i);
        });

        // 🔊 MUTE
        volumeButton.setOnClickListener(v -> {
            Intent i = new Intent(this, RadioService.class);
            i.setAction(isMuted ? RadioService.ACTION_UNMUTE : RadioService.ACTION_MUTE);
            startService(i);
        });

        // ⏱️ TEMPORIZADOR (busca el botón por nombre para no depender del id exacto)
        ImageButton timerBtn = findFirstImageButton(
                "timerButton", "sleepButton", "btnTimer", "btnSleep", "clockButton", "alarmButton"
        );
        if (timerBtn != null) {
            timerBtn.setOnClickListener(v -> showSleepTimerDialog());
        }
    }

    @Override
    protected void onStart() {
        super.onStart();

        registerReceiver(
                radioReceiver,
                new IntentFilter(RadioService.ACTION_STATE),
                Context.RECEIVER_NOT_EXPORTED
        );

        // 🔄 pedir estado real al Service
        Intent i = new Intent(this, RadioService.class);
        i.setAction(RadioService.ACTION_GET_STATE);
        startService(i);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(radioReceiver);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // NO cancelamos el temporizador aquí a propósito, porque el usuario puede salir de la app
        // y seguir contando. Si quieres que se cancele al cerrar UI, lo cambiamos.
    }

    private void showSleepTimerDialog() {
        // ✅ TU XML: dialog_timer.xml
        final android.view.View view = getLayoutInflater().inflate(R.layout.dialog_timer, null);

        SeekBar seekBar = view.findViewById(R.id.timerSeekBar);
        TextView timerValue = view.findViewById(R.id.timerValue);
        TextView cancelButton = view.findViewById(R.id.cancelButton);
        TextView acceptButton = view.findViewById(R.id.acceptButton);

        // TU XML: max=179 => minutos 1..180
        seekBar.setProgress(Math.max(0, sleepMinutesSelected - 1));
        timerValue.setText(sleepMinutesSelected + " Minutos");

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                sleepMinutesSelected = progress + 1;
                timerValue.setText(sleepMinutesSelected + " Minutos");
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        acceptButton.setOnClickListener(v -> {
            startSleepTimer(sleepMinutesSelected);
            Toast.makeText(this, "Temporizador: " + sleepMinutesSelected + " min", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void startSleepTimer(int minutes) {
        // si ya había uno, lo sustituimos
        if (sleepTimer != null) {
            sleepTimer.cancel();
            sleepTimer = null;
        }

        long ms = minutes * 60_000L;

        sleepTimer = new CountDownTimer(ms, 1000L) {
            @Override public void onTick(long millisUntilFinished) {}

            @Override
            public void onFinish() {
                // al terminar: pausamos la radio
                Intent i = new Intent(MainActivity.this, RadioService.class);
                i.setAction(RadioService.ACTION_PAUSE);
                startService(i);

                Toast.makeText(MainActivity.this, "Temporizador terminado", Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIF_PERMISSION
                );
            }
        }
    }

    // ✅ Encuentra el botón del temporizador aunque no sepamos el id exacto
    private ImageButton findFirstImageButton(String... possibleIds) {
        for (String name : possibleIds) {
            int id = getResources().getIdentifier(name, "id", getPackageName());
            if (id != 0) {
                try {
                    ImageButton b = findViewById(id) instanceof ImageButton ? (ImageButton) findViewById(id) : null;
                    if (b != null) return b;
                } catch (Exception ignored) {}
            }
        }
        return null;
    }
}
