package com.example.controlbpt;

import android.os.Bundle;
import android.widget.Button;
import android.content.Intent;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
//en esta actividad el usuario elije si ingresa productos por escaner o manual
public class Ing_producto extends AppCompatActivity {
    //se declaran las variables
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ing_producto);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bt_vender), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button bt_codigo = findViewById(R.id.bt_codigo);
        Button bt_manual = findViewById(R.id.bt_manual);
        Button bt_volver_menu_inicio = findViewById(R.id.bt_volver_menu_inicio);

        bt_manual.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Ing_producto.this, ing_producto_manual.class);
                startActivity(intent);

            }
        });

        bt_codigo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Ing_producto.this, EscanerMLKitActivity.class);
                startActivity(intent);

            }
        });

        bt_volver_menu_inicio.setOnClickListener(v -> {
            finish();
        });
    }
}