package com.example.palabritas_app;

import android.content.Context;
import android.media.MediaPlayer;

public class MusicManager {

    private static MediaPlayer mediaPlayer;
    private static int sonidoActual = 0;

    public static void reproducir(Context context, int sonido, boolean repetir) {

        // Si ya está sonando el mismo audio, no lo reinicia
        if (mediaPlayer != null && sonidoActual == sonido) {
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
            }
            return;
        }

        // Si es otro audio diferente, detiene el anterior
        detener();

        mediaPlayer = MediaPlayer.create(context.getApplicationContext(), sonido);
        sonidoActual = sonido;

        if (mediaPlayer != null) {
            mediaPlayer.setLooping(repetir);
            mediaPlayer.start();
        }
    }

    public static void detener() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }

            mediaPlayer.release();
            mediaPlayer = null;
            sonidoActual = 0;
        }
    }

    public static void pausar() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    public static void continuar() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
    }

    public static int getSonidoActual() {
        return sonidoActual;
    }
}