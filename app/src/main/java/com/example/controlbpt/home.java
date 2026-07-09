package com.example.controlbpt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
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
//si el usuario no tiene rol de admin en la base de datos, se envia a esta actividad
public class home extends AppCompatActivity {

    private int id; // ID real del usuario

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bt_vender), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        TextView tvUsername = findViewById(R.id.tv_username);

        String usuario = getIntent().getStringExtra("usuario");
        id = getIntent().getIntExtra("id", -1); // Recibe ID desde login

        tvUsername.setText(usuario);

        Button bt_in_producto = findViewById(R.id.bt_in_producto);
        Button bt_bus_producto = findViewById(R.id.bt_bus_producto);
        Button bt_inventario = findViewById(R.id.bt_inventario);
        Button bt_informes = findViewById(R.id.bt_informes);
        Button bt_graficos = findViewById(R.id.bt_graficos);
        Button bt_salir = findViewById(R.id.bt_salir);
        Button bt_vender_producto = findViewById(R.id.bt_vender_producto);


        // Botones
        bt_in_producto.setOnClickListener(v -> {
            Intent intent = new Intent(home.this, Ing_producto.class);
            startActivity(intent);
        });

        bt_bus_producto.setOnClickListener(v -> {
            Intent intent = new Intent(home.this, buscar_producto.class);
            startActivity(intent);
        });

        bt_inventario.setOnClickListener(v -> {
            Intent intent = new Intent(home.this, ver_inventario.class);
            startActivity(intent);
        });

        bt_informes.setOnClickListener(v -> {
            Intent intent = new Intent(home.this, informes.class);
            startActivity(intent);
        });

        bt_graficos.setOnClickListener(v -> {
            Intent intent = new Intent(home.this, graficos.class);
            startActivity(intent);
        });

        bt_vender_producto.setOnClickListener(v -> {
            Intent intent = new Intent(home.this, vender_producto.class);
            startActivity(intent);
        });

        bt_salir.setOnClickListener(v -> new androidx.appcompat.app.AlertDialog.Builder(home.this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Estás seguro de que quieres cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    hacerLogout(id, () -> {
                        Toast.makeText(home.this, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(home.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }, () -> Toast.makeText(home.this, "Error al cerrar sesión", Toast.LENGTH_SHORT).show());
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
