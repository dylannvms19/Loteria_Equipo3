/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package MVC_JugarPartida;

import Dominio.Carta;
import Dominio.Jugador;
import Dominio.ResumenJugador;
import java.util.List;

/**
 * Ofrece a la vista consultas de la partida y la suscripción a sus cambios.
 * @author josma
 */
public interface IModelo {

    //Obtener la tarjeta del jugador
    List<Carta> getCartasTabla(Jugador jugador);

    //Obtener las casillas marcadas
    boolean[] getCasillasMarcadas(Jugador jugador);

    //Obtener la carta actual del baraja 
    Carta getCartaActual();

    //Obtener las cartas ya gritadas del bonche 
    List<Carta> getCartasGritadas();

    //Obtener el resumen de los jugadores sin el jugador consultante
    List<ResumenJugador> getJugadores(Jugador jugador);

    //Obtener el puntaje del jugador
    int getPuntaje(Jugador jugador);

    /** Mensaje de estado para mostrar en el marcador. */
    String getAviso();

    //Metodo para saber si la partida esta finalizada o cancelada
    boolean isFinalizada();

    boolean isIniciada();

    //Metodo para saber si es que aún hay cartas en la baraja
    boolean hayCartas();

    //Método para saber si el gritón esta en modo automatico 
    boolean isAutomatico();

    // Intervalo del modo automático, en milisegundos. 
    int getIntervalo();

    //dependencias con la Ivista
    void attach(IVista observador);

    void detach(IVista observador);
}
