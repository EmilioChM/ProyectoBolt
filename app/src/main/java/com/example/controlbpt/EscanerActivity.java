package com.example.controlbpt;

// Librerias
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Size;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.common.Barcode; // Libreria de codigo de barras
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.common.InputImage;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@androidx.camera.core.ExperimentalGetImage
public class EscanerActivity extends AppCompatActivity { //Clase para la actividad de escaner de codigo de barras

    private PreviewView previewView;  //Vista de la camara para escanear
    private final int REQUEST_CAMERA_PERMISSION = 200; //Código de permiso
    private ExecutorService cameraExecutor; //Executor de la camara
    private boolean barcodeDetected = false; //Bandera para saber si se ha detectado un codigo de barras osea para evitar escaneos multiples

    @Override
    protected void onCreate(Bundle savedInstanceState) { //Metodo para crear la actividad de escaner de codigo de barras
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_escaner_mlkit);
        previewView = findViewById(R.id.previewView);
        cameraExecutor = Executors.newSingleThreadExecutor();

        // Solicita permiso de camara si no está concedido
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this); // Obtiene acceso a la cámara

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                // Preview
                androidx.camera.core.Preview preview = new androidx.camera.core.Preview.Builder()
                        .build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // Seleccionar cámara trasera
                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                // Detección de codigo de barras
                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setTargetResolution(new Size(1280, 720))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                BarcodeScannerOptions options = // Opciones de detección de codigo de barras
                        new BarcodeScannerOptions.Builder()
                                .setBarcodeFormats(
                                        Barcode.FORMAT_CODE_128,
                                        Barcode.FORMAT_EAN_13,
                                        Barcode.FORMAT_EAN_8,
                                        Barcode.FORMAT_UPC_A,
                                        Barcode.FORMAT_UPC_E,
                                        Barcode.FORMAT_CODE_39,
                                        Barcode.FORMAT_CODE_93,
                                        Barcode.FORMAT_ITF,
                                        Barcode.FORMAT_CODABAR
                                )
                                .build();

                BarcodeScanner scanner = BarcodeScanning.getClient(options); // Crea un scanner de codigo de barras

                imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> { // Analiza la imagen de la cámara
                    if (barcodeDetected) {
                        imageProxy.close();
                        return;
                    }

                    @androidx.camera.core.ExperimentalGetImage // Obtiene la imagen de la cámara
                    android.media.Image mediaImage = imageProxy.getImage();
                    if (mediaImage != null) {
                        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees()); // Crea un objeto InputImage a partir de la imagen de la cámara

                        scanner.process(image)
                                .addOnSuccessListener(barcodes -> {
                                    if (barcodes.size() > 0) {
                                        Barcode barcode = barcodes.get(0);
                                        String codigoEscaneado = barcode.getRawValue();

                                        if (codigoEscaneado != null && !codigoEscaneado.isEmpty()) {
                                            barcodeDetected = true;
                                            imageProxy.close();

                                            runOnUiThread(() -> buscarProductoYAgregar(codigoEscaneado.trim()));
                                        } else {
                                            imageProxy.close();
                                        }
                                    } else {
                                        imageProxy.close();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    imageProxy.close();
                                });
                    } else {
                        imageProxy.close();
                    }
                });


                cameraProvider.unbindAll(); // Desvincula todas las cámaras antes de vincular la nueva
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis); // Vincula la cámara a la vista y la detección de codigo de barras

            } catch (ExecutionException | InterruptedException e) { // Maneja errores
                e.printStackTrace();
                Toast.makeText(this, "Error al iniciar cámara", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this)); // Ejecuta el listener en el hilo principal
    }

    private void buscarProductoYAgregar(String codigo) { // Busca un producto por su codigo y lo agrega al Singleton de Venta
        String url = "http://10.0.2.2:3000/api/productos/" + codigo; // URL del servidor en la api para buscar el producto

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean existe = response.getBoolean("existe");

                        if (existe) {
                            JSONObject productoJSON = response.getJSONObject("producto");

                            // Solo extraes los campos necesarios
                            JSONObject nuevoProducto = new JSONObject();
                            nuevoProducto.put("nombre_producto", productoJSON.getString("nombre_producto"));
                            nuevoProducto.put("valor", productoJSON.getInt("valor"));

                            // Agregar al Singleton
                            VentaSingleton.getInstance().agregarProducto(nuevoProducto);

                            // Mostrar mensaje de exito
                            Toast.makeText(this, " Producto agregado: " + productoJSON.getString("nombre_producto"), Toast.LENGTH_SHORT).show();

                            // Regresar a la actividad de venta
                            Intent intent = new Intent();
                            intent.putExtra("codigo_barras", codigo.trim());
                            setResult(Activity.RESULT_OK, intent);
                            finish();

                        } else {
                            Toast.makeText(this, " Producto no encontrado", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, " Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, " Error al buscar producto", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, // Maneja la respuesta del permiso de camara cuando se solicita
                                           @NonNull int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    protected void onDestroy() { // Destruye la actividad
        super.onDestroy();
        cameraExecutor.shutdown(); // Destruye el executor de la camara
    }
}


