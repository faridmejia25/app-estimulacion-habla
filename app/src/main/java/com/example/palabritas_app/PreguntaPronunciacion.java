package com.example.palabritas_app;

public class PreguntaPronunciacion {

    private int imagen;
    private String palabra;

    public PreguntaPronunciacion(int imagen, String palabra) {
        this.imagen = imagen;
        this.palabra = palabra;
    }

    public int getImagen() {
        return imagen;
    }

    public String getPalabra() {
        return palabra;
    }
}
