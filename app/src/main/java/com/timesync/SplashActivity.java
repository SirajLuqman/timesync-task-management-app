package com.timesync;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds delay

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Enforce light mode globally during app launch
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Remove ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Apply animation to the loading text
        TextView loadingText = findViewById(R.id.loadingText);
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        loadingText.startAnimation(fadeIn);

        // Check user session and navigate accordingly
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            Intent intent;
            if (currentUser != null) {
                // User is logged in, go to HomeActivity
                intent = new Intent(SplashActivity.this, HomeActivity.class);
            } else {
                // User is not logged in, go to LoginActivity
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            // Clear the previous activity stack to prevent going back to SplashActivity
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // Finish the splash activity
        }, SPLASH_DELAY); // Delay time of 2 seconds
    }
}