package com.zafe.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class IniciarActivity extends AppCompatActivity {
    EditText editTxtEmail, editContrasena;
    Button btnIngresar;
    TextView txtError, txtCrearCuenta;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_iniciar);

        mAuth = FirebaseAuth.getInstance();

        editTxtEmail = findViewById(R.id.editTxtEmail);
        editContrasena = findViewById(R.id.editContrasena);
        btnIngresar = findViewById(R.id.btnIngresar);
        txtError = findViewById(R.id.txtError);
        txtCrearCuenta = findViewById(R.id.txtCrearCuenta);

        btnIngresar.setOnClickListener(v -> {
            String email = editTxtEmail.getText().toString().trim();
            String pass = editContrasena.getText().toString().trim();

            // Validación antes de llamar a Firebase: evita llamadas innecesarias y errores confusos
            if (email.isEmpty() || pass.isEmpty() || !email.contains("@") || pass.length() < 6) {
                txtError.setVisibility(View.VISIBLE);
                return;
            }
            txtError.setVisibility(View.GONE);

            mAuth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "¡Bienvenida a Zafe!", Toast.LENGTH_SHORT).show();
                            // finish() evita que el usuario vuelva al login con "Atrás"
                            startActivity(new Intent(IniciarActivity.this, HomeActivity.class));
                            finish();
                        } else {
                            txtError.setVisibility(View.VISIBLE);
                            txtError.setText("Email o contraseña incorrectos");
                        }
                    });
        });

        txtCrearCuenta.setOnClickListener(v -> {
            startActivity(new Intent(IniciarActivity.this, CrearCuentaActivity.class));
        });
    }
}