package com.example.palabritas_app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ProgresoGeneralActivity extends AppCompatActivity {

    RecyclerView rvProgresoGeneral;
    MaterialButton btnVolverPerfilesProgreso;

    ArrayList<Perfil> listaPerfiles;
    ProgresoGeneralAdapter progresoAdapter;

    int idPadre;

    String URL_LISTAR_PERFILES = "http://192.168.8.109:8080/palabritas_php/listar_perfiles.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progreso_general);

        MusicManager.reproducir(this, R.raw.fondo, true);

        rvProgresoGeneral = findViewById(R.id.rv_progreso_general);
        btnVolverPerfilesProgreso = findViewById(R.id.btn_volver_perfiles_progreso);

        idPadre = getIntent().getIntExtra("id_padre", 0);

        listaPerfiles = new ArrayList<>();

        progresoAdapter = new ProgresoGeneralAdapter(this, listaPerfiles);

        rvProgresoGeneral.setLayoutManager(new LinearLayoutManager(this));
        rvProgresoGeneral.setAdapter(progresoAdapter);

        btnVolverPerfilesProgreso.setOnClickListener(v -> finish());

        listarProgresoPerfiles();
    }

    private void listarProgresoPerfiles() {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_LISTAR_PERFILES,
                response -> {
                    try {
                        listaPerfiles.clear();

                        JSONArray jsonArray = new JSONArray(response);

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject objeto = jsonArray.getJSONObject(i);

                            int idHijo = objeto.getInt("id_hijo");
                            String nombreHijo = objeto.getString("nombre_hijo");
                            String avatar = objeto.getString("avatar");
                            int nivelActual = objeto.getInt("nivel_actual");
                            int estrellas = objeto.getInt("estrellas");

                            Perfil perfil = new Perfil(
                                    idHijo,
                                    nombreHijo,
                                    avatar,
                                    nivelActual,
                                    estrellas
                            );

                            listaPerfiles.add(perfil);
                        }

                        progresoAdapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        Toast.makeText(
                                ProgresoGeneralActivity.this,
                                "Error al leer progreso",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        ProgresoGeneralActivity.this,
                        "Error de conexión al cargar progreso",
                        Toast.LENGTH_SHORT
                ).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("id_padre", String.valueOf(idPadre));
                return parametros;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }
}