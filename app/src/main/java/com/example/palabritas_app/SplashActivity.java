package com.example.palabritas_app;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.OvershootInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    ImageView imgLogoSplash;
    ProgressBar progressSplash;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        MusicManager.reproducir(this, R.raw.splash, false);

        imgLogoSplash = findViewById(R.id.imgLogoSplash);
        progressSplash = findViewById(R.id.progressSplash);

        animarLogo();
        animarBarra();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        }, 5000);
    }

    private void animarLogo() {
        RotateAnimation rotacion = new RotateAnimation(
                0,
                360,
                Animation.RELATIVE_TO_SELF,
                0.5f,
                Animation.RELATIVE_TO_SELF,
                0.5f
        );

        rotacion.setDuration(1200);
        rotacion.setInterpolator(new OvershootInterpolator());
        rotacion.setFillAfter(true);

        imgLogoSplash.startAnimation(rotacion);
    }

    private void animarBarra() {
        ObjectAnimator animacionBarra = ObjectAnimator.ofInt(
                progressSplash,
                "progress",
                0,
                100
        );

        animacionBarra.setDuration(2800);
        animacionBarra.start();
    }
}