package com.funktastycrew.radio;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

public class TimerDialog {
    public interface TimerListener {
        void onTimerSet(int minutes);
    }

    public static void show(Context context, TimerListener listener){

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = View.inflate(context, R.layout.dialog_timer,null);

        SeekBar seekBar = view.findViewById(R.id.timerSeekBar);
        TextView timerValue = view.findViewById(R.id.timerValue);
        TextView cancel = view.findViewById(R.id.cancelButton);
        TextView accept = view.findViewById(R.id.acceptButton);

        timerValue.setText("1 Minutos");

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int minutes = progress + 1;
                timerValue.setText(minutes + "Minutos");
            }


            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        builder.setView(view);
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();

        cancel.setOnClickListener(v -> dialog.dismiss());

        accept.setOnClickListener(v -> {
            int minutesSelected = seekBar.getProgress() + 1;
            listener.onTimerSet(minutesSelected);
            dialog.dismiss();
        });
    }
}


