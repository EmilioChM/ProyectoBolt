package com.example.controlbpt;

// Librerias
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;

public class crear_user extends AppCompatActivity { //Clase para la actividad de crear usuario

    //Variables globales como campos de texto y botones
    private EditText et_nombre_user;
    private EditText et_contraseña;
    private EditText et_email;
    private Button bt_crear_user, bt_volver;

    @Override
    protected void onCreate(Bundle savedInstanceState) { //Metodo para crear la actividad de crear usuario
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_crear_user);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> { //esta parte ajusta los margenes de la vista main
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Inicializa los campos de texto y botones
        et_nombre_user = findViewById(R.id.et_nombre_user);
        et_contraseña = findViewById(R.id.et_contraseña);
        et_email = findViewById(R.id.et_email);
        Button bt_crear_user = findViewById(R.id.bt_crear_user);
        Button bt_volver = findViewById(R.id.bt_volver_menu_inicio);

        bt_crear_user.setOnClickListener(v -> { //Crea un listener para el boton de crear usuario
            String nombreUsuario = et_nombre_user.getText().toString();
            String contraseña = et_contraseña.getText().toString();
            String email = et_email.getText().toString();

            JSONObject jsonBody = new JSONObject(); //Crea un objeto JSON con los datos del usuario
            try {
                jsonBody.put("username", nombreUsuario);
                jsonBody.put("password", contraseña);
                jsonBody.put("email", email);
            } catch (JSONException e) {
                e.printStackTrace();

            }

            String url = "http://10.0.2.2:3000/api/usuarios"; //URL del servidor en la api

            RequestQueue queue = Volley.newRequestQueue(crear_user.this); //Crea una cola de peticiones Volley
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody, //Crea una solicitud POST para crear un usuario
                    response -> Toast.makeText(getApplicationContext(), "Usuario creado correctamente", Toast.LENGTH_SHORT).show(), //Muestra un mensaje de éxito
                    error -> Toast.makeText(getApplicationContext(), "Error al guardar: " + error.getMessage(), Toast.LENGTH_LONG).show() //Muestra un mensaje de error
            );
            queue.add(request); //Agrega la solicitud a la cola de peticiones
        });


        bt_volver.setOnClickListener(new View.OnClickListener() { //Crea un listener para el boton de volver
            @Override
            public void onClick(View v) { //Cuando se hace click en el boton se ejecuta el metodo onClick que abre la actividad de login
                Intent intent = new Intent(crear_user.this, MainActivity.class);
                startActivity(intent);
            }
        });

    }
}