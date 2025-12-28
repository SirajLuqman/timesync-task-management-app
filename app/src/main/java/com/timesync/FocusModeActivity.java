package com.timesync;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class FocusModeActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView timerTextView;
    private Button startButton, stopButton;
    private CountDownTimer countDownTimer;
    private long remainingTimeInMillis = 0; // Default timer value: 0

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus_mode);

        // Set status bar elements to light mode for visibility
        setLightStatusBar();

        // Initialize Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Enable back arrow
            getSupportActionBar().setTitle("Focus Mode"); // Set title programmatically
        }

        // Handle Back Arrow Click
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize Views
        timerTextView = findViewById(R.id.timer_text);
        startButton = findViewById(R.id.start_button);
        stopButton = findViewById(R.id.stop_button);

        // Timer Click Listener for Spinner-based Customization
        timerTextView.setOnClickListener(v -> showSpinnerTimerDialog());

        // Start Button Click
        startButton.setOnClickListener(v -> {
            if (remainingTimeInMillis == 0) {
                Toast.makeText(this, "Please set a valid time to start the timer", Toast.LENGTH_SHORT).show();
                return;
            }
            startFocusTimer();
        });

        // Stop Button Click
        stopButton.setOnClickListener(v -> {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            Toast.makeText(this, "Focus Mode Stopped", Toast.LENGTH_SHORT).show();
            resetUI();
        });

        // Initially disable the Stop button
        stopButton.setEnabled(false);
    }

    private void setLightStatusBar() {
        // Set the status bar elements to light mode for better visibility
        WindowInsetsControllerCompat windowInsetsController =
                ViewCompat.getWindowInsetsController(getWindow().getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(false); // Ensure light icons/text
        }
    }

    private void showSpinnerTimerDialog() {
        // Inflate the custom spinner dialog view
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_spinner_timer, null);

        // Initialize NumberPickers
        NumberPicker hoursPicker = dialogView.findViewById(R.id.hours_picker);
        NumberPicker minutesPicker = dialogView.findViewById(R.id.minutes_picker);
        NumberPicker secondsPicker = dialogView.findViewById(R.id.seconds_picker);

        // Set min and max values for each picker
        hoursPicker.setMinValue(0);
        hoursPicker.setMaxValue(23); // Max hours: 23
        minutesPicker.setMinValue(0);
        minutesPicker.setMaxValue(59); // Max minutes: 59
        secondsPicker.setMinValue(0);
        secondsPicker.setMaxValue(59); // Max seconds: 59

        // Initialize the NumberPickers with current values
        hoursPicker.setValue((int) (remainingTimeInMillis / (1000 * 60 * 60)));
        minutesPicker.setValue((int) ((remainingTimeInMillis / (1000 * 60)) % 60));
        secondsPicker.setValue((int) (remainingTimeInMillis / 1000) % 60);

        // Create and show the dialog
        new AlertDialog.Builder(this)
                .setTitle("Set Timer")
                .setView(dialogView)
                .setPositiveButton("Set", (dialog, which) -> {
                    // Get selected values from the spinners
                    int hours = hoursPicker.getValue();
                    int minutes = minutesPicker.getValue();
                    int seconds = secondsPicker.getValue();

                    // Update remaining time in milliseconds
                    remainingTimeInMillis = (hours * 3600 + minutes * 60 + seconds) * 1000L;

                    // Update the timer display
                    updateTimerText();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void startFocusTimer() {
        // Disable Start button and enable Stop button
        startButton.setEnabled(false);
        stopButton.setEnabled(true);

        countDownTimer = new CountDownTimer(remainingTimeInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingTimeInMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                timerTextView.setText("00:00:00");
                Toast.makeText(FocusModeActivity.this, "Focus Mode Completed!", Toast.LENGTH_SHORT).show();
                resetUI();
            }
        };
        countDownTimer.start();
    }

    private void resetUI() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        remainingTimeInMillis = 0;
        updateTimerText();
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
    }

    private void updateTimerText() {
        int hours = (int) (remainingTimeInMillis / (1000 * 60 * 60));
        int minutes = (int) ((remainingTimeInMillis / (1000 * 60)) % 60);
        int seconds = (int) (remainingTimeInMillis / 1000) % 60;
        timerTextView.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }
}