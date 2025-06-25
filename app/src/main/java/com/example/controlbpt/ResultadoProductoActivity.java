package com.example.controlbpt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class ResultadoProductoActivity extends AppCompatActivity {

    String apiUrl = "https://10.0.2.2:3000/api/productos?codigo="; //

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String codigo = getIntent().getStringExtra("codigo");
        buscarProducto(codigo);
    }

    private void buscarProducto(String codigo) {
        String url = apiUrl + codigo;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        // Producto existe, actualizar cantidad
                        int idProducto = response.getInt("id");
                        int cantidadActual = response.getInt("cantidad");
                        actualizarCantidad(idProducto, cantidadActual);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {

                    Intent intent = new Intent(ResultadoProductoActivity.this, ing_producto_manual.class);
                    intent.putExtra("codigo", codigo);
                    startActivity(intent);
                    finish();
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void actualizarCantidad(int idProducto, int cantidadActual) {
        Toast.makeText(this, "Producto ya existe. Agregar más cantidad...", Toast.LENGTH_SHORT).show();

    }
}
