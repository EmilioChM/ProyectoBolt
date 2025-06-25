package com.example.controlbpt;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class nuevo_producto_venta_manual extends AppCompatActivity {

    EditText etNombre, etCodigo, etCantidad;
    Button btAgregar, btCancelar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nuevo_producto_venta_manual);

        etNombre = findViewById(R.id.et_nombre_producto_venta);
        etCodigo = findViewById(R.id.et_codigo_producto_venta);
        etCantidad = findViewById(R.id.et_cantidad_producto_venta);
        btAgregar = findViewById(R.id.bt_agregaralaventa);
        btCancelar = findViewById(R.id.bt_cancelar);

        btAgregar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String codigo = etCodigo.getText().toString().trim();
            String cantidadStr = etCantidad.getText().toString().trim();

            if ((nombre.isEmpty() && codigo.isEmpty()) || cantidadStr.isEmpty()) {
                Toast.makeText(this, "Completa nombre/código y cantidad", Toast.LENGTH_SHORT).show();
                return;
            }

            int cantidadSolicitada = Integer.parseInt(cantidadStr);

            String query = !codigo.isEmpty() ? codigo : nombre;
            String url = "http://10.0.2.2:3000/api/productos/buscar?query=" + query;

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                    response -> {
                        try {
                            if (response.getBoolean("encontrado")) {
                                JSONObject producto = response.getJSONObject("producto");
                                int stock = producto.getInt("cantidad");

                                if (stock >= cantidadSolicitada) {
                                    // Crear Intent con datos del producto
                                    Intent resultIntent = new Intent();
                                    resultIntent.putExtra("nombre", producto.getString("nombre_producto"));
                                    resultIntent.putExtra("codigo", producto.getString("codigo"));
                                    resultIntent.putExtra("cantidad", cantidadSolicitada);
                                    resultIntent.putExtra("valor", producto.getInt("valor"));
                                    setResult(Activity.RESULT_OK, resultIntent);
                                    finish();
                                } else {
                                    Toast.makeText(this, "Stock insuficiente: disponible " + stock, Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(this, "Producto no encontrado", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error procesando la respuesta", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        error.printStackTrace();
                        Toast.makeText(this, "Error en la conexión con el servidor", Toast.LENGTH_SHORT).show();
                    });

            Volley.newRequestQueue(this).add(request);
        });

        btCancelar.setOnClickListener(v -> {
            Intent intent = new Intent(this, vender_producto.class);
            startActivity(intent);
            finish();
        });
    }
}




