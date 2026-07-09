package com.example.controlbpt;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        EditText etUser = findViewById(R.id.et_user);
        EditText etPass = findViewById(R.id.et_pass);
        Button btIngresar = findViewById(R.id.bt_Ingresar);
        Button bt_pass = findViewById(R.id.bt_pass);
        Button bt_crear_user = findViewById(R.id.bt_crear_user);

        btIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String usuario = etUser.getText().toString().trim();
                String contraseña = etPass.getText().toString().trim();

                if (usuario.isEmpty() || contraseña.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Completa los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                new Thread(() -> {
                    try {
                        URL url = new URL("http://10.0.2.2:3000/api/login");
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("POST");
                        conn.setRequestProperty("Content-Type", "application/json");
                        conn.setDoOutput(true);

                        JSONObject jsonParam = new JSONObject();
                        jsonParam.put("username", usuario);
                        jsonParam.put("password", contraseña);

                        OutputStream os = conn.getOutputStream();
                        os.write(jsonParam.toString().getBytes("UTF-8"));
                        os.close();

                        int responseCode = conn.getResponseCode();
                        if (responseCode == 200) {
                            // Leer respuesta JSON
                            java.io.InputStream is = conn.getInputStream();
                            java.util.Scanner s = new java.util.Scanner(is).useDelimiter("\\A");
                            String result = s.hasNext() ? s.next() : "";

                            JSONObject jsonResponse = new JSONObject(result);
                            JSONObject usuarioJson = jsonResponse.getJSONObject("usuario");
                            String rol = usuarioJson.getString("rol");
                            int idUsuario = usuarioJson.getInt("id");

                            runOnUiThread(() -> {
                                Intent intent;
                                if (rol.equalsIgnoreCase("admin")) {
                                    intent = new Intent(MainActivity.this, HomeAdmin.class);
                                } else {
                                    intent = new Intent(MainActivity.this, home.class);
                                }
                                intent.putExtra("usuario", usuario);
                                intent.putExtra("id", idUsuario);
                                startActivity(intent);
                                finish();
                            });

                        } else {
                            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Credenciales inválidas", Toast.LENGTH_SHORT).show());
                        }

                        conn.disconnect();
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show());
                    }
                }).start();
            }
        });

        bt_pass.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Recuperar_contrasena.class);
            startActivity(intent);
        });

        bt_crear_user.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, crear_user.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bt_Ingresar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
