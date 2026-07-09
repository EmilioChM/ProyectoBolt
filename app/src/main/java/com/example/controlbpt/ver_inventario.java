package com.example.controlbpt;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ver_inventario extends AppCompatActivity {

    Button bt_volver_al_inicio2;
    RecyclerView recyclerView;
    ProductoAdapter adapter;
    ArrayList<Producto> listaProductos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ver_inventario);

        bt_volver_al_inicio2 = findViewById(R.id.bt_volver_al_inicio2);
        recyclerView = findViewById(R.id.recycler_inventario);

        listaProductos = new ArrayList<>();
        adapter = new ProductoAdapter(listaProductos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        cargarInventario();

        bt_volver_al_inicio2.setOnClickListener(v -> finish());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bt_vender), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    // Método para cargar el inventario desde la API
    private void cargarInventario() {
        String url = "http://10.0.2.2:3000/api/inventario";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray productosJson = response.getJSONArray("productos");
                        listaProductos.clear();

                        for (int i = 0; i < productosJson.length(); i++) {
                            JSONObject p = productosJson.getJSONObject(i);

                            String nombre = p.getString("nombre_producto");
                            String codigo = p.getString("codigo");
                            int cantidad = p.getInt("cantidad");
                            int valor = p.getInt("valor");

                            Producto producto = new Producto(nombre, codigo, cantidad, valor);
                            listaProductos.add(producto);
                        }

                        // Cambia la lista a orden alfabético
                        Collections.sort(listaProductos, Comparator.comparing(Producto::getNombre_producto));

                        adapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error al analizar datos del inventario", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error al cargar inventario", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }
}



