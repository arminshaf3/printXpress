package com.example.printxpresss;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize dot views and animate them sequentially
        android.view.View dot1 = findViewById(R.id.dot1);
        android.view.View dot2 = findViewById(R.id.dot2);
        android.view.View dot3 = findViewById(R.id.dot3);

        if (dot1 != null && dot2 != null && dot3 != null) {
            float density = getResources().getDisplayMetrics().density;
            float bounceLimit = -12 * density; // Bounce height in dp

            // Dot 1 Animation (bounces first)
            android.animation.Keyframe k0_1 = android.animation.Keyframe.ofFloat(0f, 0f);
            android.animation.Keyframe k1_1 = android.animation.Keyframe.ofFloat(0.15f, bounceLimit);
            android.animation.Keyframe k2_1 = android.animation.Keyframe.ofFloat(0.30f, 0f);
            android.animation.Keyframe k3_1 = android.animation.Keyframe.ofFloat(1f, 0f);
            android.animation.PropertyValuesHolder pvhY_1 = android.animation.PropertyValuesHolder.ofKeyframe(
                    "translationY", k0_1, k1_1, k2_1, k3_1);
            android.animation.ObjectAnimator anim1 = android.animation.ObjectAnimator.ofPropertyValuesHolder(dot1, pvhY_1);
            anim1.setDuration(1000);
            anim1.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            anim1.start();

            // Dot 2 Animation (bounces second)
            android.animation.Keyframe k0_2 = android.animation.Keyframe.ofFloat(0f, 0f);
            android.animation.Keyframe k1_2 = android.animation.Keyframe.ofFloat(0.30f, 0f);
            android.animation.Keyframe k2_2 = android.animation.Keyframe.ofFloat(0.45f, bounceLimit);
            android.animation.Keyframe k3_2 = android.animation.Keyframe.ofFloat(0.60f, 0f);
            android.animation.Keyframe k4_2 = android.animation.Keyframe.ofFloat(1f, 0f);
            android.animation.PropertyValuesHolder pvhY_2 = android.animation.PropertyValuesHolder.ofKeyframe(
                    "translationY", k0_2, k1_2, k2_2, k3_2, k4_2);
            android.animation.ObjectAnimator anim2 = android.animation.ObjectAnimator.ofPropertyValuesHolder(dot2, pvhY_2);
            anim2.setDuration(1000);
            anim2.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            anim2.start();

            // Dot 3 Animation (bounces third)
            android.animation.Keyframe k0_3 = android.animation.Keyframe.ofFloat(0f, 0f);
            android.animation.Keyframe k1_3 = android.animation.Keyframe.ofFloat(0.60f, 0f);
            android.animation.Keyframe k2_3 = android.animation.Keyframe.ofFloat(0.75f, bounceLimit);
            android.animation.Keyframe k3_3 = android.animation.Keyframe.ofFloat(0.90f, 0f);
            android.animation.Keyframe k4_3 = android.animation.Keyframe.ofFloat(1f, 0f);
            android.animation.PropertyValuesHolder pvhY_3 = android.animation.PropertyValuesHolder.ofKeyframe(
                    "translationY", k0_3, k1_3, k2_3, k3_3, k4_3);
            android.animation.ObjectAnimator anim3 = android.animation.ObjectAnimator.ofPropertyValuesHolder(dot3, pvhY_3);
            anim3.setDuration(1000);
            anim3.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            anim3.start();
        }

        // 2.5 seconds delay before launching LoginActivity
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // Close SplashActivity so user can't navigate back to it
            }
        }, 2500);
    }
}
