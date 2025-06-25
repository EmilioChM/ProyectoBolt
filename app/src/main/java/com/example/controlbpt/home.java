package com.example.controlbpt;

// Librerias
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.content.Intent;
import android.view.View;

public class home extends AppCompatActivity { //Clase para la actividad de la pantalla principal del usuario

    @Override
    protected void onCreate(Bundle savedInstanceState) { //Metodo para crear la actividad de la pantalla principal del usuario
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bt_vender), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Obtener los elementos de la interfaz de usuario
        ImageView profileImage = findViewById(R.id.profile_image);
        TextView tvUsername = findViewById(R.id.tv_username);
        String usuario = getIntent().getStringExtra("usuario");
        tvUsername.setText(usuario);
        Button bt_in_producto = findViewById(R.id.bt_in_producto);
        Button bt_bus_producto = findViewById(R.id.bt_bus_producto);
        Button bt_inventario = findViewById(R.id.bt_inventario);
        Button bt_informes = findViewById(R.id.bt_informes);
        Button bt_graficos = findViewById(R.id.bt_graficos);
        Button bt_salir = findViewById(R.id.bt_salir);
        Button bt_vender_producto = findViewById(R.id.bt_vender_producto);

        // Cargar la imagen según el nombre del usuario
        if (usuario.equals("emilio")) {
            profileImage.setImageResource(R.drawable.admin_img);

        } else {
            // Imagen por defecto si el usuario no tiene asignada una
            profileImage.setImageResource(R.drawable.default_pic);
        }

        bt_in_producto.setOnClickListener(new View.OnClickListener() { //Metodo para crear la actividad de la pantalla principal del usuario
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(home.this, Ing_producto.class);
                startActivity(intent);

            }
        });

        bt_bus_producto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(home.this, buscar_producto.class);
                startActivity(intent);

            }
        });

        bt_inventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(home.this, ver_inventario.class);
                startActivity(intent);

            }
        });


        bt_informes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(home.this, informes.class);
                startActivity(intent);

            }
        });

        bt_graficos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(home.this, graficos.class);
                startActivity(intent);

            }
        });
        bt_vender_producto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(home.this, vender_producto.class);
                startActivity(intent);
            }
        });

        bt_salir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new androidx.appcompat.app.AlertDialog.Builder(home.this)
                        .setTitle("Cerrar sesión")
                        .setMessage("¿Estás seguro de que quieres cerrar sesión?")
                        .setPositiveButton("Sí", (dialog, which) -> {
                            Intent intent = new Intent(home.this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });

    }
}