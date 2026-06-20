package com.example.palabritas_app;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import android.widget.LinearLayout;
import android.media.MediaPlayer;

public class NivelUnoActivity extends AppCompatActivity {

    ImageView imgPalabra;
    TextView txtPregunta, txtResultado, txtContadorPregunta;
    TextView starResultado1, starResultado2, starResultado3, starResultado4, starResultado5;
    android.widget.LinearLayout contenedorEstrellasResultado;
    MaterialButton btnOpcionUno, btnOpcionDos, btnOpcionTres, btnOpcionCuatro;
    MaterialButton btnSiguiente, btnVolverMenu;

    ArrayList<PreguntaNivel> listaPreguntas;

    int preguntaActual = 0;
    int respuestasCorrectas = 0;
    boolean respondioPregunta = false;

    int idHijo;
    int nivelActual;
    int estrellasActuales;

    boolean progresoGuardado = false;

    // Cambia esta IP por la IP real de tu computadora si cambia tu red
    String URL_ACTUALIZAR_PROGRESO = "http://192.168.8.109:8080/palabritas_php/actualizar_progreso.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nivel_uno);

        MusicManager.reproducir(this, R.raw.juego, true);

        idHijo = getIntent().getIntExtra("id_hijo", 0);
        nivelActual = getIntent().getIntExtra("nivel_actual", 1);
        estrellasActuales = getIntent().getIntExtra("estrellas", 0);

        imgPalabra = findViewById(R.id.img_palabra);
        txtPregunta = findViewById(R.id.txt_pregunta);
        txtResultado = findViewById(R.id.txt_resultado);
        txtContadorPregunta = findViewById(R.id.txt_contador_pregunta);

        contenedorEstrellasResultado = findViewById(R.id.contenedor_estrellas_resultado);

        starResultado1 = findViewById(R.id.star_resultado_1);
        starResultado2 = findViewById(R.id.star_resultado_2);
        starResultado3 = findViewById(R.id.star_resultado_3);
        starResultado4 = findViewById(R.id.star_resultado_4);
        starResultado5 = findViewById(R.id.star_resultado_5);

        btnOpcionUno = findViewById(R.id.btn_opcion_uno);
        btnOpcionDos = findViewById(R.id.btn_opcion_dos);
        btnOpcionTres = findViewById(R.id.btn_opcion_tres);
        btnOpcionCuatro = findViewById(R.id.btn_opcion_cuatro);
        btnSiguiente = findViewById(R.id.btn_siguiente);
        btnVolverMenu = findViewById(R.id.btn_volver_menu);

        cargarPreguntas();
        mostrarPregunta();

        btnOpcionUno.setOnClickListener(v -> verificarRespuesta(btnOpcionUno));
        btnOpcionDos.setOnClickListener(v -> verificarRespuesta(btnOpcionDos));
        btnOpcionTres.setOnClickListener(v -> verificarRespuesta(btnOpcionTres));
        btnOpcionCuatro.setOnClickListener(v -> verificarRespuesta(btnOpcionCuatro));

        btnSiguiente.setOnClickListener(v -> siguientePregunta());

