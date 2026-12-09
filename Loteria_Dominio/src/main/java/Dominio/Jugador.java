/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dominio;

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
    
    void sumarPuntos(int puntos) { 
        puntuaje += puntos; 
    }
    
    void abandonar() { 
        activo = false; 
    }
}
