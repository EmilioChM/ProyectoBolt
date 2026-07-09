package com.example.controlbpt;
//librerias
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class informes extends AppCompatActivity {
    //se declaran las variables
    private Button bt_salir_informe;
    private Spinner spinnerPeriodo, spinnerMes, spinnerAnio;
    private RequestQueue requestQueue;
    private String periodoSeleccionado, mesSeleccionado, anioSeleccionado;

    // Variables para almacenar datos
    private JSONArray productosArray, ventasArray;
    private PdfDocument pdfDocument;
    private int paginaActual;

    // Launcher para crear archivo
    private final ActivityResultLauncher<Intent> createFileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    guardarPDF(uri);
                }
            });
    //se crea la actividad
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_informes);
        //se inicializan las variables
        bt_salir_informe = findViewById(R.id.bt_salir_informe);
        spinnerPeriodo = findViewById(R.id.spinner_periodo);
        spinnerMes = findViewById(R.id.spinner_mes);
        spinnerAnio = findViewById(R.id.spinner_anio);

        String[] periodos = {"Mensual", "Anual"};
        String[] meses = {"1","2","3","4","5","6","7","8","9","10","11","12"};
        String[] anios = {"2023","2024","2025"};
        // Configurar adaptadores
        spinnerPeriodo.setAdapter(crearAdapterConColor(periodos));
        spinnerMes.setAdapter(crearAdapterConColor(meses));
        spinnerAnio.setAdapter(crearAdapterConColor(anios));

        requestQueue = Volley.newRequestQueue(this);
        // Botón para generar informe
        Button btGenerar = findViewById(R.id.bt_generar);
        btGenerar.setOnClickListener(v -> {
            periodoSeleccionado = spinnerPeriodo.getSelectedItem().toString();
            mesSeleccionado = spinnerMes.getSelectedItem().toString();
            anioSeleccionado = spinnerAnio.getSelectedItem().toString();
            obtenerDatosYGenerarPDF();
        });

        bt_salir_informe.setOnClickListener(v -> finish());
    }
    // Crear adaptador con colores
    private ArrayAdapter<String> crearAdapterConColor(String[] datos) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, datos) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                ((TextView) v).setTextColor(Color.WHITE);
                return v;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                ((TextView) v).setTextColor(Color.BLACK);
                return v;
            }
        };
    }
    // Obtener datos y generar PDF
    private void obtenerDatosYGenerarPDF() {
        String urlProductos = "http://10.0.2.2:3000/api/productos-por-periodo?periodo=" + periodoSeleccionado + "&mes=" + mesSeleccionado + "&anio=" + anioSeleccionado;
        String urlVentas = "http://10.0.2.2:3000/api/historial-ventas-por-periodo?periodo=" + periodoSeleccionado + "&mes=" + mesSeleccionado + "&anio=" + anioSeleccionado;

        // Reset datos
        productosArray = null;
        ventasArray = null;

        // aqui pido los productos
        requestQueue.add(new JsonObjectRequest(Request.Method.GET, urlProductos, null, response -> {
            productosArray = response.optJSONArray("productos");
            verificarDatosParaGenerarPDF();
        }, error -> {
            Toast.makeText(this, "Error al obtener productos", Toast.LENGTH_SHORT).show();
        }));

        // aqui pido las ventas
        requestQueue.add(new JsonObjectRequest(Request.Method.GET, urlVentas, null, response -> {
            ventasArray = response.optJSONArray("ventas");
            verificarDatosParaGenerarPDF();
        }, error -> {
            Toast.makeText(this, "Error al obtener ventas", Toast.LENGTH_SHORT).show();
        }));
    }
    // Verificar datos para generar PDF
    private void verificarDatosParaGenerarPDF() {
        if (productosArray != null && ventasArray != null) {
            // Valido si hay registros
            if (productosArray.length() == 0 && ventasArray.length() == 0) {
                Toast.makeText(this, "Sin registros en la fecha indicada", Toast.LENGTH_LONG).show();
                return;
            }
            // Si hay datos, genera el PDF
            pdfDocument = new PdfDocument();
            paginaActual = 1;
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, paginaActual).create();
            PdfDocument.Page page = pdfDocument.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            Paint paint = new Paint();
            TextPaint textPaint = new TextPaint();

            int y = 50;
            int margenIzquierdo = 40;

            // Título principal del informe
            paint.setTextSize(20);
            paint.setFakeBoldText(true);
            canvas.drawText("INFORME DE INVENTARIO Y VENTAS", margenIzquierdo, y, paint);

            // Línea divisoria
            y += 25;
            paint.setStrokeWidth(2);
            canvas.drawLine(margenIzquierdo, y, 555, y, paint);

            // Introducción del informe
            y += 30;
            paint.setTextSize(14);
            paint.setFakeBoldText(true);
            canvas.drawText("Resumen Ejecutivo", margenIzquierdo, y, paint);

            y += 20;
            paint.setFakeBoldText(false);
            String resumen = "Resumen de ingresos y ventas realizadas para el periodo seleccionado.";
            canvas.drawText(resumen, margenIzquierdo, y, paint);
            // Fecha y período analizado
            y += 20;
            String rangoFechas;
            if (periodoSeleccionado.equalsIgnoreCase("Mensual")) {
                rangoFechas = "Periodo analizado: Mes " + mesSeleccionado + " de " + anioSeleccionado;
            } else {
                rangoFechas = "Periodo analizado: Año " + anioSeleccionado;
            }
            canvas.drawText(rangoFechas, margenIzquierdo, y, paint);

            // Estadísticas clave (los famosos KPIs)
            y += 30;
            paint.setTextSize(14);
            paint.setFakeBoldText(true);
            canvas.drawText("Estadísticas Clave", margenIzquierdo, y, paint);

            // Calculamos KPIs
            y += 20;
            paint.setTextSize(12);
            paint.setFakeBoldText(false);

            int totalProductosIngresados = productosArray.length();
            int totalVentasRealizadas = ventasArray.length();

            // Suma total vendido
            double montoTotalVendido = 0;
            // Para producto más vendido (por cantidad)
            String productoMasVendido = "";
            int cantidadMasVendida = 0;
            // Producto con mayor ingreso al inventario
            String productoMayorIngreso = "";
            int cantidadMayorIngreso = 0;
            // Suma stock total actual (sumar cantidades productos ingresados)
            int stockTotalActual = 0;

            // Contar total vendido y producto más vendido
            long minFechaVenta = Long.MAX_VALUE;
            long maxFechaVenta = Long.MIN_VALUE;

            try {
                SimpleDateFormat sdfBD = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                SimpleDateFormat sdfSimple = new SimpleDateFormat("dd-MM-yyyy", Locale.US);

                // Para producto más vendido, guardo acumulados por nombre
                // Uso un Map para sumar cantidades por producto
                java.util.HashMap<String, Integer> ventasPorProducto = new java.util.HashMap<>();

                // Para el producto de mayor ingreso el inventario, similar
                java.util.HashMap<String, Integer> ingresosPorProducto = new java.util.HashMap<>();

                // Recorrer los productos
                for (int i = 0; i < productosArray.length(); i++) {
                    JSONObject prod = productosArray.getJSONObject(i);
                    String nombre = prod.optString("nombre_producto");
                    int cantidad = prod.optInt("cantidad", 0);
                    String fechaStr = prod.optString("fecha_ingreso");
                    stockTotalActual += cantidad;

                    // Sumar ingreso por producto
                    ingresosPorProducto.put(nombre, ingresosPorProducto.getOrDefault(nombre, 0) + cantidad);
                }

                // Recorrer las ventas para el total vendido y productos más vendidos, rango fechas
                for (int i = 0; i < ventasArray.length(); i++) {
                    JSONObject venta = ventasArray.getJSONObject(i);
                    montoTotalVendido += venta.optDouble("total_venta", 0);

                    // Actualizar rango fechas de ventas
                    Date fechaVenta = sdfBD.parse(venta.optString("fecha_venta"));
                    long fechaMillis = fechaVenta.getTime();
                    if (fechaMillis < minFechaVenta) minFechaVenta = fechaMillis;
                    if (fechaMillis > maxFechaVenta) maxFechaVenta = fechaMillis;

                    // Productos vendidos en esta venta
                    String productosStr = venta.optString("productos");
                    if (!productosStr.isEmpty()) {
                        JSONArray prodVentasArray = new JSONArray(productosStr);
                        for (int j = 0; j < prodVentasArray.length(); j++) {
                            JSONObject p = prodVentasArray.getJSONObject(j);
                            String nombreProd = p.optString("nombre");
                            int cantProd = p.optInt("cantidad", 0);
                            ventasPorProducto.put(nombreProd, ventasPorProducto.getOrDefault(nombreProd, 0) + cantProd);
                        }
                    }
                }

                // Encontrar producto más vendido
                for (java.util.Map.Entry<String, Integer> entry : ventasPorProducto.entrySet()) {
                    if (entry.getValue() > cantidadMasVendida) {
                        cantidadMasVendida = entry.getValue();
                        productoMasVendido = entry.getKey();
                    }
                }

                // Encontrar producto con mayor ingreso inventario
                for (java.util.Map.Entry<String, Integer> entry : ingresosPorProducto.entrySet()) {
                    if (entry.getValue() > cantidadMayorIngreso) {
                        cantidadMayorIngreso = entry.getValue();
                        productoMayorIngreso = entry.getKey();
                    }
                }

                // Calcular promedio diario de ventas
                int diasPeriodo = 1;
                if (minFechaVenta != Long.MAX_VALUE && maxFechaVenta != Long.MIN_VALUE) {
                    long diff = maxFechaVenta - minFechaVenta;
                    diasPeriodo = (int) Math.max(1, (diff / (1000 * 60 * 60 * 24)) + 1);
                }
                double promedioDiarioVentas = montoTotalVendido / diasPeriodo;

                // Dibujar KPIs usando canvas
                canvas.drawText("Total productos ingresados: " + totalProductosIngresados, margenIzquierdo, y, paint);
                y += 18;
                canvas.drawText("Total ventas realizadas: " + totalVentasRealizadas, margenIzquierdo, y, paint);
                y += 18;
                canvas.drawText(String.format(Locale.US, "Monto total vendido: $%.2f", montoTotalVendido), margenIzquierdo, y, paint);
                y += 18;
                canvas.drawText("Producto más vendido: " + productoMasVendido + " (" + cantidadMasVendida + " unidades)", margenIzquierdo, y, paint);
                y += 18;
                canvas.drawText("Producto con mayor ingreso al inventario: " + productoMayorIngreso + " (" + cantidadMayorIngreso + " unidades)", margenIzquierdo, y, paint);
                y += 18;
                canvas.drawText(String.format(Locale.US, "Promedio diario de ventas: $%.2f", promedioDiarioVentas), margenIzquierdo, y, paint);
                y += 18;
                canvas.drawText("Stock total actual: " + stockTotalActual, margenIzquierdo, y, paint);
                y += 30;

            } catch (Exception e) {
                e.printStackTrace();
            }

            // Productos ingresados
            paint.setTextSize(14);
            paint.setFakeBoldText(true);
            canvas.drawText("Productos ingresados en este periodo:", margenIzquierdo, y, paint);
            y += 20;
            paint.setTextSize(12);
            paint.setFakeBoldText(false);

            for (int i = 0; i < productosArray.length(); i++) {
                try {
                    JSONObject prod = productosArray.getJSONObject(i);
                    String nombre = prod.optString("nombre_producto");
                    int cantidad = prod.optInt("cantidad", 0);
                    String fecha = formatearFecha(prod.optString("fecha_ingreso"));
                    String texto = "Nombre: " + nombre + " | Cantidad: " + cantidad + " | Fecha: " + fecha;
                    canvas.drawText(texto, margenIzquierdo, y, paint);
                    y += 16;
                    if (y > 800) {
                        // Nueva página
                        pdfDocument.finishPage(page);
                        paginaActual++;
                        pageInfo = new PdfDocument.PageInfo.Builder(595, 842, paginaActual).create();
                        page = pdfDocument.startPage(pageInfo);
                        canvas = page.getCanvas();
                        paint = new Paint();
                        y = 50;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // Línea separadora
            y += 20;
            paint.setStrokeWidth(1);
            canvas.drawLine(margenIzquierdo, y, 555, y, paint);
            y += 20;

            // Registro de ventas
            paint.setTextSize(14);
            paint.setFakeBoldText(true);
            canvas.drawText("Registro de ventas:", margenIzquierdo, y, paint);
            y += 25;

            // Mostrar totales ventas
            canvas.drawText("Total ventas realizadas: " + totalVentasRealizadas + " | Monto total: $" + String.format(Locale.US, "%.2f", montoTotalVendido), margenIzquierdo, y, paint);
            y += 25;

            paint.setTextSize(12);
            paint.setFakeBoldText(false);

            for (int i = 0; i < ventasArray.length(); i++) {
                try {
                    JSONObject venta = ventasArray.getJSONObject(i);
                    String fechaVenta = formatearFecha(venta.optString("fecha_venta"));
                    double totalVenta = venta.optDouble("total_venta", 0);
                    String textoVenta = "Fecha: " + fechaVenta + " - Total: $" + String.format(Locale.US, "%.2f", totalVenta);

                    // Negrita para fecha y total
                    paint.setFakeBoldText(true);
                    canvas.drawText(textoVenta, margenIzquierdo, y, paint);
                    y += 18;

                    paint.setFakeBoldText(false);
                    canvas.drawText("Productos vendidos:", margenIzquierdo + 20, y, paint);
                    y += 18;

                    // Productos vendidos detallados si existen (solo para mensual)
                    if (periodoSeleccionado.equalsIgnoreCase("Mensual")) {
                        String productosStr = venta.optString("productos");
                        if (!productosStr.isEmpty()) {
                            JSONArray productosVendidos = new JSONArray(productosStr);
                            for (int j = 0; j < productosVendidos.length(); j++) {
                                JSONObject p = productosVendidos.getJSONObject(j);
                                String prodNombre = p.optString("nombre");
                                int prodCantidad = p.optInt("cantidad", 0);
                                double prodValor = p.optDouble("valor", 0);
                                String lineaProducto = " - " + prodNombre + " | Cantidad: " + prodCantidad + " | Valor: $" + String.format(Locale.US, "%.2f", prodValor);
                                canvas.drawText(lineaProducto, margenIzquierdo + 40, y, paint);
                                y += 16;

                                if (y > 800) {
                                    pdfDocument.finishPage(page);
                                    paginaActual++;
                                    pageInfo = new PdfDocument.PageInfo.Builder(595, 842, paginaActual).create();
                                    page = pdfDocument.startPage(pageInfo);
                                    canvas = page.getCanvas();
                                    paint = new Paint();
                                    y = 50;
                                }
                            }
                        }
                    }

                    // Línea separadora después de cada venta
                    y += 10;
                    paint.setStrokeWidth(1);
                    canvas.drawLine(margenIzquierdo, y, 555, y, paint);
                    y += 20;

                    if (y > 800) {
                        pdfDocument.finishPage(page);
                        paginaActual++;
                        pageInfo = new PdfDocument.PageInfo.Builder(595, 842, paginaActual).create();
                        page = pdfDocument.startPage(pageInfo);
                        canvas = page.getCanvas();
                        paint = new Paint();
                        y = 50;
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // Pie de página
            SimpleDateFormat sdfPie = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US);
            String fechaHoraActual = sdfPie.format(new Date());
            paint.setTextSize(10);
            paint.setColor(Color.DKGRAY);
            paint.setFakeBoldText(false);
            canvas.drawText("Página " + paginaActual, 520, 830, paint);
            canvas.drawText("Generado el: " + fechaHoraActual, 40, 830, paint);

            pdfDocument.finishPage(page);

            // Guardar archivo
            lanzarSelectorArchivo();
        }
    }

    private void lanzarSelectorArchivo() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_TITLE, "Informe_BOLT_" + System.currentTimeMillis() + ".pdf");
        createFileLauncher.launch(intent);
    }

    private void guardarPDF(Uri uri) {
        try {
            if (uri != null && pdfDocument != null) {
                try (java.io.OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                    pdfDocument.writeTo(outputStream);
                    Toast.makeText(this, "Informe PDF generado correctamente", Toast.LENGTH_LONG).show();
                }
                pdfDocument.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatearFecha(String fechaISO) {
        try {
            SimpleDateFormat sdfBD = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            SimpleDateFormat sdfSalida = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
            Date date = sdfBD.parse(fechaISO);
            return sdfSalida.format(date);
        } catch (Exception e) {
            return fechaISO;
        }
    }
}