        btnVolverMenu.setOnClickListener(v -> finish());
    }

    private void cargarPreguntas() {
        listaPreguntas = new ArrayList<>();

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.lapiz,
                "¿Cuál es la palabra correcta?",
                new String[]{"lapiz", "lápiz", "lápis", "lapis"},
                "lápiz"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.casa,
                "¿Cuál es la palabra correcta?",
                new String[]{"caza", "casa", "kasa", "cas"},
                "casa"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.sol,
                "¿Cuál es la palabra correcta?",
                new String[]{"sol", "zol", "sal", "sul"},
                "sol"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.mesa,
                "¿Cuál es la palabra correcta?",
                new String[]{"meza", "mesa", "misa", "masa"},
                "mesa"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.gato1,
                "¿Cuál es la palabra correcta?",
                new String[]{"gato", "jato", "pato", "gatu"},
                "gato"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.pato,
                "¿Cuál es la palabra correcta?",
                new String[]{"pato", "bato", "dato", "patu"},
                "pato"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.silla,
                "¿Cuál es la palabra correcta?",
                new String[]{"sila", "silla", "cilla", "siyo"},
                "silla"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.pelota,
                "¿Cuál es la palabra correcta?",
                new String[]{"pelota", "belota", "peloto", "pelotae"},
                "pelota"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.leche,
                "¿Cuál es la palabra correcta?",
                new String[]{"leche", "leke", "lechi", "leje"},
                "leche"
        ));

        listaPreguntas.add(new PreguntaNivel(
                R.drawable.mano,
                "¿Cuál es la palabra correcta?",
                new String[]{"nano", "mano", "mamo", "mana"},
                "mano"
        ));
    }

    private void mostrarPregunta() {
        PreguntaNivel pregunta = listaPreguntas.get(preguntaActual);

        imgPalabra.setImageResource(pregunta.getImagen());
        txtPregunta.setText(pregunta.getPregunta());
        txtResultado.setText("");

        txtContadorPregunta.setText(
                "Pregunta " + (preguntaActual + 1) + " de " + listaPreguntas.size()
        );

        btnOpcionUno.setText(pregunta.getOpciones()[0]);
        btnOpcionDos.setText(pregunta.getOpciones()[1]);
        btnOpcionTres.setText(pregunta.getOpciones()[2]);
        btnOpcionCuatro.setText(pregunta.getOpciones()[3]);

        reiniciarBotones();

        respondioPregunta = false;

        if (preguntaActual == listaPreguntas.size() - 1) {
            btnSiguiente.setText("Finalizar nivel");
        } else {
            btnSiguiente.setText("Siguiente");
        }
    }

    private void verificarRespuesta(MaterialButton botonSeleccionado) {
        if (respondioPregunta) {
            return;
        }

        PreguntaNivel pregunta = listaPreguntas.get(preguntaActual);
        String respuestaUsuario = botonSeleccionado.getText().toString();

        if (respuestaUsuario.equals(pregunta.getRespuestaCorrecta())) {

            botonSeleccionado.setBackgroundTintList(
                    getColorStateList(android.R.color.holo_green_light)
            );

            txtResultado.setText("¡Muy bien! 🎉");
            txtResultado.setTextColor(getColor(android.R.color.holo_green_dark));

            respuestasCorrectas++;

            Toast.makeText(
                    NivelUnoActivity.this,
                    "Respuesta correcta",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            botonSeleccionado.setBackgroundTintList(
                    getColorStateList(android.R.color.holo_orange_light)
            );

            txtResultado.setText("Intenta otra vez 😊");
            txtResultado.setTextColor(getColor(android.R.color.holo_orange_dark));

            Toast.makeText(
                    NivelUnoActivity.this,
                    "Respuesta incorrecta",
                    Toast.LENGTH_SHORT
            ).show();
        }

        respondioPregunta = true;
        bloquearOpciones();
    }

    private void siguientePregunta() {
        if (!respondioPregunta) {
            Toast.makeText(
                    NivelUnoActivity.this,
                    "Primero selecciona una respuesta",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (preguntaActual < listaPreguntas.size() - 1) {
            preguntaActual++;
            mostrarPregunta();
        } else {
            mostrarResultadoFinal();
        }
    }

    private void mostrarResultadoFinal() {

        int estrellasGanadas = calcularEstrellasGanadas();
        txtContadorPregunta.setText("Nivel completado");

        if (estrellasGanadas >= 4) {
            reproducirEfecto(R.raw.ganar);

            imgPalabra.setImageResource(R.drawable.micro_feli);

            txtPregunta.setText("¡Excelente trabajo!");
            txtResultado.setText("Estas son tus estrellas:");
            mostrarEstrellasResultado(estrellasGanadas);
            txtResultado.setTextColor(getColor(android.R.color.holo_green_dark));

        } else {
            reproducirEfecto(R.raw.perder);

            imgPalabra.setImageResource(R.drawable.micro_sad);

            txtPregunta.setText("¡Buen intento!");
            txtResultado.setText("Puedes intentarlo otra vez para ganar más estrellas");
            mostrarEstrellasResultado(estrellasGanadas);
            txtResultado.setTextColor(getColor(android.R.color.holo_orange_dark));
        }

        btnOpcionUno.setVisibility(View.GONE);
        btnOpcionDos.setVisibility(View.GONE);
        btnOpcionTres.setVisibility(View.GONE);
        btnOpcionCuatro.setVisibility(View.GONE);

        btnSiguiente.setVisibility(View.GONE);

        btnVolverMenu.setText("Volver al menú principal");

        if (!progresoGuardado) {
            int nuevoNivel = 2;
            actualizarProgreso(nuevoNivel, estrellasGanadas);
            progresoGuardado = true;
        }
    }

    private void actualizarProgreso(int nuevoNivel, int estrellasGanadas) {

        if (idHijo == 0) {
            Toast.makeText(
                    NivelUnoActivity.this,
                    "No se pudo guardar el progreso",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_ACTUALIZAR_PROGRESO,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        boolean success = jsonObject.getBoolean("success");
                        String mensaje = jsonObject.getString("message");

                        Toast.makeText(
                                NivelUnoActivity.this,
                                mensaje,
                                Toast.LENGTH_SHORT
                        ).show();

                    } catch (JSONException e) {
                        Toast.makeText(
                                NivelUnoActivity.this,
                                "Error al procesar respuesta del servidor",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                error -> Toast.makeText(
                        NivelUnoActivity.this,
                        "Error de conexión al guardar progreso",
                        Toast.LENGTH_SHORT
                ).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> parametros = new HashMap<>();

                parametros.put("id_hijo", String.valueOf(idHijo));
                parametros.put("nivel_actual", String.valueOf(nuevoNivel));
                parametros.put("estrellas_ganadas", String.valueOf(estrellasGanadas));

                return parametros;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }

    private void bloquearOpciones() {
        btnOpcionUno.setEnabled(false);
        btnOpcionDos.setEnabled(false);
        btnOpcionTres.setEnabled(false);
        btnOpcionCuatro.setEnabled(false);
    }

    private void reiniciarBotones() {
        btnOpcionUno.setVisibility(View.VISIBLE);
        btnOpcionDos.setVisibility(View.VISIBLE);
        btnOpcionTres.setVisibility(View.VISIBLE);
        btnOpcionCuatro.setVisibility(View.VISIBLE);
        btnSiguiente.setVisibility(View.VISIBLE);

        btnOpcionUno.setEnabled(true);
        btnOpcionDos.setEnabled(true);
        btnOpcionTres.setEnabled(true);
        btnOpcionCuatro.setEnabled(true);
        btnSiguiente.setEnabled(true);

        btnOpcionUno.setBackgroundTintList(getColorStateList(R.color.azul_principal));
        btnOpcionDos.setBackgroundTintList(getColorStateList(R.color.azul_principal));
        btnOpcionTres.setBackgroundTintList(getColorStateList(R.color.azul_principal));
        btnOpcionCuatro.setBackgroundTintList(getColorStateList(R.color.azul_principal));
    }

    private void mostrarEstrellasResultado(int estrellasGanadas) {

        TextView[] estrellas = {
                starResultado1,
                starResultado2,
                starResultado3,
                starResultado4,
                starResultado5
        };

        contenedorEstrellasResultado.setVisibility(View.VISIBLE);

        for (int i = 0; i < estrellas.length; i++) {
            if (i < estrellasGanadas) {
                estrellas[i].setText("★");
                estrellas[i].setTextColor(getColor(android.R.color.holo_orange_light));
            } else {
                estrellas[i].setText("☆");
                estrellas[i].setTextColor(getColor(android.R.color.black));
            }
        }
    }

    private int calcularEstrellasGanadas() {
        if (respuestasCorrectas >= 9) {
            return 5;
        } else if (respuestasCorrectas >= 7) {
            return 4;
        } else if (respuestasCorrectas >= 5) {
            return 3;
        } else if (respuestasCorrectas >= 3) {
            return 2;
        } else if (respuestasCorrectas >= 1) {
            return 1;
        } else {
            return 0;
        }
    }

    private void reproducirEfecto(int sonido) {
        MediaPlayer efecto = MediaPlayer.create(this, sonido);

        if (efecto != null) {
            efecto.setOnCompletionListener(MediaPlayer::release);
            efecto.start();
        }
    }
}