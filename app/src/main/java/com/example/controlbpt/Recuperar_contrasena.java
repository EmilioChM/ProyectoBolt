package com.example.controlbpt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class Recuperar_contrasena extends AppCompatActivity {

    EditText et_correo_recuperar;
    Button bt_recuperar_contraseña, bt_volver_menu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recuperar_contrasena);

        et_correo_recuperar = findViewById(R.id.et_correo_recuperar);
        bt_recuperar_contraseña = findViewById(R.id.bt_recuperar_contraseña);
        bt_volver_menu = findViewById(R.id.bt_volver_menu);

        bt_recuperar_contraseña.setOnClickListener(v -> {
            String correo = et_correo_recuperar.getText().toString().trim();

            if (correo.isEmpty()) {
                Toast.makeText(this, "Completa el campo", Toast.LENGTH_SHORT).show();
                return;
            }
            enviarSolicitudRecuperacion(correo);
        });

        bt_volver_menu.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void enviarSolicitudRecuperacion(String correo) {
        RequestQueue queue = Volley.newRequestQueue(this);
        String url = "http://10.0.2.2:3000/api/recuperar-contrasena";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("email", correo);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    Toast.makeText(this, "Código enviado a tu correo", Toast.LENGTH_LONG).show();

                    // Enviar correo a la siguiente actividad
                    Intent intent = new Intent(this, ingresarCodigoRecuperacion.class);
                    intent.putExtra("correo", correo); // 👈 Clave correcta que luego se usa en la siguiente pantalla
                    startActivity(intent);
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        Toast.makeText(this, "Este usuario no existe", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Error al enviar el correo", Toast.LENGTH_SHORT).show();
                    }
                });

        queue.add(request);
    }
}

