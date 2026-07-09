package com.example.controlbpt;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class GestionarInventario extends AppCompatActivity {

    private ArrayList<Producto> listaProductos = new ArrayList<>();
    private ProductoAdapterGestion adapter;
    private RecyclerView recyclerView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gestionar_inventario);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerViewInventario);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProductoAdapterGestion(listaProductos, this);
        recyclerView.setAdapter(adapter);

        adapter.setOnProductoEditListener((producto, posicion) -> actualizarProductoEnAPI(producto, posicion));

        Button btSalirGestionInventario = findViewById(R.id.btSalirGestionInventario);
        btSalirGestionInventario.setOnClickListener(v -> finish());

        cargarProductosDesdeAPI();
    }
    // Método para cargar productos desde la API
    private void cargarProductosDesdeAPI() {
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2:3000/api/inventario");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json");

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    java.io.InputStream is = conn.getInputStream();
                    java.util.Scanner scanner = new java.util.Scanner(is).useDelimiter("\\A");
                    String response = scanner.hasNext() ? scanner.next() : "";
                    scanner.close();

                    JSONObject jsonResponse = new JSONObject(response);
                    JSONArray productosJson = jsonResponse.getJSONArray("productos");

                    listaProductos.clear();
                    for (int i = 0; i < productosJson.length(); i++) {
                        JSONObject obj = productosJson.getJSONObject(i);

                        Producto p = new Producto();
                        p.setId(obj.getInt("id"));  // OJO: leer id desde JSON
                        p.setNombre_producto(obj.getString("nombre_producto"));
                        p.setCodigo(obj.getString("codigo"));
                        p.setCantidad(obj.getInt("cantidad"));
                        p.setValor(obj.getInt("valor"));

                        listaProductos.add(p);
                    }

                    runOnUiThread(() -> adapter.notifyDataSetChanged());
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al cargar productos", Toast.LENGTH_SHORT).show());
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error de conexión al cargar productos", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
    // Método para actualizar un producto en la API
    private void actualizarProductoEnAPI(Producto producto, int posicion) {
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2:3000/api/editar-producto");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonParam = new JSONObject();
                jsonParam.put("id", producto.getId());
                jsonParam.put("nombre_producto", producto.getNombre_producto());
                jsonParam.put("codigo", producto.getCodigo());
                jsonParam.put("cantidad", producto.getCantidad());
                jsonParam.put("valor", producto.getValor());

                OutputStream os = conn.getOutputStream();
                os.write(jsonParam.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Producto actualizado correctamente", Toast.LENGTH_SHORT).show();
                        listaProductos.set(posicion, producto);
                        adapter.notifyItemChanged(posicion);
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al actualizar producto", Toast.LENGTH_SHORT).show());
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error de conexión al actualizar producto", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}


