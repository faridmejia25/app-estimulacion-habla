package com.example.palabritas_app;

import android.content.Intent;
import android.os.Bundle;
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

public class RegistroActivity extends AppCompatActivity {

    TextInputEditText etNombres, etApellidos, etCorreoRegistro, etClaveRegistro;
    MaterialButton btnRegistrar;
    TextView txtIniciarSesion;

    // Cambia esta IP por la IP real de tu computadora
    String URL_REGISTRO = "http://192.168.8.109:8080/palabritas_php/registro.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        MusicManager.reproducir(this, R.raw.fondo, true);

        etNombres = findViewById(R.id.etNombres);
        etApellidos = findViewById(R.id.etApellidos);
        etCorreoRegistro = findViewById(R.id.etCorreoRegistro);
        etClaveRegistro = findViewById(R.id.etClaveRegistro);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        txtIniciarSesion = findViewById(R.id.txtIniciarSesion);

        btnRegistrar.setOnClickListener(v -> validarRegistro());

        txtIniciarSesion.setOnClickListener(v -> {
            Intent intent = new Intent(RegistroActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void validarRegistro() {
        String nombres = etNombres.getText().toString().trim();
        String apellidos = etApellidos.getText().toString().trim();
        String correo = etCorreoRegistro.getText().toString().trim();
        String clave = etClaveRegistro.getText().toString().trim();

        if (nombres.isEmpty()) {
            etNombres.setError("Ingrese sus nombres");
            etNombres.requestFocus();
            return;
        }

        if (apellidos.isEmpty()) {
            etApellidos.setError("Ingrese sus apellidos");
            etApellidos.requestFocus();
            return;
        }

        if (correo.isEmpty()) {
            etCorreoRegistro.setError("Ingrese su correo");
            etCorreoRegistro.requestFocus();
            return;
        }

        if (!correo.contains("@")) {
            etCorreoRegistro.setError("Ingrese un correo válido");
            etCorreoRegistro.requestFocus();
            return;
        }

        if (clave.isEmpty()) {
            etClaveRegistro.setError("Ingrese una contraseña");
            etClaveRegistro.requestFocus();
            return;
        }

        if (clave.length() < 6) {
            etClaveRegistro.setError("La contraseña debe tener mínimo 6 caracteres");
            etClaveRegistro.requestFocus();
            return;
        }

        registrarUsuario(nombres, apellidos, correo, clave);
    }

    private void registrarUsuario(String nombres, String apellidos, String correo, String clave) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_REGISTRO,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.getBoolean("success");
                        String mensaje = jsonObject.getString("message");

                        if (success) {
                            Toast.makeText(
                                    RegistroActivity.this,
                                    mensaje,
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent = new Intent(RegistroActivity.this, LoginActivity.class);
                            startActivity(intent);
                            finish();

                        } else {
                            Toast.makeText(
                                    RegistroActivity.this,
                                    mensaje,
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(
                                RegistroActivity.this,
                                "Error al procesar la respuesta del servidor",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        RegistroActivity.this,
                        "Error de conexión con el servidor",
                        Toast.LENGTH_SHORT
                ).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();

                parametros.put("nombres", nombres);
                parametros.put("apellidos", apellidos);
                parametros.put("correo", correo);
                parametros.put("clave", clave);

                return parametros;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }
}