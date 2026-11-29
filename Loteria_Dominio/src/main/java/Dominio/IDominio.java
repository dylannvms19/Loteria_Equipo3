/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Dominio;

import DTOS.PartidaDTO;
import Dominio.Partida.MetodoVictoria;
import java.util.List;

/**
 * Define las jugadas locales y el intercambio de estado público de la partida.
 * @author Diego
 */
public interface IDominio {

    String PREFIJO_CARTA = "CARTA:";

    Carta jalarCarta();

    void registrarCartaGritada(int idCarta);

    void aplicarMensaje(String mensaje);

    /** Acepta una marca nueva si la posición es válida y su carta ya salió. */
    boolean marcarCasilla(Jugador jugador, int posicion);

    /** Registra el premio si el jugador completa el patrón y el método sigue disponible. */
    boolean reclamarPremio(Jugador jugador, MetodoVictoria metodo);

    void abandonarPartida(Jugador jugador);

    List<Carta> getCartasTabla(Jugador jugador);

    boolean[] getCasillasMarcadas(Jugador jugador);

    Carta getCartaActual();

    List<Carta> getCartasGritadas();

    List<ResumenJugador> getJugadores();

    int getPuntaje(Jugador jugador);

    String getAviso();

    boolean isFinalizada();

    boolean hayCartas();

    /** Prepara una foto pública para publicar después de una jugada local. */
    PartidaDTO getEstado();

    /** Incorpora una foto de los mismos tableros sin repetir cartas ni premios. */
    void incorporarEstadoRemoto(PartidaDTO foto);
}
