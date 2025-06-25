package com.example.controlbpt;

import android.util.Log;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class VentaSingleton {
    private static VentaSingleton instancia;
    private final List<JSONObject> productos;

    private VentaSingleton() {
        productos = new ArrayList<>();
    }

    public static synchronized VentaSingleton getInstance() {
        if (instancia == null) {
            instancia = new VentaSingleton();
        }
        return instancia;
    }

    public void agregarProducto(JSONObject producto) {
        productos.add(producto);
        Log.d("VentaSingleton", "Producto agregado: " + producto.toString());
    }

    public List<JSONObject> getProductos() {
        return productos;
    }

    public void limpiarVenta() {
        productos.clear();
    }

    public List<Producto> getProductosConvertidos() {
        List<Producto> lista = new ArrayList<>();
        for (JSONObject json : productos) {
            try {
                String nombre = json.getString("nombre_producto");
                String codigo = json.getString("codigo");
                int cantidad = json.optInt("cantidad", 1); // Asume 1 si no viene
                int valor = json.getInt("valor");

                lista.add(new Producto(nombre, codigo, cantidad, valor));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return lista;
    }

}

