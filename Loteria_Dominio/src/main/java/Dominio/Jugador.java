/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dominio;

import DTOS.JugadorDTO.Avatar;

/**
 * Mantiene el nombre, el puntaje y el estado activo de un jugador durante la partida.
 * @author Diego
 */
class Jugador {
private TarjetaJugador tarjeta;
private int idJugador;
    private String nombre;
    private int puntuaje;
    private boolean activo= true;

    void asignarTarjeta(TarjetaJugador tarjeta) {
        this.tarjeta = tarjeta;
    }

    TarjetaJugador getTarjeta() {
        return tarjeta;
    }

    private String avatar;
    static Jugador registrar(int id, String nombre, String avatar) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Escribe el nombre del jugador.");
        }
        Jugador jugador = new Jugador(id, nombre.strip(), 0);
        jugador.avatar = Avatar.desdeCodigo(avatar).name();
        return jugador;
    }

    String getAvatar() { return avatar; }

    void completarPerfil(String nombre, String avatar) {
        if (this.nombre.isEmpty() && nombre != null && !nombre.isBlank()) {
            this.nombre = nombre;
            this.avatar = avatar;
        }
    }

    private boolean confirmarInicio;

    //--------------------------------------------------------------------------
    //CASO DE USO JOS
    //--------------------------------------------------------------------------
    //Indica si el jugador ya apartó su tarjeta
    public boolean tieneTarjeta() {
        return tarjeta != null;
    }
    //--------------------------------------------------------------------------
    //FIN CASO DE USO JOS
    //--------------------------------------------------------------------------
    public Jugador(int idJugador, String nombre, int puntuaje) {
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.puntuaje = puntuaje;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntuaje() {
        return puntuaje;
    }
    
    public boolean isActivo() { 
        return activo; 
    }
    
    boolean isConfirmarInicio() {
        return confirmarInicio;
    }

    void setConfirmarInicio(boolean confirmarInicio) {
        this.confirmarInicio = confirmarInicio;
    }

    void sumarPuntos(int puntos) { 
        puntuaje += puntos; 
    }
    
    void abandonar() { 
        activo = false; 
    }
}
