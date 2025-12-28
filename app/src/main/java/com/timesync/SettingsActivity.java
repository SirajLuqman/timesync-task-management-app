package com.timesync;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "SettingsActivity";
    private Switch notificationSwitch, themeSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Load the saved theme preference before setting the content view
        SharedPreferences sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE);
        boolean isDarkMode = sharedPreferences.getBoolean("isDarkMode", false);

        // Apply the selected theme
        AppCompatDelegate.setDefaultNightMode(
                isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        setContentView(R.layout.activity_settings);

        // Initialize Toolbar
        Toolbar toolbar = findViewById(R.id.settingsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize Views
        notificationSwitch = findViewById(R.id.notificationSwitch);
        themeSwitch = findViewById(R.id.themeSwitch);

        // Set the current state of the theme switch
        themeSwitch.setChecked(isDarkMode);

        // Set Up Event Listeners
        setupEventListeners();
        setupThemeSwitch();
    }

    private void setupEventListeners() {
        // Profile Settings Click Listener
        findViewById(R.id.profileSettings).setOnClickListener(v -> {
            Log.d(TAG, "Navigating to Profile Settings");
            Toast.makeText(this, "Navigating to Profile Settings", Toast.LENGTH_SHORT).show();

            // Navigate to EditProfileActivity
            Intent intent = new Intent(SettingsActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        // About Click Listener
        findViewById(R.id.about).setOnClickListener(v -> {
            Log.d(TAG, "Opening About Dialog");

            // Inflate the custom layout for the About dialog
            View aboutView = getLayoutInflater().inflate(R.layout.dialog_about, null);

            // Build the AlertDialog
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(SettingsActivity.this);
            builder.setTitle("About This App");
            builder.setView(aboutView); // Set the custom view
            builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
            builder.show();
        });

        // Logout Button Click
        findViewById(R.id.logout).setOnClickListener(v -> {
            Log.d(TAG, "User clicked Logout");
            Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();

            // Clear Firebase authentication state
            FirebaseAuth.getInstance().signOut();

            // Clear SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("UserProfile", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear(); // Clear all saved data
            editor.apply(); // Apply changes

            Log.d(TAG, "User session cleared, navigating to LoginActivity");

            // Navigate to LoginActivity and clear back stack
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear all previous activities
            startActivity(intent);

            // Finish current activity
            finish();
        });
    }

    private void setupThemeSwitch() {
        // Save theme preference and apply theme dynamically
        SharedPreferences sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE);

        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.d(TAG, "Theme toggled. Dark mode: " + isChecked);

            // Save the theme preference
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("isDarkMode", isChecked);
            editor.apply();

            // Apply the theme dynamically
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );

            // Restart activity to apply changes
            recreate();
        });
    }
}