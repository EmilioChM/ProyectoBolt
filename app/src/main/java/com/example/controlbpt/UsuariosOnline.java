package com.example.controlbpt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Scanner;

public class UsuariosOnline extends AppCompatActivity {

    RecyclerView recyclerView;
    UsuarioAdapter adapter;
    ArrayList<Usuario> listaUsuarios;
    //se crea el adaptador para mostrar los usuarios en la lista
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_usuarios_online);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerUsuariosOnline);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        listaUsuarios = new ArrayList<>();
        adapter = new UsuarioAdapter(listaUsuarios);
        recyclerView.setAdapter(adapter);

        cargarUsuarios();

        Button btSalirUsuariosOnline = findViewById(R.id.btSalirUsuariosOnline);
        btSalirUsuariosOnline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(UsuariosOnline.this, HomeAdmin.class);
                startActivity(intent);
            }
        });
    }
    //se crea el adaptador para mostrar los usuarios en la lista
    private void cargarUsuarios() {
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2:3000/api/usuarios/online");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    InputStream inputStream = conn.getInputStream();
                    Scanner s = new Scanner(inputStream).useDelimiter("\\A");
                    String result = s.hasNext() ? s.next() : "";

                    JSONObject jsonResponse = new JSONObject(result);
                    JSONArray usuariosArray = jsonResponse.getJSONArray("usuarios");

                    listaUsuarios.clear();
                    for (int i = 0; i < usuariosArray.length(); i++) {
                        JSONObject user = usuariosArray.getJSONObject(i);
                        int id = user.getInt("id");
                        String username = user.getString("username");
                        boolean activo = user.getInt("activo") == 1;

                        listaUsuarios.add(new Usuario(id, username, activo));
                    }

                    runOnUiThread(() -> adapter.notifyDataSetChanged());
                }

                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
