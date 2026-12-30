package com.anuradha.waggy.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.anuradha.waggy.R;
import com.bumptech.glide.Glide;



public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);

            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
            }
        } else {
            getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
            );
        }


        setContentView(R.layout.activity_splash);

        ImageView imageView = findViewById(R.id.splashLogo);


        imageView.setScaleX(0f);
        imageView.setScaleY(0f);

        imageView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .setInterpolator(new android.view.animation.OvershootInterpolator())
                .start();

//        Glide.with(this)
//                .asBitmap()
//                .load(R.drawable.logo)
//                .override(300, 300)
//                .into(imageView);

        Glide.with(this)
                .load(R.drawable.logo)
                .into(imageView);


        imageView.setScaleX(0f);
        imageView.setScaleY(0f);

        imageView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .setInterpolator(new android.view.animation.OvershootInterpolator())
                .start();

        new Handler(Looper.getMainLooper())
                .postDelayed(new Runnable() {
                    @Override
                    public void run() {
//                        findViewById(R.id.slashProgressBar).setVisibility(View.VISIBLE);
                        View progress = findViewById(R.id.slashProgressBar);
                        progress.setAlpha(0f);
                        progress.setVisibility(View.VISIBLE);

                        progress.animate()
                                .alpha(1f)
                                .setDuration(500)
                                .start();
                        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    }
                },5000);
    }
}