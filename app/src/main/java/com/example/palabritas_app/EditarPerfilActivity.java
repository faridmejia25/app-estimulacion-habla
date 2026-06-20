package com.example.palabritas_app;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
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

public class EditarPerfilActivity extends AppCompatActivity {

    TextInputEditText etNombreEditarHijo;

    ImageView imgEditarAvatarPerro, imgEditarAvatarGato, imgEditarAvatarPollo;
    ImageView imgEditarAvatarRana, imgEditarAvatarConejo, imgEditarAvatarPanda;

    TextView txtAvatarEditarSeleccionado;

    MaterialButton btnGuardarCambiosPerfil, btnEliminarPerfil, btnCancelarEditarPerfil;

    int idPadre, idHijo, nivelActual, estrellas;
    String nombreHijo, avatarSeleccionado;

    String URL_EDITAR_PERFIL = "http://192.168.8.109:8080/palabritas_php/editar_perfil.php";
    String URL_VALIDAR_CLAVE = "http://192.168.8.109:8080/palabritas_php/validar_clave_padre.php";
    String URL_ELIMINAR_PERFIL = "http://192.168.8.109:8080/palabritas_php/eliminar_perfil.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_perfil);

        MusicManager.reproducir(this, R.raw.fondo, true);

        etNombreEditarHijo = findViewById(R.id.etNombreEditarHijo);

        imgEditarAvatarPerro = findViewById(R.id.imgEditarAvatarPerro);
        imgEditarAvatarGato = findViewById(R.id.imgEditarAvatarGato);
        imgEditarAvatarPollo = findViewById(R.id.imgEditarAvatarPollo);
        imgEditarAvatarRana = findViewById(R.id.imgEditarAvatarRana);
        imgEditarAvatarConejo = findViewById(R.id.imgEditarAvatarConejo);
        imgEditarAvatarPanda = findViewById(R.id.imgEditarAvatarPanda);

        txtAvatarEditarSeleccionado = findViewById(R.id.txtAvatarEditarSeleccionado);

        btnGuardarCambiosPerfil = findViewById(R.id.btnGuardarCambiosPerfil);
        btnEliminarPerfil = findViewById(R.id.btnEliminarPerfil);
        btnCancelarEditarPerfil = findViewById(R.id.btnCancelarEditarPerfil);

        recibirDatosPerfil();
        mostrarDatosActuales();
        configurarAvatares();

        btnGuardarCambiosPerfil.setOnClickListener(v -> validarCambios());

        btnEliminarPerfil.setOnClickListener(v -> mostrarConfirmacionEliminar());

