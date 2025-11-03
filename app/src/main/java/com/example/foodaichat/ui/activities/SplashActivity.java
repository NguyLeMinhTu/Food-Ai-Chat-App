package com.example.foodaichat.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.foodaichat.R;

/**
 * Simple splash that waits 800ms then opens MainChatActivity
 */
public class SplashActivity extends AppCompatActivity {
    private static final long SPLASH_DELAY_MS = 800;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainChatActivity.class));
            finish();
        }, SPLASH_DELAY_MS);
    }
}
