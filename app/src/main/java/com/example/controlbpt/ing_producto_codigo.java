package com.example.controlbpt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class ing_producto_codigo extends AppCompatActivity {

    TextView tv_nombre_producto;
    EditText et_cantidad_agregar;
    Button bt_agregar_cantidad;
    Button bt_volver;

    String codigoBarras;
    String nombreProducto;

    String URL_API = "http://10.0.2.2:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ing_producto_codigo);

        tv_nombre_producto = findViewById(R.id.tv_nombre_producto);
        et_cantidad_agregar = findViewById(R.id.et_cantidad_agregar);
        bt_agregar_cantidad = findViewById(R.id.bt_agregar_cantidad);
        bt_volver = findViewById(R.id.bt_volver_atras);

        // Obtener código de barras desde la actividad anterior
        codigoBarras = getIntent().getStringExtra("codigo");

        if (codigoBarras != null) {
            obtenerNombreProducto(codigoBarras);
        } else {
            Toast.makeText(this, "No se recibió el código de barras", Toast.LENGTH_SHORT).show();
            finish();
        }

        bt_agregar_cantidad.setOnClickListener(view -> {
            String cantidadStr = et_cantidad_agregar.getText().toString().trim();

            if (cantidadStr.isEmpty()) {
                Toast.makeText(this, "Ingresa una cantidad", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int cantidad = Integer.parseInt(cantidadStr);
                if (cantidad <= 0) throw new NumberFormatException();
                agregarCantidad(codigoBarras, cantidad);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Cantidad inválida", Toast.LENGTH_SHORT).show();
            }
        });

        bt_volver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ing_producto_codigo.this, home.class);
                startActivity(intent);
            }
        });

    }
    //se crea la actividad para obtener el nombre del producto
    private void obtenerNombreProducto(String codigo) {
        String url = URL_API + "/api/productos/" + codigo;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean existe = response.getBoolean("existe");
                        if (existe) {
                            JSONObject producto = response.getJSONObject("producto");
                            nombreProducto = producto.getString("nombre_producto");
                            tv_nombre_producto.setText(nombreProducto);
                        } else {
                            Toast.makeText(this, "Producto no encontrado", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error al leer datos del producto", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                },
                error -> {
                    Toast.makeText(this, "Error al consultar producto", Toast.LENGTH_SHORT).show();
                    finish();
                }
        );

        queue.add(request);
    }

    //se crea la actividad para agregar la cantidad
    private void agregarCantidad(String codigo, int cantidad) {
        String url = URL_API + "/api/productos/sumar-cantidad";

        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject datos = new JSONObject();
        try {
            datos.put("codigo", codigo);
            datos.put("cantidad", cantidad);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, datos,
                response -> {
                    Toast.makeText(this, "Cantidad actualizada con éxito", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> Toast.makeText(this, "Error al actualizar cantidad", Toast.LENGTH_SHORT).show()
        );


        queue.add(request);
    }
}
