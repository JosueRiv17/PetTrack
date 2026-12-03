package com.example.proyecto;

import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.SharedPreferences;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_splash);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        new Handler().postDelayed(() -> {

            SharedPreferences prefs = getSharedPreferences("sesion", MODE_PRIVATE);

            int idUsuario = prefs.getInt("id_usuario", -1);

            Intent intent;

            if (idUsuario > 0) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
                intent.putExtra("id_usuario", idUsuario);
            } else {
                intent = new Intent(SplashActivity.this, InicioSesion.class);
            }

            startActivity(intent);
            finish();

        }, 2000);
    }
}