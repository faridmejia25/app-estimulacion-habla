package com.example.palabritas_app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import android.media.MediaPlayer;

public class NivelTresActivity extends AppCompatActivity {

    ImageView imgPalabraTres;
    TextView txtPalabraPronunciar, txtEscuchado, txtResultadoTres, txtContadorPreguntaTres;
    ImageButton btnHablarMic;
    MaterialButton btnSiguienteTres, btnVolverMenuTres;

    LinearLayout contenedorEstrellasResultado;
    TextView star1, star2, star3, star4, star5;

    ArrayList<PreguntaPronunciacion> listaPalabras;

    int preguntaActual = 0;
    int respuestasCorrectas = 0;
    boolean respondioPregunta = false;
    boolean progresoGuardado = false;

    int idHijo;
    int nivelActual;
    int estrellasActuales;

    SpeechRecognizer speechRecognizer;
    Intent speechIntent;
    TextToSpeech textToSpeech;

    String palabraCorrecta = "";

    String URL_ACTUALIZAR_PROGRESO = "http://192.168.8.109:8080/palabritas_php/actualizar_progreso.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nivel_tres);

        MusicManager.reproducir(this, R.raw.juego, true);

        idHijo = getIntent().getIntExtra("id_hijo", 0);
        nivelActual = getIntent().getIntExtra("nivel_actual", 1);
        estrellasActuales = getIntent().getIntExtra("estrellas", 0);

        imgPalabraTres = findViewById(R.id.img_palabra_tres);
        txtPalabraPronunciar = findViewById(R.id.txt_palabra_pronunciar);
        txtEscuchado = findViewById(R.id.txt_escuchado);
        txtResultadoTres = findViewById(R.id.txt_resultado_tres);
        txtContadorPreguntaTres = findViewById(R.id.txt_contador_pregunta_tres);

        btnHablarMic = findViewById(R.id.btn_hablar_mic);
        btnSiguienteTres = findViewById(R.id.btn_siguiente_tres);
        btnVolverMenuTres = findViewById(R.id.btn_volver_menu_tres);

        contenedorEstrellasResultado = findViewById(R.id.contenedor_estrellas_resultado_tres);
        star1 = findViewById(R.id.star_resultado_tres_1);
        star2 = findViewById(R.id.star_resultado_tres_2);
        star3 = findViewById(R.id.star_resultado_tres_3);
        star4 = findViewById(R.id.star_resultado_tres_4);
        star5 = findViewById(R.id.star_resultado_tres_5);

        verificarPermisoMicrofono();
        configurarTextToSpeech();
        configurarSpeechRecognizer();

        cargarPalabras();
        mostrarPregunta();

        btnSiguienteTres.setOnClickListener(v -> siguientePregunta());
        btnVolverMenuTres.setOnClickListener(v -> finish());

