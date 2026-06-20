package com.example.palabritas_app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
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

public class SeleccionPerfilesActivity extends AppCompatActivity {

    RecyclerView rvPerfiles;
    MaterialButton btnAgregarPerfil, btnCerrarSesion, btnVerProgresoGeneral;

    ArrayList<Perfil> listaPerfiles;
    PerfilAdapter perfilAdapter;

    int idPadre;
    String nombreCompleto;

    String URL_LISTAR_PERFILES = "http://192.168.8.109:8080/palabritas_php/listar_perfiles.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccion_perfiles);

        MusicManager.reproducir(this, R.raw.fondo, true);

        rvPerfiles = findViewById(R.id.rvPerfiles);
        btnAgregarPerfil = findViewById(R.id.btnAgregarPerfil);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnVerProgresoGeneral = findViewById(R.id.btnVerProgresoGeneral);

        idPadre = getIntent().getIntExtra("id_padre", 0);
        nombreCompleto = getIntent().getStringExtra("nombre_completo");

        listaPerfiles = new ArrayList<>();

        perfilAdapter = new PerfilAdapter(
                this,
                listaPerfiles,
                new PerfilAdapter.OnPerfilClickListener() {
                    @Override
                    public void onPerfilClick(Perfil perfil) {

                        Intent intent = new Intent(
                                SeleccionPerfilesActivity.this,
                                MenuPrincipalActivity.class
                        );

                        intent.putExtra("id_padre", idPadre);
                        intent.putExtra("id_hijo", perfil.getIdHijo());
                        intent.putExtra("nombre_hijo", perfil.getNombreHijo());
                        intent.putExtra("avatar", perfil.getAvatar());
                        intent.putExtra("nivel_actual", perfil.getNivelActual());
                        intent.putExtra("estrellas", perfil.getEstrellas());

                        startActivity(intent);
                    }
                },
                new PerfilAdapter.OnPerfilLongClickListener() {
                    @Override
                    public void onPerfilLongClick(Perfil perfil) {
                        mostrarDialogoEditarPerfil(perfil);
                    }
                }
        );

        rvPerfiles.setLayoutManager(new GridLayoutManager(this, 2));
        rvPerfiles.setAdapter(perfilAdapter);

        btnAgregarPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SeleccionPerfilesActivity.this,
                    CrearPerfilActivity.class
            );

            intent.putExtra("id_padre", idPadre);
            startActivity(intent);
        });

        btnVerProgresoGeneral.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SeleccionPerfilesActivity.this,
                    ProgresoGeneralActivity.class
            );

            intent.putExtra("id_padre", idPadre);
            startActivity(intent);
        });

        btnCerrarSesion.setOnClickListener(v -> mostrarDialogoCerrarSesion());

        listarPerfiles();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (idPadre != 0) {
            listarPerfiles();
        }
    }

    private void listarPerfiles() {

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

                        perfilAdapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        Toast.makeText(
                                SeleccionPerfilesActivity.this,
                                "Error al leer los perfiles",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        SeleccionPerfilesActivity.this,
                        "Error de conexión al listar perfiles",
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

    private void mostrarDialogoCerrarSesion() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cerrar sesión");
        builder.setMessage("¿Seguro que deseas cerrar sesión?");

        builder.setPositiveButton("Sí, cerrar", (dialog, which) -> {
            MusicManager.detener();

            Intent intent = new Intent(
                    SeleccionPerfilesActivity.this,
                    LoginActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void mostrarDialogoEditarPerfil(Perfil perfil) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar perfil");
        builder.setMessage("¿Deseas editar el perfil de " + perfil.getNombreHijo() + "?");

        builder.setPositiveButton("Sí", (dialog, which) -> {
            Intent intent = new Intent(
                    SeleccionPerfilesActivity.this,
                    EditarPerfilActivity.class
            );

            intent.putExtra("id_padre", idPadre);
            intent.putExtra("id_hijo", perfil.getIdHijo());
            intent.putExtra("nombre_hijo", perfil.getNombreHijo());
            intent.putExtra("avatar", perfil.getAvatar());
            intent.putExtra("nivel_actual", perfil.getNivelActual());
            intent.putExtra("estrellas", perfil.getEstrellas());

            startActivity(intent);
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }
}