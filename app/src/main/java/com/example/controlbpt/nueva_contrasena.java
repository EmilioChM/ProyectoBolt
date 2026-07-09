package com.example.controlbpt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;
//en esta actividad el usuario actualiza su contraseña
public class nueva_contrasena extends AppCompatActivity {

    private EditText etNuevaContrasena, etConfirmarContrasena;
    private Button btCambiarContrasena;
    private String correoUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_contrasena);

        etNuevaContrasena = findViewById(R.id.et_nueva_contraseña);
        etConfirmarContrasena = findViewById(R.id.et_repetir_nueva_contraseña);
        btCambiarContrasena = findViewById(R.id.bt_guardar_nueva_contraseña);


        correoUsuario = getIntent().getStringExtra("email_usuario");

        btCambiarContrasena.setOnClickListener(v -> {
            String nueva = etNuevaContrasena.getText().toString().trim();
            String repetir = etConfirmarContrasena.getText().toString().trim();

            if (nueva.isEmpty() || repetir.isEmpty()) {
                Toast.makeText(this, "Completa ambos campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!nueva.equals(repetir)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            cambiarContrasena(nueva);
        });
    }
    //se crea la actividad para cambiar la contraseña
    private void cambiarContrasena(String nuevaContrasena) {
        String url = "http://10.0.2.2:3000/api/cambiar-contrasena";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(this, "Contraseña actualizada", Toast.LENGTH_SHORT).show();


                    Intent intent = new Intent(nueva_contrasena.this, confirmacionContrasena.class);
                    startActivity(intent);
                    finish();
                },
                error -> {
                    Toast.makeText(this, "Error al actualizar contraseña", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> datos = new HashMap<>();
                datos.put("email", correoUsuario);
                datos.put("nuevaContrasena", nuevaContrasena);
                return datos;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}

