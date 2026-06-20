package com.example.palabritas_app;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class CrearPerfilActivity extends AppCompatActivity {

    TextInputEditText etNombreHijo;
    ImageView imgAvatarPerro, imgAvatarGato, imgAvatarPollo;
    ImageView imgAvatarRana, imgAvatarConejo, imgAvatarPanda;
    TextView txtAvatarSeleccionado;
    MaterialButton btnGuardarPerfil;

    int idPadre;
    String avatarSeleccionado = "";

    // Cambia esta IP por la misma IP que usas en LoginActivity y RegistroActivity
    String URL_CREAR_PERFIL = "http://192.168.8.109:8080/palabritas_php/crear_perfil.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_perfil);

        MusicManager.reproducir(this, R.raw.fondo, true);

        etNombreHijo = findViewById(R.id.etNombreHijo);

        imgAvatarPerro = findViewById(R.id.imgAvatarPerro);
        imgAvatarGato = findViewById(R.id.imgAvatarGato);
        imgAvatarPollo = findViewById(R.id.imgAvatarPollo);
        imgAvatarRana = findViewById(R.id.imgAvatarRana);
        imgAvatarConejo = findViewById(R.id.imgAvatarConejo);
        imgAvatarPanda = findViewById(R.id.imgAvatarPanda);

        txtAvatarSeleccionado = findViewById(R.id.txtAvatarSeleccionado);
        btnGuardarPerfil = findViewById(R.id.btnGuardarPerfil);

        idPadre = getIntent().getIntExtra("id_padre", 0);

        configurarAvatares();

        btnGuardarPerfil.setOnClickListener(v -> validarPerfil());
    }

    private void configurarAvatares() {

        imgAvatarPerro.setOnClickListener(v -> seleccionarAvatar("perro", imgAvatarPerro));
        imgAvatarGato.setOnClickListener(v -> seleccionarAvatar("gato", imgAvatarGato));
        imgAvatarPollo.setOnClickListener(v -> seleccionarAvatar("pollo", imgAvatarPollo));
        imgAvatarRana.setOnClickListener(v -> seleccionarAvatar("rana", imgAvatarRana));
        imgAvatarConejo.setOnClickListener(v -> seleccionarAvatar("conejo", imgAvatarConejo));
        imgAvatarPanda.setOnClickListener(v -> seleccionarAvatar("panda", imgAvatarPanda));
    }

    private void seleccionarAvatar(String avatar, ImageView avatarView) {
        avatarSeleccionado = avatar;

        txtAvatarSeleccionado.setText("Avatar seleccionado: " + avatar);

        reiniciarAvatares();

        avatarView.setScaleX(1.18f);
        avatarView.setScaleY(1.18f);
        avatarView.setAlpha(1f);
    }

    private void reiniciarAvatares() {
        ImageView[] avatares = {
                imgAvatarPerro,
                imgAvatarGato,
                imgAvatarPollo,
                imgAvatarRana,
                imgAvatarConejo,
                imgAvatarPanda
        };

        for (ImageView avatar : avatares) {
            avatar.setScaleX(1f);
            avatar.setScaleY(1f);
            avatar.setAlpha(0.65f);
        }
    }

    private void validarPerfil() {
        String nombreHijo = etNombreHijo.getText().toString().trim();

        if (idPadre == 0) {
            Toast.makeText(
                    CrearPerfilActivity.this,
                    "Error: no se recibió el usuario padre",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (nombreHijo.isEmpty()) {
            etNombreHijo.setError("Ingrese el nombre del niño");
            etNombreHijo.requestFocus();
            return;
        }

        if (avatarSeleccionado.isEmpty()) {
            Toast.makeText(
                    CrearPerfilActivity.this,
                    "Seleccione un avatar",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        crearPerfil(nombreHijo, avatarSeleccionado);
    }

    private void crearPerfil(String nombreHijo, String avatar) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_CREAR_PERFIL,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.getBoolean("success");
                        String mensaje = jsonObject.getString("message");

                        Toast.makeText(
                                CrearPerfilActivity.this,
                                mensaje,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (success) {
                            finish();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(
                                CrearPerfilActivity.this,
                                "Error al procesar la respuesta del servidor",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        CrearPerfilActivity.this,
                        "Error de conexión al crear perfil",
                        Toast.LENGTH_SHORT
                ).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();

                parametros.put("id_padre", String.valueOf(idPadre));
                parametros.put("nombre_hijo", nombreHijo);
                parametros.put("avatar", avatar);

                return parametros;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }
}