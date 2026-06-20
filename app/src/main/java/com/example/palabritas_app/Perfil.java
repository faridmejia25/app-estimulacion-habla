package com.example.palabritas_app;

public class Perfil {

    private int idHijo;
    private String nombreHijo;
    private String avatar;
    private int nivelActual;
    private int estrellas;

    public Perfil(int idHijo, String nombreHijo, String avatar, int nivelActual, int estrellas) {
        this.idHijo = idHijo;
        this.nombreHijo = nombreHijo;
        this.avatar = avatar;
        this.nivelActual = nivelActual;
        this.estrellas = estrellas;
    }

    public int getIdHijo() {
        return idHijo;
    }

    public String getNombreHijo() {
        return nombreHijo;
    }

    public String getAvatar() {
        return avatar;
    }

    public int getNivelActual() {
        return nivelActual;
    }

    public int getEstrellas() {
        return estrellas;
    }
}
