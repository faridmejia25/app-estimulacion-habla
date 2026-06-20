package com.example.palabritas_app;

public class PreguntaNivel {

    private int imagen;
    private String pregunta;
    private String[] opciones;
    private String respuestaCorrecta;

    public PreguntaNivel(int imagen, String pregunta, String[] opciones, String respuestaCorrecta) {
        this.imagen = imagen;
        this.pregunta = pregunta;
        this.opciones = opciones;
        this.respuestaCorrecta = respuestaCorrecta;
    }

    public int getImagen() {
        return imagen;
    }

    public String getPregunta() {
        return pregunta;
    }

    public String[] getOpciones() {
        return opciones;
    }

    public String getRespuestaCorrecta() {
        return respuestaCorrecta;
    }
}
