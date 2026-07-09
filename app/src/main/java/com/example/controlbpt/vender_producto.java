package com.example.controlbpt;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;

public class vender_producto extends AppCompatActivity {

    Button bt_ingresar_manual, bt_volver_al_menu, bt_nuevo_producto, bt_terminar_venta;
    RecyclerView recyclerView;
    ProductoAdapter adaptador;
    ArrayList<Producto> listaProductos;
    TextView tvTotalVenta;
    EditText etEmailUser;  // Nuevo: EditText para email

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vender_producto);

        bt_nuevo_producto = findViewById(R.id.bt_nuevo_producto);
        bt_volver_al_menu = findViewById(R.id.bt_volver_al_menu);
        bt_ingresar_manual = findViewById(R.id.bt_ingresar_manual);
        recyclerView = findViewById(R.id.recycler_venta);
        tvTotalVenta = findViewById(R.id.tv_total_venta);
        bt_terminar_venta = findViewById(R.id.bt_terminar_venta);
        etEmailUser = findViewById(R.id.etEmailUser); // Inicializar EditText

        listaProductos = new ArrayList<>();
        adaptador = new ProductoAdapter(listaProductos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adaptador);

        bt_nuevo_producto.setOnClickListener(v -> {
            Intent intent = new Intent(vender_producto.this, EscanerActivity.class);
            startActivityForResult(intent, 101);
        });

        bt_ingresar_manual.setOnClickListener(v -> {
            Intent intent = new Intent(vender_producto.this, nuevo_producto_venta_manual.class);
            startActivityForResult(intent, 100);
        });

        bt_volver_al_menu.setOnClickListener(v -> {
            finish();
        });
        // Botón para terminar la venta
        bt_terminar_venta.setOnClickListener(v -> {
            if (listaProductos.isEmpty()) {
                Toast.makeText(this, "No hay productos en la venta", Toast.LENGTH_SHORT).show();
                return;
            }

            String emailCliente = etEmailUser.getText().toString().trim();

            int total = 0;
            for (Producto p : listaProductos) {
                total += p.getValor() * p.getCantidad();
                descontarProductoEnBD(p.getCodigo(), p.getCantidad());
            }

            registrarVentaEnHistorial(total);

            // SOLO enviar correo si se ingresó un email
            if (!emailCliente.isEmpty()) {
                enviarResumenPorCorreo(emailCliente, total, listaProductos);
                Toast.makeText(this, "Venta registrada y resumen enviado", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Venta registrada (sin enviar correo)", Toast.LENGTH_SHORT).show();
            }

            listaProductos.clear();
            adaptador.notifyDataSetChanged();
            actualizarTotal();
            etEmailUser.setText("");
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null) {
            String nombre = data.getStringExtra("nombre");
            String codigo = data.getStringExtra("codigo");
            int cantidad = data.getIntExtra("cantidad", 0);
            int valor = data.getIntExtra("valor", 0);

            if (nombre != null && codigo != null && cantidad > 0) {
                agregarProductoAVenta(nombre, codigo, cantidad, valor);
            } else {
                Toast.makeText(this, "Datos inválidos para agregar producto", Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            String codigoEscaneado = data.getStringExtra("codigo_barras");
            if (codigoEscaneado != null) {
                buscarProductoPorCodigo(codigoEscaneado.trim());
            }
        }
    }

    private void agregarProductoAVenta(String nombre, String codigo, int cantidad, int valor) {
        boolean encontrado = false;
        for (Producto p : listaProductos) {
            if (p.getCodigo().equals(codigo)) {
                p.setCantidad(p.getCantidad() + cantidad);
                encontrado = true;
                break;
            }
        }
        if (!encontrado) {
            listaProductos.add(new Producto(nombre, codigo, cantidad, valor));
        }
        adaptador.notifyDataSetChanged();
        actualizarTotal();
    }

    private void buscarProductoPorCodigo(String codigo) {
        String url = "http://10.0.2.2:3000/api/productos/" + codigo;

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean existe = response.getBoolean("existe");

                        if (existe) {
                            JSONObject producto = response.getJSONObject("producto");
                            String nombre = producto.getString("nombre_producto");
                            int valor = producto.getInt("valor");

                            agregarProductoAVenta(nombre, codigo, 1, valor);
                            Toast.makeText(this, "Producto encontrado", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Producto no registrado", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(vender_producto.this, ing_producto_manual.class);
                            intent.putExtra("codigo_barras", codigo);
                            startActivity(intent);
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error al procesar la respuesta", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Error de red o servidor", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }

    private void actualizarTotal() {
        int total = 0;
        for (Producto p : listaProductos) {
            total += p.getValor() * p.getCantidad();
        }
        tvTotalVenta.setText("Total: $" + total);
    }

    private void descontarProductoEnBD(String codigo, int cantidadVendida) {
        String url = "http://10.0.2.2:3000/api/descontar_producto";

        JSONObject params = new JSONObject();
        try {
            params.put("codigo", codigo);
            params.put("cantidad", cantidadVendida);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, params,
                response -> {
                    // Puedes manejar respuesta si quieres
                },
                error -> {
                    Toast.makeText(this, "Error al actualizar producto " + codigo, Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }

    private void registrarVentaEnHistorial(int total) {
        String url = "http://10.0.2.2:3000/api/registrar-venta";

        JSONObject body = new JSONObject();
        try {
            JSONArray arr = new JSONArray();
            for (Producto p : listaProductos) {
                JSONObject obj = new JSONObject();
                obj.put("codigo", p.getCodigo());
                obj.put("nombre_producto", p.getNombre_producto());
                obj.put("cantidad", p.getCantidad());
                obj.put("valor", p.getValor());
                arr.put(obj);
            }
            body.put("productosVendidos", arr);
            body.put("totalVenta", total);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, body,
                response -> {
                    Toast.makeText(this, "Venta guardada en historial", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Toast.makeText(this, "Error al registrar la venta", Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                });

        Volley.newRequestQueue(this).add(req);
    }

    private void enviarResumenPorCorreo(String email, int total, ArrayList<Producto> productos) {
        String url = "http://10.0.2.2:3000/api/enviar-resumen-venta";

        JSONObject body = new JSONObject();
        try {
            body.put("email", email);
            body.put("total", total);

            JSONArray arr = new JSONArray();
            for (Producto p : productos) {
                JSONObject obj = new JSONObject();
                obj.put("nombre_producto", p.getNombre_producto());
                obj.put("cantidad", p.getCantidad());
                obj.put("valor", p.getValor());
                arr.put(obj);
            }
            body.put("productos", arr);

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error preparando resumen para enviar", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                response -> {
                    Toast.makeText(this, "Resumen de venta enviado por correo", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Toast.makeText(this, "Error al enviar resumen por correo", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }
}