        btnCancelarEditarPerfil.setOnClickListener(v -> finish());
    }

    private void recibirDatosPerfil() {
        idPadre = getIntent().getIntExtra("id_padre", 0);
        idHijo = getIntent().getIntExtra("id_hijo", 0);
        nombreHijo = getIntent().getStringExtra("nombre_hijo");
        avatarSeleccionado = getIntent().getStringExtra("avatar");
        nivelActual = getIntent().getIntExtra("nivel_actual", 1);
        estrellas = getIntent().getIntExtra("estrellas", 0);

        if (avatarSeleccionado == null || avatarSeleccionado.isEmpty()) {
            avatarSeleccionado = "perro";
        }
    }

    private void mostrarDatosActuales() {
        etNombreEditarHijo.setText(nombreHijo);
        txtAvatarEditarSeleccionado.setText("Avatar seleccionado: " + avatarSeleccionado);
        marcarAvatarActual();
    }

    private void configurarAvatares() {
        imgEditarAvatarPerro.setOnClickListener(v -> seleccionarAvatar("perro", imgEditarAvatarPerro));
        imgEditarAvatarGato.setOnClickListener(v -> seleccionarAvatar("gato", imgEditarAvatarGato));
        imgEditarAvatarPollo.setOnClickListener(v -> seleccionarAvatar("pollo", imgEditarAvatarPollo));
        imgEditarAvatarRana.setOnClickListener(v -> seleccionarAvatar("rana", imgEditarAvatarRana));
        imgEditarAvatarConejo.setOnClickListener(v -> seleccionarAvatar("conejo", imgEditarAvatarConejo));
        imgEditarAvatarPanda.setOnClickListener(v -> seleccionarAvatar("panda", imgEditarAvatarPanda));
    }

    private void seleccionarAvatar(String avatar, ImageView avatarView) {
        avatarSeleccionado = avatar;

        txtAvatarEditarSeleccionado.setText("Avatar seleccionado: " + avatar);

        reiniciarAvatares();

        avatarView.setScaleX(1.18f);
        avatarView.setScaleY(1.18f);
        avatarView.setAlpha(1f);
    }

    private void marcarAvatarActual() {
        reiniciarAvatares();

        switch (avatarSeleccionado) {
            case "perro":
                seleccionarAvatar("perro", imgEditarAvatarPerro);
                break;
            case "gato":
                seleccionarAvatar("gato", imgEditarAvatarGato);
                break;
            case "pollo":
                seleccionarAvatar("pollo", imgEditarAvatarPollo);
                break;
            case "rana":
                seleccionarAvatar("rana", imgEditarAvatarRana);
                break;
            case "conejo":
                seleccionarAvatar("conejo", imgEditarAvatarConejo);
                break;
            case "panda":
                seleccionarAvatar("panda", imgEditarAvatarPanda);
                break;
            default:
                seleccionarAvatar("perro", imgEditarAvatarPerro);
                break;
        }
    }

    private void reiniciarAvatares() {
        ImageView[] avatares = {
                imgEditarAvatarPerro,
                imgEditarAvatarGato,
                imgEditarAvatarPollo,
                imgEditarAvatarRana,
                imgEditarAvatarConejo,
                imgEditarAvatarPanda
        };

        for (ImageView avatar : avatares) {
            avatar.setScaleX(1f);
            avatar.setScaleY(1f);
            avatar.setAlpha(0.65f);
        }
    }

    private void validarCambios() {
        String nuevoNombre = etNombreEditarHijo.getText().toString().trim();

        if (idHijo == 0) {
            Toast.makeText(
                    EditarPerfilActivity.this,
                    "No se recibió el perfil",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (nuevoNombre.isEmpty()) {
            etNombreEditarHijo.setError("Ingrese el nombre del niño");
            etNombreEditarHijo.requestFocus();
            return;
        }

        if (avatarSeleccionado.isEmpty()) {
            Toast.makeText(
                    EditarPerfilActivity.this,
                    "Seleccione un avatar",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        editarPerfil(nuevoNombre, avatarSeleccionado);
    }

    private void editarPerfil(String nuevoNombre, String nuevoAvatar) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_EDITAR_PERFIL,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.getBoolean("success");
                        String mensaje = jsonObject.getString("message");

                        Toast.makeText(
                                EditarPerfilActivity.this,
                                mensaje,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (success) {
                            finish();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(
                                EditarPerfilActivity.this,
                                "Error al procesar respuesta",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        EditarPerfilActivity.this,
                        "Error de conexión al editar perfil",
                        Toast.LENGTH_SHORT
                ).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();

                parametros.put("id_hijo", String.valueOf(idHijo));
                parametros.put("nombre_hijo", nuevoNombre);
                parametros.put("avatar", nuevoAvatar);

                return parametros;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }

    private void mostrarConfirmacionEliminar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Eliminar perfil");
        builder.setMessage("¿Seguro que deseas eliminar este perfil? Se perderá su progreso.");

        builder.setPositiveButton("Continuar", (dialog, which) -> mostrarDialogoClavePadre());

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void mostrarDialogoClavePadre() {
        EditText inputClave = new EditText(this);
        inputClave.setHint("Contraseña del padre");
        inputClave.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        inputClave.setPadding(40, 25, 40, 25);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("Ingrese la contraseña del padre para eliminar el perfil.")
                .setView(inputClave)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String clave = inputClave.getText().toString().trim();

                if (clave.isEmpty()) {
                    inputClave.setError("Ingrese la contraseña");
                    return;
                }

                validarClavePadreParaEliminar(clave, dialog);
            });
        });

        dialog.show();
    }

    private void validarClavePadreParaEliminar(String clave, AlertDialog dialog) {

        if (idPadre == 0) {
            Toast.makeText(
                    EditarPerfilActivity.this,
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
                                EditarPerfilActivity.this,
                                mensaje,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (success) {
                            dialog.dismiss();
                            eliminarPerfil();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(
                                EditarPerfilActivity.this,
                                "Error al procesar respuesta",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        EditarPerfilActivity.this,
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

    private void eliminarPerfil() {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_ELIMINAR_PERFIL,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.getBoolean("success");
                        String mensaje = jsonObject.getString("message");

                        Toast.makeText(
                                EditarPerfilActivity.this,
                                mensaje,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (success) {
                            Intent intent = new Intent(
                                    EditarPerfilActivity.this,
                                    SeleccionPerfilesActivity.class
                            );

                            intent.putExtra("id_padre", idPadre);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                            finish();
                        }

                    } catch (JSONException e) {
                        Toast.makeText(
                                EditarPerfilActivity.this,
                                "Error al procesar respuesta",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        EditarPerfilActivity.this,
                        "Error de conexión al eliminar perfil",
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
}