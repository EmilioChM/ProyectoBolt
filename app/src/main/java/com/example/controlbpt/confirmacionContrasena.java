package com.example.controlbpt;

// Librerias
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class confirmacionContrasena extends AppCompatActivity { //Clase para la actividad de confirmacion de contraseña

    Button bt_volver_login; //Boton para volver a la actividad de login

    @Override
    protected void onCreate(Bundle savedInstanceState) { //Metodo para crear la actividad
        super.onCreate(savedInstanceState); //Llama al metodo onCreate de la clase padre
        EdgeToEdge.enable(this); //Habilita los bordes de la pantalla
        setContentView(R.layout.activity_confirmacion_contrasena); //Establece la vista de la actividad osea el archivo xml

        bt_volver_login = findViewById(R.id.bt_volver_login); //Inicializa el boton

        bt_volver_login.setOnClickListener(new View.OnClickListener() { //Agrega un listener al boton
            @Override
            public void onClick(View v) {  // Cuando se hace click en el boton se ejecuta el metodo onClick que abre la actividad de login
                Intent intent = new Intent(confirmacionContrasena.this, MainActivity.class);
                startActivity(intent);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> { //esta parte ajusta los margenes de la vista main
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}