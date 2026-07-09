package com.example.controlbpt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class ingresarCodigoRecuperacion extends AppCompatActivity {

    private EditText etCorreoRecuperacion, etCodigoRecuperacion;
    private Button btIngresarCodigo, btVolverMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ingresar_codigo_recuperacion);

        // Referencias a vistas
        etCorreoRecuperacion = findViewById(R.id.et_correo_recuperacion);
        etCodigoRecuperacion = findViewById(R.id.et_codigo_recuperacion);
        btIngresarCodigo = findViewById(R.id.bt_ingresar_codigo);
        btVolverMain = findViewById(R.id.bt_volver_main);

        btIngresarCodigo.setOnClickListener(v -> validarCodigo());
        btVolverMain.setOnClickListener(v -> {
            // Volver a la pantalla principal
            Intent intent = new Intent(ingresarCodigoRecuperacion.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
    //se crea la actividad para validar el codigo
    private void validarCodigo() {
        String email = etCorreoRecuperacion.getText().toString().trim();
        String codigo = etCodigoRecuperacion.getText().toString().trim();

        if (email.isEmpty() || codigo.isEmpty()) {
            Toast.makeText(this, "Por favor completa ambos campos", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.0.2.2:3000/api/validar-codigo";

        JSONObject parametros = new JSONObject();
        try {
            parametros.put("email", email);
            parametros.put("codigo", codigo);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error creando la solicitud", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, parametros,
                response -> {
                    try {
                        String mensaje = response.getString("mensaje");
                        if (mensaje.equalsIgnoreCase("Código válido")) {
                            // Código correcto: ir a cambiar contraseña
                            Intent intent = new Intent(ingresarCodigoRecuperacion.this, nueva_contrasena.class);
                            intent.putExtra("email_usuario", email);
                            startActivity(intent);
                            finish();
                        } else {
                            // Mostrar mensaje personalizado del backend
                            Toast.makeText(ingresarCodigoRecuperacion.this, mensaje, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(ingresarCodigoRecuperacion.this, "Respuesta inválida del servidor", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String body = new String(error.networkResponse.data);
                            JSONObject errorObj = new JSONObject(body);
                            String mensajeError = errorObj.optString("mensaje", "Error en la solicitud");
                            Toast.makeText(ingresarCodigoRecuperacion.this, mensajeError, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Toast.makeText(ingresarCodigoRecuperacion.this, "Error en la conexión", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(ingresarCodigoRecuperacion.this, "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show();
                    }
                });

        queue.add(jsonObjectRequest);
    }
}