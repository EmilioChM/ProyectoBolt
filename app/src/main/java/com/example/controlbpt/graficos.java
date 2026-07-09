package com.example.controlbpt;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class graficos extends AppCompatActivity {

    Spinner spTipo, spPeriodo;
    EditText etAnio, etMes;
    Button btGenerar, bt_salir_graficos;
    CustomPieChart customPieChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graficos);

        spTipo = findViewById(R.id.sp_tipo);
        spPeriodo = findViewById(R.id.sp_periodo);
        etAnio = findViewById(R.id.et_anio);
        etMes = findViewById(R.id.et_mes);
        btGenerar = findViewById(R.id.bt_generar);
        customPieChart = findViewById(R.id.customPieChart);
        bt_salir_graficos = findViewById(R.id.bt_salir_graficos);

        ArrayAdapter<CharSequence> adapterTipo = ArrayAdapter.createFromResource(
                this, R.array.tipo_array, R.layout.spinner_item);
        adapterTipo.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spTipo.setAdapter(adapterTipo);

        ArrayAdapter<CharSequence> adapterPeriodo = ArrayAdapter.createFromResource(
                this, R.array.periodo_array, R.layout.spinner_item);
        adapterPeriodo.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spPeriodo.setAdapter(adapterPeriodo);

        btGenerar.setOnClickListener(v -> generarGrafico());
        bt_salir_graficos.setOnClickListener(v -> finish());
    }
    // Método para generar el gráfico
    private void generarGrafico() {
        String tipo = spTipo.getSelectedItem().toString().toLowerCase();
        String periodo = spPeriodo.getSelectedItem().toString();
        String anio = etAnio.getText().toString().trim();
        String mes = etMes.getText().toString().trim();

        if (anio.isEmpty()) {
            Toast.makeText(this, "Ingrese año", Toast.LENGTH_SHORT).show();
            return;
        }
        if (periodo.equals("Mensual") && mes.isEmpty()) {
            Toast.makeText(this, "Ingrese mes para periodo mensual", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.0.2.2:3000/api/estadisticas-productos?tipo=" + tipo +
                "&periodo=" + periodo + "&anio=" + anio + "&orden=desc";

        if (periodo.equals("Mensual")) url += "&mes=" + mes;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray datos = response.getJSONArray("datos");
                        List<CustomPieChart.PieData> todosProductos = new ArrayList<>();

                        for (int i = 0; i < datos.length(); i++) {
                            JSONObject p = datos.getJSONObject(i);
                            String nombre = p.optString("nombre_producto", "").trim();

                            // Evitar nombres vacíos o "null"
                            if (nombre.isEmpty() || nombre.equalsIgnoreCase("null")) {
                                continue;  // Saltar producto sin nombre
                            }

                            int valor = 0;
                            if (tipo.equals("vendidos") && p.has("total_vendido")) {
                                valor = p.getInt("total_vendido");
                            } else if (tipo.equals("registrados") && p.has("total_registrado")) {
                                valor = p.getInt("total_registrado");
                            }

                            if (valor > 0) {
                                todosProductos.add(new CustomPieChart.PieData(nombre, valor));
                            }
                        }

                        if (todosProductos.isEmpty()) {
                            Toast.makeText(this, "Sin registros en ese periodo", Toast.LENGTH_SHORT).show();
                            customPieChart.setData(null);
                            return;
                        }

                        // Ordenar productos de mayor a menor valor
                        todosProductos.sort((a, b) -> Float.compare(b.value, a.value));

                        // Tomar top 5 y sumar resto como "Otros"
                        List<CustomPieChart.PieData> top5 = new ArrayList<>();
                        float sumaTop5 = 0;
                        for (int i = 0; i < Math.min(5, todosProductos.size()); i++) {
                            top5.add(todosProductos.get(i));
                            sumaTop5 += todosProductos.get(i).value;
                        }

                        float sumaTotal = 0;
                        for (CustomPieChart.PieData d : todosProductos) {
                            sumaTotal += d.value;
                        }

                        float otros = sumaTotal - sumaTop5;
                        if (otros > 0) {
                            top5.add(new CustomPieChart.PieData("Otros", otros));
                        }

                        customPieChart.setData(top5);

                    } catch (Exception e) {
                        Toast.makeText(this, "Error procesando datos", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                },
                error -> {
                    Toast.makeText(this, "Error en API", Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                });

        Volley.newRequestQueue(this).add(request);
    }
}









