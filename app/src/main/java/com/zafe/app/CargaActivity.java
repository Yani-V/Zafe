package com.zafe.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class CargaActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carga);

        // Pantalla de carga: espera 2 segundos y va al login
        // Handler + Looper.getMainLooper() = corre en el hilo principal, sin bloquear la UI
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(CargaActivity.this, IniciarActivity.class));
            // finish() evita que el usuario vuelva a la pantalla de carga con "Atrás"
            finish();
        }, 2000);
    }
}