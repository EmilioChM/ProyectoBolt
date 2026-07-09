package com.example.controlbpt;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class buscar_producto extends AppCompatActivity {

    RecyclerView recyclerVentas;
    Button bt_volver_al_inicio;
    ArrayList<VentaResumen> listaVentas;
    VentaResumenAdapter adapter;
    //Esta actividad es el historial de ventas, lo deje como buscar producto porque
    //ocurrireron algunos problemas con otras actividades al intentar cambiar el nombre
    //Carga la actividad desde el archivo xml
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscar_producto);

        //Inicializa los botones y el recycler
        bt_volver_al_inicio = findViewById(R.id.bt_volver_al_inicio);
        recyclerVentas = findViewById(R.id.recycler_historial);
        recyclerVentas.setLayoutManager(new LinearLayoutManager(this));

        listaVentas = new ArrayList<>(); //inicializa la lista de ventas vacia
        adapter = new VentaResumenAdapter(listaVentas, this::mostrarProductosDeVenta); //crea el adaptador con la lista de ventas
        recyclerVentas.setAdapter(adapter); //asigna el adaptador al recycler

        bt_volver_al_inicio.setOnClickListener(v -> finish()); //regresa a la actividad anterior

        obtenerHistorialVentas();
    }

    private void obtenerHistorialVentas() { //obtiene el historial de ventas
        String url = "http://10.0.2.2:3000/api/historial-ventas"; //url del servidor en la api
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, //Crea la solicitud GET para traer los datos en formato JSON
                response -> {
                    Log.d("HISTORIAL", response.toString()); //valida que el JSON tenga la propiedad historial
                    try {
                        if (!response.has("historial")) {
                            Toast.makeText(this, "Respuesta inesperada: falta historial", Toast.LENGTH_LONG).show();
                            return;
                        }
                        JSONArray historial = response.getJSONArray("historial"); //obtiene el historial de ventas y limpia la lista actual
                        listaVentas.clear();
                        for (int i = 0; i < historial.length(); i++) {
                            JSONObject obj = historial.getJSONObject(i);
                            listaVentas.add(new VentaResumen(
                                    obj.getInt("id"),
                                    obj.getString("fecha_venta"),
                                    obj.getInt("total_venta")
                            ));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) { //en caso de que el JSON sea invalido muestra el tipo de error o algun error de conexión
                        e.printStackTrace();
                        Toast.makeText(this, "Error: JSON inválido", Toast.LENGTH_LONG).show();
                    }
                },
                error -> { //en caso de que la solicitud falle muestra el tipo de error o algun error de conexión
                    error.printStackTrace();
                    Toast.makeText(this, "Error al obtener historial: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        );
        Volley.newRequestQueue(this).add(request); //agrega la solicitud a la cola de peticiones
    }

    private void mostrarProductosDeVenta(VentaResumen venta) { //muestra los productos de una venta usando su id
        String url = "http://10.0.2.2:3000/api/historial-ventas/" + venta.getId();

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> { //si la solicitud es exitosa muestra los productos de la venta
                    try {
                        JSONArray productos = response.getJSONArray("productos"); //obtiene los productos de la venta y prepara una cadena para mostrar los detalles
                        StringBuilder detalles = new StringBuilder();

                        for (int i = 0; i < productos.length(); i++) { //Recorre los productos y crea una cadena tipo lista con los detalles
                            JSONObject p = productos.getJSONObject(i);
                            detalles.append("• ")
                                    .append(p.getString("nombre_producto"))  // Cambiado a "nombre_producto"
                                    .append(" x")
                                    .append(p.getInt("cantidad"))
                                    .append(" - $")
                                    .append(p.getInt("valor"))
                                    .append("\n");
                        }

                        new AlertDialog.Builder(this) //Muestra los detalles de la venta en una alerta tipo AlertDialog
                                .setTitle("Venta del " + venta.getFecha())
                                .setMessage(detalles.toString())
                                .setPositiveButton("OK", null)
                                .show();

                    } catch (JSONException e) { //en caso de que el JSON sea invalido muestra el tipo de error o algun error de conección
                        Toast.makeText(this, "Error al leer productos", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error al obtener detalles", Toast.LENGTH_SHORT).show()
        );
        //Agrega la solicitud a la cola de peticiones
        Volley.newRequestQueue(this).add(request);
    }
}