        btnHablarMic.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                iniciarEscucha();
                btnHablarMic.setScaleX(0.92f);
                btnHablarMic.setScaleY(0.92f);
                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_UP) {
                detenerEscucha();
                btnHablarMic.setScaleX(1f);
                btnHablarMic.setScaleY(1f);
                return true;
            }

            return true;
        });
    }

    private void verificarPermisoMicrofono() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    100
            );
        }
    }

    private void configurarTextToSpeech() {
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.setLanguage(new Locale("es", "ES"));
                textToSpeech.setSpeechRate(0.85f);
            }
        });
    }

    private void configurarSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);

        speechIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        speechIntent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES");
        speechIntent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);

        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                txtEscuchado.setText("Escuchando...");
            }

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {
                txtEscuchado.setText("Procesando...");
            }

            @Override
            public void onError(int error) {
                txtEscuchado.setText("No pude escuchar bien. Intenta otra vez.");
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> resultados = results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                );

                if (resultados != null && resultados.size() > 0) {
                    String palabraEscuchada = resultados.get(0).toLowerCase().trim();
                    txtEscuchado.setText("Escuché: " + palabraEscuchada);
                    verificarPronunciacion(palabraEscuchada);
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });
    }

    private void cargarPalabras() {
        listaPalabras = new ArrayList<>();

        listaPalabras.add(new PreguntaPronunciacion(R.drawable.casa, "casa"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.mesa, "mesa"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.sol, "sol"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.gato1, "gato"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.lapiz, "lápiz"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.pato, "pato"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.silla, "silla"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.pelota, "pelota"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.leche, "leche"));
        listaPalabras.add(new PreguntaPronunciacion(R.drawable.mano, "mano"));
    }

    private void mostrarPregunta() {
        PreguntaPronunciacion pregunta = listaPalabras.get(preguntaActual);

        palabraCorrecta = pregunta.getPalabra().toLowerCase();

        imgPalabraTres.setImageResource(pregunta.getImagen());
        txtPalabraPronunciar.setText(pregunta.getPalabra().toUpperCase());
        txtContadorPreguntaTres.setText("Palabra " + (preguntaActual + 1) + " de " + listaPalabras.size());

        txtEscuchado.setText("Mantén presionado el micrófono y repite la palabra");
        txtResultadoTres.setText("");
        contenedorEstrellasResultado.setVisibility(View.GONE);

        respondioPregunta = false;
        btnHablarMic.setVisibility(View.VISIBLE);
        btnSiguienteTres.setVisibility(View.VISIBLE);

        if (preguntaActual == listaPalabras.size() - 1) {
            btnSiguienteTres.setText("Finalizar nivel");
        } else {
            btnSiguienteTres.setText("Siguiente");
        }

        reproducirPalabra(pregunta.getPalabra());
    }

    private void reproducirPalabra(String palabra) {
        if (textToSpeech != null) {
            textToSpeech.speak(
                    palabra,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "palabra_actual"
            );
        }
    }

    private void iniciarEscucha() {
        if (respondioPregunta) {
            Toast.makeText(this, "Ya respondiste esta palabra", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            speechRecognizer.startListening(speechIntent);
        } else {
            verificarPermisoMicrofono();
        }
    }

    private void detenerEscucha() {
        try {
            speechRecognizer.stopListening();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void verificarPronunciacion(String palabraEscuchada) {
        if (respondioPregunta) {
            return;
        }

        String escuchadaNormalizada = normalizarTexto(palabraEscuchada);
        String correctaNormalizada = normalizarTexto(palabraCorrecta);

        if (escuchadaNormalizada.contains(correctaNormalizada)) {
            respuestasCorrectas++;
            respondioPregunta = true;

            txtResultadoTres.setText("¡Muy bien! 🎉");
            txtResultadoTres.setTextColor(getColor(android.R.color.holo_green_dark));

            imgPalabraTres.setImageResource(R.drawable.micro_feli);

        } else {
            respondioPregunta = true;

            txtResultadoTres.setText("Buen intento 😊");
            txtResultadoTres.setTextColor(getColor(android.R.color.holo_orange_dark));

            imgPalabraTres.setImageResource(R.drawable.micro_sad);
        }
    }

    private String normalizarTexto(String texto) {
        return texto
                .toLowerCase()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
                .trim();
    }

    private void siguientePregunta() {
        if (!respondioPregunta) {
            Toast.makeText(
                    this,
                    "Primero mantén presionado el micrófono y repite la palabra",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (preguntaActual < listaPalabras.size() - 1) {
            preguntaActual++;
            mostrarPregunta();
        } else {
            mostrarResultadoFinal();
        }
    }

    private void mostrarResultadoFinal() {
        int estrellasGanadas = calcularEstrellasGanadas();
        txtContadorPreguntaTres.setText("Nivel completado");

        if (estrellasGanadas >= 4) {
            reproducirEfecto(R.raw.ganar);

            imgPalabraTres.setImageResource(R.drawable.micro_feli);
            txtPalabraPronunciar.setText("¡Excelente trabajo!");
            txtResultadoTres.setText("Estas son tus estrellas:");
            txtResultadoTres.setTextColor(getColor(android.R.color.holo_green_dark));
        } else {
            reproducirEfecto(R.raw.perder);

            imgPalabraTres.setImageResource(R.drawable.micro_sad);
            txtPalabraPronunciar.setText("¡Buen intento!");
            txtResultadoTres.setText("Puedes intentarlo otra vez para ganar más estrellas");
            txtResultadoTres.setTextColor(getColor(android.R.color.holo_orange_dark));
        }

        txtEscuchado.setText("");
        btnHablarMic.setVisibility(View.GONE);
        btnSiguienteTres.setVisibility(View.GONE);
        btnVolverMenuTres.setText("Volver al menú principal");

        mostrarEstrellasResultado(estrellasGanadas);

        if (!progresoGuardado) {
            int nuevoNivel = 3;
            actualizarProgreso(nuevoNivel, estrellasGanadas);
            progresoGuardado = true;
        }
    }

    private void mostrarEstrellasResultado(int estrellasGanadas) {
        TextView[] estrellas = {star1, star2, star3, star4, star5};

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

    private void actualizarProgreso(int nuevoNivel, int estrellasGanadas) {
        if (idHijo == 0) {
            Toast.makeText(this, "No se pudo guardar el progreso", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_ACTUALIZAR_PROGRESO,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String mensaje = jsonObject.getString("message");

                        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();

                    } catch (JSONException e) {
                        Toast.makeText(this, "Error al procesar respuesta del servidor", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error de conexión al guardar progreso", Toast.LENGTH_SHORT).show()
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

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }

        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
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