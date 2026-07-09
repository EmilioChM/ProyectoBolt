package com.example.controlbpt;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

public class ing_producto_manual extends AppCompatActivity {

    EditText etFechaIngreso, etCodigo, etNombreProducto, etCantidad, etPeso, etValor;
    Button btGuardar;
    Button btVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ing_producto_manual);

        // Vincular elementos de UI
        etFechaIngreso = findViewById(R.id.et_fecha_ingreso);
        etCodigo = findViewById(R.id.et_codigo);
        etNombreProducto = findViewById(R.id.et_nombre_producto);
        etCantidad = findViewById(R.id.et_cantidad);
        etPeso = findViewById(R.id.et_peso);
        etValor = findViewById(R.id.et_valor);
        btGuardar = findViewById(R.id.bt_guardar);
        btVolver = findViewById(R.id.bt_volver_ingresar_producto);

        btVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ing_producto_manual.this, Ing_producto.class);
                startActivity(intent);
            }
        });

        // Autocompletar el campo "código" si viene del escáner
        String codigoEscaneado = getIntent().getStringExtra("codigo");
        if (codigoEscaneado != null) {
            etCodigo.setText(codigoEscaneado);
        }

        // Selección de fecha con DatePicker
        etFechaIngreso.setOnClickListener(v -> mostrarDatePicker());

        // Botón guardar
        btGuardar.setOnClickListener(v -> guardarProducto());
    }
    //se crea la actividad para seleccionar la fecha
    private void mostrarDatePicker() {
        final Calendar calendario = Calendar.getInstance();
        int año = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String fecha = year + "-" + (month + 1) + "-" + dayOfMonth;
                    etFechaIngreso.setText(fecha);
                }, año, mes, dia);
        datePickerDialog.show();
    }
    //se crea la actividad para guardar el producto
    private void guardarProducto() {
        String fecha = etFechaIngreso.getText().toString().trim();
        String codigo = etCodigo.getText().toString().trim();
        String nombre = etNombreProducto.getText().toString().trim();
        String cantidad = etCantidad.getText().toString().trim();
        String peso = etPeso.getText().toString().trim();
        String valor = etValor.getText().toString().trim();

        if (fecha.isEmpty() || codigo.isEmpty() || nombre.isEmpty() ||
                cantidad.isEmpty() || peso.isEmpty() || valor.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear objeto JSON para enviar al backend
        JSONObject datosProducto = new JSONObject();
        try {
            datosProducto.put("fecha", fecha);
            datosProducto.put("codigo", codigo);
            datosProducto.put("nombre", nombre);
            datosProducto.put("cantidad", Integer.parseInt(cantidad));
            datosProducto.put("peso", Double.parseDouble(peso));
            datosProducto.put("valor", Double.parseDouble(valor));
        } catch (JSONException e) {
            e.printStackTrace();
        }


        String url = "http://10.0.2.2:3000/api/productos";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, datosProducto,
                response -> {
                    Toast.makeText(this, "Producto guardado correctamente", Toast.LENGTH_LONG).show();
                    finish(); // Volver a la pantalla anterior
                },
                error -> {
                    Toast.makeText(this, "Error al guardar el producto", Toast.LENGTH_LONG).show();
                    error.printStackTrace();
                });

        Volley.newRequestQueue(this).add(request);
    }
}
