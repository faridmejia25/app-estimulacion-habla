package com.example.palabritas_app;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MenuPrincipalActivity extends AppCompatActivity {

    ImageView imgAvatarMenu;
    TextView txtSaludoMenu, txtNivelActual, txtEstrellas;
    MaterialButton btnNivelUno, btnNivelDos, btnNivelTres, btnCambiarPerfil;

    int idHijo, nivelActual, estrellas, idPadre;
    String nombreHijo, avatar;

    String URL_OBTENER_PERFIL = "http://192.168.8.109:8080/palabritas_php/obtener_perfil.php";
    String URL_VALIDAR_CLAVE = "http://192.168.8.109:8080/palabritas_php/validar_clave_padre.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_principal);

        MusicManager.reproducir(this, R.raw.fondo, true);

        imgAvatarMenu = findViewById(R.id.imgAvatarMenu);
        txtSaludoMenu = findViewById(R.id.txtSaludoMenu);
        txtNivelActual = findViewById(R.id.txtNivelActual);
        txtEstrellas = findViewById(R.id.txtEstrellas);

        btnNivelUno = findViewById(R.id.btnNivelUno);
        btnNivelDos = findViewById(R.id.btnNivelDos);
        btnNivelTres = findViewById(R.id.btnNivelTres);
        btnCambiarPerfil = findViewById(R.id.btnCambiarPerfil);

        recibirDatosPerfil();
        mostrarDatosPerfil();
        configurarBotones();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (idHijo != 0) {
            obtenerPerfilActualizado();
        }
    }

    private void recibirDatosPerfil() {
        idPadre = getIntent().getIntExtra("id_padre", 0);
        idHijo = getIntent().getIntExtra("id_hijo", 0);
        nombreHijo = getIntent().getStringExtra("nombre_hijo");
        avatar = getIntent().getStringExtra("avatar");
        nivelActual = getIntent().getIntExtra("nivel_actual", 1);
        estrellas = getIntent().getIntExtra("estrellas", 0);
    }

    private void mostrarDatosPerfil() {
        txtSaludoMenu.setText("¡Hola, " + nombreHijo + "!");
        txtNivelActual.setText("Nivel actual: " + nivelActual);
        txtEstrellas.setText("⭐ " + estrellas + " estrellas");

        imgAvatarMenu.setImageResource(obtenerImagenAvatar(avatar));

        actualizarEstadoNiveles();
    }

    private void configurarBotones() {
        btnNivelUno.setOnClickListener(v -> {
            Intent intent = new Intent(MenuPrincipalActivity.this, NivelUnoActivity.class);

            intent.putExtra("id_hijo", idHijo);
            intent.putExtra("nombre_hijo", nombreHijo);
            intent.putExtra("avatar", avatar);
            intent.putExtra("nivel_actual", nivelActual);
            intent.putExtra("estrellas", estrellas);

            startActivity(intent);
        });

        btnNivelDos.setOnClickListener(v -> {
            if (nivelActual >= 2) {
                Intent intent = new Intent(MenuPrincipalActivity.this, NivelDosActivity.class);

                intent.putExtra("id_hijo", idHijo);
                intent.putExtra("nombre_hijo", nombreHijo);
                intent.putExtra("avatar", avatar);
                intent.putExtra("nivel_actual", nivelActual);
                intent.putExtra("estrellas", estrellas);

                startActivity(intent);

            } else {
                Toast.makeText(
                        MenuPrincipalActivity.this,
                        "Nivel bloqueado",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        btnNivelTres.setOnClickListener(v -> {
            if (nivelActual >= 3) {
                Intent intent = new Intent(MenuPrincipalActivity.this, NivelTresActivity.class);

                intent.putExtra("id_hijo", idHijo);
                intent.putExtra("nombre_hijo", nombreHijo);
                intent.putExtra("avatar", avatar);
                intent.putExtra("nivel_actual", nivelActual);
                intent.putExtra("estrellas", estrellas);

                startActivity(intent);

            } else {
                Toast.makeText(
                        MenuPrincipalActivity.this,
                        "Nivel bloqueado",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        btnCambiarPerfil.setOnClickListener(v -> mostrarDialogoClavePadre());
    }

    private void obtenerPerfilActualizado() {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_OBTENER_PERFIL,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.getBoolean("success");

                        if (success) {
                            idHijo = jsonObject.getInt("id_hijo");
                            nombreHijo = jsonObject.getString("nombre_hijo");
                            avatar = jsonObject.getString("avatar");
                            nivelActual = jsonObject.getInt("nivel_actual");
                            estrellas = jsonObject.getInt("estrellas");

                            mostrarDatosPerfil();

                        } else {
                            Toast.makeText(
                                    MenuPrincipalActivity.this,
                                    jsonObject.getString("message"),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(
                                MenuPrincipalActivity.this,
                                "Error al leer perfil actualizado",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        MenuPrincipalActivity.this,
                        "Error de conexión al actualizar menú",
                        Toast.LENGTH_SHORT
                ).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("id_hijo", String.valueOf(idHijo));
                return parametros;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }

    private void actualizarEstadoNiveles() {

        btnNivelUno.setEnabled(true);

        if (nivelActual >= 2) {
            btnNivelDos.setEnabled(true);
            btnNivelDos.setText("Nivel 2  •  Sonidos y sílabas");
        } else {
            btnNivelDos.setEnabled(true);
            btnNivelDos.setText("Nivel 2  •  Sonidos y sílabas 🔒");
        }

        if (nivelActual >= 3) {
            btnNivelTres.setEnabled(true);
            btnNivelTres.setText("Nivel 3  •  Pronunciación");
        } else {
            btnNivelTres.setEnabled(true);
            btnNivelTres.setText("Nivel 3  •  Pronunciación 🔒");
        }
    }

    private int obtenerImagenAvatar(String avatar) {
        if (avatar == null) {
            return R.drawable.perro;
        }

        switch (avatar) {
            case "perro":
                return R.drawable.perro;
            case "gato":
                return R.drawable.gato;
            case "pollo":
                return R.drawable.pollo;
            case "rana":
                return R.drawable.rana;
            case "conejo":
                return R.drawable.conejo;
            case "panda":
                return R.drawable.panda;
            default:
                return R.drawable.perro;
        }
    }

    private void mostrarDialogoClavePadre() {

        EditText inputClave = new EditText(this);
        inputClave.setHint("Contraseña del padre");
        inputClave.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        inputClave.setPadding(40, 25, 40, 25);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Confirmar cambio de perfil")
                .setMessage("Ingrese la contraseña del padre para volver a los perfiles.")
                .setView(inputClave)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Confirmar", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String clave = inputClave.getText().toString().trim();

                if (clave.isEmpty()) {
                    inputClave.setError("Ingrese la contraseña");
                    return;
                }

                validarClavePadre(clave, dialog);
            });
        });

        dialog.show();
    }

    private void validarClavePadre(String clave, AlertDialog dialog) {

        if (idPadre == 0) {
            Toast.makeText(
                    MenuPrincipalActivity.this,
                    "No se encontró el usuario padre",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_VALIDAR_CLAVE,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.getBoolean("success");
                        String mensaje = jsonObject.getString("message");

                        Toast.makeText(
                                MenuPrincipalActivity.this,
                                mensaje,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (success) {
                            dialog.dismiss();

                            Intent intent = new Intent(
                                    MenuPrincipalActivity.this,
                                    SeleccionPerfilesActivity.class
                            );

                            intent.putExtra("id_padre", idPadre);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                            finish();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(
                                MenuPrincipalActivity.this,
                                "Error al procesar respuesta",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        MenuPrincipalActivity.this,
                        "Error de conexión al validar clave",
                        Toast.LENGTH_SHORT
                ).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();

                parametros.put("id_padre", String.valueOf(idPadre));
                parametros.put("clave", clave);

                return parametros;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }
}