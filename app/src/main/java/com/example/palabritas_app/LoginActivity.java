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

public class LoginActivity extends AppCompatActivity {

    TextInputEditText etCorreo, etClave;
    MaterialButton btnLogin;
    TextView txtRegistrarse;

    // IMPORTANTE:
    // Cambia esta IP por la IP de tu computadora.
    // No uses localhost en el celular.
    String URL_LOGIN = "http://192.168.8.109:8080/palabritas_php/login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        MusicManager.reproducir(this, R.raw.fondo, true);

        etCorreo = findViewById(R.id.etCorreo);
        etClave = findViewById(R.id.etClave);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegistrarse = findViewById(R.id.txtRegistrarse);

        btnLogin.setOnClickListener(v -> validarLogin());

        txtRegistrarse.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    private void validarLogin() {
        String correo = etCorreo.getText().toString().trim();
        String clave = etClave.getText().toString().trim();

        if (correo.isEmpty()) {
            etCorreo.setError("Ingrese su correo");
            etCorreo.requestFocus();
            return;
        }

        if (clave.isEmpty()) {
            etClave.setError("Ingrese su contraseña");
            etClave.requestFocus();
            return;
        }

        iniciarSesion(correo, clave);
    }

    private void iniciarSesion(String correo, String clave) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_LOGIN,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.getBoolean("success");

                        if (success) {

                            int idPadre = jsonObject.getInt("id_padre");
                            String nombreCompleto = jsonObject.getString("nombre_completo");

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Bienvenido " + nombreCompleto,
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent = new Intent(
                                    LoginActivity.this,
                                    SeleccionPerfilesActivity.class
                            );

                            intent.putExtra("id_padre", idPadre);
                            intent.putExtra("nombre_completo", nombreCompleto);

                            startActivity(intent);
                            finish();

                        } else {

                            String mensaje = jsonObject.getString("message");

                            Toast.makeText(
                                    LoginActivity.this,
                                    mensaje,
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(
                                LoginActivity.this,
                                "Error al procesar la respuesta del servidor",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> {
                    Toast.makeText(
                            LoginActivity.this,
                            "Error de conexión con el servidor",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();

                parametros.put("correo", correo);
                parametros.put("clave", clave);

                return parametros;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }
}