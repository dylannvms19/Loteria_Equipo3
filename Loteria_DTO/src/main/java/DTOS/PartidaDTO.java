/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTOS;

import java.util.ArrayList;
import java.util.List;

/**
 * Transporta la foto pública de la partida. La baraja pendiente permanece en el dominio.
 * @author MrGam
 */
public class PartidaDTO implements IContenidoMensaje {

    private ConfiguracionPartida configuracion = ConfiguracionPartida.PREDETERMINADA;

    public ConfiguracionPartida getConfiguracion() { return configuracion; }
    public void setConfiguracion(ConfiguracionPartida configuracion) { this.configuracion = configuracion; }

    private CartaDTO cartaActual;
    private List<CartaDTO> cartasGritadas;
    private List<JugadorDTO> jugadores;
    private String aviso;
    private boolean finalizada;
    private boolean hayCartas;

    public PartidaDTO() {
        this.cartasGritadas = new ArrayList<>();
        this.jugadores = new ArrayList<>();
    }

    public PartidaDTO(CartaDTO cartaActual, List<CartaDTO> cartasGritadas, List<JugadorDTO> jugadores, String aviso, boolean finalizada, boolean hayCartas) {
        this.cartaActual = cartaActual;
        this.cartasGritadas = cartasGritadas;
        this.jugadores = jugadores;
        this.aviso = aviso;
        this.finalizada = finalizada;
        this.hayCartas = hayCartas;
    }

    public CartaDTO getCartaActual() {
        return cartaActual;
    }

    public void setCartaActual(CartaDTO cartaActual) {
        this.cartaActual = cartaActual;
    }

    public List<CartaDTO> getCartasGritadas() {
        return cartasGritadas;
    }

    public void setCartasGritadas(List<CartaDTO> cartasGritadas) {
        this.cartasGritadas = cartasGritadas;
    }

    public List<JugadorDTO> getJugadores() {
        return jugadores;
    }

    public void setJugadores(List<JugadorDTO> jugadores) {
        this.jugadores = jugadores;
    }

    public String getAviso() {
        return aviso;
    }

    public void setAviso(String aviso) {
        this.aviso = aviso;
    }

    public boolean isFinalizada() {
        return finalizada;
    }

    public void setFinalizada(boolean finalizada) {
        this.finalizada = finalizada;
    }

    public boolean isHayCartas() {
        return hayCartas;
    }

    public void setHayCartas(boolean hayCartas) {
        this.hayCartas = hayCartas;
    }
}
