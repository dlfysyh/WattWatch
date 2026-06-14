package com.example.individualass;

import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.HandlerCompat;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Holds the screen for exactly 3 seconds (3000ms)
        HandlerCompat.createAsync(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Seamlessly jump to the Main Calculator Activity
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);

                // Clear Splash Activity out of the background stack safely
                finish();
            }
        }, 3000);
    }
}