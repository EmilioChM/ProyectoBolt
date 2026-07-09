package com.example.controlbpt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;
//Cuando el usuario tiene rol de admin el la BDD se envia a esta actividad
public class HomeAdmin extends AppCompatActivity {

    private int id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recibir ID del usuario logueado
        id = getIntent().getIntExtra("id", -1);

        Button btVerUsuarios = findViewById(R.id.btVerUsuarios);
        Button btGestionarBDD = findViewById(R.id.btGestionarBDD);
        //Button btGestionarUsers = findViewById(R.id.btGestionarUsers);
        Button btSalirAdmin = findViewById(R.id.btSalirAdmin);

        btVerUsuarios.setOnClickListener(view -> {
            Intent intent = new Intent(HomeAdmin.this, UsuariosOnline.class);
            startActivity(intent);
        });

        btGestionarBDD.setOnClickListener(view -> {
            Intent intent = new Intent(HomeAdmin.this, GestionarInventario.class);
            startActivity(intent);
        });
        //esta actividad aun no está en uso
        //btGestionarUsers.setOnClickListener(view -> {
            //Intent intent = new Intent(HomeAdmin.this, GestionarUsuarios.class);
            //startActivity(intent);
        //});

        btSalirAdmin.setOnClickListener(view -> new androidx.appcompat.app.AlertDialog.Builder(HomeAdmin.this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Estás seguro de que quieres cerrar sesión de administrador?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    hacerLogout(id, () -> {
                        Toast.makeText(HomeAdmin.this, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(HomeAdmin.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }, () -> Toast.makeText(HomeAdmin.this, "Error al cerrar sesión", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancelar", null)
                .show());
    }

    // Llamada a logout usando Volley
    private void hacerLogout(int userId, Runnable onSuccess, Runnable onError) {
        String url = "http://10.0.2.2:3000/api/logout";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("id", userId);
        } catch (JSONException e) {
            e.printStackTrace();
            if (onError != null) onError.run();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    if (onSuccess != null) onSuccess.run();
                },
                error -> {
                    error.printStackTrace();
                    if (onError != null) onError.run();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }
}
